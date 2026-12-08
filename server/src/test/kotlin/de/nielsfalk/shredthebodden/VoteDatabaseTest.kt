package de.nielsfalk.shredthebodden

import io.kotest.core.spec.style.FreeSpec
import java.util.concurrent.Executors

class VoteDatabaseTest : FreeSpec({
    val database = TestPostgres.newDatabase()

    beforeTest {
        database.clear()
    }

    "the first vote for an image counts as one" {
        database.add("147_highlife.jpg")

        assert(database.voteCount("147_highlife.jpg") == 1L)
        assert(database.filenamesByVotes() == listOf("147_highlife.jpg"))
    }

    "a vote for the same image again raises its count" {
        database.add("147_highlife.jpg")

        database.add("147_highlife.jpg")

        assert(database.voteCount("147_highlife.jpg") == 2L)
    }

    "an image keeps one entry however often it is voted for" {
        repeat(5) { database.add("147_highlife.jpg") }
        database.add("149_phonk.jpg")

        assert(database.voteCount("147_highlife.jpg") == 5L)
        assert(database.voteCount("149_phonk.jpg") == 1L)
        assert(database.filenamesByVotes() == listOf("147_highlife.jpg", "149_phonk.jpg"))
    }

    "votes cast at the same time are all counted" {
        val voters = Executors.newFixedThreadPool(8)
        val pendingVotes = List(24) { voters.submit { database.add("147_highlife.jpg") } }

        voters.shutdown()
        pendingVotes.forEach { it.get() }

        assert(database.voteCount("147_highlife.jpg") == 24L)
    }

    "the count is kept when a new server connects" {
        database.add("147_highlife.jpg")
        database.add("147_highlife.jpg")

        val countSeenByNewServer = TestPostgres.newDatabase().voteCount("147_highlife.jpg")

        assert(countSeenByNewServer == 2L)
    }

    "an image without votes has no count" {
        assert(database.voteCount("147_highlife.jpg") == null)
    }

    "the most voted image comes first" {
        repeat(2) { database.add("147_highlife.jpg") }
        database.add("149_phonk.jpg")
        repeat(3) { database.add("150_dancehall.jpg") }

        assert(database.filenamesByVotes() == listOf("150_dancehall.jpg", "147_highlife.jpg", "149_phonk.jpg"))
    }

    "images with the same number of votes are ordered by file name" {
        database.add("149_phonk.jpg")
        database.add("147_highlife.jpg")

        assert(database.filenamesByVotes() == listOf("147_highlife.jpg", "149_phonk.jpg"))
    }

    "without votes the list is empty" {
        assert(database.filenamesByVotes().isEmpty())
    }
})
