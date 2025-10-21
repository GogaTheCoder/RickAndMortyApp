package com.rickandmortyapp.data.repository

import androidx.paging.*
import com.rickandmortyapp.data.local.AppDatabase
import com.rickandmortyapp.data.local.entity.CharacterEntity
import com.rickandmortyapp.data.mappers.toEntity
import com.rickandmortyapp.data.remote.RickAndMortyApi
import com.rickandmortyapp.data.remote.mediator.CharactersRemoteMediator
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalPagingApi::class)
@Singleton
class CharactersRepository @Inject constructor(
    private val db: AppDatabase,
    private val api: RickAndMortyApi
) {
    fun getCharacters(): Flow<PagingData<CharacterEntity>> =
        Pager(
            config = PagingConfig(pageSize = 20, prefetchDistance = 2),
            remoteMediator = CharactersRemoteMediator(db, api),
            pagingSourceFactory = { db.charactersDao().pagingSource() }
        ).flow

    fun getCharactersFiltered(
        name: String?,
        status: String?,
        species: String?
    ): Flow<PagingData<CharacterEntity>> =
        Pager(
            config = PagingConfig(pageSize = 20, prefetchDistance = 2),
            remoteMediator = CharactersRemoteMediator(db, api), // продолжает догружать в БД
            pagingSourceFactory = { db.charactersDao().pagingSourceFiltered(name, status, species) }
        ).flow


    fun observeCharacter(id: Int): Flow<CharacterEntity?> =
        db.charactersDao().observeById(id)

    suspend fun refreshCharacter(id: Int) {
        val dto = api.getCharacterById(id)
        db.charactersDao().upsert(dto.toEntity())
    }
}