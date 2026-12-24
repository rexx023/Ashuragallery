package com.ashura.gallery.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ImagePagingSource(
    private val context: Context,
    private val sort: SortOrder,
    private val bucketId: Long?
) : PagingSource<Int, MediaImage>() {

    override fun getRefreshKey(state: PagingState<Int, MediaImage>) =
        state.anchorPosition?.let { maxOf(0, it - state.config.initialLoadSize / 2) }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MediaImage> =
        withContext(Dispatchers.IO) {
            try {
                val offset = params.key ?: 0
                val limit = params.loadSize
                val order = when (sort) {
                    SortOrder.NEWEST -> "${MediaStore.Images.Media.DATE_ADDED} DESC"
                    SortOrder.OLDEST -> "${MediaStore.Images.Media.DATE_ADDED} ASC"
                    SortOrder.LARGEST -> "${MediaStore.Images.Media.SIZE} DESC"
                    SortOrder.NAME -> "${MediaStore.Images.Media.DISPLAY_NAME} ASC"
                }
                val selection = bucketId?.let { "${MediaStore.Images.Media.BUCKET_ID} = ?" }
                val args = bucketId?.let { arrayOf(it.toString()) }
                val proj = arrayOf(
                    MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.DATE_ADDED, MediaStore.Images.Media.SIZE,
                    MediaStore.Images.Media.WIDTH, MediaStore.Images.Media.HEIGHT,
                    MediaStore.Images.Media.BUCKET_ID, MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                    MediaStore.Images.Media.MIME_TYPE
                )
                val items = mutableListOf<MediaImage>()
                val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val queryArgs = Bundle().apply {
                        putInt(ContentResolver.QUERY_ARG_LIMIT, limit)
                        putInt(ContentResolver.QUERY_ARG_OFFSET, offset)
                        if (selection != null && args != null) {
                            putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                            putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, args)
                        }
                        putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, order)
                    }
                    context.contentResolver.query(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, queryArgs, null
                    )
                } else {
                    context.contentResolver.query(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, selection, args,
                        "$order LIMIT $limit OFFSET $offset"
                    )
                }
                cursor?.use { c ->
                    val idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                    while (c.moveToNext()) {
                        val id = c.getLong(idCol)
                        items += MediaImage(
                            id, ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id),
                            c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)) ?: "",
                            c.getLong(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)),
                            c.getLong(c.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)),
                            c.getInt(c.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)),
                            c.getInt(c.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)),
                            c.getLong(c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)),
                            c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)) ?: "Other",
                            c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)) ?: "image/*"
                        )
                    }
                }
                LoadResult.Page(items,
                    prevKey = if (offset == 0) null else maxOf(0, offset - limit),
                    nextKey = if (items.size < limit) null else offset + limit)
            } catch (e: Exception) { LoadResult.Error(e) }
        }
}
