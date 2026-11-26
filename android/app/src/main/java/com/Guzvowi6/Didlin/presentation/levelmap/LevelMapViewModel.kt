package com.Guzvowi6.Didlin.presentation.levelmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Guzvowi6.Didlin.domain.repository.ContentRepository
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LevelMapViewModel(
    private val progress: ProgressRepository,
    private val content: ContentRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LevelMapUiState())
    val state: StateFlow<LevelMapUiState> = _state.asStateFlow()

    private var noticeJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        val stored = progress.load()
        val stages = content.stages()
        val nodes = stages.map { stage ->
            StageNode(
                index = stage.index,
                nameRes = stage.nameRes,
                stars = stored.starsOf(stage.index),
                best = stored.bestOf(stage.index),
                unlocked = stage.index <= stored.highestUnlockedStage
            )
        }
        _state.update {
            it.copy(
                nodes = nodes,
                totalStars = stored.totalStars,
                maxStars = stages.size * 3,
                lockedNotice = false
            )
        }
    }

    fun showLockedNotice() {
        noticeJob?.cancel()
        _state.update { it.copy(lockedNotice = true) }
        noticeJob = viewModelScope.launch {
            delay(1600L)
            _state.update { it.copy(lockedNotice = false) }
        }
    }

    override fun onCleared() {
        noticeJob?.cancel()
        super.onCleared()
    }
}
