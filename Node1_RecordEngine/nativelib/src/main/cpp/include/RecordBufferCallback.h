#ifndef OBOE_RECORD_RECORDINGCALLBACK_H
#define OBOE_RECORD_RECORDINGCALLBACK_H


#include <oboe/AudioStream.h>
#include "RecordBufferQueue.h"

#ifndef MODULE_NAME
#define MODULE_NAME  "RecordBufferCallback"
#endif


class RecordBufferCallback : public oboe::AudioStreamCallback {

private:
    const char* TAG = "RecordBufferCallback:: %s";
    RecordBufferQueue* pBufferQueue = nullptr;
    JNIEnv* env;

public:
    RecordBufferCallback() = default;
    /** RecordBufferQueue instance passed from OboeAudioEngine replacing nullptr reference **/
    explicit RecordBufferCallback(RecordBufferQueue* recordBufferQueue) {
        pBufferQueue = recordBufferQueue;
    }

    /** Defined by oboe::AudioStreamCallback **/
    oboe::DataCallbackResult
    onAudioReady(oboe::AudioStream *audioStream, void *audioData, int32_t numFrames);

    /** Defined by oboe::AudioStreamCallback **/
    oboe::DataCallbackResult processRecordingFrames(int16_t *audioData);
};

#endif //OBOE_RECORD_RECORDINGCALLBACK_H
