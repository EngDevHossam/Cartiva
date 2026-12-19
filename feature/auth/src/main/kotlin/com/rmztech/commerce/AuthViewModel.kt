package com.rmztech.commerce


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rmztech.commerce.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthUiState(val busy: Boolean = false, val failed: Boolean = false, val completed: Boolean = false)
sealed interface AuthAction {
    data object Login : AuthAction
    data class Register(val name: String) : AuthAction
    data object Refresh : AuthAction
    data object Logout : AuthAction
    data object Clear : AuthAction
}
open class AuthViewModel(private val repository: AccountRepository) : ViewModel() {
    val account = repository.account.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private val mutable = MutableStateFlow(AuthUiState())
    val state = mutable.asStateFlow()
    fun dispatch(action: AuthAction) {
        if (action == AuthAction.Clear) { if (!mutable.value.busy) mutable.value = AuthUiState(); return }
        if (mutable.value.busy) return
        mutable.value = AuthUiState(busy = true)
        viewModelScope.launch {
            try {
                when (action) {
                    AuthAction.Login -> repository.demoLogin()
                    is AuthAction.Register -> repository.localRegistration(action.name)
                    AuthAction.Refresh -> repository.refresh()
                    AuthAction.Logout -> repository.logout()
                    AuthAction.Clear -> Unit
                }
                mutable.value = AuthUiState(completed = true)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutable.value = AuthUiState(failed = true) }
        }
    }
}
