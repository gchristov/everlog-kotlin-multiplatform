package com.everlog.android.template.data.store

import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.data.store.CollectionStore
import com.everlog.android.common.data.store.DocumentStore
import com.everlog.android.common.kotlin.di.TestLab
import com.everlog.android.template.data.model.RoutineDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

// The routine stores, one of each until destroy(). Test Lab runs keep routines in memory, so robots don't create data.
@SingleIn(AppScope::class)
@Inject
class TemplateStores(
    private val session: UserSession,
    private val testLab: TestLab,
    private val decorator: RoutineDecorator,
) {
    private var routines: CollectionStore<RoutineDto>? = null
    private var routine: DocumentStore<RoutineDto>? = null

    @Synchronized
    fun routinesStore(): CollectionStore<RoutineDto> = routines ?: (
        if (testLab.isRun()) UserRoutinesInMemoryStore(decorator) else UserRoutinesStore(session, decorator)
    ).also {
        routines = it
        // The list it holds shows its exercises as they are now, e.g. once they've loaded late
        decorator.onLateArrival { redecorate() }
    }

    @Synchronized
    fun routineStore(): DocumentStore<RoutineDto> =
        routine ?: (if (testLab.isRun()) UserRoutineInMemoryStore(decorator) else UserRoutineStore(session, decorator, testLab)).also { routine = it }

    @Synchronized
    fun destroy() {
        routines?.destroy()
        routines = null
        routine?.destroy()
        routine = null
    }

    @Synchronized
    private fun redecorate() {
        routines?.redecorate()
    }
}
