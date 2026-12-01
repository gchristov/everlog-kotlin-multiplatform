package com.everlog.android.template.editor

import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.template.data.session.templateRestSeconds
import com.everlog.android.template.data.session.toTemplateBlocks
import com.everlog.android.template.data.session.withTemplateBlocks
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.SetMode
import com.everlog.android.workoutbuilder.data.SetRef
import com.everlog.android.workoutbuilder.data.ValueField
import com.everlog.android.workoutbuilder.data.WorkoutBlock
import com.everlog.android.workoutbuilder.data.block
import com.everlog.android.workoutbuilder.data.refs
import com.everlog.android.workoutbuilder.data.set
import com.everlog.android.workoutbuilder.ui.exercisetable.CellFocus
import com.everlog.android.workoutbuilder.ui.exercisetable.countField

internal fun TemplateEditorState.opened(routine: RoutineDto, ids: WorkoutBuilderIds, defaultName: String): TemplateEditorState {
    val opened = copy(
        load = TemplateLoad.Ready,
        routine = routine,
        name = routine.name?.takeIf { it.isNotBlank() } ?: defaultName,
        restSeconds = routine.templateRestSeconds(),
        blocks = routine.toTemplateBlocks(ids),
    )
    return opened.copy(opened = opened.content())
}

// The template as saving would write it
internal fun TemplateEditorState.edited(): RoutineDto? =
    routine?.withTemplateBlocks(blocks, restSeconds)?.also { it.name = name }

internal fun TemplateEditorState.content(): TemplateContent? = edited()?.let { routine ->
    TemplateContent(
        name = routine.name.orEmpty(),
        restSeconds = restSeconds,
        groups = routine.exerciseGroups.map { group ->
            @Suppress("UNCHECKED_CAST")
            val exercises = group.asMap()["exercises"] as List<Map<String, Any?>>
            group.asMap() + ("exercises" to exercises.map { it - "exercise" })
        },
    )
}

// Whether the template differs from how it opened. Undoing an edit by hand (deleting a set just added, typing the
// old value back) leaves it unchanged.
internal fun TemplateEditorState.hasChanges(): Boolean = opened != null && content() != opened

// Closing the keypad (a null cell) keeps the selection, so the keyboard button opens on it again
internal fun TemplateEditorState.focusOn(cell: CellFocus?) = copy(focus = cell, typed = null, selected = cell?.ref ?: selected)

internal fun TemplateEditorState.countCell(ref: SetRef): CellFocus? = blocks.set(ref)?.let { CellFocus(ref, countField(it)) }

// The set after the focused one, in the table's order
internal fun TemplateEditorState.nextSet(): SetRef? {
    val refs = blocks.refs()
    val at = refs.indexOf(focus?.ref ?: return null)
    return refs.getOrNull(at + 1)
}

internal fun TemplateEditorState.mainKey(): TemplateMainKey? = when {
    focus == null -> null
    nextSet() != null -> TemplateMainKey.NextSet
    else -> TemplateMainKey.Done
}

/**
 * The focused time, when it differs from another set of the same exercise, so the keypad can offer it for every set.
 */
internal fun TemplateEditorState.timeForAllSets(): Int? {
    val cell = focus?.takeIf { it.field == ValueField.Time } ?: return null
    val seconds = blocks.set(cell.ref)?.timeSeconds ?: return null
    val block = blocks.block(cell.ref.blockId) ?: return null
    val others = block.exerciseSets(cell.ref.index)
    return seconds.takeIf { others.size > 1 && others.any { it.mode != SetMode.Time || it.timeSeconds != seconds } }
}

private fun WorkoutBlock.exerciseSets(index: Int) = rounds.map { it.sets[index] }.filterNot { it.removed }

// After sets or exercises go: a cell or selection that went with them goes too
internal fun TemplateEditorState.withoutGoneSets() = copy(
    focus = focus?.takeIf { blocks.set(it.ref)?.removed == false },
    selected = selected?.takeIf { blocks.set(it)?.removed == false },
    typed = typed?.takeIf { focus?.let { blocks.set(it.ref)?.removed == false } == true },
)

// Whether the delete that can be undone took a whole exercise: deleting an exercise's last set deletes it, or takes it
// out of its superset
internal fun TemplateEditorState.deletionRemovedExercise(): Boolean {
    val deleted = deletion ?: return false
    val now = blocks.firstOrNull { it.id == deleted.block.id }?.exercises?.size ?: 0
    return now < deleted.block.exercises.size
}
