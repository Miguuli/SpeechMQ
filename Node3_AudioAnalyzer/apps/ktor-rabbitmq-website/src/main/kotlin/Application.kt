package com.example

import BufferMessage
import EntryClass
import freemarker.cache.ClassTemplateLoader
import freemarker.core.HTMLOutputFormat
import io.ktor.application.*
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.features.logging.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.freemarker.*
import io.ktor.http.*
import io.ktor.http.cio.websocket.*
import io.ktor.http.content.*
import io.ktor.request.*
import io.ktor.response.*
import io.ktor.routing.*
import io.ktor.server.netty.*
import io.ktor.websocket.*
import kotlinx.coroutines.delay

/**
 * Main
 *
 * @param args
 */

fun main(args: Array<String>): Unit = io.ktor.server.netty.EngineMain.main(args)

/**
 * Module
 *
 */
@Suppress("unused") // Referenced in application.conf
fun Application.module(){

    install(FreeMarker) {
        templateLoader = ClassTemplateLoader(this::class.java.classLoader, "templates")
        outputFormat = HTMLOutputFormat.INSTANCE
    }
    install(WebSockets){

    }
    var consumer: RecordBufferConsumer? = null
    val entryClass = EntryClass()
    routing {
        static("/static") {
            resources("files")
        }

        get("/start") {
            if(consumer!=null)return@get
            consumer = RecordBufferConsumer(log).takeIf { true }

            call.respond(
                FreeMarkerContent(
                    "index.ftl",
                    mutableMapOf("entries" to entryClass.entries)
                )
            )
        }

        get("/close") {
            consumer?.cancelConsumer()
            call.respondText("tried close()")
        }
        webSocket("/echo") {
            while(true){
                send(entryClass.entries.first().bufferBody)
                delay(1000)
            }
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
    }
}