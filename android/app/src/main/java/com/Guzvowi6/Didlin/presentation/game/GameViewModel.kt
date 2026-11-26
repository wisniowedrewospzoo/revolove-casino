package com.Guzvowi6.Didlin.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.domain.model.Board
import com.Guzvowi6.Didlin.domain.model.RelayOutcome
import com.Guzvowi6.Didlin.domain.model.RelayResult
import com.Guzvowi6.Didlin.domain.model.RouteDraft
import com.Guzvowi6.Didlin.domain.model.Stage
import com.Guzvowi6.Didlin.domain.model.TileType
import com.Guzvowi6.Didlin.domain.model.seconds
import com.Guzvowi6.Didlin.domain.repository.ContentRepository
import com.Guzvowi6.Didlin.domain.repository.ProgressRepository
import com.Guzvowi6.Didlin.domain.repository.SettingsRepository
import com.Guzvowi6.Didlin.domain.usecase.EvaluateRewardsUseCase
import com.Guzvowi6.Didlin.domain.usecase.GenerateBoardUseCase
import com.Guzvowi6.Didlin.domain.usecase.RelayRecord
import com.Guzvowi6.Didlin.domain.usecase.ResolveRouteUseCase
import com.Guzvowi6.Didlin.domain.usecase.RouteOutcome
import com.Guzvowi6.Didlin.domain.usecase.StepVerdict
import com.Guzvowi6.Didlin.domain.usecase.ValidateStepUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val content: ContentRepository,
    private val generateBoard: GenerateBoardUseCase,
    private val validateStep: ValidateStepUseCase,
    private val resolveRoute: ResolveRouteUseCase,
    private val evaluateRewards: EvaluateRewardsUseCase,
    private val stage: Int,
    private val attempt: Int
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<RelayResult>(Channel.BUFFERED)
    val events: Flow<RelayResult> = _events.receiveAsFlow()

    private var ticker: Job? = null
    private var runner: Job? = null
    private var misroutes = 0
    private var finished = false

    init {
        deal()
    }

    private fun stageData(): Stage {
        val stages = content.stages()
        return stages.getOrElse(stage - 1) { stages.first() }
    }

    private fun deal() {
        val options = settings.load()
        val data = stageData()
        val board = generateBoard(data, attempt)
        val seconds = options.timerMode.seconds()
        _state.value = GameUiState(
            phase = GamePhase.DEALING,
            board = board,
            route = listOf(board.depot),
            stage = data.index,
            districtRes = data.nameRes,
            seed = board.seed,
            showValues = options.showTileValues,
            highContrast = options.highContrast,
            secondsLeft = seconds,
            totalSeconds = seconds,
            integrity = GameConfig.RELAY_INTEGRITY
        )
        viewModelScope.launch {
            delay(GameConfig.DEAL_ANIM_MS)
            _state.update { it.copy(phase = GamePhase.PLANNING) }
            startTimer()
        }
        viewModelScope.launch {
            delay(GameConfig.HINT_VISIBLE_MS)
            _state.update { it.copy(hintDimmed = true) }
        }
    }

    private fun startTimer() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            var elapsed = 0L
            while (isActive) {
                delay(GameConfig.TICK_MS)
                elapsed += GameConfig.TICK_MS
                if (elapsed < 1000L) continue
                elapsed -= 1000L
                val next = _state.value.secondsLeft - 1
                _state.update { it.copy(secondsLeft = if (next < 0) 0 else next) }
                if (next <= 0) {
                    expire()
                    return@launch
                }
            }
        }
    }

    private fun stopTimer() {
        ticker?.cancel()
        ticker = null
    }

    fun pause() {
        if (_state.value.phase == GamePhase.FINISHED) return
        stopTimer()
        _state.update { it.copy(paused = true) }
    }

    fun resume() {
        val current = _state.value
        if (current.phase == GamePhase.FINISHED || current.phase == GamePhase.RUNNING) return
        _state.update { it.copy(paused = false) }
        startTimer()
    }

    fun onTileTap(index: Int) {
        val current = _state.value
        val board = current.board ?: return
        if (!current.interactive) return
        val draft = RouteDraft(current.route)
        when (validateStep(board, draft, index)) {
            StepVerdict.EXTENDED -> applyRoute(board, draft.extend(index).steps)
            StepVerdict.UNDONE -> applyRoute(board, draft.undo().steps)
            StepVerdict.MISROUTE -> registerMisroute()
            StepVerdict.IGNORED -> Unit
        }
    }

    fun undoStep() {
        val current = _state.value
        val board = current.board ?: return
        if (!current.interactive || current.route.size <= 1) return
        applyRoute(board, RouteDraft(current.route).undo().steps)
    }

    fun resetRoute() {
        val current = _state.value
        val board = current.board ?: return
        if (!current.interactive) return
        applyRoute(board, listOf(board.depot))
    }

    private fun applyRoute(board: Board, steps: List<Int>) {
        val projection = resolveRoute.project(board, RouteDraft(steps))
        val last = steps.lastOrNull()
        val ready = last != null && board.tile(last).type == TileType.HUB
        _state.update {
            it.copy(
                route = steps,
                carried = projection.carried,
                projectedCredits = projection.credits,
                phase = if (ready) GamePhase.READY else GamePhase.PLANNING
            )
        }
    }

    private fun registerMisroute() {
        misroutes++
        val current = _state.value
        val integrity = current.integrity - 1
        val seconds = (current.secondsLeft - GameConfig.MISROUTE_TIME_PENALTY_S).coerceAtLeast(0)
        _state.update {
            it.copy(
                integrity = if (integrity < 0) 0 else integrity,
                secondsLeft = seconds,
                misrouteTick = it.misrouteTick + 1
            )
        }
        if (integrity <= 0) {
            collapse()
        } else if (seconds <= 0) {
            expire()
        }
    }

    private fun collapse() {
        if (finished) return
        finished = true
        stopTimer()
        _state.update { it.copy(phase = GamePhase.FINISHED, collapsing = true, paused = false) }
        viewModelScope.launch {
            delay(GameConfig.COLLAPSE_ANIM_MS)
            complete(RelayOutcome.COLLAPSED, null)
        }
    }

    private fun expire() {
        if (finished) return
        finished = true
        stopTimer()
        _state.update { it.copy(phase = GamePhase.FINISHED, collapsing = true, secondsLeft = 0) }
        viewModelScope.launch {
            delay(GameConfig.COLLAPSE_ANIM_MS)
            complete(RelayOutcome.EXPIRED, null)
        }
    }

    fun commit() {
        val current = _state.value
        val board = current.board ?: return
        if (current.phase != GamePhase.READY || finished) return
        stopTimer()
        val secondsLeft = current.secondsLeft
        val outcome = resolveRoute(board, RouteDraft(current.route), secondsLeft)
        _state.update {
            it.copy(phase = GamePhase.RUNNING, courierStep = 0, carried = 0, credits = 0, paused = false)
        }
        runner?.cancel()
        runner = viewModelScope.launch {
            outcome.steps.forEachIndexed { position, step ->
                delay(GameConfig.COURIER_STEP_MS)
                _state.update {
                    it.copy(courierStep = position, carried = step.carried, credits = step.credits)
                }
            }
            delay(GameConfig.COLLAPSE_ANIM_MS)
            finished = true
            val kind = if (outcome.delivered) RelayOutcome.DELIVERED else RelayOutcome.STALLED
            complete(kind, outcome)
        }
    }

    private fun complete(kind: RelayOutcome, outcome: RouteOutcome?) {
        val current = _state.value
        val data = stageData()
        val board = current.board
        val credits = outcome?.credits ?: 0
        val secondsLeft = if (kind == RelayOutcome.DELIVERED) current.secondsLeft else 0
        val record = RelayRecord(
            stage = data.index,
            districtId = data.districtId,
            outcome = kind,
            credits = credits,
            kiosksUsed = outcome?.kiosksUsed ?: 0,
            topRate = outcome?.topRate ?: 0f,
            tollsPassed = outcome?.tollsPassed ?: 0,
            surgeTokens = outcome?.surgeTokens ?: 0,
            tokensCollected = outcome?.tokensCollected ?: 0,
            secondsLeft = secondsLeft,
            misroutes = misroutes,
            stageHadTolls = board?.hasTolls() ?: false
        )
        val stored = progress.load()
        val evaluation = evaluateRewards(
            progress = stored,
            stage = data,
            record = record,
            stamps = content.stamps(),
            missions = content.missions()
        )
        progress.save(evaluation.progress)
        val result = RelayResult(
            stage = data.index,
            attempt = attempt,
            districtId = data.districtId,
            seed = current.seed,
            outcome = kind,
            credits = credits,
            tokensBanked = credits - (outcome?.overtime ?: 0),
            surgeBonus = outcome?.surgeTokens ?: 0,
            tollsPaid = outcome?.tollsPaid ?: 0,
            overtime = outcome?.overtime ?: 0,
            secondsLeft = secondsLeft,
            kiosksUsed = outcome?.kiosksUsed ?: 0,
            topRate = outcome?.topRate ?: 0f,
            tokensCollected = outcome?.tokensCollected ?: 0,
            tollsPassed = outcome?.tollsPassed ?: 0,
            misroutes = misroutes,
            stageHadTolls = record.stageHadTolls,
            stars = evaluation.stars,
            newBest = evaluation.newBest,
            nextStageUnlocked = evaluation.nextStageUnlocked,
            unlockedStamps = evaluation.unlockedStamps,
            advancedMissions = evaluation.advancedMissions
        )
        _state.update { it.copy(phase = GamePhase.FINISHED) }
        viewModelScope.launch { _events.send(result) }
    }

    override fun onCleared() {
        stopTimer()
        runner?.cancel()
        super.onCleared()
    }
}
