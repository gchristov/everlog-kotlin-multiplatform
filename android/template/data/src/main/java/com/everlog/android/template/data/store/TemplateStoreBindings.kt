package com.everlog.android.template.data.store

import com.everlog.android.common.data.store.DocumentStore
import com.everlog.android.template.data.model.RoutineDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

// The routine store the routine repository keeps Test Lab runs' routines in
@ContributesTo(AppScope::class)
@BindingContainer
object TemplateStoreBindings {
    @Provides
    fun routineStore(stores: TemplateStores): DocumentStore<RoutineDto> = stores.routineStore()
}
