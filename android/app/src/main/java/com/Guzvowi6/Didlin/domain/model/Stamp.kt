package com.Guzvowi6.Didlin.domain.model

enum class StampKind {
    FIRST_DELIVERY,
    CLEAN_LINE,
    MINT_MOGUL,
    RATE_HUNTER,
    DOUBLE_DIP,
    TOLL_PAYER,
    TOLL_DODGER,
    SURGE_RIDER,
    OVERTIME_ACE,
    HARBOUR_REGULAR,
    NIGHT_LOOP,
    DISPATCHER
}

data class Stamp(
    val id: Int,
    val kind: StampKind,
    val titleRes: Int,
    val conditionRes: Int,
    val target: Int
)
