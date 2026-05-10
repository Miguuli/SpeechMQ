
#ifndef OBOE_RECORD_AUDIOENGINE_H
#define OBOE_RECORD_AUDIOENGINE_H

#ifndef MODULE_NAME
#define MODULE_NAME  "OboeAudioEngine"
#endif

#include <jni.h>
#include <oboe/Oboe.h>
#include "../utils/logging.h"
#include <oboe/Definitions.h>
#include <oboe/AudioStream.h>
#include "RecordBufferQueue.h"
#include "RecordBufferCallback.h"

/**
 * Oboe AudioStream implementation for recording audio
 */
class OboeAudioEngine {

public:
    OboeAudioEngine();
    ~OboeAudioEngine();

    /** Instance of Oboe callback class **/
    RecordBufferCallback recordingCallback = RecordBufferCallback(&bufferQueue);

    void stopRecording();
    void startRecording(JNIEnv *env);

private:

    const char* TAG = "OboeAudioEngine:: %s";
    std::atomic<bool> currentlyRecording = {true};

    /** Oboe configuration parameters **/
    oboe::ManagedStream recordingStream = nullptr;
    oboe::PerformanceMode mPerformanceMode = oboe::PerformanceMode::LowLatency;
    oboe::SharingMode mSharingMode = oboe::SharingMode::Shared;
    oboe::InputPreset mInputPreset = oboe::InputPreset::VoiceRecognition;
    oboe::Direction mDirection = oboe::Direction::Input;
    oboe::AudioFormat mFormat = oboe::AudioFormat::I16;
    int32_t mFramesPerCallback = 960;
    int32_t mSampleRate = 16000;
    int32_t mInputChannelCount = oboe::ChannelCount::Mono;

    /** Instance of buffer queue implementation using lock-free queues **/
    RecordBufferQueue bufferQueue;

    void setupStream();
    void startStream();
    void stopStream();
    void closeStream();
};


#endif //OBOE_RECORD_AUDIOENGINE_H
