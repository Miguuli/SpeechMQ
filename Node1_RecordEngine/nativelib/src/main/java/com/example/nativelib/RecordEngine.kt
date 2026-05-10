package com.example.nativelib

import timber.log.Timber
import java.lang.IllegalArgumentException
import java.lang.IllegalStateException
import java.nio.ByteBuffer

/**
 * Record engine adapts Oboe to be used with Kotlin
 *
 * @constructor Create empty Record engine
 */
class RecordEngine {

    companion object {

        init {
            System.loadLibrary("audioEngine")
        }

        // Native methods
        @JvmStatic external fun create(): Boolean
        @JvmStatic external fun delete()
        @JvmStatic external fun startRecording()
        @JvmStatic external fun stopRecording()

        var record:Thread? = null
        var errorCode = "NO_ERROR"
        val publisher = RecordBufferPublisher().takeIf { (true) }

        /**
         * Sets up recording thread
         *
         * @param _listener
         * @return
         */
        fun open(): String {
            try{
                record = Thread {
                    audioRecord()
                }
            }catch(e: IllegalArgumentException){
                errorCode = e.toString()
            }
            return errorCode
        }

        /**
         * Starts the recording thread
         *
         * @return
         */
        fun start(): String {
            try {
                record!!.start()
            } catch (e: IllegalThreadStateException) {
                errorCode = e.toString()
            }
            return errorCode
        }

        /**
         * Thread function that starts recording audio when thread is started
         *
         */
        private fun audioRecord() {
            try {
                startRecording()
                Timber.i("startRecording() called")
            } catch (e: IllegalStateException) {
                errorCode = e.toString()
            }
        }


        /**
         * Closes recording thread and publisher channel
         *
         * @return
         */
        fun close(): String {
            if (record != null) {
                try {
                    //publisher?.closeChannel()
                    record!!.join()
                } catch (e: InterruptedException) {
                    errorCode = e.toString()
                }
            }
            return errorCode
        }
    }
}