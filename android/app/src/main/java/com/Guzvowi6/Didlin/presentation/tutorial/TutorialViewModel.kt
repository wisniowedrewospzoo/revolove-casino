package com.Guzvowi6.Didlin.presentation.tutorial

import androidx.lifecycle.ViewModel
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TutorialViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    private val _step = MutableStateFlow(0)
    val step: StateFlow<Int> = _step.asStateFlow()

    fun next() {
        if (_step.value < LAST_STEP) _step.value = _step.value + 1
    }

    fun back() {
        if (_step.value > 0) _step.value = _step.value - 1
    }

    fun markSeen() {
        val stored = progress.load()
        if (!stored.tutorialSeen) progress.save(stored.copy(tutorialSeen = true))
    }

    companion object {
        const val LAST_STEP = 3
    }
}
