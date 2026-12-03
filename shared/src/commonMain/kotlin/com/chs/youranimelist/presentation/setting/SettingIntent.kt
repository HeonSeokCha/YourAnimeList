package com.chs.youranimelist.presentation.setting

sealed interface SettingIntent {
    data object ClickLoad : SettingIntent
    data object ClickSave : SettingIntent
    data class SelectValue(val value: String) : SettingIntent
    data object CloseDialog : SettingIntent
}