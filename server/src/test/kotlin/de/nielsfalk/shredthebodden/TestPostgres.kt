package de.nielsfalk.shredthebodden

import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

/**
 * One PostgreSQL container for the whole test run. It starts when the first
 * test needs it, so tests without a database never touch Docker.
 */
object TestPostgres {
    private val container: PostgreSQLContainer<*> by lazy {
        PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine")).apply {
            withDatabaseName("shred_the_bodden")
            withUsername("test")
            withPassword("test")
            start()
        }
    }

    private val settings: DatabaseSettings by lazy {
        DatabaseSettings(jdbcUrl = container.jdbcUrl, user = container.username, password = container.password)
    }

    /** A fresh database handle on the shared container. Each test clears the votes first. */
    fun newDatabase(): VoteDatabase = VoteDatabase(settings)
}
