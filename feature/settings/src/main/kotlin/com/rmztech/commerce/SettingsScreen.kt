package com.rmztech.commerce

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rmztech.commerce.domain.*

@Composable fun SettingsScreen(state: ShopSettings, arabicEnabled: Boolean, model: SettingsViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Panel {
            Heading(t("Language", "اللغة"))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(!arabicEnabled, { model.dispatch(SettingsAction.Language(false)) }); Text("English")
                Spacer(Modifier.width(12.dp))
                RadioButton(arabicEnabled, { model.dispatch(SettingsAction.Language(true)) }); Text("العربية")
            }
        }
        Panel {
            Heading(t("Appearance", "المظهر"))
            listOf("system" to t("System", "النظام"), "light" to t("Light", "فاتح"), "dark" to t("Dark", "داكن")).forEach { (mode, label) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(state.darkMode == mode, { model.dispatch(SettingsAction.Theme(mode)) }); Text(label)
                }
            }
        }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t("Order inbox", "إشعارات الطلبات"), Modifier.weight(1f))
                Switch(state.orderAlerts, { model.dispatch(SettingsAction.Alerts(it)) })
            }
            Text(t("Controls local order messages only, not remote push.", "يتحكم بالرسائل المحلية فقط وليس الإشعارات البعيدة."))
        }
    }
}
