package com.ashura.gallery.ui.about

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(title = { Text("About") }, navigationIcon = { TextButton(onBack) { Text("Back") } })
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(24.dp)) {
            Text("Ashura Gallery", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text("Version 1.0.0", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            Text("A fast, private, offline photo gallery. All photos stay on your device. No account, no upload, no tracking.")
            Spacer(Modifier.height(24.dp))
            Text("Credits", style = MaterialTheme.typography.titleMedium)
            Text("Built with Jetpack Compose, MediaStore, Room, and Coil.")
        }
    }
}
