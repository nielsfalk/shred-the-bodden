package de.nielsfalk.shredthebodden

import de.nielsfalk.shredthebodden.shared.HealthResponse
import de.nielsfalk.shredthebodden.shared.SiteText
import io.kotest.core.spec.style.FreeSpec
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json

class HealthTest : FreeSpec({
    "GET /api/health reports ok" {
        testApplication {
            application {
                module()
            }

            val response = client.get("/api/health") {
                header(HttpHeaders.Origin, "http://localhost:8081")
            }

            assert(response.status == HttpStatusCode.OK)
            val health = Json.decodeFromString<HealthResponse>(response.bodyAsText())
            assert(health.status == "ok")
            assert(health.service == SiteText.serviceName)
        }
    }

    "GET /api/health answers a CORS preflight from localhost" {
        testApplication {
            application {
                module()
            }

            val response = client.options("/api/health") {
                header(HttpHeaders.Origin, "http://localhost:8081")
                header(HttpHeaders.AccessControlRequestMethod, "GET")
            }

            assert(response.status == HttpStatusCode.OK)
            assert(response.headers[HttpHeaders.AccessControlAllowOrigin] != null)
        }
    }
})
