package com.ashura.gallery.ui.albums

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ashura.gallery.data.Album
import com.ashura.gallery.data.ImageRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumsScreen(repo: ImageRepository, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    var albums by remember { mutableStateOf<List<Album>>(emptyList()) }
    LaunchedEffect(Unit) { albums = repo.albums() }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Albums") }, navigationIcon = { TextButton(onBack) { Text("Back") } })
    }) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad)) {
            items(albums, key = { it.bucketId }) { a ->
                Row(Modifier.fillMaxWidth().clickable { onOpen(a.bucketId) }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(a.coverUri, a.name, contentScale = ContentScale.Crop,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(a.name, style = MaterialTheme.typography.titleMedium)
                        Text("${a.count} photos", style = MaterialTheme.typography.bodySmall)
                    }
                }
                HorizontalDivider()
            }
        }
    }
}
