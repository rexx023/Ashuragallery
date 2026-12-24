package com.ashura.gallery.ui.gallery

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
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
    val selected by vm.selectedIds.collectAsState()
    val activeFilter by vm.filter.collectAsState()
    val isSelectionMode = selected.isNotEmpty()
    var menu by remember { mutableStateOf(false) }

    Scaffold(topBar = {
        if (isSelectionMode) {
            TopAppBar(
                title = { Text("${selected.size} selected") },
                navigationIcon = {
                    IconButton(onClick = { vm.clearSelection() }) {
                        Icon(Icons.Filled.Close, "Clear")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        selected.forEach { id ->
                            if (!favs.contains(id)) vm.toggle(id, false)
                        }
                        vm.clearSelection()
                    }) {
                        Icon(Icons.Filled.Favorite, "Favorite Selected")
                    }
                }
            )
        } else {
            TopAppBar(title = { Text("Ashura Gallery") }, actions = {
                IconButton(onClick = onFavorites) { Icon(Icons.Filled.Favorite, "Favorites") }
                IconButton(onClick = onAlbums) { Icon(Icons.Filled.PhotoLibrary, "Folders") }
                IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "More") }
                DropdownMenu(menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("About") }, onClick = { menu = false; onAbout() })
                }
            })
        }
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeFilter == MediaFilter.ALL,
                    onClick = { vm.setFilter(MediaFilter.ALL) },
                    label = { Text("All") }
                )
                FilterChip(
                    selected = activeFilter == MediaFilter.PHOTOS,
                    onClick = { vm.setFilter(MediaFilter.PHOTOS) },
                    label = { Text("Photos") }
                )
                FilterChip(
                    selected = activeFilter == MediaFilter.VIDEOS,
                    onClick = { vm.setFilter(MediaFilter.VIDEOS) },
                    label = { Text("Videos") }
                )
                FilterChip(
                    selected = false,
                    onClick = onAlbums,
                    label = { Text("Folders") }
                )
            }

            if (items.itemCount == 0 && items.loadState.refresh is LoadState.NotLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No media found")
                }
            } else {
                LazyVerticalGrid(
                    GridCells.Adaptive(110.dp),
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    items(items.itemCount) { i ->
                        val img = items[i] ?: return@items
                        val isVideo = img.mimeType.startsWith("video/")
                        val showItem = when (activeFilter) {
                            MediaFilter.ALL -> true
                            MediaFilter.PHOTOS -> !isVideo
                            MediaFilter.VIDEOS -> isVideo
                        }
                        if (!showItem) return@items

                        val isSelected = selected.contains(img.id)
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .background(Color.DarkGray)
                                .then(
                                    if (isSelected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary)
                                    else Modifier
                                )
                                .combinedClickable(
                                    onClick = {
                                        if (isSelectionMode) vm.toggleSelection(img.id)
                                        else onOpen(img.id)
                                    },
                                    onLongClick = { vm.toggleSelection(img.id) }
                                )
                        ) {
                            AsyncImage(
                                img.uri, img.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (isSelected) {
                                Icon(
                                    Icons.Filled.CheckCircle, null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                                )
                            } else {
                                IconButton(
                                    { vm.toggle(img.id, favs.contains(img.id)) },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Icon(
                                        if (favs.contains(img.id)) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        null, tint = if (favs.contains(img.id)) FavTint else Color.White
                                    )
                                }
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
}
