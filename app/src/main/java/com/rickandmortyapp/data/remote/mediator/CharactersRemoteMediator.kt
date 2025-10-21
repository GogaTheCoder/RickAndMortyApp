package com.rickandmortyapp.data.remote.mediator

import androidx.paging.RemoteMediator
import com.rickandmortyapp.data.local.AppDatabase
import com.rickandmortyapp.data.remote.RickAndMortyApi
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.room.withTransaction
import com.rickandmortyapp.data.local.entity.CharacterEntity
import com.rickandmortyapp.data.local.entity.RemoteKeys
import com.rickandmortyapp.data.mappers.toEntity

@OptIn(ExperimentalPagingApi::class)
class CharactersRemoteMediator(
    private val db: AppDatabase,
    private val api: RickAndMortyApi
) : RemoteMediator<Int, CharacterEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, CharacterEntity>
    ): MediatorResult {
        val page = when (loadType) {
            LoadType.REFRESH -> 1
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> db.remoteKeysDao().nextKey() ?: return MediatorResult.Success(true)
        }

        return try {
            val response = api.getCharacters(page)
            val endReached = response.info.next == null

            db.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    db.remoteKeysDao().clear()
                    db.charactersDao().clear()
                }
                db.charactersDao().upsertAll(response.results.map { it.toEntity() })
                db.remoteKeysDao().upsert(RemoteKeys(nextKey = if (endReached) null else page + 1))
            }

            MediatorResult.Success(endOfPaginationReached = endReached)
        } catch (e: Exception) {
            MediatorResult.Error(e)
        }
    }
}