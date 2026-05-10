package com.example.nativelib

import com.example.nativelib.RecordBufferEvent.AudioEngineBuffer.Companion.bufferFromEngine_
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.*

/**
 * New buffer event
 *
 * @property cb
 * @constructor Create empty New buffer event
 */
private sealed class NewBufferEvent(val cb: RecordBufferEvent) {
    var id = 0

    /**
     * Run
     *
     */
    abstract fun run()
}

/**
 * New buffer event job
 *
 * @property bufferToWrapper
 * @property callback
 * @constructor
 *
 * @param cb
 */


private class NewBufferEventJob(
    cb: RecordBufferEvent, val bufferToWrapper: ByteBuffer?,
    val callback: BufferEventListener?,
val publisher: RecordBufferPublisher?): NewBufferEvent(cb) {

    override fun run() {
        cb.my_scope.launch { callback?.onBufferEvent(bufferToWrapper!!)
            val tempArrayInput = bufferToWrapper
                ?.order(ByteOrder.LITTLE_ENDIAN)
                ?.asReadOnlyBuffer()

            val tempArray = ByteArray(bufferToWrapper!!.limit())

            for(index in tempArray.indices) {
                tempArray[index] = tempArrayInput!![index]
            }

            if(publisher?.channel?.isOpen == true){
                publisher.publishToBroker(tempArray)
            }
        }
    }
}

/**
 * Record buffer event
 *
 * @constructor Create empty Record buffer event
 */
class RecordBufferEvent {

    private var queue: Queue<NewBufferEvent> = LinkedList()
    private var next_node: NewBufferEvent? = null
    private var id = 0
    var result_cb: BufferEventListener? = null
    private val my_job = SupervisorJob()
    val my_scope = CoroutineScope(my_job + Dispatchers.Main)
    val publisher = RecordEngine.publisher!!

    /**
     * Next operation
     *
     * @param run_next
     */
    private fun nextOperation(run_next: NewBufferEvent?) {
        var next = run_next

        /* Next notification or null if no nodes left */
        while (next != null) {
            next.run()
            next = queueManager(null)
        }
    }

    /**
     * Queue manager
     *
     * @param node
     * @return
     */
    @Synchronized
    private fun queueManager(node: NewBufferEvent?): NewBufferEvent? {
        if (node != null) {
            queue.add(node)
            if (next_node != null) return null
        }
        next_node = queue.poll()

        return next_node
    }

    /**
     * Request operation
     *
     * @param node
     */
    private fun requestOperation(node: NewBufferEvent) {
        node.id = id


        /* Next node is null, if there is thread running already */
        val next = queueManager(node) ?: return

        /* No thread running, start new one */
        my_scope.launch(Dispatchers.Default) {
            nextOperation(next)
        }
    }

    /**
     * New buffer, this is called after an item has been popped from the buffer queue
     *
     * @param bufferFromEngine
     */
    fun newBuffer(bufferFromEngine: ByteBuffer?) {
        bufferFromEngine_ = bufferFromEngine

        requestOperation(NewBufferEventJob(this, bufferFromEngine_!!,
            this.result_cb, publisher))
    }

    /**
     * Audio engine buffer
     *
     * @constructor Create empty Audio engine buffer
     */
    internal class AudioEngineBuffer {
        companion object{
            @JvmStatic var bufferFromEngine_: ByteBuffer? = null
        }
    }
}
