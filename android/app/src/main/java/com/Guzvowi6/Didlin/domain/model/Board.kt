package com.Guzvowi6.Didlin.domain.model

import kotlin.math.abs

data class Board(
    val stage: Int,
    val districtId: Int,
    val cols: Int,
    val rows: Int,
    val seed: Int,
    val tiles: List<Tile>,
    val depot: Int,
    val hub: Int
) {
    fun tile(index: Int): Tile = tiles[index]

    fun isAdjacent(a: Int, b: Int): Boolean {
        if (a < 0 || b < 0 || a >= tiles.size || b >= tiles.size) return false
        val rowA = a / cols
        val colA = a % cols
        val rowB = b / cols
        val colB = b % cols
        return (rowA == rowB && abs(colA - colB) == 1) || (colA == colB && abs(rowA - rowB) == 1)
    }

    fun neighbours(index: Int): List<Int> {
        val row = index / cols
        val col = index % cols
        val found = mutableListOf<Int>()
        if (row > 0) found.add(index - cols)
        if (row < rows - 1) found.add(index + cols)
        if (col > 0) found.add(index - 1)
        if (col < cols - 1) found.add(index + 1)
        return found
    }

    fun hasTolls(): Boolean = tiles.any { it.type == TileType.TOLL }
}
