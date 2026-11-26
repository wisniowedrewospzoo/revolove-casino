package com.Guzvowi6.Didlin.presentation.settings

import com.Guzvowi6.Didlin.domain.model.TimerMode

data class SettingsUiState(
    val timerMode: TimerMode = TimerMode.STANDARD,
    val showTileValues: Boolean = true,
    val highContrast: Boolean = false,
    val confirmReset: Boolean = false,
    val resetDone: Boolean = false
)
