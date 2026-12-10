package com.chs.youranimelist.presentation.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chs.youranimelist.data.model.LoadQuality
import com.chs.youranimelist.domain.usecase.GetLoadQualityUseCase
import com.chs.youranimelist.domain.usecase.PutLoadQualityUseCase
import com.chs.youranimelist.presentation.UiConst
import com.chs.youranimelist.util.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class SettingViewModel(
    private val getLoadQualityUseCase: GetLoadQualityUseCase,
    private val putLoadQualityUseCase: PutLoadQualityUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SettingState())
    val state = _state
        .onStart {
            initObserve()
        }
        .stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        _state.value
    )

    fun onEvent(event: SettingIntent) {
        when (event) {

            SettingIntent.ClickLoad -> {
                _state.update {
                    it.copy(
                        selectSettingInfo = UiConst.TITLE_LOAD_QUALITY,
                        selectValue = it.loadQualityValue.name,
                        settingList = UiConst.LOAD_QUALITY_LIST,
                        showDialog = true
                    )
                }
            }

            SettingIntent.ClickSave -> {
                if (_state.value.selectSettingInfo == null) return
                val quality = LoadQuality.valueOf(_state.value.selectValue)
                putSettingValue(quality)
                _state.update { it.copy(showDialog = false, selectSettingInfo = _state.value.selectValue to quality) }
            }

            SettingIntent.CloseDialog -> {
                _state.update { it.copy(showDialog = false) }
            }

            is SettingIntent.SelectValue -> {
                _state.update { it.copy(selectValue = event.value) }
            }
        }
    }

    private fun initObserve() {
        viewModelScope.launch {
            getLoadQualityUseCase().collect { value ->
                _state.update {
                    it.copy(loadQualityValue = value)
                }
            }
        }
    }

    private fun putSettingValue(value: LoadQuality) {
        viewModelScope.launch {
            putLoadQualityUseCase(value)
        }
    }
}