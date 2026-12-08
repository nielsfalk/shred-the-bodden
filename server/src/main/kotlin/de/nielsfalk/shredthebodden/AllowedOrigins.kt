package de.nielsfalk.shredthebodden

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.response.respondText
import java.net.URI

/**
 * Origins allowed to call this server: local development and GitHub Pages.
 * Requests without an Origin header (curl, health checks) are not allowed either.
 */
fun isAllowedOrigin(origin: String?): Boolean {
    val host = origin
        ?.let { runCatching { URI(it).host }.getOrNull() }
        ?.lowercase()
        ?: return false
    return host == "localhost" || host == "127.0.0.1" || host.endsWith(".github.io")
}

/** Answers every request whose Origin header is missing or not allowed with 403. */
val OriginRestriction = createApplicationPlugin(name = "OriginRestriction") {
    onCall { call ->
        if (!isAllowedOrigin(call.request.headers[HttpHeaders.Origin])) {
            call.respondText("Origin not allowed", ContentType.Text.Plain, HttpStatusCode.Forbidden)
        }
    }
}
