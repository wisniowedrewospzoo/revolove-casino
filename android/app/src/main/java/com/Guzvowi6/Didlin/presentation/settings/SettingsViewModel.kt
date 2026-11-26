package com.Guzvowi6.Didlin.presentation.settings

import androidx.lifecycle.ViewModel
import com.Guzvowi6.Didlin.domain.model.GameSettings
import com.Guzvowi6.Didlin.domain.model.TimerMode
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository
import com.Guzvowi6.Didlin.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val stored = settings.load()
        _state.update {
            it.copy(
                timerMode = stored.timerMode,
                showTileValues = stored.showTileValues,
                highContrast = stored.highContrast
            )
        }
    }

    fun selectTimer(mode: TimerMode) {
        _state.update { it.copy(timerMode = mode) }
        persist()
    }

    fun toggleTileValues(value: Boolean) {
        _state.update { it.copy(showTileValues = value) }
        persist()
    }

    fun toggleContrast(value: Boolean) {
        _state.update { it.copy(highContrast = value) }
        persist()
    }

    fun askReset() {
        _state.update { it.copy(confirmReset = true) }
    }

    fun cancelReset() {
        _state.update { it.copy(confirmReset = false) }
    }

    fun confirmReset() {
        progress.clear()
        settings.save(GameSettings(TimerMode.STANDARD, showTileValues = true, highContrast = false))
        _state.update {
            it.copy(
                timerMode = TimerMode.STANDARD,
                showTileValues = true,
                highContrast = false,
                confirmReset = false,
                resetDone = true
            )
        }
    }

    private fun persist() {
        val current = _state.value
        settings.save(
            GameSettings(
                timerMode = current.timerMode,
                showTileValues = current.showTileValues,
                highContrast = current.highContrast
            )
        )
    }
}
