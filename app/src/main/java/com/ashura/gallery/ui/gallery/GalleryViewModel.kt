package com.ashura.gallery.ui.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashura.gallery.AshuraGalleryApp
import com.ashura.gallery.data.SortOrder
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MediaFilter { ALL, PHOTOS, VIDEOS }

class GalleryViewModel(private val app: AshuraGalleryApp) : ViewModel() {
    private val sort = MutableStateFlow(SortOrder.NEWEST)
    val filter = MutableStateFlow(MediaFilter.ALL)

    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds: StateFlow<Set<Long>> = _selectedIds.asStateFlow()

    val favorites: StateFlow<Set<Long>> = app.repository.favoriteIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val images = sort.flatMapLatest { app.repository.pagedImages(it) }

    fun setSort(s: SortOrder) { sort.value = s }
    fun setFilter(f: MediaFilter) { filter.value = f }

    fun toggle(id: Long, isFav: Boolean) = viewModelScope.launch {
        app.repository.toggleFavorite(id, isFav)
    }

    fun toggleSelection(id: Long) {
        _selectedIds.update { current ->
            if (current.contains(id)) current - id else current + id
        }
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
    }
}
