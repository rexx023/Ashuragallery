package com.ashura.gallery.ui.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashura.gallery.AshuraGalleryApp
import com.ashura.gallery.data.SortOrder
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GalleryViewModel(private val app: AshuraGalleryApp) : ViewModel() {
    private val sort = MutableStateFlow(SortOrder.NEWEST)
    val favorites: StateFlow<Set<Long>> = app.repository.favoriteIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())
    val images = sort.flatMapLatest { app.repository.pagedImages(it) }
    fun setSort(s: SortOrder) { sort.value = s }
    fun toggle(id: Long, isFav: Boolean) = viewModelScope.launch {
        app.repository.toggleFavorite(id, isFav)
    }
}
