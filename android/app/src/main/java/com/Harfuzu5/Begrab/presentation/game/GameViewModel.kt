package com.Harfuzu5.Begrab.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Harfuzu5.Begrab.core.config.GameConfig
import com.Harfuzu5.Begrab.data.sample.SampleData
import com.Harfuzu5.Begrab.domain.model.Lane
import com.Harfuzu5.Begrab.domain.model.RoundOutcome
import com.Harfuzu5.Begrab.domain.model.RoundResult
import com.Harfuzu5.Begrab.domain.repository.ProgressRepository
import com.Harfuzu5.Begrab.domain.repository.SettingsRepository
import com.Harfuzu5.Begrab.domain.usecase.GenerateLaneUseCase
import com.Harfuzu5.Begrab.domain.usecase.ResolveTurnUseCase
import com.Harfuzu5.Begrab.domain.usecase.ScoreLaneUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val generateLane: GenerateLaneUseCase,
    private val resolveTurn: ResolveTurnUseCase,
    private val scoreLane: ScoreLaneUseCase
) : ViewModel() {

    private val state = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = state.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = eventChannel.receiveAsFlow()

    private var lane: Lane? = null
    private var tilts = IntArray(0)
    private var turnStart = IntArray(0)
    private var attempt = 0
    private var resolveJob: Job? = null
    private var finished = false

    fun openLane(levelIndex: Int) {
        resolveJob?.cancel()
        finished = false
        attempt += 1
        val spec = SampleData.spec(levelIndex)
        val built = generateLane(spec, attempt)
        lane = built
        tilts = IntArray(built.stops) { built.rows[it].startTilt }
        turnStart = tilts.copyOf()
        val options = settings.load()
        val coach = if (options.coachHints && !options.tutorialSeen) 1 else 0
        state.value = GameUiState(
            ready = true,
            levelIndex = levelIndex,
            stops = built.stops,
            rows = rowStates(built, 0, emptyMap()),
            sunStep = 0,
            flockRow = -1,
            adjustmentsLeft = built.adjustments,
            adjustmentsUsed = 0,
            shaded = 0,
            streak = 0,
            heat = 0,
            par = built.par,
            resolving = false,
            canReset = false,
            coachStep = coach,
            shadePreview = options.shadePreview,
            shadeTexture = options.shadeTexture,
            paused = false
        )
    }

    fun tiltAwning(rowIndex: Int) {
        val built = lane ?: return
        val snapshot = state.value
        if (snapshot.resolving || snapshot.paused || finished) return
        if (rowIndex < snapshot.sunStep || rowIndex >= built.stops) return
        if (built.rows[rowIndex].rusted) return
        if (snapshot.adjustmentsLeft <= 0) return
        tilts[rowIndex] = resolveTurn.nextTilt(tilts[rowIndex])
        state.update {
            it.copy(
                rows = rowStates(built, it.sunStep, resolvedMap(it)),
                adjustmentsLeft = it.adjustmentsLeft - 1,
                adjustmentsUsed = it.adjustmentsUsed + 1,
                canReset = true,
                coachStep = if (it.coachStep == 1) 2 else it.coachStep
            )
        }
    }

    fun resetTilts() {
        val built = lane ?: return
        val snapshot = state.value
        if (snapshot.resolving || snapshot.paused || !snapshot.canReset || finished) return
        var refund = 0
        for (index in tilts.indices) {
            if (tilts[index] != turnStart[index]) refund += 1
        }
        tilts = turnStart.copyOf()
        state.update {
            it.copy(
                rows = rowStates(built, it.sunStep, resolvedMap(it)),
                adjustmentsLeft = it.adjustmentsLeft + refund,
                adjustmentsUsed = (it.adjustmentsUsed - refund).coerceAtLeast(0),
                canReset = false
            )
        }
    }

    fun advanceSun() {
        val built = lane ?: return
        val snapshot = state.value
        if (snapshot.resolving || snapshot.paused || finished || !snapshot.ready) return
        resolveJob = viewModelScope.launch {
            val step = snapshot.sunStep
            if (step >= built.stops) return@launch
            state.update { it.copy(resolving = true, flockRow = step) }
            delay(GameConfig.FLOCK_WALK_MS.toLong())
            val row = built.rows[step]
            val isShaded = resolveTurn.span(row.anchorCol, tilts[step], step).contains(row.stopCol)
            var refunded = false
            state.update { current ->
                var streak = current.streak
                var heat = current.heat
                var left = current.adjustmentsLeft
                var shadedCount = current.shaded
                if (isShaded) {
                    shadedCount += 1
                    streak += 1
                    if (streak >= GameConfig.STREAK_REFUND_AT) {
                        streak = 0
                        left += 1
                        refunded = true
                    }
                } else {
                    heat += 1
                    streak = 0
                }
                current.copy(
                    shaded = shadedCount,
                    streak = streak,
                    heat = heat,
                    adjustmentsLeft = left,
                    flashToken = current.flashToken + 1,
                    flashShaded = isShaded,
                    rows = markResolved(current.rows, step, isShaded)
                )
            }
            delay(GameConfig.FLASH_MS)
            val next = step + 1
            turnStart = tilts.copyOf()
            state.update {
                it.copy(
                    sunStep = next,
                    rows = rowStates(built, next, resolvedMap(it)),
                    canReset = false,
                    resolving = false,
                    coachStep = when (it.coachStep) {
                        0 -> 0
                        3 -> 0
                        else -> 3
                    }
                )
            }
            if (refunded) delay(60L)
            val reached = state.value
            when {
                reached.heat >= GameConfig.MAX_HEAT -> finishRound(RoundOutcome.OVERHEATED)
                next >= built.stops -> finishRound(RoundOutcome.HOME)
            }
        }
    }

    fun dismissCoach() {
        state.update { it.copy(coachStep = 0) }
    }

    fun setPaused(paused: Boolean) {
        state.update { it.copy(paused = paused) }
    }

    fun pauseRound() {
        resolveJob?.cancel()
        resolveJob = null
    }

    private suspend fun finishRound(outcome: RoundOutcome) {
        if (finished) return
        finished = true
        val snapshot = state.value
        val before = progress.load()
        val previousBest = before.lanes.getOrNull(snapshot.levelIndex)?.bestAdjustments ?: 0
        val cleared = outcome == RoundOutcome.HOME
        val stars = scoreLane(outcome, snapshot.heat, snapshot.adjustmentsUsed, snapshot.par)
        val after = progress.record(snapshot.levelIndex, stars, snapshot.adjustmentsUsed, cleared)
        settings.markTutorialSeen()
        val result = RoundResult(
            levelIndex = snapshot.levelIndex,
            outcome = outcome,
            shaded = snapshot.shaded,
            stops = snapshot.stops,
            adjustmentsUsed = snapshot.adjustmentsUsed,
            par = snapshot.par,
            stars = stars,
            newBest = cleared && (previousBest == 0 || snapshot.adjustmentsUsed < previousBest),
            nextLaneUnlocked = after.unlocked > before.unlocked
        )
        eventChannel.send(GameEvent.Finished(result))
    }

    private fun resolvedMap(current: GameUiState): Map<Int, Boolean> =
        current.rows.filter { it.resolved }.associate { it.index to it.shaded }

    private fun markResolved(
        rows: List<RowUiState>,
        index: Int,
        shaded: Boolean
    ): List<RowUiState> = rows.map {
        if (it.index == index) it.copy(resolved = true, shaded = shaded) else it
    }

    private fun rowStates(
        built: Lane,
        sunStep: Int,
        resolved: Map<Int, Boolean>
    ): List<RowUiState> = built.rows.map { row ->
        val shade = resolveTurn.span(row.anchorCol, tilts[row.index], sunStep)
        val preview = resolveTurn.span(row.anchorCol, tilts[row.index], sunStep + 1)
        RowUiState(
            index = row.index,
            stopCol = row.stopCol,
            anchorCol = row.anchorCol,
            tilt = tilts[row.index],
            rusted = row.rusted,
            shadeStart = shade.first,
            shadeEnd = shade.last,
            previewStart = preview.first,
            previewEnd = preview.last,
            resolved = resolved.containsKey(row.index),
            shaded = resolved[row.index] == true
        )
    }
}
