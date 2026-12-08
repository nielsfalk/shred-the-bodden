package de.nielsfalk.shredthebodden

import de.nielsfalk.dataTables.Data
import io.kotest.core.spec.style.FreeSpec

class DatabaseSettingsTest : FreeSpec({
    "DATABASE_URL is read as a PostgreSQL url" - {
        @Data("url"                                                                               , "user"  , "password" , "jdbcUrl"                                                                                           , "resolvedUser" , "resolvedPassword") SettingsCase {
              "postgres://shred:secret@db.example.com:5432/shred_the_bodden"                      ǀ ""      ǀ ""         ǀ "jdbc:postgresql://db.example.com:5432/shred_the_bodden?user=shred&password=secret"                 ǀ "shred"        ǀ "secret"
              "postgresql://db.example.com/shred_the_bodden?sslmode=require"                      ǀ "shred" ǀ "secret"   ǀ "jdbc:postgresql://db.example.com:5432/shred_the_bodden?sslmode=require&user=shred&password=secret" ǀ "shred"        ǀ "secret"
              "jdbc:postgresql://db.example.com:5432/shred_the_bodden?user=shred&password=secret" ǀ ""      ǀ ""         ǀ "jdbc:postgresql://db.example.com:5432/shred_the_bodden?user=shred&password=secret"                 ǀ "shred"        ǀ "secret"
              "postgres://db.example.com/shred_the_bodden"                                        ǀ ""      ǀ ""         ǀ "jdbc:postgresql://db.example.com:5432/shred_the_bodden"                                            ǀ ""             ǀ ""
              "https://example.com/database"                                                      ǀ ""      ǀ ""         ǀ ""                                                                                                  ǀ ""             ǀ ""
        }.each {
            "url \"$url\"" {
                val settings = DatabaseSettings.parse(url, user.ifEmpty { null }, password.ifEmpty { null })

                assert(settings?.jdbcUrl.orEmpty() == jdbcUrl)
                assert(settings?.user.orEmpty() == resolvedUser)
                assert(settings?.password.orEmpty() == resolvedPassword)
            }
        }
    }

    "without DATABASE_URL there is no database" {
        val settings = DatabaseSettings.fromEnvironment(mapOf("DATABASE_USER" to "shred"))

        assert(settings == null)
    }

    "credentials come from the environment when the url has none" {
        val settings =
            DatabaseSettings.fromEnvironment(
                mapOf(
                    "DATABASE_URL" to "postgres://db.example.com/shred_the_bodden",
                    "DATABASE_USER" to "shred",
                    "DATABASE_PASSWORD" to "secret",
                ),
            )

        assert(settings?.jdbcUrl == "jdbc:postgresql://db.example.com:5432/shred_the_bodden?user=shred&password=secret")
    }
})
