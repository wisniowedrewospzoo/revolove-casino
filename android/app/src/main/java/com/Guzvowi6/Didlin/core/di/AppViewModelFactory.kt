package com.Guzvowi6.Didlin.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.Guzvowi6.Didlin.domain.repository.ContentRepository
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository
import com.Guzvowi6.Didlin.domain.repository.SettingsRepository
import com.Guzvowi6.Didlin.domain.usecase.EvaluateRewardsUseCase
import com.Guzvowi6.Didlin.domain.usecase.GenerateBoardUseCase
import com.Guzvowi6.Didlin.domain.usecase.ResolveRouteUseCase
import com.Guzvowi6.Didlin.domain.usecase.ValidateStepUseCase
import com.Guzvowi6.Didlin.presentation.app.AppViewModel
import com.Guzvowi6.Didlin.presentation.collection.CollectionViewModel
import com.Guzvowi6.Didlin.presentation.game.GameViewModel
import com.Guzvowi6.Didlin.presentation.gameover.GameOverViewModel
import com.Guzvowi6.Didlin.presentation.levelmap.LevelMapViewModel
import com.Guzvowi6.Didlin.presentation.menu.MenuViewModel
import com.Guzvowi6.Didlin.presentation.missions.MissionsViewModel
import com.Guzvowi6.Didlin.presentation.settings.SettingsViewModel
import com.Guzvowi6.Didlin.presentation.splash.SplashViewModel
import com.Guzvowi6.Didlin.presentation.tutorial.TutorialViewModel

class AppViewModelFactory(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val content: ContentRepository,
    private val generateBoard: GenerateBoardUseCase,
    private val validateStep: ValidateStepUseCase,
    private val resolveRoute: ResolveRouteUseCase,
    private val evaluateRewards: EvaluateRewardsUseCase,
    private val stage: Int,
    private val attempt: Int
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(progress, settings, content, evaluateRewards)
            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    progress = progress,
                    settings = settings,
                    content = content,
                    generateBoard = generateBoard,
                    validateStep = validateStep,
                    resolveRoute = resolveRoute,
                    evaluateRewards = evaluateRewards,
                    stage = stage,
                    attempt = attempt
                )
            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(progress, content)
            modelClass.isAssignableFrom(LevelMapViewModel::class.java) ->
                LevelMapViewModel(progress, content)
            modelClass.isAssignableFrom(TutorialViewModel::class.java) ->
                TutorialViewModel(progress)
            modelClass.isAssignableFrom(CollectionViewModel::class.java) ->
                CollectionViewModel(progress, content)
            modelClass.isAssignableFrom(MissionsViewModel::class.java) ->
                MissionsViewModel(progress, content, evaluateRewards)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(progress, settings)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
