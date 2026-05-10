#include "../include/RecordBufferCallback.h"
#include <jni.h>

/**
 * Gives a callback result when a buffer is ready
 * Audiodata cast to int16_t to fit for ASR engines buffer type
 * @param audioStream
 * @param audioData
 * @param numFrames
 * @return
 */
oboe::DataCallbackResult
RecordBufferCallback::onAudioReady(oboe::AudioStream *audioStream, void *audioData, int32_t numFrames) {
    return processRecordingFrames(static_cast<int16_t *>(audioData));
}

/**
 * Pushes audioData to lock-free queue in RecordBufferQueue
 * @param audioData
 * @return
 */
oboe::DataCallbackResult
RecordBufferCallback::processRecordingFrames(int16_t *audioData) {

    if(pBufferQueue) {
        pBufferQueue->lockFreeQueue.push(audioData);
    }
    return oboe::DataCallbackResult::Continue;
}