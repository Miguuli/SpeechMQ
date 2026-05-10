package com.example
import BufferPayload
import EntryPayloadClass
import com.rabbitmq.client.CancelCallback
import com.rabbitmq.client.Channel
import com.rabbitmq.client.Connection
import com.rabbitmq.client.ConnectionFactory
import com.rabbitmq.client.ConsumerShutdownSignalCallback
import com.rabbitmq.client.DeliverCallback
import com.rabbitmq.client.ShutdownSignalException
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.features.websocket.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.http.cio.websocket.*
import org.slf4j.Logger
import java.io.IOException
import java.nio.ByteBuffer
import kotlinx.coroutines.*
import java.nio.ByteOrder
import kotlin.math.*

/**
 * Record buffer consumer
 *
 * @constructor
 *
 * @param log
 */
class RecordBufferConsumer(log: Logger) {
    val my_log = log
    val my_job = SupervisorJob()
    val my_scope = CoroutineScope(Dispatchers.IO + my_job)
    var channel: Channel? = null
    var connection: Connection? = null
    var my_consumerTag = String()
    val entryPayloadClass = EntryPayloadClass()

    val client = HttpClient(CIO) {
        //install(Logging)
        install(WebSockets)
    }

    companion object {
        const val QUEUE_NAME = "test"
        /* Parameters below are needed when using the messages */
        @JvmStatic
        var tempArray: ShortArray? = null
        @JvmStatic
        var tempBuffer: ByteBuffer? = null
        @JvmStatic
        var tempAbsoluteArray: DoubleArray? = null
    }

    init {
        my_scope.launch {
            runCatching {
                ConnectionFactory()
                    .takeIf { (true) }
                    .also {
                        setupConnectionFactory(it)
                    }
            }.onFailure {
                my_log.error(it.message)
            }
        }
    }

    /** DeliverCallback **/
    private fun my_deliverCallback() = DeliverCallback { consumerTag, message ->

        my_scope.launch {
            runCatching {
                my_consumerTag = consumerTag

                channel?.basicAck(
                    message.envelope.deliveryTag,false
                )
                my_log.debug("message delivered, size: ${message.body.size}")
                val average_value = computeAverage(message.body)
                //testws()
                postToWebsite(average_value)
            }.onFailure {
                //my_log.debug(it.message)
            }
        }
    }

    /**
     * Converts byte array to short array
     * Short array to absolute double array
     * Computes average of array and prints it to debug terminal
     */
    private fun computeAverage(byteArray: ByteArray?): Int {
        tempBuffer = ByteBuffer.wrap(byteArray!!)

        val tempArrayInput = tempBuffer?.order(ByteOrder.LITTLE_ENDIAN)?.asShortBuffer()
        tempArray = ShortArray(tempArrayInput!!.limit())
        tempAbsoluteArray = DoubleArray(tempArrayInput.limit())

        for (index in 0 until tempArray!!.size) {
            tempArray!![index] = tempArrayInput[index]
            tempAbsoluteArray!![index] = tempArray!![index].toDouble().absoluteValue
        }
        my_log.debug("converted tempAbsoluteArray (double, absolute) average value: ${tempAbsoluteArray!!.average()}")
        return tempAbsoluteArray!!.average().roundToInt()
    }

    /** CancelCallback **/
    private fun my_cancelCallback() = CancelCallback { consumerTag ->
        my_scope.launch {
            runCatching {
                my_consumerTag = consumerTag
                my_log.debug("consumer: $consumerTag cancel")
            }.onFailure {
                my_log.error(it.message)
            }
        }
    }

    /** ShutdownSignalCallback **/
    private fun my_shutdownSignalCallback() = ConsumerShutdownSignalCallback { consumerTag, sig ->
        try {
            my_consumerTag = consumerTag
            my_log.debug("consumer: $consumerTag shutdown: $sig")
        } catch (e1: IOException) {
            print(e1.message)
        } catch (e2: ShutdownSignalException) {
            print(e2.message)
        }
    }


    /**
     * Setup connection factory
     *
     */
    private fun setupConnectionFactory(factory: ConnectionFactory?) {
        my_scope.launch {
            runCatching {
                //factory?.host = "130.231.200.207"
                //factory?.port = 10051
                factory?.host = "localhost"
                factory?.port = 5672
                factory?.virtualHost = "/"
                factory?.username = "android_consumer"
                factory?.password = "android_consumer"
                factory?.isAutomaticRecoveryEnabled = false
                connection = factory?.newConnection()
                channel = connection?.createChannel()
                channel?.basicQos(10)
                setupConsumer()
            }.onFailure {
                my_log.error(it.message)
            }
        }
    }

    /**
     * Setup Consumer
     *
     */
    private fun setupConsumer() {
        my_scope.launch {
            if (channel?.isOpen == false) {
                return@launch
            }
            runCatching {
                createConsumer()
            }.onFailure {
                my_log.error(it.message)
            }
        }
    }

    /**
     * Register a consumer that subscribes to publishers events.
     * Consumer depends on 2 callbacks: Deliver- and CancelCallback
     */
    private fun createConsumer() {
        my_scope.launch {
            runCatching {
                channel?.basicConsume(
                    QUEUE_NAME,
                    my_deliverCallback(),
                    my_cancelCallback(),
                    my_shutdownSignalCallback()
                )
            }.onFailure {
                my_log.error(it.message)
            }
        }
    }
    private fun testws() {
        my_scope.launch {
            runCatching {
                client.webSocket(method = HttpMethod.Get,
                    host = "localhost", port = 8051, path = "/echo"){
                    val othersMessage = incoming.receive() as? Frame.Text
                    my_log.debug("received ${othersMessage!!.readText()}")
                }
            }.onFailure {
                my_log.error(it.localizedMessage)
            }
        }
    }

    private fun postToWebsite(average_value: Int) {
        my_scope.launch {
            runCatching {

                val newBufferEntry = BufferPayload(average_value)
                entryPayloadClass.bufferEntries.add(0, newBufferEntry)

                client.launch {
                    val response: HttpResponse =

                        client.submitForm(
                            url = "http://localhost:8051/start",
                            formParameters = Parameters.build {
                                append("bufferBody",
                                            "$average_value")
                            }
                        )
                    my_log.debug(response.status.toString())
                }
            }.onFailure {
                my_log.error(it.message)
            }
        }
    }

    /**
     * Cancel consumer
     *
     */
    fun cancelConsumer() {
        my_scope.launch {
            try{
                channel?.basicCancel(my_consumerTag)
                closeChannel()
            }catch (e: IOException) {
                my_log.debug(e.message)
            }
        }
    }

    /**
     * Close channel
     *
     */
    private fun closeChannel() {
        my_scope.launch {
            runCatching {
                if (channel?.isOpen == false) {
                    return@launch
                }
                channel?.abort()
                if (connection?.isOpen == false) {
                    return@launch
                }
                connection?.close()
            }.onFailure {
                my_log.error(it.message)
            }
        }
    }
}