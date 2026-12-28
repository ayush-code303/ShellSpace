package com.shellspace.desktop

import android.app.Application
import android.util.Log
import com.shellspace.desktop.core.terminal.TermuxHostPaths

class ShellSpaceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // nativeLibraryDir moves on every app update; fix host env before ANY host script runs.
        runCatching { TermuxHostPaths.refreshHostEnvIfStale(filesDir, this) }
            .onFailure { Log.w("ShellSpaceApp", "host env refresh failed", it) }
    }
}
