package com.everlog.android.home.screen

// Play's in-app updates, which Home checks for as it comes to the front
interface HomeAppUpdates {
    fun check()

    // Play's update flow finished with [resultCode]
    fun onFlowResult(resultCode: Int)

    // Installs the downloaded update, which restarts the app
    fun restart()

    fun release()
}
