package com.test.featureleaderboard.domain

import com.test.corescoreengine.ScoreGenerator
import com.test.featureleaderboard.model.LeaderboardUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOn

class LeaderboardRepository(private val scoreGenerator: ScoreGenerator) {

    private val userScoresMap = HashMap<String, Int>()
    private val userNamesMap = HashMap<String, String>()
    private var lastUpdatedUserId: String? = null

    fun getRealTimeLeaderboard(): Flow<List<LeaderboardUser>> {
        return scoreGenerator.startEngine()
            .map { update ->
                // 1. Data pool update
                val currentScore = userScoresMap.getOrDefault(update.userId, 0)
                userScoresMap[update.userId] = currentScore + update.scoreDelta
                userNamesMap[update.userId] = update.username
                lastUpdatedUserId = update.userId

                // 2. Sort in DESCENDING order
                val sortedList = userScoresMap.toList().sortedByDescending { it.second }

                // 3. Same score -> Same Rank, with rank skipping logic applied
                val rankedList = ArrayList<LeaderboardUser>()
                var currentRank = 1
                var previousScore = -1
                var itemsSkipped = 0

                for (i in sortedList.indices) {
                    val userId = sortedList[i].first
                    val score = sortedList[i].second
                    val username = userNamesMap[userId].orEmpty()

                    if (score == previousScore) {
                        itemsSkipped++
                    } else {
                        currentRank += itemsSkipped
                        itemsSkipped = 1
                        previousScore = score
                    }

                    rankedList.add(
                        LeaderboardUser(
                            rank = currentRank,
                            userId = userId,
                            username = username,
                            score = score,
                            isUpdated = (userId == lastUpdatedUserId)
                        )
                    )
                }
                rankedList
            }
            .flowOn(Dispatchers.Default)
    }
}