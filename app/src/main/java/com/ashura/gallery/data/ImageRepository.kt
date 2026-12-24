package com.ashura.gallery.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.ashura.gallery.data.db.FavoriteEntity
import com.ashura.gallery.data.db.FavoritesDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ImageRepository(private val context: Context, private val dao: FavoritesDao) {

    fun pagedImages(sort: SortOrder, bucketId: Long? = null): Flow<PagingData<MediaImage>> =
        Pager(PagingConfig(pageSize = 60, prefetchDistance = 120, enablePlaceholders = false),
            pagingSourceFactory = { ImagePagingSource(context, sort, bucketId) }).flow

    fun favoriteIds(): Flow<List<Long>> = dao.observeIds()

    suspend fun toggleFavorite(id: Long, isFav: Boolean) = withContext(Dispatchers.IO) {
        if (isFav) dao.remove(id) else dao.add(FavoriteEntity(id, System.currentTimeMillis()))
    }

    suspend fun albums(): List<Album> = withContext(Dispatchers.IO) {
        val out = mutableListOf<Album>()
        context.contentResolver.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Images.Media.BUCKET_ID, MediaStore.Images.Media.BUCKET_DISPLAY_NAME, MediaStore.Images.Media._ID),
            null, null, "${MediaStore.Images.Media.DATE_ADDED} DESC")?.use { c ->
            val bi = c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)
            val ni = c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val ii = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val map = LinkedHashMap<Long, Album>()
            while (c.moveToNext()) {
                val bid = c.getLong(bi)
                val existing = map[bid]
                val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, c.getLong(ii))
                map[bid] = if (existing == null) Album(bid, c.getString(ni) ?: "Other", 1, uri)
                            else existing.copy(count = existing.count + 1)
            }
            out += map.values.sortedByDescending { it.count }
        }
        out
    }

    suspend fun byIds(ids: List<Long>): List<MediaImage> = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext emptyList()
        val sel = "${MediaStore.Images.Media._ID} IN (${ids.joinToString(",")})"
        readImages(sel, null)
    }

    suspend fun albumImages(bucketId: Long): List<MediaImage> = withContext(Dispatchers.IO) {
        readImages("${MediaStore.Images.Media.BUCKET_ID} = ?", arrayOf(bucketId.toString()))
    }

    private fun readImages(selection: String, args: Array<String>?): List<MediaImage> {
        val list = mutableListOf<MediaImage>()
        context.contentResolver.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATE_ADDED, MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.WIDTH, MediaStore.Images.Media.HEIGHT,
                MediaStore.Images.Media.BUCKET_ID, MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Images.Media.MIME_TYPE), selection, args,
            "${MediaStore.Images.Media.DATE_ADDED} DESC")?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                list += MediaImage(id,
                    ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id),
                    c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)) ?: "",
                    c.getLong(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)),
                    c.getLong(c.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)),
                    c.getInt(c.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)),
                    c.getInt(c.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)),
                    c.getLong(c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)),
                    c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)) ?: "",
                    c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)) ?: "image/*")
            }
        }
        return list
    }
}
