package com.everlog.android.common.remoteconfig

import com.google.gson.Gson
import timber.log.Timber

// Values set in the Firebase console, each feature reading its own keys
interface RemoteConfig {
    // The key's value, from the last fetch or the defaults; null when there's neither
    fun string(key: String): String?

    fun long(key: String): Long?

    // Fetches the console's values, which later reads see
    fun refresh()

    // Calls back once the last fetched values have loaded from disk, which a process takes a moment to do after it
    // starts. Only code that may run before the app's startup, such as an alarm, needs to wait.
    fun ready(onReady: () -> Unit)
}

inline fun <reified T> RemoteConfig.json(key: String): T? = RemoteConfigJson.parse(string(key), T::class.java)

object RemoteConfigJson {
    // A typo in the console (e.g. a string where a number is expected) gives null rather than a crash
    fun <T> parse(json: String?, type: Class<T>): T? {
        if (json.isNullOrEmpty()) return null
        return try {
            Gson().fromJson(json, type)
        } catch (e: Exception) {
            Timber.tag("RemoteConfig").e(e, "Invalid remote config: %s", json)
            null
        }
    }
}

// What only the app knows, which it binds
interface RemoteConfigSettings {
    // The app's defaults, used until the first fetch
    val defaultsResId: Int

    // Debug builds fetch every time rather than at most hourly
    val isDebugBuild: Boolean
}
