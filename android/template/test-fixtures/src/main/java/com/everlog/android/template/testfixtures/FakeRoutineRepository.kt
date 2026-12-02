package com.everlog.android.template.testfixtures

import arrow.core.Either
import com.everlog.android.common.kotlin.Load
import com.everlog.android.template.data.Routine
import com.everlog.android.template.data.RoutineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class FakeRoutineRepository(
    var saveRoutines: Either<Throwable, Unit> = Either.Right(Unit),
    var routine: Flow<Load<Routine?>> = flowOf(Load.Ready(null)),
) : RoutineRepository {
    // What routines() gives, changed by the test as it goes
    val routines = MutableStateFlow<Load<List<Routine>>>(Load.Loading)

    // The routines of each save, in order
    val saved = mutableListOf<List<Routine>>()

    override fun routine(uuid: String): Flow<Load<Routine?>> = routine

    override fun routines(): Flow<Load<List<Routine>>> = routines

    override suspend fun saveRoutines(routines: List<Routine>): Either<Throwable, Unit> {
        saved += routines
        return saveRoutines
    }

    override suspend fun exerciseTemplateCounts(): Either<Throwable, Map<String, Int>> = Either.Right(emptyMap())
}
