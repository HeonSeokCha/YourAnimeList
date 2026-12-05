package com.chs.youranimelist.domain.usecase

import com.chs.youranimelist.data.model.LoadQuality
import com.chs.youranimelist.domain.repository.SettingRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single

@Single
class GetLoadQualityUseCase(
    private val repository: SettingRepository
) {
    operator fun invoke(): Flow<LoadQuality> {
        return repository.getLoadQualityValue()
    }
}