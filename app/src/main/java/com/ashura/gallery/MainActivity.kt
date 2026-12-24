package com.ashura.gallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ashura.gallery.ui.nav.AppNavHost
import com.ashura.gallery.ui.perm.PermissionGate
import com.ashura.gallery.ui.theme.AshuraGalleryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AshuraGalleryTheme { PermissionGate { AppNavHost() } } }
    }
}
