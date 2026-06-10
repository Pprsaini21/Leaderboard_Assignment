package com.test.featureleaderboard.model

data class LeaderboardUser(
    val rank: Int,
    val userId: String,
    val username: String,
    val score: Int,
    val isUpdated: Boolean = false
)
