package com.test.featureleaderboard.ui

import androidx.lifecycle.ViewModel
import com.test.featureleaderboard.domain.LeaderboardRepository
import com.test.featureleaderboard.model.LeaderboardUser
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class LeaderboardViewModel(private val repository: LeaderboardRepository) : ViewModel() {

    val leaderboardState: StateFlow<List<LeaderboardUser>> = repository.getRealTimeLeaderboard()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}