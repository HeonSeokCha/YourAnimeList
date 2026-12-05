package com.chs.youranimelist.presentation.setting

import com.chs.youranimelist.data.model.LoadQuality

data class SettingState(
    val loadQualityValue: LoadQuality = LoadQuality.MEDIUM,
    val showDialog: Boolean = false,
    val selectSettingInfo: Pair<String, LoadQuality>? = null,
    val settingList: List<String> = emptyList(),
    val selectValue: String = ""
)