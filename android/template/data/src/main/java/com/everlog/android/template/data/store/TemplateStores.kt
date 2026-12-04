package com.everlog.android.template.data.store

import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.common.kotlin.di.appGraph
import com.everlog.android.common.kotlin.di.CommonGraph
import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.data.store.CollectionStore
import com.everlog.android.common.data.store.DocumentStore
import com.everlog.android.template.data.model.RoutineDto

// The routine stores, one of each until destroy(). Test Lab runs keep routines in memory, so robots don't create data.
object TemplateStores {

    // Set by the app at startup, until the app's graph builds the stores
    lateinit var session: UserSession

    private var routines: CollectionStore<RoutineDto>? = null
    private var routine: DocumentStore<RoutineDto>? = null

    @JvmStatic
    @Synchronized
    fun routinesStore(): CollectionStore<RoutineDto> =
        routines ?: (if (inMemory()) UserRoutinesInMemoryStore() else UserRoutinesStore(session)).also { routines = it }

    @JvmStatic
    @Synchronized
    fun routineStore(): DocumentStore<RoutineDto> =
        routine ?: (if (inMemory()) UserRoutineInMemoryStore() else UserRoutineStore(session)).also { routine = it }

    // The list it holds shows its exercises as they are now, e.g. once they've loaded late
    @Synchronized
    fun redecorate() {
        routines?.redecorate()
    }

    @JvmStatic
    @Synchronized
    fun destroy() {
        routines?.destroy()
        routines = null
        routine?.destroy()
        routine = null
    }

    private fun inMemory() = AppContext.appGraph<CommonGraph>().testLab.isRun()
}
