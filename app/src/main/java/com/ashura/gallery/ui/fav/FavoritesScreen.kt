package com.ashura.gallery.ui.fav

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ashura.gallery.AshuraGalleryApp
import com.ashura.gallery.data.MediaImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(app: AshuraGalleryApp, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    var items by remember { mutableStateOf<List<MediaImage>>(emptyList()) }
    LaunchedEffect(Unit) { app.repository.favoriteIds().collect { items = app.repository.byIds(it) } }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Favorites") }, navigationIcon = { TextButton(onBack) { Text("Back") } })
    }) { pad ->
        LazyVerticalGrid(GridCells.Adaptive(110.dp), Modifier.fillMaxSize().padding(pad)) {
            items(items.size) { i ->
                AsyncImage(items[i].uri, null, contentScale = ContentScale.Crop,
                    modifier = Modifier.aspectRatio(1f).padding(2.dp).clickable { onOpen(items[i].id) })
            }
        }
    }
}
