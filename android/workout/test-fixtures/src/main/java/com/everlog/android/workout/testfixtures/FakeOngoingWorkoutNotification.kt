package com.everlog.android.workout.testfixtures

import com.everlog.android.workout.data.notification.OngoingWorkoutNotification

class FakeOngoingWorkoutNotification : OngoingWorkoutNotification {
    var stops = 0

    override fun stop() {
        stops++
    }
}
