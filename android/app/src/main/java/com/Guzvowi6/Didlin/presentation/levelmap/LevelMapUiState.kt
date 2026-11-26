package com.Guzvowi6.Didlin.presentation.levelmap

data class StageNode(
    val index: Int,
    val nameRes: Int,
    val stars: Int,
    val best: Int,
    val unlocked: Boolean
)

data class LevelMapUiState(
    val nodes: List<StageNode> = emptyList(),
    val totalStars: Int = 0,
    val maxStars: Int = 0,
    val lockedNotice: Boolean = false
)
