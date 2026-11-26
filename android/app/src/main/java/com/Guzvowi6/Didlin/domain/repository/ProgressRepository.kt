package com.Guzvowi6.Didlin.domain.repository

import com.Guzvowi6.Didlin.domain.model.PlayerProgress

interface ProgressRepository {
    fun load(): PlayerProgress
    fun save(progress: PlayerProgress)
    fun clear()
}
