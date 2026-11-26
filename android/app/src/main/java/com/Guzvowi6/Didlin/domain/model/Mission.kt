package com.Guzvowi6.Didlin.domain.model

enum class MissionKind {
    RELAYS,
    CREDITS_ONE_RELAY,
    KIOSKS_ONE_ROUTE,
    SECONDS_LEFT,
    TOLLS_PASSED,
    TOKENS_ONE_RELAY,
    THREE_STARS,
    DISTRICT_DELIVER,
    NO_MISROUTE
}

data class Mission(
    val id: Int,
    val kind: MissionKind,
    val titleRes: Int,
    val descRes: Int,
    val target: Int,
    val reward: Int,
    val districtId: Int
)
