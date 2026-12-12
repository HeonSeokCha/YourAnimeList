package com.chs.youranimelist.presentation.setting

import com.chs.youranimelist.data.model.LoadQuality

sealed interface SettingIntent {
    data object ClickItem : SettingIntent
    data object ClickSave : SettingIntent
    data class SelectValue(val value: LoadQuality) : SettingIntent
    data object CloseDialog : SettingIntent
}