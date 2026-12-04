package com.everlog.android.common.kotlin.di

// A Firebase Test Lab or Play pre-launch run, which doesn't write data or show tips that block Robo scripts
interface TestLab {
    fun isRun(): Boolean
}
