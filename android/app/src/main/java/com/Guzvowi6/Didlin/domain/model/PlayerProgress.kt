package com.Guzvowi6.Didlin.domain.model

data class PlayerProgress(
    val highestUnlockedStage: Int,
    val bestScores: List<Int>,
    val stars: List<Int>,
    val lifetimeCredits: Int,
    val stampsUnlocked: Set<Int>,
    val stampProgress: Map<Int, Int>,
    val missionRotation: Int,
    val missionProgress: Map<Int, Int>,
    val missionsClaimed: Set<Int>,
    val relaysCompleted: Int,
    val tutorialSeen: Boolean
) {
    fun bestOf(stage: Int): Int = bestScores.getOrElse(stage - 1) { 0 }

    fun starsOf(stage: Int): Int = stars.getOrElse(stage - 1) { 0 }

    val totalStars: Int get() = stars.sum()
}
