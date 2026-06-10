package com.test.featureleaderboard

import org.junit.Assert.assertEquals
import org.junit.Test

data class TestLeaderboardUser(
    val username: String,
    val score: Int,
    var rank: Int = 0
)

class LeaderboardRankingTest {

    private fun computeLeaderboardRanks(users: List<TestLeaderboardUser>): List<TestLeaderboardUser> {
        // Rule 1: Sorted by score DESC
        val sortedList = users.sortedByDescending { it.score }
        if (sortedList.isEmpty()) return emptyList()

        // Rule 2 & 3: Rank computation with tie-breaker and rank skipping
        sortedList[0].rank = 1
        var currentRank = 1
        var duplicateCount = 1

        for (i in 1 until sortedList.size) {
            if (sortedList[i].score == sortedList[i - 1].score) {
                // TIE CASE: Same score -> same rank
                sortedList[i].rank = currentRank
                duplicateCount++
            } else {
                // RANK SKIPPING CASE: Skip next ranks based on group count
                currentRank += duplicateCount
                sortedList[i].rank = currentRank
                duplicateCount = 1 // Reset counter for next tier
            }
        }
        return sortedList
    }

    @Test
    fun verify_leaderboard_ranking_and_rank_skipping_logic() {
        // 1. GIVEN: Unsorted players data mix with tie scores
        val rawData = listOf(
            TestLeaderboardUser(username = "Manya", score = 2900),
            TestLeaderboardUser(username = "Deepander", score = 3200),
            TestLeaderboardUser(username = "Vishal", score = 3200), // Tie for 1st place
            TestLeaderboardUser(username = "Predskin_Singh", score = 3100)
        )

        // 2. WHEN: Process through ranking logic
        val processedLeaderboard = computeLeaderboardRanks(rawData)

        // 3. THEN: Assertions to check if all PDF conditions are fulfilled
        assertEquals(4, processedLeaderboard.size)

        // Check DESC Sorting Sequence: 3200 -> 3200 -> 3100 -> 2900
        assertEquals("Deepander", processedLeaderboard[0].username)
        assertEquals("Vishal", processedLeaderboard[1].username)
        assertEquals("Predskin Singh", processedLeaderboard[2].username)
        assertEquals("Manya", processedLeaderboard[3].username)

        // Check PDF Ranking & Skipping Rules:
        // Rank 1: Deepander (3200)
        // Rank 1: Vishal (3200) -> Same score -> Same rank!
        // Rank 3: Predskin Singh (3100) -> Rank 2 skipped automatically!
        // Rank 4: Manya (2900)
        assertEquals(1, processedLeaderboard[0].rank)
        assertEquals(1, processedLeaderboard[1].rank)
        assertEquals(3, processedLeaderboard[2].rank) // Exact Rank 2 skip verification
        assertEquals(4, processedLeaderboard[3].rank)
    }
}