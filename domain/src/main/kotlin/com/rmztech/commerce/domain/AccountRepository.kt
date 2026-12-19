package com.rmztech.commerce.domain

import kotlinx.coroutines.flow.Flow

data class Account(val name: String, val remoteDemo: Boolean)
data class ShopSettings(val darkMode: String = "system", val arabic: Boolean? = null,
    val onboarded: Boolean = false, val orderAlerts: Boolean = true)

interface AccountRepository {
    val account: Flow<Account?>
    suspend fun demoLogin()
    suspend fun localRegistration(displayName: String)
    suspend fun refresh()
    suspend fun logout()
}
interface SettingsRepository {
    val settings: Flow<ShopSettings>
    suspend fun language(arabic: Boolean)
    suspend fun theme(mode: String)
    suspend fun completeOnboarding()
    suspend fun orderAlerts(enabled: Boolean)
}
