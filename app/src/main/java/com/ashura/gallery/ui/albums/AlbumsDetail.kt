package com.ashura.gallery.ui.albums

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.ashura.gallery.AshuraGalleryApp
import com.ashura.gallery.data.SortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumsDetail(app: AshuraGalleryApp, bucketId: Long, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val items = app.repository.pagedImages(SortOrder.NEWEST, bucketId).collectAsLazyPagingItems()
    Scaffold(topBar = {
        TopAppBar(title = { Text("Album") }, navigationIcon = { TextButton(onBack) { Text("Back") } })
    }) { pad ->
        LazyVerticalGrid(GridCells.Adaptive(110.dp), Modifier.fillMaxSize().padding(pad)) {
            items(items.itemCount) { i ->
                items[i]?.let { img ->
                    AsyncImage(img.uri, img.name, contentScale = ContentScale.Crop,
                        modifier = Modifier.aspectRatio(1f).padding(2.dp).clickable { onOpen(img.id) })
                }
            }
        }
    }
}
