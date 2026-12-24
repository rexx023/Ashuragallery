package com.ashura.gallery.ui.viewer

import android.app.Activity
import android.content.IntentSender
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
    if (images.isEmpty()) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }; return }

    val startIndex = images.indexOfFirst { it.id == startId }.coerceAtLeast(0)
    val pager = rememberPagerState(initialPage = startIndex) { images.size }
    var slideshow by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }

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
        if (slideshow) { delay(3000); if (pager.currentPage < images.size - 1) pager.animateScrollToPage(pager.currentPage + 1) }
    }

    val current = images[pager.currentPage.coerceIn(0, images.lastIndex)]

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { p -> ZoomableImage(images[p].uri.toString()) }
        TopAppBar(title = { Text(current.name, maxLines = 1) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Black.copy(alpha = 0.4f), titleContentColor = Color.White,
                navigationIconContentColor = Color.White, actionIconContentColor = Color.White),
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.Close, null) } })

        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.4f)).padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly) {
            IconButton({ ctx.shareImage(current.uri) }) { Icon(Icons.Filled.Share, null, tint = Color.White) }
            IconButton({ editing = true }) { Icon(Icons.Filled.Edit, null, tint = Color.White) }
            IconButton({ slideshow = !slideshow }) {
                Icon(if (slideshow) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, tint = Color.White)
            }
            IconButton(::doDelete) { Icon(Icons.Filled.Delete, null, tint = Color.White) }
        }
    }

    if (editing) {
        EditDialog(current.uri.toString(), { editing = false }) { edit ->
            editing = false
            scope.launch { ctx.exportEdited(current.uri, edit) }
        }
    }
}

@Composable
private fun ZoomableImage(url: String) {
    var s by remember { mutableStateOf(1f) }
    var tx by remember { mutableStateOf(0f) }
    var ty by remember { mutableStateOf(0f) }
    AsyncImage(url, null, contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize()
            .graphicsLayer(scaleX = s, scaleY = s, translationX = tx, translationY = ty)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    s = (s * zoom).coerceIn(1f, 6f)
                    if (s > 1f) { tx += pan.x; ty += pan.y } else { tx = 0f; ty = 0f }
                }
            })
}

@Composable
private fun EditDialog(preview: String, onDismiss: () -> Unit, onSave: (EditState) -> Unit) {
    var edit by remember { mutableStateOf(EditState()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Edit") },
        text = { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ edit = edit.copy(rotation = (edit.rotation + 90) % 360) }) { Text("Rotate") }
            OutlinedButton({ edit = edit.copy(flipH = !edit.flipH) }) { Text("Flip H") }
            OutlinedButton({ edit = edit.copy(flipV = !edit.flipV) }) { Text("Flip V") }
        } },
        confirmButton = { TextButton({ onSave(edit) }) { Text("Save copy") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } })
}
