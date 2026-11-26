package com.Guzvowi6.Didlin.presentation.collection

data class StampView(
    val id: Int,
    val titleRes: Int,
    val conditionRes: Int,
    val unlocked: Boolean,
    val progress: Int,
    val target: Int
)

data class CollectionUiState(
    val stamps: List<StampView> = emptyList(),
    val unlockedCount: Int = 0,
    val total: Int = 0,
    val selectedId: Int = 0
)
