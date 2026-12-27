package com.tanwir.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.tanwir.studio.di.LocalAppContainer
import com.tanwir.studio.ui.nav.MajelisNavHost
import com.tanwir.studio.ui.theme.MajelisTheme
import com.tanwir.studio.ui.nav.AppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TanwirStudioApp
        setContent {
            CompositionLocalProvider(LocalAppContainer provides app.container) {
                AppRoot()
            }
        }
    }
}
