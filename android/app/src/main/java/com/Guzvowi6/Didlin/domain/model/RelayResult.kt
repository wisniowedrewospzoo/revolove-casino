package com.Guzvowi6.Didlin.domain.model

enum class RelayOutcome { DELIVERED, EXPIRED, COLLAPSED, STALLED }

data class RelayResult(
    val stage: Int,
    val attempt: Int,
    val districtId: Int,
    val seed: Int,
    val outcome: RelayOutcome,
    val credits: Int,
    val tokensBanked: Int,
    val surgeBonus: Int,
    val tollsPaid: Int,
    val overtime: Int,
    val secondsLeft: Int,
    val kiosksUsed: Int,
    val topRate: Float,
    val tokensCollected: Int,
    val tollsPassed: Int,
    val misroutes: Int,
    val stageHadTolls: Boolean,
    val stars: Int,
    val newBest: Boolean,
    val nextStageUnlocked: Boolean,
    val unlockedStamps: List<Int>,
    val advancedMissions: List<Int>
)
