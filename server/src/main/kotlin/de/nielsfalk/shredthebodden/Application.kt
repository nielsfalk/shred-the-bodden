package de.nielsfalk.shredthebodden

import de.nielsfalk.shredthebodden.shared.HealthResponse
import de.nielsfalk.shredthebodden.shared.SiteText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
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
    // Rejects every request that does not come from localhost or a GitHub Pages
    // site, including requests without an Origin header.
    install(OriginRestriction)
    install(CORS) {
        // The same origins OriginRestriction allows, on any port, so browsers
        // may read the responses.
        allowOrigins { isAllowedOrigin(it) }
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowHeader(HttpHeaders.ContentType)
    }
    routing {
        get("/") {
            call.respondText("{}", ContentType.Application.Json)
        }
        get("/api/health") {
            call.respond(HealthResponse(status = "ok", service = SiteText.serviceName))
        }
    }
}
