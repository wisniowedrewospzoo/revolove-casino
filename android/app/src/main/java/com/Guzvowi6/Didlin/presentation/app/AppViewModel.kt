package com.Guzvowi6.Didlin.presentation.app

import androidx.lifecycle.ViewModel
import com.Guzvowi6.Didlin.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val stack = ArrayDeque<Screen>()
    private val current = MutableStateFlow<Screen>(Screen.Splash)

    val screen: StateFlow<Screen> = current.asStateFlow()

    fun navigate(target: Screen) {
        val present = current.value
        if (present !is Screen.Splash) stack.addLast(present)
        current.value = target
    }

    fun replace(target: Screen) {
        current.value = target
    }

    fun openMenu() {
        stack.clear()
        current.value = Screen.Menu
    }

    fun back() {
        val previous = stack.removeLastOrNull()
        current.value = previous ?: Screen.Menu
    }
}
