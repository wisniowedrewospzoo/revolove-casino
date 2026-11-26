package com.Guzvowi6.Didlin.domain.model

import com.Guzvowi6.Didlin.core.config.GameConfig

enum class TimerMode { RELAXED, STANDARD, EXPRESS }

fun TimerMode.seconds(): Int = when (this) {
    TimerMode.RELAXED -> GameConfig.TIMER_RELAXED_S
    TimerMode.STANDARD -> GameConfig.TIMER_STANDARD_S
    TimerMode.EXPRESS -> GameConfig.TIMER_EXPRESS_S
}

data class GameSettings(
    val timerMode: TimerMode,
    val showTileValues: Boolean,
    val highContrast: Boolean
)
