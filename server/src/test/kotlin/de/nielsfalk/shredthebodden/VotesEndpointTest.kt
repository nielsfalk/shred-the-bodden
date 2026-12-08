package de.nielsfalk.shredthebodden

import de.nielsfalk.dataTables.Data
import io.kotest.core.spec.style.FreeSpec
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*

class VotesEndpointTest : FreeSpec({
    val database = TestPostgres.newDatabase()

    beforeTest {
        database.clear()
    }

    "a vote is saved with any of the accepted request bodies" - {
        @Data("requestBody" , "contentType"     ) BodyCase {
              "{}"          ǀ "application/json"
              ""            ǀ ""
        }.each {
            "body \"$requestBody\"" {
                testApplication {
                    application {
                        module(database)
                    }

                    val response =
                        client.post("/votes/147_highlife.jpg") {
                            header(HttpHeaders.Origin, "http://localhost:8082")
                            if (requestBody.isNotEmpty()) {
                                setBody(requestBody)
                                contentType(ContentType.parse(contentType))
                            }
                        }

                    assert(response.status == HttpStatusCode.Created)
                }

                assert(database.filenamesByVotes() == listOf("147_highlife.jpg"))
            }
        }
    }

    "a vote names the image by its jpg or png file name" - {
        @Data("filename"                      , "status") FilenameCase {
              "149_phonk"                     ǀ 400
              "149_phonk.webp"                ǀ 400
              "149_phonk.JPG"                 ǀ 400
              "149 phonk.jpg"                 ǀ 400
              "..%2F149_phonk.jpg"            ǀ 400
              "149_phonk.jpg"                 ǀ 201
              "shred-the-bodden-original.png" ǀ 201
        }.each {
            "POST /votes/$filename" {
                testApplication {
                    application {
                        module(database)
                    }

                    val response =
                        client.post("/votes/$filename") {
                            header(HttpHeaders.Origin, "http://localhost:8082")
                        }

                    assert(response.status == HttpStatusCode.fromValue(status))
                }
            }
        }
    }

    "an invalid vote saves nothing" {
        testApplication {
            application {
                module(database)
            }

            val rejected = client.post("/votes/149_phonk") { header(HttpHeaders.Origin, "http://localhost:8082") }
            val listed = client.get("/votes") { header(HttpHeaders.Origin, "http://localhost:8082") }

            assert(rejected.status == HttpStatusCode.BadRequest)
            assert(listed.bodyAsText() == "[]")
        }
    }

    "a rejected vote answers with a JSON error that names the rule" {
        testApplication {
            application {
                module(database)
            }

            val response = client.post("/votes/149_phonk") { header(HttpHeaders.Origin, "http://localhost:8082") }

            assert(response.contentType()?.withoutParameters() == ContentType.Application.Json)
            assert(response.bodyAsText().contains(".png") == true)
        }
    }

    "GET /votes answers a JSON array with the most voted image first" {
        testApplication {
            application {
                module(database)
            }

            val first = client.post("/votes/149_phonk.jpg") { header(HttpHeaders.Origin, "http://localhost:8082") }
            client.post("/votes/147_highlife.jpg") { header(HttpHeaders.Origin, "http://localhost:8082") }
            client.post("/votes/147_highlife.jpg") { header(HttpHeaders.Origin, "http://localhost:8082") }

            assert(first.status == HttpStatusCode.Created)

            val listed = client.get("/votes") { header(HttpHeaders.Origin, "http://localhost:8082") }

            assert(listed.status == HttpStatusCode.OK)
            assert(listed.contentType()?.withoutParameters() == ContentType.Application.Json)
            assert(listed.bodyAsText() == """["147_highlife.jpg","149_phonk.jpg"]""")
        }
    }

    "GET /votes answers an empty array without votes" {
        testApplication {
            application {
                module(database)
            }

            val listed = client.get("/votes") { header(HttpHeaders.Origin, "http://localhost:8082") }

            assert(listed.status == HttpStatusCode.OK)
            assert(listed.bodyAsText() == "[]")
        }
    }

    "a vote is still there after a server restart" {
        var firstServerStatus: HttpStatusCode? = null
        testApplication {
            application {
                module(database)
            }

            firstServerStatus = client.post("/votes/147_highlife.jpg") { header(HttpHeaders.Origin, "http://localhost:8082") }.status
        }

        var listedAfterRestart = ""
        testApplication {
            application {
                module(database)
            }

            listedAfterRestart = client.get("/votes") { header(HttpHeaders.Origin, "http://localhost:8082") }.bodyAsText()
        }

        assert(firstServerStatus == HttpStatusCode.Created)
        assert(listedAfterRestart == """["147_highlife.jpg"]""")
    }

    "a vote from a request without an allowed origin is not saved" {
        testApplication {
            application {
                module(database)
            }

            val rejected = client.post("/votes/147_highlife.jpg")
            val listed = client.get("/votes") { header(HttpHeaders.Origin, "http://localhost:8082") }

            assert(rejected.status == HttpStatusCode.Forbidden)
            assert(listed.bodyAsText() == "[]")
        }
    }

    "without a configured database the vote endpoints answer 503" - {
        @Data("httpMethod" , "path"                   ) EndpointCase {
              "GET"        ǀ "/votes"
              "POST"       ǀ "/votes/147_highlife.jpg"
        }.each {
            "$httpMethod $path" {
                testApplication {
                    application {
                        module(votes = null)
                    }

                    val response =
                        client.request {
                            method = HttpMethod.parse(httpMethod)
                            url(path)
                            header(HttpHeaders.Origin, "http://localhost:8082")
                        }

                    assert(response.status == HttpStatusCode.ServiceUnavailable)
                    assert(response.bodyAsText() == """{"error":"The database is not configured."}""")
                }
            }
        }
    }
})
