package com.ashura.gallery.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritesDao {
    @Query("SELECT mediaId FROM favorites ORDER BY addedAt DESC")
    fun observeIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(e: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE mediaId = :id")
    suspend fun remove(id: Long)
}
