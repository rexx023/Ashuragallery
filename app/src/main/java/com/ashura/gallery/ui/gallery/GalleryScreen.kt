package com.ashura.gallery.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.ashura.gallery.ui.theme.FavTint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    vm: GalleryViewModel,
    onOpen: (Long) -> Unit,
    onAlbums: () -> Unit,
    onFavorites: () -> Unit,
    onAbout: () -> Unit
) {
    val items = vm.images.collectAsLazyPagingItems()
    val favs by vm.favorites.collectAsState()
    var menu by remember { mutableStateOf(false) }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Gallery") }, actions = {
            IconButton(onClick = onFavorites) { Icon(Icons.Filled.Favorite, "Favorites") }
            IconButton(onClick = onAlbums) { Icon(Icons.Filled.PhotoLibrary, "Albums") }
            IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "More") }
            DropdownMenu(menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("About") }, onClick = { menu = false; onAbout() })
            }
        })
    }) { pad ->
        if (items.itemCount == 0 && items.loadState.refresh is LoadState.NotLoading) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) { Text("No photos found") }
        } else {
            LazyVerticalGrid(GridCells.Adaptive(110.dp),
                Modifier.fillMaxSize().padding(pad),
                contentPadding = PaddingValues(4.dp)) {
                items(items.itemCount) { i ->
                    val img = items[i] ?: return@items
                    Box {
                        AsyncImage(img.uri, img.name, contentScale = ContentScale.Crop,
                            modifier = Modifier.aspectRatio(1f).padding(2.dp).background(Color.DarkGray)
                                .clickable { onOpen(img.id) })
                        IconButton({ vm.toggle(img.id, favs.contains(img.id)) },
                            modifier = Modifier.align(Alignment.TopEnd)) {
                            Icon(if (favs.contains(img.id)) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                null, tint = if (favs.contains(img.id)) FavTint else Color.White)
                        }
                    }
                }
                if (items.loadState.append is LoadState.Loading) {
                    item { Box(Modifier.fillMaxWidth().padding(16.dp)) { CircularProgressIndicator() } }
                }
            }
        }
    }
}
