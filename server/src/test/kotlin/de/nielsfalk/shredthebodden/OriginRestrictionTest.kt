package de.nielsfalk.shredthebodden

import de.nielsfalk.dataTables.Data
import io.kotest.core.spec.style.FreeSpec
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*

class OriginRestrictionTest : FreeSpec({
    "an origin is allowed only when it is localhost or a GitHub Pages site" - {
        @Data("origin"                               , "allowed") OriginCase {
              "http://localhost:8082"                ǀ true
              "http://127.0.0.1:5173"                ǀ true
              "https://nielsfalk.github.io"          ǀ true
              "https://anybody.github.io"            ǀ true
              ""                                     ǀ false
              "null"                                 ǀ false
              "https://example.com"                  ǀ false
              "https://github.io"                    ǀ false
              "https://nielsfalk.github.io.evil.com" ǀ false
              "http://localhost.evil.com"            ǀ false
        }.each {
            "origin \"$origin\"" {
                assert(isAllowedOrigin(origin.ifEmpty { null }) == allowed)
            }
        }
    }

    "a request is served only from an allowed origin" - {
        @Data("origin"                               , "status") RequestCase {
              "http://localhost:8082"                ǀ 200
              "https://nielsfalk.github.io"          ǀ 200
              ""                                     ǀ 403
              "https://example.com"                  ǀ 403
              "https://nielsfalk.github.io.evil.com" ǀ 403
        }.each {
            "GET / with Origin \"$origin\"" {
                testApplication {
                    application {
                        module()
                    }

                    val response = client.get("/") {
                        if (origin.isNotEmpty()) header(HttpHeaders.Origin, origin)
                    }

                    assert(response.status == HttpStatusCode.fromValue(status))
                }
            }
        }
    }

    "GET / returns an empty JSON object" {
        testApplication {
            application {
                module()
            }

            val response = client.get("/") {
                header(HttpHeaders.Origin, "http://localhost:8082")
            }

            assert(response.status == HttpStatusCode.OK)
            assert(response.bodyAsText() == "{}")
            assert(response.contentType()?.withoutParameters() == ContentType.Application.Json)
            assert(response.headers[HttpHeaders.AccessControlAllowOrigin] == "http://localhost:8082")
        }
    }

    "a CORS preflight from localhost on any port permits GET and POST" {
        testApplication {
            application {
                module()
            }

            val response = client.options("/votes/147_highlife.jpg") {
                header(HttpHeaders.Origin, "http://localhost:8082")
                header(HttpHeaders.AccessControlRequestMethod, "POST")
                header(HttpHeaders.AccessControlRequestHeaders, HttpHeaders.ContentType)
            }

            assert(response.status == HttpStatusCode.OK)
            assert(response.headers[HttpHeaders.AccessControlAllowOrigin] == "http://localhost:8082")
            assert(response.headers[HttpHeaders.AccessControlAllowMethods]?.contains("POST") == true)
        }
    }

    "a request without an Origin header never reaches a route" {
        testApplication {
            application {
                module()
            }

            val response = client.get("/api/health")

            assert(response.status == HttpStatusCode.Forbidden)
            assert(response.bodyAsText() == "Origin not allowed")
        }
    }

    "a CORS preflight from another site is rejected" {
        testApplication {
            application {
                module()
            }

            val response = client.options("/api/health") {
                header(HttpHeaders.Origin, "https://example.com")
                header(HttpHeaders.AccessControlRequestMethod, "GET")
            }

            assert(response.status == HttpStatusCode.Forbidden)
            assert(response.headers[HttpHeaders.AccessControlAllowOrigin] == null)
        }
    }
})
