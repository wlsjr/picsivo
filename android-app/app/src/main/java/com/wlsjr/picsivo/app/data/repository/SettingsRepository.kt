package com.wlsjr.picsivo.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // 输出设置已移除（压缩自动原格式，转换在主页 Tab 中选择）

    val saveLocation: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_SAVE_LOCATION] ?: "app_storage"
    }

    val fileNaming: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_FILE_NAMING] ?: "append_suffix"
    }

    // 通知设置
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_NOTIFICATIONS_ENABLED] ?: true
    }

    // 文件管理
    val autoDeleteOriginal: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTO_DELETE_ORIGINAL] ?: false
    }

    val keepHistory: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_KEEP_HISTORY] ?: true
    }

    suspend fun setSaveLocation(location: String) {
        context.dataStore.edit { it[KEY_SAVE_LOCATION] = location }
    }

    suspend fun setFileNaming(naming: String) {
        context.dataStore.edit { it[KEY_FILE_NAMING] = naming }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setAutoDeleteOriginal(autoDelete: Boolean) {
        context.dataStore.edit { it[KEY_AUTO_DELETE_ORIGINAL] = autoDelete }
    }

    suspend fun setKeepHistory(keep: Boolean) {
        context.dataStore.edit { it[KEY_KEEP_HISTORY] = keep }
    }

    companion object {
        private val KEY_SAVE_LOCATION = stringPreferencesKey("save_location")
        private val KEY_FILE_NAMING = stringPreferencesKey("file_naming")
        private val KEY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val KEY_AUTO_DELETE_ORIGINAL = booleanPreferencesKey("auto_delete_original")
        private val KEY_KEEP_HISTORY = booleanPreferencesKey("keep_history")
    }
}
