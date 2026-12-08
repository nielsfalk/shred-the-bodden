package de.nielsfalk.shredthebodden

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.plus
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.deleteAll
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.upsert

/** The votes of one gallery image, named by its file name. Each image has one row. */
object Votes : Table("votes") {
    val filename = varchar("filename", 255)

    /** Number of votes cast for the image. */
    val voteCount = long("vote_count")

    /** When the image was voted for the first time, as epoch milliseconds. */
    val createdAt = long("created_at")

    override val primaryKey = PrimaryKey(filename)
}

/**
 * Stores vote counts in PostgreSQL.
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

    /**
     * Counts a vote for [filename]. The first vote creates the image's row with
     * the count 1; every further vote raises the count by one. There is no
     * per-visitor limit.
     */
    fun add(filename: String): Unit =
        transaction(database) {
            Votes.upsert(
                Votes.filename,
                onUpdate = { it[Votes.voteCount] = Votes.voteCount + 1L },
            ) {
                it[Votes.filename] = filename
                it[Votes.voteCount] = 1L
                it[Votes.createdAt] = System.currentTimeMillis()
            }
        }

    /** The number of votes for [filename], or null when the image has none. */
    fun voteCount(filename: String): Long? =
        transaction(database) {
            Votes.selectAll().where { Votes.filename eq filename }.firstOrNull()?.get(Votes.voteCount)
        }

    /** The voted file names, the most votes first, ties by file name. */
    fun filenamesByVotes(): List<String> =
        transaction(database) {
            Votes
                .selectAll()
                .orderBy(Votes.voteCount to SortOrder.DESC, Votes.filename to SortOrder.ASC)
                .map { it[Votes.filename] }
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
