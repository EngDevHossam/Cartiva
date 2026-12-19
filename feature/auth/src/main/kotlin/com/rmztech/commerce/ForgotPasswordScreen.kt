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

@Composable fun ForgotPasswordScreen(go: (String) -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Heading(t("Reset password", "إعادة تعيين كلمة المرور"), size = 28)
        Text(t("Simulation only. Use a fictional email; nothing is sent.", "محاكاة فقط. استخدم بريداً وهمياً؛ لن يتم إرسال شيء."))
        OutlinedTextField(email, { email = it.take(120) }, label = { Text(t("Fictional email", "بريد وهمي")) },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        Action(t("Continue to test code", "المتابعة إلى الرمز التجريبي"), '@' in email && '.' in email.substringAfter('@')) {
            go("otp")
        }
    }
}
