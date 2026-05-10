
#ifndef MODULE_NAME
#define MODULE_NAME  "nativelib"
#endif

#include "include/OboeAudioEngine.h"

const char *TAG = "nativelib:: %s";
static OboeAudioEngine *audioEngine = nullptr;

extern "C" {

/** Construct OboeAudioEngine
 * @param JNIEnv *env
 * @param jclass clazz
 */
JNIEXPORT jboolean JNICALL
Java_com_example_nativelib_RecordEngine_create(JNIEnv *env,
                                                           jclass clazz) {

    LOGD(TAG, "create(): ");

    if (audioEngine == nullptr) {
        audioEngine = new OboeAudioEngine();
    }

    return (audioEngine != nullptr);
}

/** Delete OboeAudioEngine
 * @param JNIEnv *env
 * @param jclass clazz
 */
JNIEXPORT void JNICALL
Java_com_example_nativelib_RecordEngine_delete(JNIEnv *env, jclass) {

    LOGD(TAG, "delete(): ");

    delete audioEngine;
    audioEngine = nullptr;

}

/** Start recording a Oboe::ManagedStream
 * @param JNIEnv *env
 * @param jclass clazz
 */
JNIEXPORT void JNICALL
Java_com_example_nativelib_RecordEngine_startRecording(JNIEnv *env, jclass) {
    LOGD(TAG, "startRecording(): ");

    if (audioEngine != nullptr) {
        audioEngine->startRecording(env);
    }
}

/** Stop recording OboeAudioEngine
 * Leads to a close of audiostream
 * @param JNIEnv *env
 * @param jclass clazz
 */
JNIEXPORT void JNICALL
Java_com_example_nativelib_RecordEngine_stopRecording(JNIEnv *env, jclass) {

    LOGD(TAG, "stopRecording(): ");

    if (audioEngine == nullptr) {
        LOGE(TAG, "audioEngine is null, you must call create() method before calling this method");
        return;
    }

    audioEngine->stopRecording();
}
}
