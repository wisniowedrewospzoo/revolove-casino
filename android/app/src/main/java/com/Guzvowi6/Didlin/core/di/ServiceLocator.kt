package com.Guzvowi6.Didlin.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.Guzvowi6.Didlin.data.local.PreferencesStorage
import com.Guzvowi6.Didlin.data.repository.ContentRepositoryImpl
import com.Guzvowi6.Didlin.data.repository.ProgressRepositoryImpl
import com.Guzvowi6.Didlin.data.repository.SettingsRepositoryImpl
import com.Guzvowi6.Didlin.domain.repository.ContentRepository
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository
import com.Guzvowi6.Didlin.domain.repository.SettingsRepository
import com.Guzvowi6.Didlin.domain.usecase.EvaluateRewardsUseCase
import com.Guzvowi6.Didlin.domain.usecase.GenerateBoardUseCase
import com.Guzvowi6.Didlin.domain.usecase.ResolveRouteUseCase
import com.Guzvowi6.Didlin.domain.usecase.ValidateStepUseCase

object ServiceLocator {

    private var graph: Graph? = null

    fun init(context: Context) {
        if (graph != null) return
        val storage = PreferencesStorage(context.applicationContext)
        graph = Graph(
            progress = ProgressRepositoryImpl(storage),
            settings = SettingsRepositoryImpl(storage),
            content = ContentRepositoryImpl(),
            generateBoard = GenerateBoardUseCase(),
            validateStep = ValidateStepUseCase(),
            resolveRoute = ResolveRouteUseCase(),
            evaluateRewards = EvaluateRewardsUseCase()
        )
    }

    val factory: ViewModelProvider.Factory
        get() = factoryFor(1, 0)

    fun factoryFor(stage: Int, attempt: Int): ViewModelProvider.Factory {
        val current = graph ?: error(NOT_READY)
        return AppViewModelFactory(
            progress = current.progress,
            settings = current.settings,
            content = current.content,
            generateBoard = current.generateBoard,
            validateStep = current.validateStep,
            resolveRoute = current.resolveRoute,
            evaluateRewards = current.evaluateRewards,
            stage = stage,
            attempt = attempt
        )
    }

    private class Graph(
        val progress: ProgressRepository,
        val settings: SettingsRepository,
        val content: ContentRepository,
        val generateBoard: GenerateBoardUseCase,
        val validateStep: ValidateStepUseCase,
        val resolveRoute: ResolveRouteUseCase,
        val evaluateRewards: EvaluateRewardsUseCase
    )

    private const val NOT_READY = "ServiceLocator.init was not called"
}
