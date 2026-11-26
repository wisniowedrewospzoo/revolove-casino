package com.Guzvowi6.Didlin.domain.model

data class Stage(
    val index: Int,
    val districtId: Int,
    val nameRes: Int,
    val cols: Int,
    val rows: Int,
    val blocked: Int,
    val kioskRates: List<Float>,
    val tolls: Int,
    val twoStar: Int,
    val threeStar: Int
)
