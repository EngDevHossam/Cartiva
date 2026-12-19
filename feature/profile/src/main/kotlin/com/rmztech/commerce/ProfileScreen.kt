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

@Composable fun ProfileScreen(account: Account?, uiBusy: Boolean, uiFailed: Boolean,
    login: () -> Unit, logout: () -> Unit, refresh: () -> Unit, go: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Panel {
            Heading(account?.name ?: t("Guest shopper", "زائر"), size = 28)
            Text(if (account?.remoteDemo == true) t("DummyJSON test account", "حساب تجريبي")
                else if (account != null) t("Local demo profile", "ملف تجريبي محلي") else t("Shop without signing in", "تسوّق دون تسجيل الدخول"))
            if (account == null) Action(t("Sign in", "تسجيل الدخول"), onClick = login)
            else {
                if (account.remoteDemo) OutlinedButton(refresh, enabled = !uiBusy) { Text(t("Refresh test token", "تجديد الرمز التجريبي")) }
                OutlinedButton(logout, enabled = !uiBusy) { Text(t("Sign out", "تسجيل الخروج")) }
            }
            if (uiBusy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (uiFailed) Text(t("Action failed. Retry or sign out.", "تعذر التنفيذ. حاول مجدداً أو سجّل الخروج."))
        }
        listOf("orders" to t("Order history", "سجل الطلبات"), "notifications" to t("Notifications", "الإشعارات"),
            "settings" to t("Settings", "الإعدادات"), "categories" to t("Categories", "الفئات"),
            "onboarding" to t("Welcome guide", "دليل الترحيب")).forEach { (route, label) ->
            OutlinedButton({ go(route) }, Modifier.fillMaxWidth()) { Text(label); Spacer(Modifier.weight(1f)); Text("›") }
        }
        Text(t("Demo purchases belong to this installation, not to a server account.", "المشتريات التجريبية تخص هذا الجهاز وليس حساباً على خادم."))
    }
}
