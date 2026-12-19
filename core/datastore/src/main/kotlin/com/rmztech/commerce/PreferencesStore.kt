package com.rmztech.commerce


import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.rmztech.commerce.domain.*
import kotlinx.coroutines.flow.*
import java.io.IOException

private val Context.settingsData by preferencesDataStore("commerce_settings")
class PreferencesStore(context: Context) : SettingsRepository {
    private val data = context.applicationContext.settingsData
    private val themeKey = stringPreferencesKey("theme")
    private val languageKey = booleanPreferencesKey("arabic")
    private val introKey = booleanPreferencesKey("onboarded")
    private val alertsKey = booleanPreferencesKey("alerts")
    override val settings = data.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { ShopSettings(it[themeKey] ?: "system", it[languageKey], it[introKey] ?: false, it[alertsKey] ?: true) }
    override suspend fun language(arabic: Boolean) { data.edit { it[languageKey] = arabic } }
    override suspend fun theme(mode: String) { require(mode in listOf("system", "light", "dark")); data.edit { it[themeKey] = mode } }
    override suspend fun completeOnboarding() { data.edit { it[introKey] = true } }
    override suspend fun orderAlerts(enabled: Boolean) { data.edit { it[alertsKey] = enabled } }
}
