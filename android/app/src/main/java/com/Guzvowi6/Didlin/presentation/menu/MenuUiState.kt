package com.Guzvowi6.Didlin.presentation.menu

import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.domain.model.TimerMode

data class MenuUiState(
    val stage: Int = 1,
    val totalStages: Int = GameConfig.STAGES,
    val districtRes: Int = 0,
    val credits: Int = 0,
    val bestRelay: Int = 0,
    val stamps: Int = 0,
    val totalStamps: Int = GameConfig.STAMPS,
    val missionsReady: Int = 0,
    val missionsActive: Int = GameConfig.MISSIONS_ACTIVE,
    val tutorialSeen: Boolean = false,
    val timerMode: TimerMode = TimerMode.STANDARD,
    val stageProgress: Float = 0f
)
