package com.example.model

/**
 * Buffer message
 *
 * @property bufferBody
 * @constructor Create empty Buffer message
 */
data class BufferMessage(var bufferBody: String)

/**
 * Entry class
 *
 * @constructor Create empty Entry class
 */
class EntryClass{
    val entries = mutableListOf(BufferMessage(
        "test"
    ))
}

/**
 * Buffer payload
 *
 * @property bufferPayload
 * @constructor Create empty Buffer payload
 */
data class BufferPayload(var bufferPayload: Int)

/**
 * Entry payload class
 *
 * @constructor Create empty Entry payload class
 */
class EntryPayloadClass{
    val bufferEntries = mutableListOf(BufferPayload(0)
    )
}