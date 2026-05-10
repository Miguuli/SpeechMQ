#include "../include/OboeAudioEngine.h"


OboeAudioEngine::OboeAudioEngine() = default;
OboeAudioEngine::~OboeAudioEngine() = default;
/**
 * Sets up Oboe AudioStream for recording audio
 * @param env
 */
void OboeAudioEngine::startRecording(JNIEnv *env) {
    LOGD(TAG, "startRecording(): ");
    setupStream();

    if (recordingStream) {
        startStream();
        bufferQueue.enableStream(currentlyRecording);
        // Starts a polling event loop
        bufferQueue.eventLoop(env);
    } else {
        LOGE(TAG, "startRecording(): Failed to create recording stream");
        closeStream();
    }
}
/**
 * Stops and shuts down AudioStream
 */
void OboeAudioEngine::stopRecording() {

    LOGD(TAG, "stopRecording(): ");

    if(recordingStream){
        stopStream();
        closeStream();
    }
}
/**
 * Sets up AudioStream configuration parameters and opens stream
 */
void OboeAudioEngine::setupStream() {

    LOGD(TAG, "setupStream(): ");

    oboe::AudioStreamBuilder builder;
    builder.setChannelCount(mInputChannelCount);
    builder.setDirection(mDirection);
    builder.setFormat(mFormat);
    builder.setSampleRate(mSampleRate);
    builder.setCallback(&recordingCallback);
    builder.setFramesPerCallback(mFramesPerCallback);
    builder.setInputPreset(mInputPreset);

    oboe::Result result = builder.openManagedStream(recordingStream);
    if (result != oboe::Result::OK){
        LOGE("Error opening stream: %s", oboe::convertToText(result));
    }
}

/**
 * Starts the Oboe AudioStream to record audio
 */
void OboeAudioEngine::startStream() {
    LOGD(TAG, "startStream(): ");

    oboe::Result streamResult = recordingStream->requestStart();
    if (streamResult != oboe::Result::OK) {
        LOGE(TAG, "Error starting stream. %s", oboe::convertToText(streamResult));
    }
}

/**
 * Stops Oboe AudioStream
 */
void OboeAudioEngine::stopStream() {

    LOGD(TAG, "stopStream(): ");
    currentlyRecording = false;
    bufferQueue.enableStream(currentlyRecording);

    oboe::Result result = recordingStream->stop(0L);
    if (result != oboe::Result::OK) {
        LOGE(TAG, "Error stopping stream. %s", oboe::convertToText(result));
    }
}

/**
 * Shuts down Oboe AudioStream
 */
void OboeAudioEngine::closeStream() {

    LOGD(TAG, "closeStream(): ");

    if (recordingStream) {
        oboe::Result result = recordingStream->close();
        if (result != oboe::Result::OK) {
            LOGE(TAG, "Error closing stream. %s", oboe::convertToText(result));
        } else {
            recordingStream = nullptr;
        }
    }
}