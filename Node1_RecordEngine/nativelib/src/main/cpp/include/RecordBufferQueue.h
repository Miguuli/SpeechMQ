
#ifndef OBOE_RECORD_BUFFERQUEUE_H
#define OBOE_RECORD_BUFFERQUEUE_H

#ifndef MODULE_NAME
#define MODULE_NAME  "RecordBufferQueue"
#endif


#include "../utils/LockFreeQueue.h"
#include <jni.h>

constexpr int sampleCnt = 960;
constexpr int queueItems = 4;
/**
 * Buffer Queue that pushes items to lock-free queue and pops them.
 * Then it copies the items to a byte buffer jobjects address
 * and finally using JNI forwards them to RecordBufferInterface.kt
 */
class RecordBufferQueue {

public:
    void enableStream(bool streamEnabled) { mStreamEnabled = streamEnabled; };
    void eventLoop(JNIEnv *pEnv);
    LockFreeQueue<int16_t*, queueItems> lockFreeQueue;
    int16_t* mRecordBuffer = new int16_t[sampleCnt]{0};
private:
    const char* TAG = "RecordBufferQueue:: %s";

    /** JNI parameters for accessing Kotlin classes **/
    jclass recordBufferEventId = nullptr;
    jmethodID recordBufferEventCtor = nullptr;
    jobject recordBufferEventCtorObj = nullptr;
    jmethodID newBuffer = nullptr;
    jobject recordBufferObj = nullptr;
    std::atomic<bool> mStreamEnabled {false };

    void sendNewBuffer(JNIEnv *env, int16_t* pInt);
    void initBufferEvent(JNIEnv *env);
};

#endif //OBOE_RECORD_BUFFERQUEUE_H
