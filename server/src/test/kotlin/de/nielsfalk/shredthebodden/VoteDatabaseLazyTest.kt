package de.nielsfalk.shredthebodden

import io.kotest.core.spec.style.FreeSpec
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.server.testing.*

class VoteDatabaseLazyTest : FreeSpec({
    "the database opens on the first vote, not before" {
        val database = TestPostgres.newDatabase()

        testApplication {
            application {
                module(database)
            }

            val health = client.get("/api/health") { header(HttpHeaders.Origin, "http://localhost:8082") }
            val root = client.get("/") { header(HttpHeaders.Origin, "http://localhost:8082") }

            assert(health.status == HttpStatusCode.OK)
            assert(root.status == HttpStatusCode.OK)
            assert(!database.isInitialized)

            val vote = client.post("/votes/147_highlife.jpg") { header(HttpHeaders.Origin, "http://localhost:8082") }

            assert(vote.status == HttpStatusCode.Created)
        }

        assert(database.isInitialized)
    }

    "reading the votes opens the database as well" {
        val database = TestPostgres.newDatabase()

        testApplication {
            application {
                module(database)
            }

            val response = client.get("/votes") { header(HttpHeaders.Origin, "http://localhost:8082") }

            assert(response.status == HttpStatusCode.OK)
        }

        assert(database.isInitialized)
    }
})
