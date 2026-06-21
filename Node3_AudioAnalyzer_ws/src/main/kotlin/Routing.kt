package com.example

import com.example.model.BufferMessage
import com.example.model.EntryClass
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.freemarker.FreeMarkerContent
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.server.http.content.*
import io.ktor.server.request.receiveParameters
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.websocket.send
import kotlinx.coroutines.delay
import kotlinx.coroutines.time.delay
import java.util.Collections
import kotlin.time.Duration.Companion.milliseconds

fun Application.configureRouting() {
    routing {
        val entryClass = EntryClass()

        get("/start") {
            call.respond(
                FreeMarkerContent(
                    "index.ftl",
                    mutableMapOf("entries" to entryClass.entries)
                )
            )
        }

        get("/close") {
            call.respondText("tried close()")
        }
        post("/start") {
            val params = call.receiveParameters()
            val bufferBody = params["bufferBody"] ?: return@post call.respond(HttpStatusCode.BadRequest)
            val newEntry = BufferMessage(bufferBody)
            entryClass.entries.add(0, newEntry)

            call.respond(
                FreeMarkerContent(
                    "index.ftl",
                    mutableMapOf("entries" to entryClass.entries)
                )
            )
        }
        webSocket("/echo") {
            while(true){
                send(entryClass.entries.first().bufferBody)
                delay(1000.milliseconds)
            }
        }
        staticResources("/static", "static")
    }
}