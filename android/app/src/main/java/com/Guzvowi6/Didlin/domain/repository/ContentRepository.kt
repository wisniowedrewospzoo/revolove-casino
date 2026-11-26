package com.Guzvowi6.Didlin.domain.repository

import com.Guzvowi6.Didlin.domain.model.Mission
import com.Guzvowi6.Didlin.domain.model.Stage
import com.Guzvowi6.Didlin.domain.model.Stamp

interface ContentRepository {
    fun stages(): List<Stage>
    fun stamps(): List<Stamp>
    fun missions(): List<Mission>
    fun districtNameRes(districtId: Int): Int
}
