package com.ashura.gallery.ui.viewer

import android.app.Activity
import android.content.IntentSender
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ashura.gallery.data.EditState
import com.ashura.gallery.data.MediaImage
import com.ashura.gallery.data.PhotoFilter
import com.ashura.gallery.data.deleteDirect
import com.ashura.gallery.data.deleteRequestIntentSender
import com.ashura.gallery.data.exportEdited
import com.ashura.gallery.data.shareImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewerScreen(vm: ViewerViewModel, startId: Long, onBack: () -> Unit) {
    val images by vm.images.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    if (images.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val startIndex = images.indexOfFirst { it.id == startId }.coerceAtLeast(0)
    val pager = rememberPagerState(initialPage = startIndex) { images.size }
    var slideshow by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }

    val deleteLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { r -> if (r.resultCode == Activity.RESULT_OK) onBack() }

    fun doDelete() {
        val img = images.getOrNull(pager.currentPage) ?: return
        if (Build.VERSION.SDK_INT >= 30) {
            val sender: IntentSender = ctx.deleteRequestIntentSender(listOf(img.uri))
            deleteLauncher.launch(IntentSenderRequest.Builder(sender).build())
        } else if (ctx.deleteDirect(listOf(img.uri))) onBack()
    }

    LaunchedEffect(slideshow, pager.currentPage) {
        if (slideshow) {
            delay(3000)
            if (pager.currentPage < images.size - 1) pager.animateScrollToPage(pager.currentPage + 1)
        }
    }

    val current = images[pager.currentPage.coerceIn(0, images.lastIndex)]

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { p -> ZoomableImage(images[p].uri.toString()) }
        TopAppBar(
            title = { Text(current.name, maxLines = 1) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Black.copy(alpha = 0.4f), titleContentColor = Color.White,
                navigationIconContentColor = Color.White, actionIconContentColor = Color.White
            ),
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.Close, null) } },
            actions = {
                IconButton(onClick = { showDetails = true }) {
                    Icon(Icons.Filled.Info, "Details", tint = Color.White)
                }
            }
        )

        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.4f)).padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton({ ctx.shareImage(current.uri) }) { Icon(Icons.Filled.Share, null, tint = Color.White) }
            IconButton({ editing = true }) { Icon(Icons.Filled.Edit, null, tint = Color.White) }
            IconButton({ showDetails = true }) { Icon(Icons.Filled.Info, null, tint = Color.White) }
            IconButton({ slideshow = !slideshow }) {
                Icon(if (slideshow) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, tint = Color.White)
            }
            IconButton(::doDelete) { Icon(Icons.Filled.Delete, null, tint = Color.White) }
        }
    }

    if (editing) {
        EditDialog(onDismiss = { editing = false }) { edit ->
            editing = false
            scope.launch {
                val res = ctx.exportEdited(current.uri, edit)
                if (res != null) Toast.makeText(ctx, "Saved edited copy!", Toast.LENGTH_SHORT).show()
                else Toast.makeText(ctx, "Failed to save", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showDetails) {
        DetailsDialog(current) { showDetails = false }
    }
}

@Composable
private fun DetailsDialog(img: MediaImage, onDismiss: () -> Unit) {
    val sizeKb = img.size / 1024.0
    val sizeText = if (sizeKb >= 1024) String.format("%.2f MB", sizeKb / 1024.0) else String.format("%.1f KB", sizeKb)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Name: ${img.name}")
                Text("Folder: ${img.bucketName}")
                Text("Resolution: ${img.width} x ${img.height}")
                Text("Size: $sizeText")
                Text("Type: ${img.mimeType}")
            }
        },
        confirmButton = { TextButton(onDismiss) { Text("Close") } }
    )
}

@Composable
private fun ZoomableImage(url: String) {
    var s by remember { mutableStateOf(1f) }
    var tx by remember { mutableStateOf(0f) }
    var ty by remember { mutableStateOf(0f) }
    AsyncImage(
        url, null, contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize()
            .graphicsLayer(scaleX = s, scaleY = s, translationX = tx, translationY = ty)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    s = (s * zoom).coerceIn(1f, 6f)
                    if (s > 1f) { tx += pan.x; ty += pan.y } else { tx = 0f; ty = 0f }
                }
            }
    )
}

@Composable
private fun EditDialog(onDismiss: () -> Unit, onSave: (EditState) -> Unit) {
    var edit by remember { mutableStateOf(EditState()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit & Filters") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Transform", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton({ edit = edit.copy(rotation = (edit.rotation + 90) % 360) }) { Text("Rotate") }
                    OutlinedButton({ edit = edit.copy(flipH = !edit.flipH) }) { Text("Flip H") }
                    OutlinedButton({ edit = edit.copy(flipV = !edit.flipV) }) { Text("Flip V") }
                }
                Text("Filters", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PhotoFilter.values().forEach { f ->
                        FilterChip(
                            selected = edit.filter == f,
                            onClick = { edit = edit.copy(filter = f) },
                            label = { Text(f.label) }
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton({ onSave(edit) }) { Text("Save copy") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}
