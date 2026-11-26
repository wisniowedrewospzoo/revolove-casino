package com.Guzvowi6.Didlin.core.ui

fun formatCount(value: Int): String {
    val negative = value < 0
    val digits = kotlin.math.abs(value).toString()
    val builder = StringBuilder()
    for (position in digits.indices) {
        if (position > 0 && (digits.length - position) % 3 == 0) builder.append(' ')
        builder.append(digits[position])
    }
    return if (negative) "-" + builder.toString() else builder.toString()
}

fun formatRate(rate: Float): String {
    val whole = rate.toInt()
    val tenths = ((rate - whole) * 10f + 0.5f).toInt()
    return if (tenths == 0) whole.toString() else whole.toString() + "." + tenths
}

fun formatClock(seconds: Int): String {
    val safe = if (seconds < 0) 0 else seconds
    return safe.toString()
}
