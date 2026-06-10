package com.test.corescoreengine

data class ScoreUpdate(
    val userId: String,
    val username: String,
    val scoreDelta: Int
)
