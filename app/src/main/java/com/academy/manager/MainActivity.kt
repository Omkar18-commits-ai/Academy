package com.academy.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.LocalSession
import com.academy.manager.ui.navigation.AcademyNavGraph
import com.academy.manager.ui.theme.AcademyManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before super.onCreate() / setContent, and before anything else
        // touches the window — this wires up the Android 12+ SplashScreen API using the
        // Theme.AcademyManager.Splash theme declared in AndroidManifest.xml.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as AcademyApplication).container

        setContent {
            val session by container.sessionManager.session.collectAsState(initial = null)

            AcademyManagerTheme {
                CompositionLocalProvider(
                    LocalAppContainer provides container,
                    LocalSession provides session
                ) {
                    AcademyNavGraph()
                }
            }
        }
    }
}
