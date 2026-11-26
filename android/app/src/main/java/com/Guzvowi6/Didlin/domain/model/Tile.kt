package com.Guzvowi6.Didlin.domain.model

enum class TileType { PLAIN, CHECKPOINT, TOLL, BLOCKED, DEPOT, HUB }

data class Tile(
    val index: Int,
    val row: Int,
    val col: Int,
    val type: TileType,
    val tokens: Int,
    val rate: Float,
    val surge: Boolean
)
