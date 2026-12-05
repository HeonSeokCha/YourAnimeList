package com.chs.youranimelist.data.repository

import com.chs.youranimelist.data.model.LoadQuality
import com.chs.youranimelist.data.source.DataStorePrefManager
import com.chs.youranimelist.domain.repository.SettingRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single

@Single
class SettingRepositoryImpl(
    private val dataStorePrefManager: DataStorePrefManager
): SettingRepository {
    override fun getLoadQualityValue(): Flow<LoadQuality> {
        return dataStorePrefManager.getQuality()
    }

    override suspend fun putLoadQualityValue(value: LoadQuality) {
        dataStorePrefManager.putQuality(value)
    }
}