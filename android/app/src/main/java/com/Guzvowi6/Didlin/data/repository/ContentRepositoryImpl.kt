package com.Guzvowi6.Didlin.data.repository

import com.Guzvowi6.Didlin.R
import com.Guzvowi6.Didlin.data.sample.SampleData
import com.Guzvowi6.Didlin.domain.model.Mission
import com.Guzvowi6.Didlin.domain.model.Stage
import com.Guzvowi6.Didlin.domain.model.Stamp
import com.Guzvowi6.Didlin.domain.repository.ContentRepository

class ContentRepositoryImpl : ContentRepository {

    override fun stages(): List<Stage> = SampleData.stages

    override fun stamps(): List<Stamp> = SampleData.stamps

    override fun missions(): List<Mission> = SampleData.missions

    override fun districtNameRes(districtId: Int): Int =
        SampleData.districtNames.getOrElse(districtId) { R.string.district_harbour }
}
