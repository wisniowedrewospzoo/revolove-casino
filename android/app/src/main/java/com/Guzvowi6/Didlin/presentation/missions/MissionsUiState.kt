package com.Guzvowi6.Didlin.presentation.missions

data class MissionView(
    val id: Int,
    val titleRes: Int,
    val descRes: Int,
    val progress: Int,
    val target: Int,
    val reward: Int,
    val claimed: Boolean
) {
    val complete: Boolean get() = progress >= target
}

data class MissionsUiState(
    val missions: List<MissionView> = emptyList(),
    val readyCount: Int = 0,
    val credits: Int = 0
)
