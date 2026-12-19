package com.rmztech.commerce

import androidx.lifecycle.viewModelScope
import com.rmztech.commerce.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthStateTest {
    private class FakeAccounts : AccountRepository {
        override val account = MutableStateFlow<Account?>(null)
        var fail = false
        override suspend fun demoLogin() {
            if (fail) error("offline")
            account.value = Account("Test", true)
        }
        override suspend fun localRegistration(displayName: String) { account.value = Account(displayName, false) }
        override suspend fun refresh() { if (fail) error("expired") }
        override suspend fun logout() { account.value = null }
    }

    @Test fun loginFailureRetryAndLogout() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repo = FakeAccounts()
        val vm = AuthViewModel(repo)
        try {
            repo.fail = true
            vm.dispatch(AuthAction.Login)
            assertTrue(vm.state.value.busy)
            runCurrent()
            assertTrue(vm.state.value.failed)
            repo.fail = false
            vm.dispatch(AuthAction.Login)
            runCurrent()
            assertTrue(vm.state.value.completed)
            assertEquals(Account("Test", true), vm.account.value)
            vm.dispatch(AuthAction.Logout)
            runCurrent()
            assertNull(vm.account.value)
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}
