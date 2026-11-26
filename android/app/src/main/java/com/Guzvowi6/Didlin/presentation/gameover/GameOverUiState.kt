package com.Guzvowi6.Didlin.presentation.gameover

data class GameOverUiState(
    val ready: Boolean = false,
    val districtRes: Int = 0,
    val stampTitles: List<Int> = emptyList(),
    val missionTitles: List<Int> = emptyList(),
    val missionProgress: List<Pair<Int, Int>> = emptyList(),
    val lifetimeCredits: Int = 0,
    val nextStage: Int = 0
)
