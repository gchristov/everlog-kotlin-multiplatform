package com.everlog.android.workout.log

import com.everlog.android.exercise.data.domain.Exercise
import com.everlog.android.exercise.data.domain.toExercise
import com.everlog.android.workout.data.prefill.PrefillSource
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.mvvm.CommonViewModel
import com.everlog.android.workout.WorkoutScreenNames
import com.everlog.android.exercise.data.model.library.LibraryExercise
import com.everlog.android.workout.data.OngoingWorkoutRepository
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.prefill.LoadPrefillSourcesUseCase
import com.everlog.android.workout.data.prefill.WorkoutSetPrefill
import com.everlog.android.workout.data.prefill.filledFromHistory
import com.everlog.android.workout.data.prefill.lastSets
import com.everlog.android.workout.data.prefill.withAddedRoundFilled
import com.everlog.android.workout.data.prefill.withSuggestionsRefilled
import com.everlog.android.workout.data.prefillRequiredMetrics
import com.everlog.android.workout.data.session.WorkoutDraft
import com.everlog.android.workout.data.session.toDraft
import com.everlog.android.workout.data.session.toWorkout
import com.everlog.android.workoutbuilder.data.SetMode
import com.everlog.android.workoutbuilder.data.SetRef
import com.everlog.android.workoutbuilder.data.ValueField
import com.everlog.android.workoutbuilder.data.WorkoutBlock
import com.everlog.android.workoutbuilder.data.WorkoutBuilderDefaults
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.addGroups
import com.everlog.android.workoutbuilder.data.addRound
import com.everlog.android.workoutbuilder.data.block
import com.everlog.android.workoutbuilder.data.completeSet
import com.everlog.android.workoutbuilder.data.deleteBlock
import com.everlog.android.workoutbuilder.data.deleteSet
import com.everlog.android.workoutbuilder.data.domain.ExerciseGroup
import com.everlog.android.workoutbuilder.data.moveBlock
import com.everlog.android.workoutbuilder.data.nextOpenAfter
import com.everlog.android.workoutbuilder.data.refs
import com.everlog.android.workoutbuilder.data.restore
import com.everlog.android.workoutbuilder.data.round
import com.everlog.android.workoutbuilder.data.set
import com.everlog.android.workoutbuilder.data.setMode
import com.everlog.android.workoutbuilder.data.setValue
import com.everlog.android.workoutbuilder.data.uncompleteSet
import com.everlog.android.workoutbuilder.data.withExercises
import com.everlog.android.workoutbuilder.data.withRestSeconds
import com.everlog.android.workoutbuilder.ui.exercisetable.CellFocus
import com.everlog.android.workoutbuilder.ui.exercisetable.parse
import com.everlog.android.workoutbuilder.ui.exercisetable.steppedValue
import com.everlog.android.workoutbuilder.ui.exercisetable.typedAfterBackspace
import com.everlog.android.workoutbuilder.ui.exercisetable.typedAfterKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import timber.log.Timber

/**
 * The ongoing workout as a table, typed into with a docked keypad. The workout is saved as the ongoing one after
 * every change, so it can be resumed, and finishing saves it to Firestore and checks it off the plan.
 *
 * @param workout The workout as launched or resumed (see [load]). The state holds its blocks; everything else
 * comes from here.
 * @param ids The ids [workout]'s blocks were given, so blocks added later don't clash
 * @param resumed Whether [workout] is a saved copy being resumed, whose sets were filled in from history already
 * @param tickMillis How often the workout's time moves on while the screen shows; null stops it, for tests
 */
internal class WorkoutLogViewModel(
    dispatcher: CoroutineDispatcher,
    private val workout: WorkoutDraft,
    private val resumed: Boolean,
    private val fromPlan: Boolean,
    private val repository: OngoingWorkoutRepository,
    private val settings: WorkoutLogSettings,
    private val analytics: Analytics,
    private val alerts: WorkoutLogAlerts,
    private val notification: WorkoutLogNotification,
    private val loadPrefillSources: LoadPrefillSourcesUseCase,
    private val prefill: WorkoutSetPrefill,
    private val ownExerciseUpdates: () -> Flow<List<LibraryExercise>>,
    private val clock: () -> Long = System::currentTimeMillis,
    private val ids: WorkoutBuilderIds = WorkoutBuilderIds(),
    private val tickMillis: Long? = TickMillis,
) : CommonViewModel<WorkoutLogState>(dispatcher, initialWorkoutLogState(workout, settings, clock())) {

    private var ticking: Job? = null
    private var showing = false

    // What the notification was last sent to show
    private var notified: Pair<SetRef?, Boolean>? = null

    // By exercise uuid, once the user's history has loaded
    private var sources: Map<String, PrefillSource> = emptyMap()

    init {
        save()
        // A resumed workout was filled in when it started, and the user may have cleared values since
        loadHistory(state.value.blocks, fill = !resumed)
        followOwnExercises()
        // The notification shows the set the screen has selected, which changes without the workout changing
        launchCoroutine {
            state.map(::shownTarget).distinctUntilChanged().collect { shown ->
                if (shown != notified) notifyWorkout()
            }
        }
    }

    // A setting such as the weight unit may have changed while the screen was away, and the notification shows it too
    fun onResume() {
        showing = true
        // Logged before the screen's other events, so they're credited to it
        analytics.screenViewed(WorkoutScreenNames.LOG)
        val suggestions = state.value.suggestions
        setState { withSettings(settings).copy(now = clock()) }
        if (state.value.suggestions != suggestions) refillSuggestions()
        notifyWorkout()
        keepTicking()
    }

    // The time stops while the screen's away, unless a countdown is running, so a rest still sounds with the phone locked
    fun onPause() {
        showing = false
        // Typing saves once the keypad moves on, which may not happen if the app is killed in the background
        if (state.value.typed != null) save()
    }

    /**
     * Moves the time on, and ends a countdown that has run out, with a sound. A timed set is left to be ticked.
     */
    fun tick() {
        setState { copy(now = clock()) }
        val timer = state.value.timer ?: return
        if (clock() < timer.endsAt) {
            when (timer) {
                is WorkoutTimer.Rest -> notification.showRest(remainingPercent(timer), state.value.timerRemainingSeconds())
                is WorkoutTimer.SetTimer -> notifyWorkout()
            }
            return
        }
        setState { stopped(timer) }
        alerts.timerRanOut()
        notifyWorkout()
    }

    private fun remainingPercent(timer: WorkoutTimer): Int =
        if (timer.totalSeconds <= 0) 0 else (state.value.timerRemainingSeconds() * 100 / timer.totalSeconds).coerceIn(0, 100)

    private fun keepTicking() {
        val tick = tickMillis ?: return
        if (ticking?.isActive == true) return
        ticking = launchCoroutine {
            while (isActive && (showing || state.value.timer != null)) {
                delay(tick)
                tick()
            }
        }
    }

    fun onCellTapped(cell: CellFocus) {
        val opening = state.value.focus == null
        finishTyping()
        leaveSetTimer(cell.ref)
        setState { focusOn(cell) }
        if (opening) analytics.log("workout_keypad_shown", "source" to KeypadShownFrom.Cell.id)
    }

    // Moving on to another set stops a timer left running on the last, so it can be started again rather than ticked
    private fun leaveSetTimer(ref: SetRef) {
        val timer = state.value.timer as? WorkoutTimer.SetTimer ?: return
        if (timer.ref == ref) return
        setState { copy(timer = null) }
        notifyWorkout()
        analytics.log("workout_timer_stopped_exercise")
    }

    fun onShowKeypad() {
        if (state.value.focus != null) return
        setState { (selected ?: current)?.let { focusOn(countCell(it)) } ?: this }
        if (state.value.focus != null) analytics.log("workout_keypad_shown", "source" to KeypadShownFrom.Button.id)
    }

    fun onHideKeypad() = hideKeypad(KeypadHiddenBy.Collapse)

    private fun hideKeypad(by: KeypadHiddenBy) {
        if (state.value.focus == null) return
        finishTyping()
        setState { focusOn(null) }
        analytics.log("workout_keypad_hidden", "source" to by.id)
    }

    fun onBack() {
        when {
            state.value.editing -> onEditDone()
            state.value.focus != null -> hideKeypad(KeypadHiddenBy.Back)
            else -> onClose()
        }
    }

    fun onDigit(digit: Char) = type(digit)

    fun onDecimal() = type('.')

    fun onBackspace() {
        val state = state.value
        val cell = state.focus ?: return
        val set = state.blocks.set(cell.ref) ?: return
        enter(cell, typedAfterBackspace(state.typed, set, cell.field, state.unit))
    }

    fun onStep(direction: Int) {
        finishTyping()
        val cell = state.value.focus ?: return
        step(cell, direction) { copy(typed = null, reveal = reveal + 1) }
    }

    // The keypad's ± and the notification's
    private fun step(cell: CellFocus, direction: Int, then: WorkoutLogState.() -> WorkoutLogState = { this }) {
        val state = state.value
        val set = state.blocks.set(cell.ref) ?: return
        val stepped = steppedValue(set, cell.field, state.unit, state.weightStep, direction)
        change { withValue(cell, stepped).then() }
        logValueChanged(cell.field, stepped)
    }

    // Typing reps or time carries on in the other
    fun onModeSelected(mode: SetMode) {
        finishTyping()
        val cell = state.value.focus ?: return
        change {
            val switched = copy(blocks = blocks.setMode(cell.ref, mode))
            if (cell.field == ValueField.Weight) switched else switched.focusOn(CellFocus(cell.ref, if (mode == SetMode.Time) ValueField.Time else ValueField.Reps))
        }
    }

    fun onMainKey() {
        finishTyping()
        val cell = state.value.focus ?: return
        when (state.value.mainKey) {
            KeypadMainKey.Next -> setState { focusOn(CellFocus(cell.ref, if (cell.field == ValueField.Weight) ValueField.Time else ValueField.Weight)) }
            KeypadMainKey.Done -> {
                if (state.value.isTiming(cell.ref)) endTimer(fromNotification = false)
                // On to the set to complete next, or closed once every set is done
                setState { focusOn(current?.let { countCell(it) }).let { it.copy(timedSets = it.timedSets - cell.ref) } }
            }
            KeypadMainKey.CompleteSet -> {
                complete(cell.ref)
                setState { focusOn(current?.let { countCell(it) }) }
            }
            KeypadMainKey.StartTimer -> onStartSetTimer(cell.ref)
            null -> Unit
        }
    }

    // The closed keypad's main action: a timed set's timer starts first, then the set completes
    fun onCompleteTarget() {
        finishTyping()
        val state = state.value
        val target = state.target ?: return
        if (state.targetStartsTimer) onStartSetTimer(target) else complete(target)
    }

    // Without a time there's nothing to count down, so the keypad opens on it instead
    fun onStartSetTimer(ref: SetRef) {
        finishTyping()
        startSetTimer(ref, fromNotification = false)
    }

    private fun startSetTimer(ref: SetRef, fromNotification: Boolean) {
        val set = state.value.blocks.set(ref) ?: return
        val seconds = set.timeSeconds ?: return setState { focusOn(CellFocus(ref, ValueField.Time)) }
        change {
            copy(
                // A done set run again stays done
                current = if (set.done) current else ref,
                timer = WorkoutTimer.SetTimer(ref, endsAt = clock() + seconds * 1000L, totalSeconds = seconds),
                now = clock(),
            ).select(ref)
        }
        // WorkoutService logs the notification's buttons itself
        if (!fromNotification) analytics.log("workout_timer_started_exercise")
        keepTicking()
    }

    /**
     * A rest's change carries on to every rest after it, a set timer's to the set's time.
     */
    fun onTimerStep(direction: Int) {
        val timer = state.value.timer ?: return
        val offset = direction * TimerStepSeconds
        val total = (timer.totalSeconds + offset).coerceAtLeast(0)
        when (timer) {
            // Taken down to nothing, it only ends this rest: the ones after keep theirs
            is WorkoutTimer.Rest -> change {
                copy(
                    timer = timer.copy(endsAt = timer.endsAt + offset * 1000L, totalSeconds = total),
                    blocks = if (total > 0) blocks.withRestSeconds(total) else blocks,
                )
            }
            is WorkoutTimer.SetTimer -> change {
                copy(
                    timer = timer.copy(endsAt = timer.endsAt + offset * 1000L, totalSeconds = total),
                    blocks = blocks.setValue(timer.ref, ValueField.Time, total.toFloat()),
                )
            }
        }
        // Taking the last seconds off ends it
        tick()
    }

    // Skip on a rest, Stop on a set timer: no sound, and the set is left to be ticked
    fun onTimerEnd() = endTimer(fromNotification = false)

    private fun endTimer(fromNotification: Boolean) {
        val timer = state.value.timer ?: return
        setState { stopped(timer) }
        notifyWorkout()
        if (fromNotification) return
        when (timer) {
            is WorkoutTimer.Rest -> analytics.log("workout_timer_stopped_rest")
            is WorkoutTimer.SetTimer -> analytics.log("workout_timer_stopped_exercise")
        }
    }

    fun onScreenStarted() {
        val state = state.value
        notified = shownTarget(state)
        notification.start(state.notificationState())
    }

    fun onScreenClosed() = notification.stop()

    // The notification's buttons, each with the set it showed

    // The main button, which does what the screen's does for the set
    fun onNotificationMainAction(shown: SetRef) {
        val ref = inWorkout(shown) ?: return
        finishTyping()
        if (state.value.startsTimer(ref)) startSetTimer(ref, fromNotification = true) else complete(ref, fromNotification = true)
    }

    fun onNotificationWeight(shown: SetRef, direction: Int) {
        inWorkout(shown)?.let { step(CellFocus(it, ValueField.Weight), direction) }
    }

    fun onNotificationReps(shown: SetRef, direction: Int) {
        inWorkout(shown)?.let { step(CellFocus(it, ValueField.Reps), direction) }
    }

    // While the set's timer runs, the keypad's ± change the timer instead
    fun onNotificationTime(shown: SetRef, direction: Int) {
        val ref = inWorkout(shown) ?: return
        if (state.value.isTiming(ref)) onTimerStep(direction) else step(CellFocus(ref, ValueField.Time), direction)
    }

    fun onNotificationStopTimer(shown: SetRef) {
        val ref = inWorkout(shown) ?: return
        if (state.value.isTiming(ref)) endTimer(fromNotification = true)
    }

    fun onNotificationRestStop() {
        if (state.value.timer is WorkoutTimer.Rest) endTimer(fromNotification = true)
    }

    // A set deleted since the notification showed it is gone
    private fun inWorkout(ref: SetRef): SetRef? = ref.takeIf { state.value.blocks.set(it) != null }

    private fun type(key: Char) {
        val state = state.value
        val cell = state.focus ?: return
        enter(cell, typedAfterKey(state.typed, cell.field, key) ?: return)
    }

    // Saving the whole workout on every key is slow on long workouts, so a typed value is saved by finishTyping. The
    // notification follows each key.
    private fun enter(cell: CellFocus, text: String) {
        setState { copy(deletion = null).withValue(cell, parse(cell.field, text)).copy(typed = text, reveal = reveal + 1) }
        notifyWorkout()
    }

    // Every event that moves the keypad on from the cell calls this first, so a typed value is saved and logged once.
    // It's logged as typed, in the user's unit, rather than converted back from kg.
    private fun finishTyping() {
        val state = state.value
        val cell = state.focus ?: return
        val typed = state.typed ?: return
        logValueChanged(cell.field, parse(cell.field, typed))
        setState { copy(typed = null) }
        save()
    }

    fun onTick(ref: SetRef) {
        finishTyping()
        leaveSetTimer(ref)
        setState { if (focus != null) focusOn(countCell(ref)) else select(ref) }
        val set = state.value.blocks.set(ref) ?: return
        if (set.done) {
            change { copy(blocks = blocks.uncompleteSet(ref), current = current ?: ref) }
            // A done set undone
            analytics.log(
                "set_edited",
                "set_type" to state.value.blocks.block(ref.blockId)?.setType?.name,
                "timed" to (set.mode == SetMode.Time),
            )
        } else {
            complete(ref)
        }
    }

    private fun complete(ref: SetRef, fromNotification: Boolean = false) {
        val before = state.value
        val set = before.blocks.set(ref) ?: return
        if (set.done) return
        val completion = before.blocks.completeSet(ref, before.current, clock())
        // A rest replaces any countdown running, and completing another set ends a running set timer
        val restSeconds = completion.blocks.block(ref.blockId)?.restSeconds ?: 0
        val rest = if (completion.startsRest && restSeconds > 0) {
            WorkoutTimer.Rest(endsAt = clock() + restSeconds * 1000L, totalSeconds = restSeconds)
        } else {
            null
        }
        change {
            copy(
                blocks = completion.blocks,
                current = completion.current,
                timer = rest ?: timer.takeUnless { it is WorkoutTimer.SetTimer },
                timedSets = timedSets - ref,
                now = clock(),
            ).followCurrent()
        }
        val type = completion.blocks.block(ref.blockId)?.setType
        analytics.log(
            "set_completed",
            "source" to completionSource(fromNotification),
            "set_type" to type?.name,
            "timed" to (set.mode == SetMode.Time),
        )
        val round = completion.blocks.round(ref.blockId, ref.roundId)
        val exercises = round?.sets?.count { !it.removed } ?: 0
        if (round?.done == true && exercises > 1) {
            analytics.log(
                "set_group_completed",
                "source" to completionSource(fromNotification),
                "set_type" to type?.name,
                "exercises" to exercises,
            )
        }
        if (rest != null) {
            analytics.log("workout_timer_started_rest")
            keepTicking()
        }
    }

    fun onAddSet(blockId: Long) {
        val block = state.value.blocks.block(blockId) ?: return
        if (block.rounds.size >= MaxSets) {
            setState { copy(message = WorkoutLogMessage.TooManySets(MaxSets)) }
            return
        }
        val blocks = state.value.blocks.addRound(blockId, ids).map { if (it.id == blockId) it.withAddedRoundFilled(sources, prefill) else it }
        // When every set was done, the new one is current
        change { copy(blocks = blocks, current = current ?: blocks.nextOpenAfter(null)).followCurrent() }
        analytics.log("set_added")
    }

    fun onDeleteSet(ref: SetRef) {
        finishTyping()
        val before = state.value
        val (blocks, deleted) = before.blocks.deleteSet(ref) ?: return
        change(keepUndo = true) { withSetsGone(blocks).copy(deletion = Deletion(deleted, before.current)) }
        analytics.log("set_deleted")
    }

    fun onUndoDelete() {
        val deletion = state.value.deletion ?: return
        change { copy(blocks = blocks.restore(deletion.sets), current = deletion.current ?: current) }
    }

    fun onUndoGone() = setState { copy(deletion = null) }

    fun onMessageShown() = setState { copy(message = null) }

    fun onDeleteExercise(blockId: Long) = setState { copy(dialog = WorkoutLogDialog.DeleteExercise(blockId)) }

    fun onDeleteExerciseConfirmed(blockId: Long) {
        finishTyping()
        change {
            val remaining = withSetsGone(blocks.deleteBlock(blockId))
            // No rest without exercises to rest between, nor anything left to edit
            val any = remaining.blocks.isNotEmpty()
            remaining.copy(timer = remaining.timer.takeIf { any }, editing = editing && any, dialog = null)
        }
    }

    fun onEditWorkout() {
        finishTyping()
        setState { focusOn(null).copy(editing = true) }
    }

    fun onEditDone() = setState { copy(editing = false) }

    fun onMoveExercise(from: Int, to: Int) = change { copy(blocks = blocks.moveBlock(from, to)) }

    fun onRestTimerSettings() = setState { copy(dialog = WorkoutLogDialog.RestTimer) }

    // A rest already running keeps its time
    // From the rest wheel, already on its steps and in range
    fun onRestPicked(seconds: Int) {
        if (seconds == state.value.restSeconds) return
        change { copy(blocks = blocks.withRestSeconds(seconds)) }
        analytics.log("set_rest_time_modified", "value" to seconds)
    }

    fun onExercisesPicked(groups: List<ExerciseGroup>) {
        if (groups.isEmpty()) return
        val before = state.value.blocks
        change {
            val blocks = blocks.addGroups(groups, ids)
            // In an empty workout, or with every set done, the first new set becomes current
            copy(blocks = blocks, current = current ?: blocks.nextOpenAfter(this.blocks.refs().lastOrNull())).followCurrent()
        }
        analytics.log("routine_exercise_group_added")
        // Only the new exercises, so values cleared in the others aren't filled in again
        loadHistory(state.value.blocks.filter { block -> before.none { it.id == block.id } }, fill = true)
    }

    /**
     * Loads each exercise's history, for its last time and for sets added later. With [fill], and when the muscle
     * goal fills sets in, it fills their empty values too.
     */
    private fun loadHistory(blocks: List<WorkoutBlock>, fill: Boolean) {
        val exercises = blocks.flatMap { block -> block.exercises.mapNotNull { it.exercise } }.distinctBy { it.uuid }
        if (exercises.isEmpty()) return
        val loading = exercises.mapNotNull { it.uuid }.toSet()
        setState { copy(historyLoading = historyLoading + loading) }
        launchCoroutine {
            try {
                fillFromHistory(blocks, exercises, fill)
            } finally {
                setState { copy(historyLoading = historyLoading - loading) }
            }
        }
    }

    private suspend fun fillFromHistory(blocks: List<WorkoutBlock>, exercises: List<Exercise>, fill: Boolean) {
        val started = clock()
        val loaded = loadPrefillSources(exercises)
        analytics.log(
            "workout_history_loaded",
            "exercises" to exercises.size,
            "duration_ms" to (clock() - started),
            "outcome" to if (loaded.isLeft()) "failed" else "loaded",
        )
        loaded.fold(
            // Without history (offline before it ever synced) the sets keep their values
            { Timber.tag(TAG).w("Couldn't load history to fill in from: %s", it.message) },
            { found ->
                sources = sources + found
                setState {
                    copy(
                        lastTime = lastTime + found.mapValues { (_, source) -> source.lastSets() },
                        oneRepMaxes = oneRepMaxes + found.mapValues { (_, source) -> source.orm },
                    )
                }
                if (fill && prefill.fillsSets()) {
                    val before = blocks.associateBy { it.id }
                    change {
                        copy(blocks = this.blocks.map { block -> before[block.id]?.let { block.filledFromHistory(it, sources, prefill) } ?: block })
                    }
                }
            },
        )
    }

    // Set suggestions changed while the screen was away, e.g. from the keypad note's Change
    private fun refillSuggestions() = change { copy(blocks = blocks.map { it.withSuggestionsRefilled(sources, prefill) }) }

    fun onSetSuggestionsTapped() {
        finishTyping()
        // Named after the old workout screen's muscle goal button
        analytics.log("workout_change_muscle_goal")
    }

    // Unticked sets are saved as they are, those with reps or a time as done, so it asks first
    fun onFinish() {
        finishTyping()
        if (state.value.unfinishedSets > 0) {
            setState { copy(dialog = WorkoutLogDialog.Finish) }
        } else {
            finish()
        }
    }

    fun onFinishConfirmed() = finish()

    private fun finish() {
        val finished = workout.copy(blocks = state.value.blocks).toWorkout(completedDate = clock())
        repository.clearOngoing()
        analytics.log("workout_completed")
        repository.saveFinished(finished, fromPlan)
        setState { copy(dialog = null, exit = WorkoutLogExit.Finished(finished)) }
    }

    // Close or Back. With sets done, the prompt offers Finish instead.
    fun onClose() {
        finishTyping()
        val blocks = state.value.blocks
        val refs = blocks.refs()
        val completed = refs.count { blocks.set(it)?.done == true }
        val untickedSaved = refs.count { ref ->
            blocks.set(ref)?.let { !it.done && (if (it.mode == SetMode.Time) it.timeSeconds != null else it.reps != null) } == true
        }
        setState { copy(dialog = WorkoutLogDialog.Discard(completed, untickedSaved)) }
        analytics.log("workout_discard_prompt_shown", "source" to DISCARD_SOURCE, "sets_completed" to completed)
    }

    fun onDiscardConfirmed() {
        repository.clearOngoing()
        analytics.log("workout_stopped")
        setState { copy(dialog = null, exit = WorkoutLogExit.Discarded) }
    }

    // Choosing Finish over Discard already confirms it, so unlike Finish this doesn't ask about unticked sets
    fun onDiscardFinish() {
        analytics.log("workout_discard_prompt_finished")
        finish()
    }

    fun onDialogDismissed() {
        if (state.value.dialog is WorkoutLogDialog.Discard) {
            analytics.log("workout_discard_prompt_cancelled", "source" to DISCARD_SOURCE)
        }
        setState { copy(dialog = null) }
    }

    // The user's own exercises follow the cache while the screen is open, so one renamed from its details shows straight
    // away, and a resumed workout shows the names they have now
    private fun followOwnExercises() {
        launchCoroutine {
            ownExerciseUpdates().collect { own ->
                val current = own.associate { it.uuid to it.toExercise() }
                if (state.value.blocks.withExercises(current) != state.value.blocks) {
                    change { copy(blocks = blocks.withExercises(current)) }
                }
            }
        }
    }

    // Undo puts the deleted block back as it was, so any other change ends it
    private fun change(keepUndo: Boolean = false, reducer: WorkoutLogState.() -> WorkoutLogState) {
        setState { (if (keepUndo) this else copy(deletion = null)).reducer() }
        save()
    }

    private fun save() {
        if (state.value.exit == null) {
            repository.saveOngoing(workout.copy(blocks = state.value.blocks))
            notifyWorkout()
        }
    }

    private fun notifyWorkout() {
        val state = state.value
        notified = shownTarget(state)
        notification.update(state.notificationState())
    }

    private fun shownTarget(state: WorkoutLogState) = state.target to state.targetStartsTimer

    // Weights in the user's unit
    private fun logValueChanged(field: ValueField, value: Float?) = when (field) {
        ValueField.Weight -> analytics.log("set_weight_modified", "value" to value)
        ValueField.Reps -> analytics.log("set_reps_modified", "value" to value?.toInt())
        ValueField.Time -> analytics.log("set_time_modified", "value" to value?.toInt())
    }

    private fun completionSource(fromNotification: Boolean) = if (fromNotification) "notification" else "screen"


    companion object {
        private const val TickMillis = 1000L
        private val TimerStepSeconds = WorkoutBuilderDefaults.TIME_STEP_SECONDS
        private val MaxSets = WorkoutBuilderDefaults.MAX_EXERCISE_SETS
        private const val TAG = "WorkoutLogViewModel"

        // Where the prompt to discard the workout showed, as Home's resume prompt logs "home"
        private const val DISCARD_SOURCE = "workout"

        /**
         * The launch intent only has the workout as it was when it started. When it's resumed, or Android rebuilds
         * the screen after the app was killed, the saved copy has everything done since.
         */
        fun load(launched: WorkoutDto, repository: OngoingWorkoutRepository, ids: WorkoutBuilderIds): LoadedWorkout {
            val saved = repository.savedCopyOf(launched.uuid!!, ids)
            if (saved != null) {
                return LoadedWorkout(saved, resumed = true)
            }
            launched.prefillRequiredMetrics()
            return LoadedWorkout(launched.toDraft(ids), resumed = false)
        }
    }
}

internal data class LoadedWorkout(val workout: WorkoutDraft, val resumed: Boolean)
