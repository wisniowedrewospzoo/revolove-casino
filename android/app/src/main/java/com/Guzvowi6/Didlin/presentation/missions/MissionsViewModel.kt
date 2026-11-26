package com.Guzvowi6.Didlin.presentation.missions

import androidx.lifecycle.ViewModel
import com.Guzvowi6.Didlin.domain.repository.ContentRepository
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository
import com.Guzvowi6.Didlin.domain.usecase.EvaluateRewardsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MissionsViewModel(
    private val progress: ProgressRepository,
    private val content: ContentRepository,
    private val evaluateRewards: EvaluateRewardsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MissionsUiState())
    val state: StateFlow<MissionsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val stored = progress.load()
        val missions = content.missions()
        val activeIds = evaluateRewards.activeMissionIds(missions, stored.missionRotation)
        val views = activeIds.mapNotNull { id ->
            val mission = missions.firstOrNull { it.id == id } ?: return@mapNotNull null
            MissionView(
                id = mission.id,
                titleRes = mission.titleRes,
                descRes = mission.descRes,
                progress = (stored.missionProgress[mission.id] ?: 0).coerceAtMost(mission.target),
                target = mission.target,
                reward = mission.reward,
                claimed = stored.missionsClaimed.contains(mission.id)
            )
        }
        _state.update {
            it.copy(
                missions = views,
                readyCount = views.count { view -> view.complete && !view.claimed },
                credits = stored.lifetimeCredits
            )
        }
    }

    fun claim(id: Int) {
        val missions = content.missions()
        val mission = missions.firstOrNull { it.id == id } ?: return
        val stored = progress.load()
        val value = stored.missionProgress[id] ?: 0
        if (value < mission.target || stored.missionsClaimed.contains(id)) return
        progress.save(evaluateRewards.claim(stored, mission, missions))
        refresh()
    }
}
