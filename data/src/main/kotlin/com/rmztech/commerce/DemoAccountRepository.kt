package com.rmztech.commerce


import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.rmztech.commerce.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException

private val Context.sessionStore by preferencesDataStore("demo_session")
class DemoAccountRepository(context: Context, private val api: AuthApi,
    private val vault: TokenVault) : AccountRepository {
    private val data = context.applicationContext.sessionStore
    private val lock = Mutex()
    private val name = stringPreferencesKey("name")
    private val access = stringPreferencesKey("access")
    private val refreshKey = stringPreferencesKey("refresh")
    override val account = data.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs -> prefs[name]?.let { Account(it, prefs[refreshKey] != null) } }
    override suspend fun demoLogin() = lock.withLock {
        val response = api.login(DemoLoginRequest())
        withContext(Dispatchers.IO) {
            val a = vault.seal(response.accessToken)
            val r = vault.seal(response.refreshToken)
            data.edit { it[name] = response.firstName; it[access] = a; it[refreshKey] = r }
        }
        Unit
    }
    override suspend fun localRegistration(displayName: String) = lock.withLock {
        require(displayName.trim().length in 2..50)
        data.edit { it.clear(); it[name] = displayName.trim() }
        Unit
    }
    override suspend fun refresh() = lock.withLock {
        val encrypted = data.data.first()[refreshKey] ?: error("No remote demo session")
        val token = withContext(Dispatchers.IO) { vault.open(encrypted) }
        val response = api.refresh(RefreshRequest(token))
        withContext(Dispatchers.IO) {
            val a = vault.seal(response.accessToken)
            val r = vault.seal(response.refreshToken)
            data.edit { it[access] = a; it[refreshKey] = r }
        }
        Unit
    }
    override suspend fun logout() = lock.withLock { data.edit { it.clear() }; Unit }
}
