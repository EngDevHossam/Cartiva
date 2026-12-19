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

@Composable fun RegisterScreen(model: AuthViewModel, go: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var accepted by rememberSaveable { mutableStateOf(false) }
    val ui by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(ui.completed) { if (ui.completed) { model.dispatch(AuthAction.Clear); go("profile") } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Heading(t("Create a demo profile", "أنشئ ملفاً تجريبياً"), size = 28)
        Text(t("This profile stays on this device. No account is created on a server.",
            "الملف يبقى على هذا الجهاز فقط. لا يتم إنشاء حساب على خادم."))
        OutlinedTextField(name, { name = it.take(50) }, label = { Text(t("Fictional display name", "اسم تجريبي")) },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(accepted, { accepted = it })
            Text(t("I understand this is a local simulation", "أفهم أن هذا الملف محاكاة محلية"))
        }
        Action(t("Create profile", "إنشاء الملف"), name.trim().length >= 2 && accepted && !ui.busy) {
            model.dispatch(AuthAction.Register(name))
        }
        if (ui.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (ui.failed) Text(t("Unable to save profile", "تعذر حفظ الملف"), color = MaterialTheme.colorScheme.error)
    }
}
