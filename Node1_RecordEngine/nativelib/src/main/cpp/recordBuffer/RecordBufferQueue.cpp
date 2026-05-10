#include "../include/RecordBufferQueue.h"

/**
 * Polls for recording buffer items in lock-free queue
 * Then passes buffer to be sent by sendNewBuffer
 * @param pEnv
 */
void RecordBufferQueue::eventLoop(JNIEnv *pEnv) {
    initBufferEvent(pEnv);

    while(mStreamEnabled) {
        if (lockFreeQueue.peek(mRecordBuffer)) {
            lockFreeQueue.pop(mRecordBuffer);
            sendNewBuffer(pEnv, mRecordBuffer);
        }
    }
}

/** Initializes JNI parameters to enable access to Kotlin classes through JNI
 *
 * @param env
 */
void RecordBufferQueue::initBufferEvent(JNIEnv *env) {

    recordBufferEventId = env->FindClass("com/example/nativelib/RecordBufferEvent");
    recordBufferEventCtor = env->GetMethodID(recordBufferEventId, "<init>", "()V");
    recordBufferEventCtorObj = env->NewObject(recordBufferEventId, recordBufferEventCtor);
    recordBufferObj = env->NewDirectByteBuffer(mRecordBuffer, 960 * 2);
    newBuffer = env->GetMethodID(recordBufferEventId, "newBuffer",
                                 "(Ljava/nio/ByteBuffer;)V");
}

/**
 * Copies short recording buffer to a jobject (= byte buffer) and sends it to RecordBufferInterface
 * @param env
 * @param pRecordBuffer
 */
void RecordBufferQueue::sendNewBuffer(JNIEnv *env, int16_t *pRecordBuffer) {

    if(recordBufferEventId){
        std::memcpy(env->GetDirectBufferAddress(recordBufferObj), pRecordBuffer, sampleCnt * 2);
        if(recordBufferEventCtor){
            env->CallVoidMethod(recordBufferEventCtorObj, newBuffer, recordBufferObj);
        }
    }
}