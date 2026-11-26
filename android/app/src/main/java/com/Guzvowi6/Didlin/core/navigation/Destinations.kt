package com.Guzvowi6.Didlin.core.navigation

import com.Guzvowi6.Didlin.domain.model.RelayResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val stage: Int, val attempt: Int) : Screen
    data class GameOver(val result: RelayResult) : Screen
    data object LevelMap : Screen
    data object Tutorial : Screen
    data object Collection : Screen
    data object Missions : Screen
    data object Settings : Screen
}
