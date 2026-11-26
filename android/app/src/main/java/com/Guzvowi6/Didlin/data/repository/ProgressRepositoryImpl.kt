package com.Guzvowi6.Didlin.data.repository

import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.data.local.PreferencesStorage
import com.Guzvowi6.Didlin.domain.model.PlayerProgress
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository

class ProgressRepositoryImpl(
    private val storage: PreferencesStorage
) : ProgressRepository {

    override fun load(): PlayerProgress = PlayerProgress(
        highestUnlockedStage = storage.readInt(KEY_STAGE, 1).coerceIn(1, GameConfig.STAGES),
        bestScores = List(GameConfig.STAGES) { storage.readInt(KEY_BEST + (it + 1), 0) },
        stars = List(GameConfig.STAGES) { storage.readInt(KEY_STARS + (it + 1), 0) },
        lifetimeCredits = storage.readInt(KEY_CREDITS, 0),
        stampsUnlocked = decodeSet(storage.readString(KEY_STAMPS, "")),
        stampProgress = decodeMap(storage.readString(KEY_STAMP_PROGRESS, "")),
        missionRotation = storage.readInt(KEY_ROTATION, 0),
        missionProgress = decodeMap(storage.readString(KEY_MISSION_PROGRESS, "")),
        missionsClaimed = decodeSet(storage.readString(KEY_MISSIONS_CLAIMED, "")),
        relaysCompleted = storage.readInt(KEY_RELAYS, 0),
        tutorialSeen = storage.readBoolean(KEY_TUTORIAL, false)
    )

    override fun save(progress: PlayerProgress) {
        storage.writeInt(KEY_STAGE, progress.highestUnlockedStage)
        progress.bestScores.forEachIndexed { index, value -> storage.writeInt(KEY_BEST + (index + 1), value) }
        progress.stars.forEachIndexed { index, value -> storage.writeInt(KEY_STARS + (index + 1), value) }
        storage.writeInt(KEY_CREDITS, progress.lifetimeCredits)
        storage.writeString(KEY_STAMPS, encodeSet(progress.stampsUnlocked))
        storage.writeString(KEY_STAMP_PROGRESS, encodeMap(progress.stampProgress))
        storage.writeInt(KEY_ROTATION, progress.missionRotation)
        storage.writeString(KEY_MISSION_PROGRESS, encodeMap(progress.missionProgress))
        storage.writeString(KEY_MISSIONS_CLAIMED, encodeSet(progress.missionsClaimed))
        storage.writeInt(KEY_RELAYS, progress.relaysCompleted)
        storage.writeBoolean(KEY_TUTORIAL, progress.tutorialSeen)
    }

    override fun clear() {
        storage.clearAll()
    }

    private fun encodeSet(values: Set<Int>): String = values.sorted().joinToString(",")

    private fun decodeSet(raw: String): Set<Int> =
        raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    private fun encodeMap(values: Map<Int, Int>): String =
        values.entries.sortedBy { it.key }.joinToString(",") { it.key.toString() + ":" + it.value }

    private fun decodeMap(raw: String): Map<Int, Int> {
        val result = mutableMapOf<Int, Int>()
        for (chunk in raw.split(",")) {
            val parts = chunk.split(":")
            if (parts.size != 2) continue
            val key = parts[0].trim().toIntOrNull() ?: continue
            val value = parts[1].trim().toIntOrNull() ?: continue
            result[key] = value
        }
        return result
    }

    private companion object {
        const val KEY_STAGE = "highest_unlocked_stage"
        const val KEY_BEST = "best_score_s"
        const val KEY_STARS = "stars_s"
        const val KEY_CREDITS = "lifetime_credits"
        const val KEY_STAMPS = "stamps_unlocked"
        const val KEY_STAMP_PROGRESS = "stamp_progress"
        const val KEY_ROTATION = "mission_rotation_index"
        const val KEY_MISSION_PROGRESS = "mission_progress"
        const val KEY_MISSIONS_CLAIMED = "missions_claimed"
        const val KEY_RELAYS = "relays_completed"
        const val KEY_TUTORIAL = "tutorial_seen"
    }
}
