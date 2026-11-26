package com.Guzvowi6.Didlin.domain.usecase

import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.domain.model.Board
import com.Guzvowi6.Didlin.domain.model.RouteDraft
import com.Guzvowi6.Didlin.domain.model.TileType

data class StepEffect(
    val index: Int,
    val type: TileType,
    val carried: Int,
    val credits: Int,
    val gainedTokens: Int,
    val bankedCredits: Int,
    val stalled: Boolean
)

data class RouteOutcome(
    val steps: List<StepEffect>,
    val credits: Int,
    val carried: Int,
    val tokensCollected: Int,
    val surgeTokens: Int,
    val tollsPaid: Int,
    val tollsPassed: Int,
    val kiosksUsed: Int,
    val topRate: Float,
    val overtime: Int,
    val delivered: Boolean,
    val stalledAt: Int
)

class ResolveRouteUseCase {

    operator fun invoke(board: Board, draft: RouteDraft, secondsLeft: Int): RouteOutcome {
        var carried = 0
        var credits = 0
        var tokensCollected = 0
        var surgeTokens = 0
        var tollsPaid = 0
        var tollsPassed = 0
        var kiosksUsed = 0
        var topRate = 0f
        var overtime = 0
        var delivered = false
        var stalledAt = -1
        val steps = mutableListOf<StepEffect>()

        for (index in draft.steps) {
            val tile = board.tile(index)
            var gained = 0
            var banked = 0
            var stalled = false
            when (tile.type) {
                TileType.PLAIN -> {
                    val base = tile.tokens
                    val value = if (tile.surge) base * GameConfig.SURGE_MULTIPLIER else base
                    carried += value
                    gained = value
                    tokensCollected += value
                    if (tile.surge) surgeTokens += value - base
                }
                TileType.CHECKPOINT -> {
                    banked = (carried * tile.rate).toInt()
                    credits += banked
                    carried = 0
                    kiosksUsed++
                    if (tile.rate > topRate) topRate = tile.rate
                }
                TileType.TOLL -> {
                    if (carried < GameConfig.TOLL_COST) {
                        stalled = true
                        stalledAt = index
                    } else {
                        carried -= GameConfig.TOLL_COST
                        tollsPaid += GameConfig.TOLL_COST
                        tollsPassed++
                    }
                }
                TileType.HUB -> {
                    banked = (carried * GameConfig.HUB_RATE).toInt()
                    credits += banked
                    carried = 0
                    overtime = secondsLeft * GameConfig.OVERTIME_PER_SECOND
                    credits += overtime
                    delivered = true
                }
                TileType.DEPOT -> Unit
                TileType.BLOCKED -> Unit
            }
            steps.add(
                StepEffect(
                    index = index,
                    type = tile.type,
                    carried = carried,
                    credits = credits,
                    gainedTokens = gained,
                    bankedCredits = banked,
                    stalled = stalled
                )
            )
            if (stalled) break
        }

        return RouteOutcome(
            steps = steps,
            credits = credits,
            carried = carried,
            tokensCollected = tokensCollected,
            surgeTokens = surgeTokens,
            tollsPaid = tollsPaid,
            tollsPassed = tollsPassed,
            kiosksUsed = kiosksUsed,
            topRate = topRate,
            overtime = overtime,
            delivered = delivered,
            stalledAt = stalledAt
        )
    }

    fun project(board: Board, draft: RouteDraft): RouteOutcome = invoke(board, draft, 0)
}
