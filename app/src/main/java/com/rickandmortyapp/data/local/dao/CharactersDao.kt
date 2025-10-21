package com.rickandmortyapp.data.local.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.rickandmortyapp.data.local.entity.CharacterEntity

@Dao
interface CharactersDao {
    @Query("SELECT * FROM characters ORDER BY id ASC")
    fun pagingSource(): PagingSource<Int, CharacterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CharacterEntity>)

    @Query("DELETE FROM characters")
    suspend fun clear()

    @Query("""
    SELECT * FROM characters
    WHERE (:name IS NULL OR name LIKE '%' || :name || '%')
      AND (:status IS NULL OR status = :status)
      AND (:species IS NULL OR species = :species)
    ORDER BY id ASC
""")
    fun pagingSourceFiltered(
        name: String?,
        status: String?,
        species: String?
    ): PagingSource<Int, CharacterEntity>


    @Query("SELECT * FROM characters WHERE id = :id")
    fun observeById(id: Int): kotlinx.coroutines.flow.Flow<CharacterEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CharacterEntity)


}
