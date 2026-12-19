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

@Composable fun LoginScreen(model: AuthViewModel, go: (String) -> Unit) {
    val ui by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(ui.completed) {
        if (ui.completed) { model.dispatch(AuthAction.Clear); go("profile") }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Heading(t("Welcome back", "أهلاً بعودتك"), size = 32)
        Text(t("Try the public DummyJSON demo account. Do not enter real credentials.",
            "جرّب الحساب التجريبي العام. لا تدخل بيانات تسجيل دخول حقيقية."))
        Panel {
            Text(t("Demo account", "الحساب التجريبي"))
            Text("emilys")
            Action(t("Sign in with test account", "الدخول بالحساب التجريبي"), !ui.busy) {
                model.dispatch(AuthAction.Login)
            }
            if (ui.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (ui.failed) Text(t("Sign-in failed. Check your network and retry.", "تعذر الدخول. تحقق من الاتصال."),
                color = MaterialTheme.colorScheme.error)
        }
        OutlinedButton({ go("register") }, Modifier.fillMaxWidth()) { Text(t("Create local demo profile", "إنشاء ملف تجريبي")) }
        TextButton({ go("forgot") }) { Text(t("Forgot password? (simulation)", "نسيت كلمة المرور؟ (محاكاة)")) }
        TextButton({ go("home") }) { Text(t("Continue as guest", "المتابعة كزائر")) }
    }
}
