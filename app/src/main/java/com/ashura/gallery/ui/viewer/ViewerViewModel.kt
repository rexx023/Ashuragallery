package com.ashura.gallery.ui.viewer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashura.gallery.AshuraGalleryApp
import com.ashura.gallery.data.MediaImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ViewerViewModel(app: AshuraGalleryApp, state: SavedStateHandle) : ViewModel() {
    private val startId = state.get<Long>("id") ?: 0L
    private val bucketId = state.get<Long>("bucket")?.takeIf { it > 0 }
    private val _images = MutableStateFlow<List<MediaImage>>(emptyList())
    val images = _images.asStateFlow()

    init {
        viewModelScope.launch {
            _images.value = if (bucketId != null) app.repository.albumImages(bucketId)
                            else app.repository.byIds(listOf(startId))
        }
    }
}
