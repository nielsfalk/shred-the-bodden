package de.nielsfalk.shredthebodden

import de.nielsfalk.shredthebodden.shared.HealthResponse
import de.nielsfalk.shredthebodden.shared.SiteText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.util.logging.KtorSimpleLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private val log = KtorSimpleLogger("shred-the-bodden")
private val json = Json

/**
 * A vote names a gallery image by its file name, for example `147_highlife.jpg`
 * or `shred-the-bodden-original.png`.
 */
private val voteFilename = Regex("^[A-Za-z0-9_-]{1,200}\\.(jpg|png)$")

fun main() {
    embeddedServer(CIO, port = 8080) {
        module()
    }.start(wait = true)
}

/**
 * [votes] stores the votes. It is null when no database is configured, in which
 * case the vote endpoints answer 503 and the rest of the server still works.
 */
fun Application.module(votes: VoteDatabase? = databaseFromEnvironment()) {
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
            call.respondJson("{}")
        }
        get("/api/health") {
            call.respond(HealthResponse(status = "ok", service = SiteText.serviceName))
        }
        get("/votes") {
            val database =
                votes
                    ?: run {
                        call.respondJson("""{"error":"The database is not configured."}""", HttpStatusCode.ServiceUnavailable)
                        return@get
                    }

            val filenames = withContext(Dispatchers.IO) { database.filenamesByVotes() }

            call.respondJson(json.encodeToString(filenames))
        }
        post("/votes/{filename}") {
            val filename = call.parameters["filename"]
            if (filename == null || !voteFilename.matches(filename)) {
                call.respondJson(
                    """{"error":"The file name must be a gallery image name ending in .jpg or .png, using letters, digits, _ and -."}""",
                    HttpStatusCode.BadRequest,
                )
                return@post
            }
            val database =
                votes
                    ?: run {
                        call.respondJson("""{"error":"The database is not configured."}""", HttpStatusCode.ServiceUnavailable)
                        return@post
                    }

            withContext(Dispatchers.IO) { database.add(filename) }

            call.respondText("", status = HttpStatusCode.Created)
        }
    }
}

private suspend fun ApplicationCall.respondJson(text: String, status: HttpStatusCode = HttpStatusCode.OK) {
    respondText(text, ContentType.Application.Json, status)
}

/** Reads `DATABASE_URL`; a set but unusable value disables voting and is reported. */
private fun databaseFromEnvironment(): VoteDatabase? {
    val isConfigured = !System.getenv("DATABASE_URL").isNullOrBlank()
    val settings = DatabaseSettings.fromEnvironment()
    if (isConfigured && settings == null) {
        log.error("DATABASE_URL is set but is not a PostgreSQL url, so voting is disabled.")
    }
    return settings?.let(::VoteDatabase)
}
