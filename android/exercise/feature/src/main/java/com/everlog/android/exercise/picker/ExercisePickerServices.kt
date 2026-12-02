package com.everlog.android.exercise.picker

import com.everlog.android.common.persistence.PreferencesManager
import com.everlog.android.exercise.data.model.picker.StoredFilterToken
import com.google.gson.Gson
import timber.log.Timber

// The picker's recent searches, kept on the device
internal interface ExercisePickerRecentSearches {
    fun load(): List<List<FilterToken>>

    fun save(searches: List<List<FilterToken>>)
}

internal class RealExercisePickerRecentSearches : PreferencesManager(), ExercisePickerRecentSearches {

    private enum class PreferenceKeys {
        EXERCISE_PICKER_RECENT_SEARCHES
    }

    override fun load(): List<List<FilterToken>> {
        val json = getPreference(PreferenceKeys.EXERCISE_PICKER_RECENT_SEARCHES.name, "")
        if (json.isNullOrEmpty()) return emptyList()
        return try {
            // Arrays rather than a TypeToken, whose generic type R8 can strip in release builds
            Gson().fromJson(json, Array<Array<StoredFilterToken>>::class.java).orEmpty().mapNotNull { search ->
                search.mapNotNull { stored ->
                    val key = FilterKey.entries.find { it.name == stored.key } ?: return@mapNotNull null
                    val values = stored.values.orEmpty().ifEmpty { return@mapNotNull null }
                    FilterToken(key = key, values = values, not = stored.not)
                }.ifEmpty { null }
            }
        } catch (e: Exception) {
            Timber.tag(TAG).w(e, "Couldn't read the recent searches")
            emptyList()
        }
    }

    override fun save(searches: List<List<FilterToken>>) {
        val stored = searches.map { search -> search.map { StoredFilterToken(it.key.name, it.values, it.not) } }
        savePreference(Gson().toJson(stored), PreferenceKeys.EXERCISE_PICKER_RECENT_SEARCHES.name)
    }

    private companion object {
        const val TAG = "ExercisePickerRecent"
    }
}
