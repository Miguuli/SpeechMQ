package com.example

import com.example.model.EntryPayloadClass
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.websocket.*
import io.ktor.http.*
import io.ktor.websocket.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class RecordBufferClient {
    val my_job = SupervisorJob()
    val my_scope = CoroutineScope(Dispatchers.IO + my_job)

    val client = HttpClient(CIO) {
        //install(Logging)
        install(WebSockets)
    }
    val entryPayloadClass = EntryPayloadClass()

    private fun testws() {
        my_scope.launch {
            runCatching {
                client.webSocket(method = HttpMethod.Get,
                    host = "localhost", port = 8051, path = "/echo"){
                    val othersMessage = incoming.receive() as? Frame.Text
                    //my_log.debug("received ${othersMessage!!.readText()}")
                }
            }.onFailure {
                //my_log.error(it.localizedMessage)
            }
        }
    }
}