package com.example.nativelib

import com.rabbitmq.client.Channel
import com.rabbitmq.client.Connection
import com.rabbitmq.client.ConnectionFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.IOException
import java.net.URISyntaxException
import java.security.KeyManagementException
import java.security.NoSuchAlgorithmException
import java.util.concurrent.TimeoutException

/**
 * RecordBufferPublisher
 *
 * @constructor Create empty RecordBufferPublisher
 */
class RecordBufferPublisher {
    val my_job = SupervisorJob()
    val my_scope = CoroutineScope(Dispatchers.IO + my_job)

    var factory: ConnectionFactory? = null
    var channel:Channel? = null
    var connection: Connection? = null

    companion object{
        const val QUEUE_NAME = "test"
    }

    init {
        my_scope.launch {
            factory = ConnectionFactory()
            setupConnection()
        }
    }

    /**
     * Setup connection
     *
     */
    fun setupConnection() {

        try {
            factory?.host = "130.231.200.207"
            factory?.port = 10051
            factory?.virtualHost = "/"
            factory?.username = "android"
            factory?.password = "android"
            factory?.isAutomaticRecoveryEnabled = false

            connection = factory?.newConnection()
            channel = connection?.createChannel()
            channel?.basicQos(10,false)
        } catch (e1: KeyManagementException) {
            e1.printStackTrace()
        } catch (e2: NoSuchAlgorithmException) {
            e2.printStackTrace()
        } catch (e3: URISyntaxException) {
            e3.printStackTrace()
        } catch (e4: java.net.ConnectException) {
        e4.printStackTrace()
        }
    }

    /**
     * Publish to AMQP
     *
     */
    fun publishToBroker(message: ByteArray?) {
        my_scope.launch {
            try{
                channel?.basicPublish("", QUEUE_NAME,
                    null, message)
            }catch (e:IOException) {
                Timber.e(e.message)
            }
        }
    }

    fun closeChannel() {
        my_scope.launch {
            try{
                if(channel?.isOpen == false) {
                    return@launch
                }
                channel?.close()
                if(connection?.isOpen == false) {
                    return@launch
                }
                connection?.close()
            }catch (e1:IOException) {
                Timber.e(e1.message)
            }catch (e2: TimeoutException) {
                Timber.e(e2.message)
            }
        }
    }
}