package com.test.corescoreengine

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

class ScoreGenerator {

    // Fixed pool of users
    private val players = listOf(
        Pair("1", "Deepander"),
        Pair("2", "Fredkin Singh"),
        Pair("3", "Himanshu"),
        Pair("4", "Manya Agarwal"),
        Pair("5", "Vishal"),
        Pair("6", "Shreyas"),
        Pair("7", "Anwesha"),
        Pair("8", "Premjit"),
        Pair("9", "Harshit"),
        Pair("10", "Iqbal"),
        Pair("11", "Mohit Sharma"),
        Pair("12", "Aditya Patil"),
        Pair("13", "Ayush Rawat"),
        Pair("13", "Shubham"),
        Pair("13", "Arshi"),
    )


    fun startEngine(): Flow<ScoreUpdate> = flow {
        while (true) {
            // 1. Random interval
            val randomDelay = Random.nextLong(500, 2000)
            delay(randomDelay)

            // 2. Select Random
            val randomPlayer = players[Random.nextInt(players.size)]

            // 3. Score increase
            val scoreDelta = Random.nextInt(50, 250)

            // 4. Update using flow
            emit(
                ScoreUpdate(
                    userId = randomPlayer.first,
                    username = randomPlayer.second,
                    scoreDelta = scoreDelta
                )
            )
        }
    }
}