package com.example.nativelib

import java.nio.ByteBuffer

/**
 * Buffer event listener
 *
 * @constructor Create empty Buffer event listener
 */
interface BufferEventListener{
    /**
     * On buffer event: events are sent to job queue in RecordBufferEvent.kt
     *
     * @param tempArray
     */
    fun onBufferEvent(tempArray: ByteBuffer?)
}