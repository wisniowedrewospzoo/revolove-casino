package com.Guzvowi6.Didlin.presentation.collection

import androidx.lifecycle.ViewModel
import com.Guzvowi6.Didlin.domain.repository.ContentRepository
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CollectionViewModel(
    private val progress: ProgressRepository,
    private val content: ContentRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CollectionUiState())
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val stored = progress.load()
        val views = content.stamps().map { stamp ->
            val unlocked = stored.stampsUnlocked.contains(stamp.id)
            StampView(
                id = stamp.id,
                titleRes = stamp.titleRes,
                conditionRes = stamp.conditionRes,
                unlocked = unlocked,
                progress = if (unlocked) stamp.target else (stored.stampProgress[stamp.id] ?: 0),
                target = stamp.target
            )
        }
        _state.update {
            it.copy(
                stamps = views,
                unlockedCount = views.count { view -> view.unlocked },
                total = views.size
            )
        }
    }

    fun select(id: Int) {
        _state.update { it.copy(selectedId = if (it.selectedId == id) 0 else id) }
    }
}
