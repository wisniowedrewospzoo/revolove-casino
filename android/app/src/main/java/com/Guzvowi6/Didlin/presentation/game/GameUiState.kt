package com.Guzvowi6.Didlin.presentation.game

import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.domain.model.Board

enum class GamePhase { DEALING, PLANNING, READY, RUNNING, FINISHED }

data class GameUiState(
    val phase: GamePhase = GamePhase.DEALING,
    val board: Board? = null,
    val route: List<Int> = emptyList(),
    val carried: Int = 0,
    val credits: Int = 0,
    val projectedCredits: Int = 0,
    val integrity: Int = GameConfig.RELAY_INTEGRITY,
    val secondsLeft: Int = GameConfig.TIMER_STANDARD_S,
    val totalSeconds: Int = GameConfig.TIMER_STANDARD_S,
    val stage: Int = 1,
    val districtRes: Int = 0,
    val seed: Int = 0,
    val showValues: Boolean = true,
    val highContrast: Boolean = false,
    val courierStep: Int = 0,
    val misrouteTick: Int = 0,
    val hintDimmed: Boolean = false,
    val collapsing: Boolean = false,
    val paused: Boolean = false
) {
    val canCommit: Boolean get() = phase == GamePhase.READY
    val canUndo: Boolean get() = route.size > 1 && (phase == GamePhase.PLANNING || phase == GamePhase.READY)
    val interactive: Boolean get() = !paused && (phase == GamePhase.PLANNING || phase == GamePhase.READY)
}
