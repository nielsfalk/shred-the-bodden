package de.nielsfalk.shredthebodden

import io.kotest.core.spec.style.FreeSpec

class VoteDatabaseTest : FreeSpec({
    val database = TestPostgres.newDatabase()

    beforeTest {
        database.clear()
    }

    "a stored vote is listed under its file name" {
        database.add("147_highlife.jpg")

        assert(database.filenamesByVotes() == listOf("147_highlife.jpg"))
    }

    "the same image can be voted any number of times" {
        database.add("147_highlife.jpg")
        database.add("147_highlife.jpg")
        database.add("149_phonk.jpg")

        assert(database.filenamesByVotes() == listOf("147_highlife.jpg", "149_phonk.jpg"))
    }

    "the most voted image comes first" {
        database.add("149_phonk.jpg")
        database.add("147_highlife.jpg")
        database.add("147_highlife.jpg")
        database.add("150_dancehall.jpg")
        database.add("150_dancehall.jpg")
        database.add("150_dancehall.jpg")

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

    "votes are still there when a new server connects" {
        database.add("147_highlife.jpg")

        val listedByNewServer = TestPostgres.newDatabase().filenamesByVotes()

        assert(listedByNewServer == listOf("147_highlife.jpg"))
    }
})
