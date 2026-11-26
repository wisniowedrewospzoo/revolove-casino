package com.Guzvowi6.Didlin.domain.usecase

import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.domain.model.Mission
import com.Guzvowi6.Didlin.domain.model.MissionKind
import com.Guzvowi6.Didlin.domain.model.PlayerProgress
import com.Guzvowi6.Didlin.domain.model.RelayOutcome
import com.Guzvowi6.Didlin.domain.model.Stage
import com.Guzvowi6.Didlin.domain.model.Stamp
import com.Guzvowi6.Didlin.domain.model.StampKind

data class RelayRecord(
    val stage: Int,
    val districtId: Int,
    val outcome: RelayOutcome,
    val credits: Int,
    val kiosksUsed: Int,
    val topRate: Float,
    val tollsPassed: Int,
    val surgeTokens: Int,
    val tokensCollected: Int,
    val secondsLeft: Int,
    val misroutes: Int,
    val stageHadTolls: Boolean
)

data class RewardEvaluation(
    val progress: PlayerProgress,
    val stars: Int,
    val newBest: Boolean,
    val nextStageUnlocked: Boolean,
    val unlockedStamps: List<Int>,
    val advancedMissions: List<Int>
)

class EvaluateRewardsUseCase {

    operator fun invoke(
        progress: PlayerProgress,
        stage: Stage,
        record: RelayRecord,
        stamps: List<Stamp>,
        missions: List<Mission>
    ): RewardEvaluation {
        val delivered = record.outcome == RelayOutcome.DELIVERED
        val stars = when {
            !delivered -> 0
            record.credits >= stage.threeStar -> 3
            record.credits >= stage.twoStar -> 2
            else -> 1
        }
        val previousBest = progress.bestOf(stage.index)
        val newBest = delivered && record.credits > previousBest

        val bestScores = progress.bestScores.toMutableList()
        if (newBest) bestScores[stage.index - 1] = record.credits
        val starList = progress.stars.toMutableList()
        if (stars > starList[stage.index - 1]) starList[stage.index - 1] = stars

        val unlockedStage = if (delivered && stage.index < GameConfig.STAGES) {
            maxOf(progress.highestUnlockedStage, stage.index + 1)
        } else {
            progress.highestUnlockedStage
        }
        val nextStageUnlocked = unlockedStage > progress.highestUnlockedStage
        val credits = progress.lifetimeCredits + record.credits
        val relays = progress.relaysCompleted + if (delivered) 1 else 0

        val stampValues = progress.stampProgress.toMutableMap()
        for (stamp in stamps) {
            val value = stampValue(stamp, record, delivered, starList, credits, relays)
            val stored = stampValues[stamp.id] ?: 0
            if (value > stored) stampValues[stamp.id] = value
        }
        val unlocked = progress.stampsUnlocked.toMutableSet()
        val fresh = mutableListOf<Int>()
        for (stamp in stamps) {
            if (unlocked.contains(stamp.id)) continue
            if ((stampValues[stamp.id] ?: 0) >= stamp.target) {
                unlocked.add(stamp.id)
                fresh.add(stamp.id)
            }
        }

        val activeIds = activeMissionIds(missions, progress.missionRotation)
        val missionValues = progress.missionProgress.toMutableMap()
        val advanced = mutableListOf<Int>()
        for (mission in missions) {
            if (!activeIds.contains(mission.id)) continue
            if (progress.missionsClaimed.contains(mission.id)) continue
            val stored = missionValues[mission.id] ?: 0
            val updated = missionValue(mission, record, delivered, stars, stored)
            if (updated > stored) {
                missionValues[mission.id] = updated
                advanced.add(mission.id)
            }
        }

        val updatedProgress = progress.copy(
            highestUnlockedStage = unlockedStage,
            bestScores = bestScores,
            stars = starList,
            lifetimeCredits = credits,
            stampsUnlocked = unlocked,
            stampProgress = stampValues,
            missionProgress = missionValues,
            relaysCompleted = relays
        )

        return RewardEvaluation(
            progress = updatedProgress,
            stars = stars,
            newBest = newBest,
            nextStageUnlocked = nextStageUnlocked,
            unlockedStamps = fresh,
            advancedMissions = advanced
        )
    }

    fun activeMissionIds(missions: List<Mission>, rotation: Int): List<Int> {
        if (missions.isEmpty()) return emptyList()
        val span = minOf(GameConfig.MISSIONS_ACTIVE, missions.size)
        return (0 until span).map { missions[(rotation + it).mod(missions.size)].id }
    }

    fun claim(progress: PlayerProgress, mission: Mission, missions: List<Mission>): PlayerProgress {
        val rotation = progress.missionRotation + 1
        val stillActive = activeMissionIds(missions, rotation).toSet()
        val claimed = (progress.missionsClaimed + mission.id).filter { stillActive.contains(it) }.toSet()
        val values = progress.missionProgress.filterKeys { stillActive.contains(it) }
        return progress.copy(
            lifetimeCredits = progress.lifetimeCredits + mission.reward,
            missionRotation = rotation,
            missionsClaimed = claimed,
            missionProgress = values
        )
    }

    private fun stampValue(
        stamp: Stamp,
        record: RelayRecord,
        delivered: Boolean,
        stars: List<Int>,
        lifetimeCredits: Int,
        relays: Int
    ): Int = when (stamp.kind) {
        StampKind.FIRST_DELIVERY -> relays
        StampKind.CLEAN_LINE -> if (delivered && record.misroutes == 0) 1 else 0
        StampKind.MINT_MOGUL -> record.credits
        StampKind.RATE_HUNTER -> if (record.topRate >= GameConfig.TOP_KIOSK_RATE) 1 else 0
        StampKind.DOUBLE_DIP -> record.kiosksUsed
        StampKind.TOLL_PAYER -> record.tollsPassed
        StampKind.TOLL_DODGER ->
            if (delivered && record.stageHadTolls && record.tollsPassed == 0) 1 else 0
        StampKind.SURGE_RIDER -> record.surgeTokens
        StampKind.OVERTIME_ACE -> if (delivered) record.secondsLeft else 0
        StampKind.HARBOUR_REGULAR -> minOf(stars.getOrElse(0) { 0 }, stars.getOrElse(1) { 0 })
        StampKind.NIGHT_LOOP -> if (delivered && record.stage == GameConfig.STAGES) 1 else 0
        StampKind.DISPATCHER -> lifetimeCredits
    }

    private fun missionValue(
        mission: Mission,
        record: RelayRecord,
        delivered: Boolean,
        stars: Int,
        stored: Int
    ): Int = when (mission.kind) {
        MissionKind.RELAYS -> if (delivered) stored + 1 else stored
        MissionKind.CREDITS_ONE_RELAY -> maxOf(stored, record.credits)
        MissionKind.KIOSKS_ONE_ROUTE -> maxOf(stored, record.kiosksUsed)
        MissionKind.SECONDS_LEFT -> if (delivered) maxOf(stored, record.secondsLeft) else stored
        MissionKind.TOLLS_PASSED -> maxOf(stored, record.tollsPassed)
        MissionKind.TOKENS_ONE_RELAY -> maxOf(stored, record.tokensCollected)
        MissionKind.THREE_STARS -> maxOf(stored, stars)
        MissionKind.DISTRICT_DELIVER ->
            if (delivered && record.districtId == mission.districtId) stored + 1 else stored
        MissionKind.NO_MISROUTE -> if (delivered && record.misroutes == 0) stored + 1 else stored
    }
}
