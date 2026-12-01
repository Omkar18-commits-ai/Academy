package com.academy.manager

import android.app.Application
import com.academy.manager.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers

class AcademyApplication : Application() {

    /** Lives as long as the process — used only to launch the one-time demo-data seeding
     *  coroutine from Room's onCreate callback, which cannot itself suspend. */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this, applicationScope)
    }
}
