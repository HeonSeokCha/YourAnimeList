package com.chs.youranimelist.presentation.setting

import com.chs.youranimelist.data.model.LoadQuality
import com.chs.youranimelist.presentation.UiConst

data class SettingState(
    val loadQualityValue: LoadQuality = LoadQuality.MEDIUM,
    val selectValue: LoadQuality = LoadQuality.MEDIUM,
    val showDialog: Boolean = false,
    val settingList: List<LoadQuality> = UiConst.LOAD_QUALITY_LIST,
)