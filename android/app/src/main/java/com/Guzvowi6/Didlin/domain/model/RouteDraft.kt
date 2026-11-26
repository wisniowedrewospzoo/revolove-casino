package com.Guzvowi6.Didlin.domain.model

data class RouteDraft(val steps: List<Int>) {

    val length: Int get() = steps.size

    fun head(): Int = steps.lastOrNull() ?: -1

    fun holds(index: Int): Boolean = steps.contains(index)

    fun extend(index: Int): RouteDraft = RouteDraft(steps + index)

    fun undo(): RouteDraft = if (steps.size > 1) RouteDraft(steps.dropLast(1)) else this
}
