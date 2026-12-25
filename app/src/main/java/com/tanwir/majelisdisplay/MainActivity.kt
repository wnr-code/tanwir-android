package com.tanwir.majelisdisplay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.tanwir.majelisdisplay.di.LocalAppContainer
import com.tanwir.majelisdisplay.ui.nav.MajelisNavHost
import com.tanwir.majelisdisplay.ui.theme.MajelisTheme
import com.tanwir.majelisdisplay.ui.nav.AppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MajelisDisplayApp
        setContent {
            CompositionLocalProvider(LocalAppContainer provides app.container) {
                AppRoot()
            }
        }
    }
}
