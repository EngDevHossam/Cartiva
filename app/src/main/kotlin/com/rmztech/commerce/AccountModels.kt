package com.rmztech.commerce


import com.rmztech.commerce.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel class CommerceAuthModel @Inject constructor(repo: AccountRepository) : AuthViewModel(repo)
@HiltViewModel class CommerceSettingsModel @Inject constructor(repo: SettingsRepository) : SettingsViewModel(repo)
