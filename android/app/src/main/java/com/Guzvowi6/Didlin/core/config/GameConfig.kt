package com.Guzvowi6.Didlin.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L
    const val TIMER_RELAXED_S = 120
    const val TIMER_STANDARD_S = 90
    const val TIMER_EXPRESS_S = 60
    const val MISROUTE_TIME_PENALTY_S = 10
    const val RELAY_INTEGRITY = 2
    const val TOLL_COST = 12
    const val HUB_RATE = 1.0f
    const val OVERTIME_PER_SECOND = 2
    const val SURGE_MULTIPLIER = 2
    const val COURIER_STEP_MS = 120L
    const val COLLAPSE_ANIM_MS = 600L
    const val DEAL_ANIM_MS = 350L
    const val HINT_VISIBLE_MS = 6000L
    const val TICK_MS = 100L
    const val MAX_BOARD_GEN_ATTEMPTS = 20
    const val STAGES = 8
    const val STAMPS = 12
    const val MISSION_POOL = 9
    const val MISSIONS_ACTIVE = 3
    const val MINT_MOGUL_TARGET = 500
    const val SURGE_RIDER_TARGET = 60
    const val OVERTIME_ACE_TARGET = 50
    const val DISPATCHER_TARGET = 12000
    const val TOLL_PAYER_TARGET = 3
    const val DOUBLE_DIP_TARGET = 2
    const val TOP_KIOSK_RATE = 2.5f

    val plainTokenValues = listOf(3, 5, 8)
    val plainTokenWeights = listOf(50, 35, 15)
    val kioskRates = listOf(1.5f, 2.0f, 2.5f)
}
