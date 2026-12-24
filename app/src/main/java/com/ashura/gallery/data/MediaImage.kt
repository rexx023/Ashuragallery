package com.ashura.gallery.data

import android.net.Uri

data class MediaImage(
    val id: Long, val uri: Uri, val name: String, val dateAdded: Long,
    val size: Long, val width: Int, val height: Int,
    val bucketId: Long, val bucketName: String, val mimeType: String
)

enum class SortOrder { NEWEST, OLDEST, LARGEST, NAME }

data class Album(val bucketId: Long, val name: String, val count: Int, val coverUri: Uri)
