package com.Guzvowi6.Didlin.presentation.menu

import androidx.lifecycle.ViewModel
import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.domain.repository.ContentRepository
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository
import com.Guzvowi6.Didlin.domain.repository.SettingsRepository
import com.Guzvowi6.Didlin.domain.usecase.EvaluateRewardsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val content: ContentRepository,
    private val evaluateRewards: EvaluateRewardsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val stored = progress.load()
        val options = settings.load()
        val missions = content.missions()
        val activeIds = evaluateRewards.activeMissionIds(missions, stored.missionRotation)
        val ready = missions.count { mission ->
            activeIds.contains(mission.id) &&
                !stored.missionsClaimed.contains(mission.id) &&
                (stored.missionProgress[mission.id] ?: 0) >= mission.target
        }
        val stage = stored.highestUnlockedStage.coerceIn(1, GameConfig.STAGES)
        val stageData = content.stages().getOrNull(stage - 1)
        _state.update {
            it.copy(
                stage = stage,
                districtRes = stageData?.nameRes ?: 0,
                credits = stored.lifetimeCredits,
                bestRelay = stored.bestScores.maxOrNull() ?: 0,
                stamps = stored.stampsUnlocked.size,
                missionsReady = ready,
                tutorialSeen = stored.tutorialSeen,
                timerMode = options.timerMode,
                stageProgress = stage.toFloat() / GameConfig.STAGES.toFloat()
            )
        }
    }
}
