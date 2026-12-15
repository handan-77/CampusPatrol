package com.campus.patrol.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "patrol_prefs")

/** 巡检员姓名本机保存：关闭重开仍保留 */
class UserPrefs(private val context: Context) {
    companion object {
        private val KEY_INSPECTOR = stringPreferencesKey("inspector")
        private val KEY_THEME = stringPreferencesKey("theme_mode")
    }

    val inspector: Flow<String> = context.dataStore.data.map { it[KEY_INSPECTOR] ?: "" }

    suspend fun save(name: String) {
        context.dataStore.edit { it[KEY_INSPECTOR] = name }
    }

    /** 主题模式：system / light / dark，默认跟随系统 */
    val themeMode: Flow<String> = context.dataStore.data.map { it[KEY_THEME] ?: "system" }

    suspend fun saveTheme(mode: String) {
        context.dataStore.edit { it[KEY_THEME] = mode }
    }
}
