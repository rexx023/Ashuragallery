package com.ashura.gallery

import android.app.Application
import com.ashura.gallery.data.db.AppDatabase
import com.ashura.gallery.data.ImageRepository

class AshuraGalleryApp : Application() {
    val database by lazy { AppDatabase.build(this) }
    val repository by lazy { ImageRepository(this, database.favoritesDao()) }
}
