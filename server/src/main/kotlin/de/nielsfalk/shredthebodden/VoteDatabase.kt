package de.nielsfalk.shredthebodden

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.deleteAll
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

/** One vote for one gallery image, named by its jpg file name. */
object Votes : Table("votes") {
    val id = long("id").autoIncrement()
    val filename = varchar("filename", 255)

    /** When the vote was cast, as epoch milliseconds. */
    val createdAt = long("created_at")
}

/**
 * Stores votes in PostgreSQL.
 *
 * Nothing connects to the database before the first vote is saved or read, so
 * starting the server costs no database traffic. The table is created on
 * that first use.
 */
class VoteDatabase(settings: DatabaseSettings) {
    /** True once a request needed the database. */
    @Volatile
    var isInitialized: Boolean = false
        private set

    private val database: Database by lazy {
        isInitialized = true
        Database.connect(dataSource(settings)).also { db ->
            transaction(db) { SchemaUtils.create(Votes) }
        }
    }

    /** Saves one vote for [filename]. Every call counts, there is no per-visitor limit. */
    fun add(filename: String): Unit =
        transaction(database) {
            Votes.insert {
                it[Votes.filename] = filename
                it[Votes.createdAt] = System.currentTimeMillis()
            }
        }

    /** The voted file names, the most votes first, ties by file name. */
    fun filenamesByVotes(): List<String> {
        val votes = Votes.filename.count()
        return transaction(database) {
            Votes
                .select(Votes.filename, votes)
                .groupBy(Votes.filename)
                .orderBy(votes to SortOrder.DESC, Votes.filename to SortOrder.ASC)
                .map { it[Votes.filename] }
        }
    }

    /** Removes every vote; used to give each test an empty database. */
    fun clear(): Unit =
        transaction(database) {
            Votes.deleteAll()
        }

    private fun dataSource(settings: DatabaseSettings): HikariDataSource =
        HikariDataSource(
            HikariConfig().apply {
                jdbcUrl = settings.jdbcUrl
                username = settings.user
                password = settings.password
                maximumPoolSize = 5
            },
        )
}
