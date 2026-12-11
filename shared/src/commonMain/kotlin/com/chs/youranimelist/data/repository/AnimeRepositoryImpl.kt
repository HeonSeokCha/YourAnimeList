package com.chs.youranimelist.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.chs.youranimelist.util.Constants
import com.chs.youranimelist.data.AnimeDetailInfoQuery
import com.chs.youranimelist.data.GenreTagQuery
import com.chs.youranimelist.data.HomeAnimeListQuery
import com.chs.youranimelist.domain.model.AnimeDetailInfo
import com.chs.youranimelist.domain.model.AnimeInfo
import com.chs.youranimelist.domain.model.AnimeRecommendList
import com.chs.youranimelist.domain.model.AnimeThemeInfo
import com.chs.youranimelist.domain.repository.AnimeRepository
import com.chs.youranimelist.data.source.db.dao.AnimeListDao
import com.chs.youranimelist.data.mapper.*
import com.chs.youranimelist.data.paging.AnimeRecPagingSource
import com.chs.youranimelist.data.paging.AnimeSortPagingSource
import com.chs.youranimelist.data.source.db.dao.GenreDao
import com.chs.youranimelist.data.source.db.dao.TagDao
import com.chs.youranimelist.data.source.db.entity.GenreEntity
import com.chs.youranimelist.data.source.db.entity.TagEntity
import com.chs.youranimelist.data.type.MediaSeason
import com.chs.youranimelist.data.type.MediaSort
import com.chs.youranimelist.data.type.MediaStatus
import com.chs.youranimelist.util.DataError
import com.chs.youranimelist.util.DataResult
import com.chs.youranimelist.domain.model.SortFilter
import com.chs.youranimelist.data.mapper.toAnimeDetailInfo
import com.chs.youranimelist.data.mapper.toAnimeEntity
import com.chs.youranimelist.data.mapper.toAnimeInfo
import com.chs.youranimelist.data.mapper.toAnimeRecommendList
import com.chs.youranimelist.data.mapper.toAnimeThemeInfo
import com.chs.youranimelist.data.model.LoadQuality
import com.chs.youranimelist.data.source.DataStorePrefManager
import com.chs.youranimelist.data.source.MalService
import com.chs.youranimelist.domain.model.AnimeSavedInfo
import com.chs.youranimelist.domain.model.SeasonType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single

@Single(binds = [AnimeRepository::class])
class AnimeRepositoryImpl(
    private val apolloClient: ApolloClient,
    private val malService: MalService,
    private val animeDao: AnimeListDao,
    private val genreDao: GenreDao,
    private val tagDao: TagDao,
    private val dataStorePrefManager: DataStorePrefManager
) : AnimeRepository {

    override fun getAnimeRecommendList(
        currentSeason: SeasonType,
        nextSeason: SeasonType,
        currentYear: Int,
        variationYear: Int
    ): Flow<DataResult<AnimeRecommendList, DataError.RemoteError>> = flow {
        val response = try {
            apolloClient
                .query(
                    HomeAnimeListQuery(
                        currentSeason = Optional.present(MediaSeason.valueOf(currentSeason.rawValue)),
                        nextSeason = Optional.present(MediaSeason.valueOf(nextSeason.rawValue)),
                        currentYear = Optional.present(currentYear),
                        variationYear = Optional.present(variationYear)
                    )
                )
                .execute()
        } catch (e: Exception) {
            emit(DataResult.Error(DataError.RemoteError(e.message)))
            return@flow
        }

        val data = response.data
        if (data == null) {
            emit(
                DataResult.Error(
                    DataError.RemoteError(
                        response.exception?.message ?: response.errors?.firstOrNull()?.message
                    )
                )
            )
            return@flow
        }

        emitAll(
            dataStorePrefManager.getQuality()
                .distinctUntilChanged()
                .map { quality -> DataResult.Success(data.toAnimeRecommendList(quality)) }
        )
    }

    override fun getAnimeFilteredList(
        filter: SortFilter
    ): Flow<PagingData<AnimeInfo>> {
        return Pager(
            PagingConfig(
                pageSize = Constants.PAGING_SIZE,
                initialLoadSize = Constants.PAGING_SIZE * 3
            )
        ) {
            AnimeSortPagingSource(
                apolloClient = apolloClient,
                sort = filter.selectSort.map { MediaSort.safeValueOf(it.rawValue) },
                season = MediaSeason.entries.find { it.rawValue == filter.selectSeason?.rawValue },
                seasonYear = filter.selectYear,
                genres = filter.selectGenre,
                tags = filter.selectTags,
                status = MediaStatus.entries.find { it.rawValue == filter.selectStatus?.rawValue },
                loadQuality = dataStorePrefManager.getQuality()
            )
        }.flow
    }

    override suspend fun getAnimeDetailInfo(animeId: Int): DataResult<AnimeDetailInfo, DataError.RemoteError> {
        return try {
            val response = apolloClient
                .query(
                    AnimeDetailInfoQuery(Optional.present(animeId))
                )
                .execute()

            if (response.data == null) {
                return if (response.exception == null) {
                    DataResult.Error(DataError.RemoteError(response.errors!!.first().message))
                } else {
                    DataResult.Error(DataError.RemoteError(response.exception!!.message))
                }
            }

            val quality = dataStorePrefManager.getQuality().first()
            DataResult.Success(response.data!!.toAnimeDetailInfo(quality))
        } catch (e: Exception) {
            DataResult.Error(DataError.RemoteError(e.message))
        }
    }

    override fun getAnimeDetailInfoRecommendList(animeId: Int): Flow<PagingData<AnimeInfo>> {
        return Pager(
            PagingConfig(
                pageSize = Constants.PAGING_SIZE,
                initialLoadSize = Constants.PAGING_SIZE * 3
            )
        ) {
            AnimeRecPagingSource(
                apolloClient = apolloClient,
                animeId = animeId,
                quality = dataStorePrefManager.getQuality()
            )
        }.flow
    }

    override suspend fun getAnimeDetailTheme(animeId: Int): DataResult<AnimeThemeInfo, DataError.RemoteError> {
        return try {
            DataResult.Success(malService.getAnimeTheme(animeId).toAnimeThemeInfo())
        } catch (e: Exception) {
            DataResult.Error(DataError.RemoteError(e.message))
        }
    }


    override fun getSavedMediaInfoList(): Flow<List<AnimeSavedInfo>> {
        return animeDao.getAllAnimeList().map {
            it.map { animeEntity ->
                animeEntity.toAnimeInfo()
            }
        }
    }

    override fun getSavedMediaInfo(id: Int): Flow<AnimeSavedInfo?> {
        return animeDao.checkAnimeList(id).map {
            it?.toAnimeInfo()
        }
    }

    override suspend fun insertMediaInfo(info: AnimeSavedInfo) {
        animeDao.insert(info.toAnimeEntity())
    }

    override suspend fun deleteMediaInfo(info: AnimeSavedInfo) {
        animeDao.delete(info.toAnimeEntity())
    }

    override suspend fun getRecentGenreTagList() {
        val data = apolloClient
            .query(GenreTagQuery())
            .execute()
            .data

        withContext(Dispatchers.IO) {
            val genreJob = async {
                val list = data?.genreCollection
                    ?.filterNotNull()
                    ?: emptyList()

                if (list.isEmpty()) return@async

                genreDao.insertMultiple(
                    *list.map {
                        GenreEntity(it)
                    }.toTypedArray()
                )
            }

            val tagJob = async {
                val list = data?.mediaTagCollection
                    ?.filterNotNull()
                    ?.filter { it.isAdult == false }
                    ?.map {
                        it.name to it.description
                    } ?: emptyList()

                if (list.isEmpty()) return@async

                tagDao.insertMultiple(
                    *list.map {
                        TagEntity(
                            name = it.first,
                            desc = it.second
                        )
                    }.toTypedArray()
                )
            }

            awaitAll(genreJob, tagJob)
        }
    }

    override suspend fun getSavedGenreList(): List<String> {
        return genreDao.getAllGenres().map {
            it.name
        }
    }

    override suspend fun getSavedTagList(): List<Pair<String, String?>> {
        return tagDao.getAllTags().map {
            it.name to it.desc
        }
    }
}