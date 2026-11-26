package com.Guzvowi6.Didlin.domain.repository

import com.Guzvowi6.Didlin.domain.model.GameSettings

interface SettingsRepository {
    fun load(): GameSettings
    fun save(settings: GameSettings)
}
