package com.Guzvowi6.Didlin.domain.usecase

import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.domain.model.Board
import com.Guzvowi6.Didlin.domain.model.Stage
import com.Guzvowi6.Didlin.domain.model.Tile
import com.Guzvowi6.Didlin.domain.model.TileType
import kotlin.random.Random

class GenerateBoardUseCase {

    operator fun invoke(stage: Stage, attempt: Int): Board {
        val seed = stage.index * 7919 xor (attempt + 1) * 104729
        var pass = 0
        while (pass < GameConfig.MAX_BOARD_GEN_ATTEMPTS) {
            val candidate = build(stage, seed, pass)
            if (isPlayable(candidate)) return candidate
            pass++
        }
        return fallback(stage, seed)
    }

    private fun build(stage: Stage, seed: Int, pass: Int): Board {
        val random = Random(seed + pass * 31)
        val cols = stage.cols
        val rows = stage.rows
        val size = cols * rows
        val depotCol = cols / 2
        val depot = (rows - 1) * cols + depotCol
        val hubCol = random.nextInt(cols)
        val hub = hubCol
        val surgeRowTop = random.nextBoolean()
        val surgeColLeft = random.nextBoolean()

        val types = MutableList(size) { TileType.PLAIN }
        types[depot] = TileType.DEPOT
        types[hub] = TileType.HUB

        val free = (0 until size).filter { it != depot && it != hub }.shuffled(random).toMutableList()
        repeat(minOf(stage.blocked, free.size)) { types[free.removeAt(0)] = TileType.BLOCKED }

        val rates = mutableMapOf<Int, Float>()
        for (rate in stage.kioskRates) {
            if (free.isEmpty()) break
            val cell = free.removeAt(0)
            types[cell] = TileType.CHECKPOINT
            rates[cell] = rate
        }
        repeat(minOf(stage.tolls, free.size)) { types[free.removeAt(0)] = TileType.TOLL }

        val tiles = ArrayList<Tile>(size)
        for (index in 0 until size) {
            val row = index / cols
            val col = index % cols
            val inSurge = (if (surgeRowTop) row < rows / 2 else row >= rows / 2) &&
                (if (surgeColLeft) col < cols / 2 else col >= cols / 2)
            val type = types[index]
            val tokens = if (type == TileType.PLAIN) weightedToken(random) else 0
            tiles.add(
                Tile(
                    index = index,
                    row = row,
                    col = col,
                    type = type,
                    tokens = tokens,
                    rate = rates[index] ?: 0f,
                    surge = inSurge && type == TileType.PLAIN
                )
            )
        }
        return Board(
            stage = stage.index,
            districtId = stage.districtId,
            cols = cols,
            rows = rows,
            seed = seed,
            tiles = tiles,
            depot = depot,
            hub = hub
        )
    }

    private fun weightedToken(random: Random): Int {
        val roll = random.nextInt(100)
        var acc = 0
        for (position in GameConfig.plainTokenValues.indices) {
            acc += GameConfig.plainTokenWeights[position]
            if (roll < acc) return GameConfig.plainTokenValues[position]
        }
        return GameConfig.plainTokenValues.last()
    }

    private fun isPlayable(board: Board): Boolean {
        val reachable = reach(board) { it != TileType.BLOCKED && it != TileType.TOLL }
        if (!reachable) return false
        val plainOnRoute = board.tiles.count { it.type == TileType.PLAIN }
        return plainOnRoute >= board.cols
    }

    private fun reach(board: Board, passable: (TileType) -> Boolean): Boolean {
        val seen = BooleanArray(board.tiles.size)
        val queue = ArrayDeque<Int>()
        queue.addLast(board.depot)
        seen[board.depot] = true
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current == board.hub) return true
            for (next in board.neighbours(current)) {
                if (seen[next]) continue
                val type = board.tile(next).type
                if (next != board.hub && !passable(type)) continue
                seen[next] = true
                queue.addLast(next)
            }
        }
        return false
    }

    private fun fallback(stage: Stage, seed: Int): Board {
        val cols = stage.cols
        val rows = stage.rows
        val size = cols * rows
        val depotCol = cols / 2
        val depot = (rows - 1) * cols + depotCol
        val hub = depotCol
        val kioskRow = rows / 2
        val kiosk = kioskRow * cols + depotCol
        val random = Random(seed)
        val tiles = ArrayList<Tile>(size)
        for (index in 0 until size) {
            val row = index / cols
            val col = index % cols
            val type = when (index) {
                depot -> TileType.DEPOT
                hub -> TileType.HUB
                kiosk -> TileType.CHECKPOINT
                else -> TileType.PLAIN
            }
            tiles.add(
                Tile(
                    index = index,
                    row = row,
                    col = col,
                    type = type,
                    tokens = if (type == TileType.PLAIN) weightedToken(random) else 0,
                    rate = if (type == TileType.CHECKPOINT) GameConfig.TOP_KIOSK_RATE else 0f,
                    surge = type == TileType.PLAIN && row < rows / 2
                )
            )
        }
        return Board(
            stage = stage.index,
            districtId = stage.districtId,
            cols = cols,
            rows = rows,
            seed = seed,
            tiles = tiles,
            depot = depot,
            hub = hub
        )
    }
}
