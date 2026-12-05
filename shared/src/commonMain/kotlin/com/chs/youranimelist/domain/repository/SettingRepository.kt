package com.chs.youranimelist.domain.repository

import com.chs.youranimelist.data.model.LoadQuality
import kotlinx.coroutines.flow.Flow

interface SettingRepository {
    fun getLoadQualityValue(): Flow<LoadQuality>
    suspend fun putLoadQualityValue(value: LoadQuality)
}