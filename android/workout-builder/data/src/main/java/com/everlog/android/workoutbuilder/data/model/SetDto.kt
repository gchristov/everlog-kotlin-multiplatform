package com.everlog.android.workoutbuilder.data.model

import com.everlog.android.common.data.model.FirestoreDto
import com.google.firebase.firestore.Exclude
import java.io.Serializable
import java.util.*

data class SetDto (

        // Dates
        private var startedDate: Long? = null,
        private var completedDate: Long? = null,
        // Reps
        private var requiredReps: Int? = null,
        private var reps: Int? = null,
        // Weight
        // In kg, whatever the user's unit. A field, so Firestore and Gson map it by its name rather than through a getter
        @JvmField var weight: Float? = null,
        // Time
        private var requiredTimeSeconds: Int? = null,
        private var timeSeconds: Int? = null,

        // Aux

        var remainingTimeSeconds: Int? = null,
        // Deleted from one exercise in a superset or circuit's round during a workout, kept so the round's other
        // sets still line up with their exercises. Only the ongoing workout has these; finishing drops them.
        @get:Exclude @set:Exclude
        var removed: Boolean = false,
        // The values the Compose workout screen filled in from history, weight in kg, until they're changed or
        // the set done: they show as suggestions. Only the ongoing workout has them.
        @get:Exclude @set:Exclude
        var suggestedWeight: Float? = null,
        @get:Exclude @set:Exclude
        var suggestedReps: Int? = null,
        @get:Exclude @set:Exclude
        var suggestedTimeSeconds: Int? = null

) : Serializable, FirestoreDto {

    override fun documentId(): String {
        return UUID.randomUUID().toString()
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        // Dates
        map["startedDate"] = startedDate
        map["completedDate"] = completedDate
        // Reps
        map["requiredReps"] = requiredReps
        map["reps"] = reps
        // Weight
        map["weight"] = weight
        // Time
        map["requiredTimeSeconds"] = requiredTimeSeconds
        map["timeSeconds"] = timeSeconds
        return map
    }

    // Firestore finds the private fields through these getters, and the setters keep reps and time apart, so
    // they stay here until the set has a mapper. The rest is in SetChecks and SetChanges.

    // Reps

    fun getRequiredReps(): Int {
        return if (requiredReps != null) {
            requiredReps!!
        } else {
            0
        }
    }

    fun getReps(): Int {
        return if (reps != null) {
            reps!!
        } else {
            -1
        }
    }

    fun updateRequiredReps(value: Int?) {
        requiredReps = when {
            value == null -> value
            value <= 0 -> null
            else -> {
                // Reps and time are separate
                clearRequiredTime()
                value
            }
        }
    }

    fun updateReps(value: Int?) {
        reps = when {
            value == null -> value
            value <= 0 -> null
            else -> {
                // Reps and time are separate
                remainingTimeSeconds = null
                clearTime()
                clearRequiredTime()
                value
            }
        }
    }

    fun clearRequiredReps() {
        updateRequiredReps(null)
    }

    fun clearReps() {
        updateReps(null)
    }

    // Time

    fun getRequiredTimeSeconds(): Int {
        return if (requiredTimeSeconds != null) {
            requiredTimeSeconds!!
        } else {
            0
        }
    }

    fun getTimeSeconds(): Int {
        return if (timeSeconds != null) {
            timeSeconds!!
        } else {
            0
        }
    }

    fun updateRequiredTimeSeconds(value: Int?) {
        requiredTimeSeconds = when {
            value == null -> value
            value <= 0 -> null
            else -> {
                // Reps and time are separate
                clearRequiredReps()
                value
            }
        }
    }

    fun updateTimeSeconds(value: Int?) {
        timeSeconds = when {
            value == null -> value
            value <= 0 -> null
            else -> {
                // Reps and time are separate
                clearReps()
                clearRequiredReps()
                value
            }
        }
    }

    fun isRequiredTimeEntered(): Boolean {
        return requiredTimeSeconds != null
    }

    fun isTimeEntered(): Boolean {
        return timeSeconds != null
    }

    fun clearRequiredTime() {
        updateRequiredTimeSeconds(null)
    }

    fun clearTime() {
        updateTimeSeconds(null)
    }

    // Dates

    // Do NOT make this private, otherwise the Firebase model converter doesn't see it
    fun getStartedDate(): Long {
        return if (startedDate != null) {
            startedDate!!
        } else {
            0
        }
    }

    // Do NOT make this private, otherwise the Firebase model converter doesn't see it
    fun getCompletedDate(): Long {
        return if (completedDate != null) {
            completedDate!!
        } else {
            0
        }
    }

    fun updateStartedDate(value: Long?) {
        this.startedDate = value
    }

    fun updateCompletedDate(value: Long?) {
        this.completedDate = value
    }

    fun clearStartDate() {
        updateStartedDate(null)
    }

    fun clearCompletedDate() {
        updateCompletedDate(null)
    }

    // The stored values as they are, for the domain mapper: the getters above turn a missing value into 0 or -1.
    // Named without "get" so Firestore doesn't take them for properties.
    fun rawStartedDate(): Long? = startedDate

    fun rawCompletedDate(): Long? = completedDate

    fun rawRequiredReps(): Int? = requiredReps

    fun rawReps(): Int? = reps

    fun rawRequiredTimeSeconds(): Int? = requiredTimeSeconds

    fun rawTimeSeconds(): Int? = timeSeconds

}
