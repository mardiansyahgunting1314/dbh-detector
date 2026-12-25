package com.treemonitoring

import android.app.Application
import com.treemonitoring.data.TreeStore
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class TreeMonitoringApp : Application() {
    /** Outlives the screens, so a save is not cut off by leaving one. */
    val scope = MainScope()
    val store by lazy { TreeStore(this) }

    override fun onCreate() {
        super.onCreate()
        scope.launch { store.load() }
    }
}
