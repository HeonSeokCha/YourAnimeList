package com.chs.youranimelist.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.chs.youranimelist.data.SearchCharacterQuery
import com.chs.youranimelist.domain.model.CharacterInfo
import com.chs.youranimelist.data.mapper.toCharacterInfo
import com.chs.youranimelist.data.model.LoadQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.single

class SearchCharacterPagingSource(
    private val apolloClient: ApolloClient,
    private val search: String,
    private val loadQuality: Flow<LoadQuality>
) : PagingSource<Int, CharacterInfo>() {

    override fun getRefreshKey(state: PagingState<Int, CharacterInfo>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CharacterInfo> {
        return try {
            val page = params.key ?: 1
            val response = apolloClient.query(
                SearchCharacterQuery(
                    page = Optional.present(page),
                    search = Optional.present(search)
                )
            ).execute()

            if (response.data == null) {
                return if (response.exception == null) {
                    LoadResult.Error(Exception(response.errors!!.first().message))
                } else {
                    LoadResult.Error(Exception(response.exception!!.message))
                }
            }

            val data = response
                .data!!
                .page

            val loadQuality = loadQuality.single()

            LoadResult.Page(
                data = data?.characters?.map { it?.characterBasicInfo?.toCharacterInfo(loadQuality)!! }!!,
                prevKey = null,
                nextKey = if (data.pageInfo?.pageBasicInfo?.hasNextPage == true) page + 1 else null
            )

        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}