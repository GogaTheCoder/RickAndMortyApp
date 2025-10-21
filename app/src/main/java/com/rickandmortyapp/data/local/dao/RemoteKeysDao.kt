package com.rickandmortyapp.data.local.dao

import androidx.room.*
import com.rickandmortyapp.data.local.entity.RemoteKeys

@Dao
interface RemoteKeysDao {
    @Query("SELECT nextKey FROM remote_keys WHERE label = :label")
    suspend fun nextKey(label: String = "characters"): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(keys: RemoteKeys)

    @Query("DELETE FROM remote_keys WHERE label = :label")
    suspend fun clear(label: String = "characters")
}
