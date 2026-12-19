package com.rmztech.commerce


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rmztech.commerce.domain.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface SettingsAction {
    data class Language(val arabic: Boolean) : SettingsAction
    data class Theme(val mode: String) : SettingsAction
    data class Alerts(val enabled: Boolean) : SettingsAction
    data object FinishIntro : SettingsAction
}
open class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    val state = repository.settings.map<ShopSettings, ShopSettings?> { it }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    fun dispatch(action: SettingsAction) = viewModelScope.launch {
        when (action) {
            is SettingsAction.Language -> repository.language(action.arabic)
            is SettingsAction.Theme -> repository.theme(action.mode)
            is SettingsAction.Alerts -> repository.orderAlerts(action.enabled)
            SettingsAction.FinishIntro -> repository.completeOnboarding()
        }
    }
}
