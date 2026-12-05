package com.chs.youranimelist.domain.usecase

import com.chs.youranimelist.data.model.LoadQuality
import com.chs.youranimelist.domain.repository.SettingRepository
import org.koin.core.annotation.Single

@Single
class PutLoadQualityUseCase(
    private val repository: SettingRepository
) {
    suspend operator fun invoke(value: LoadQuality) {
        repository.putLoadQualityValue(value)
    }
}