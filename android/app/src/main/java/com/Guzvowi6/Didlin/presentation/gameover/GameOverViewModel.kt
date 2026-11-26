package com.Guzvowi6.Didlin.presentation.gameover

import androidx.lifecycle.ViewModel
import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.domain.model.RelayResult
import com.Guzvowi6.Didlin.domain.repository.ContentRepository
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameOverViewModel(
    private val progress: ProgressRepository,
    private val content: ContentRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    fun bind(result: RelayResult) {
        val stored = progress.load()
        val stamps = content.stamps()
        val missions = content.missions()
        val stampTitles = result.unlockedStamps.mapNotNull { id ->
            stamps.firstOrNull { it.id == id }?.titleRes
        }
        val missionTitles = result.advancedMissions.mapNotNull { id ->
            missions.firstOrNull { it.id == id }?.titleRes
        }
        val missionProgress = result.advancedMissions.mapNotNull { id ->
            val mission = missions.firstOrNull { it.id == id } ?: return@mapNotNull null
            (stored.missionProgress[id] ?: 0) to mission.target
        }
        val next = if (result.stage < GameConfig.STAGES && stored.highestUnlockedStage > result.stage) {
            result.stage + 1
        } else {
            0
        }
        _state.update {
            it.copy(
                ready = true,
                districtRes = content.districtNameRes(result.districtId),
                stampTitles = stampTitles,
                missionTitles = missionTitles,
                missionProgress = missionProgress,
                lifetimeCredits = stored.lifetimeCredits,
                nextStage = next
            )
        }
    }
}
