package com.Guzvowi6.Didlin.data.repository

import com.Guzvowi6.Didlin.data.local.PreferencesStorage
import com.Guzvowi6.Didlin.domain.model.GameSettings
import com.Guzvowi6.Didlin.domain.model.TimerMode
import com.Guzvowi6.Didlin.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val storage: PreferencesStorage
) : SettingsRepository {

    override fun load(): GameSettings = GameSettings(
        timerMode = modeOf(storage.readString(KEY_TIMER, TimerMode.STANDARD.name)),
        showTileValues = storage.readBoolean(KEY_VALUES, true),
        highContrast = storage.readBoolean(KEY_CONTRAST, false)
    )

    override fun save(settings: GameSettings) {
        storage.writeString(KEY_TIMER, settings.timerMode.name)
        storage.writeBoolean(KEY_VALUES, settings.showTileValues)
        storage.writeBoolean(KEY_CONTRAST, settings.highContrast)
    }

    private fun modeOf(raw: String): TimerMode =
        TimerMode.entries.firstOrNull { it.name == raw } ?: TimerMode.STANDARD

    private companion object {
        const val KEY_TIMER = "timer_mode"
        const val KEY_VALUES = "show_tile_values"
        const val KEY_CONTRAST = "high_contrast_markers"
    }
}
