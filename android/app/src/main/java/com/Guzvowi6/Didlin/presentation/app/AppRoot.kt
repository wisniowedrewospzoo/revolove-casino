package com.Guzvowi6.Didlin.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Guzvowi6.Didlin.core.di.ServiceLocator
import com.Guzvowi6.Didlin.core.navigation.Screen
import com.Guzvowi6.Didlin.presentation.collection.CollectionPanel
import com.Guzvowi6.Didlin.presentation.game.GameScreen
import com.Guzvowi6.Didlin.presentation.gameover.GameOverScreen
import com.Guzvowi6.Didlin.presentation.levelmap.LevelMapPanel
import com.Guzvowi6.Didlin.presentation.menu.MenuScreen
import com.Guzvowi6.Didlin.presentation.missions.MissionsPanel
import com.Guzvowi6.Didlin.presentation.settings.SettingsPanel
import com.Guzvowi6.Didlin.presentation.splash.SplashScreen
import com.Guzvowi6.Didlin.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val app: AppViewModel = viewModel(factory = ServiceLocator.factory)
    val screen by app.screen.collectAsStateWithLifecycle()

    BackHandler(enabled = screen !is Screen.Splash && screen !is Screen.Menu) { app.back() }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            (fadeIn(tween(220)) + slideInHorizontally(tween(320)) { it / 8 }) togetherWith
                fadeOut(tween(180))
        },
        label = "rootScreen",
        modifier = Modifier.fillMaxSize()
    ) { target ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (target) {
                is Screen.Splash -> SplashScreen(onFinished = { app.openMenu() })
                is Screen.Menu -> MenuScreen(
                    onPlay = { stage -> app.navigate(Screen.Game(stage, 0)) },
                    onLevelMap = { app.navigate(Screen.LevelMap) },
                    onTutorial = { app.navigate(Screen.Tutorial) },
                    onCollection = { app.navigate(Screen.Collection) },
                    onMissions = { app.navigate(Screen.Missions) },
                    onSettings = { app.navigate(Screen.Settings) }
                )
                is Screen.Game -> GameScreen(
                    stage = target.stage,
                    attempt = target.attempt,
                    onMenu = { app.openMenu() },
                    onFinished = { result -> app.replace(Screen.GameOver(result)) }
                )
                is Screen.GameOver -> GameOverScreen(
                    result = target.result,
                    onPlayAgain = { stage, attempt -> app.replace(Screen.Game(stage, attempt)) },
                    onNextStage = { stage -> app.replace(Screen.Game(stage, 0)) },
                    onMenu = { app.openMenu() }
                )
                is Screen.LevelMap -> LevelMapPanel(
                    onMenu = { app.openMenu() },
                    onStage = { stage -> app.replace(Screen.Game(stage, 0)) }
                )
                is Screen.Tutorial -> TutorialPanel(onMenu = { app.openMenu() })
                is Screen.Collection -> CollectionPanel(onMenu = { app.openMenu() })
                is Screen.Missions -> MissionsPanel(onMenu = { app.openMenu() })
                is Screen.Settings -> SettingsPanel(onMenu = { app.openMenu() })
            }
        }
    }
}
