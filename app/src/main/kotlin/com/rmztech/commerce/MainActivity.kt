package com.rmztech.commerce

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.*
import com.rmztech.commerce.domain.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.navigation.compose.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale

@dagger.hilt.android.AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val model by viewModels<CommerceModel>()
    private val account by viewModels<CommerceAuthModel>()
    private val settingsModel by viewModels<CommerceSettingsModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings by settingsModel.state.collectAsStateWithLifecycle()
            val ready = settings
            val ar = ready?.arabic ?: (Locale.getDefault().language == "ar")
            val dark = when (ready?.darkMode) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
            val scheme = if (dark) darkColorScheme(primary = Color(0xFFA7E3C9), onPrimary = green,
                background = Color(0xFF111B18), surface = Color(0xFF182521))
            else lightColorScheme(primary = green, background = Color(0xFFFCFAF6), surface = Color.White,
                secondaryContainer = pale, onSecondaryContainer = green)
            CompositionLocalProvider(arabic provides ar, LocalLayoutDirection provides
                if (ar) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                MaterialTheme(colorScheme = scheme) {
                    if (ready == null) Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        CircularProgressIndicator()
                    } else Storefront(model, account, settingsModel, ready, ar)
                }
            }
        }
    }
}
