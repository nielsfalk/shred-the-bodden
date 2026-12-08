package de.nielsfalk.shredthebodden

import de.nielsfalk.shredthebodden.shared.HealthResponse
import de.nielsfalk.shredthebodden.shared.SiteText
import io.ktor.http.HttpHeaders
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.serialization.kotlinx.json.*

fun main() {
    embeddedServer(CIO, port = 8080) {
        module()
    }.start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json()
    }
    install(CORS) {
        // Allow the Kobweb dev server (and any static host in production) to call
        // this API from the browser. TODO: restrict to specific origins in production.
        anyHost()
        // The client POSTs JSON (Content-Type: application/json), a non-simple content
        // type that triggers a CORS preflight; allow it so the preflight doesn't 403.
        allowHeader(HttpHeaders.ContentType)
    }
    routing {
        get("/api/health") {
            call.respond(HealthResponse(status = "ok", service = SiteText.serviceName))
        }
    }
}
