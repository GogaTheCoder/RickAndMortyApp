package com.rickandmortyapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rickandmortyapp.data.local.dao.CharactersDao
import com.rickandmortyapp.data.local.dao.RemoteKeysDao
import com.rickandmortyapp.data.local.entity.CharacterEntity
import com.rickandmortyapp.data.local.entity.RemoteKeys

@Database(
    entities = [CharacterEntity::class, RemoteKeys::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun charactersDao(): CharactersDao
    abstract fun remoteKeysDao(): RemoteKeysDao
}