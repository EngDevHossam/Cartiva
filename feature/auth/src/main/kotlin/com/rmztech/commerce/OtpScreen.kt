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

@Composable fun OtpScreen(go: (String) -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Heading(t("Verify test code", "تحقق من الرمز التجريبي"), size = 28)
        Text(t("No message was sent. Use the simulated code 123456. No password is changed.",
            "لم تُرسل أي رسالة. استخدم الرمز التجريبي 123456. لن تتغير أي كلمة مرور."))
        OutlinedTextField(code, { code = it.filter(Char::isDigit).take(6); error = false },
            label = { Text(t("Six-digit test code", "الرمز التجريبي")) },
            isError = error, singleLine = true, modifier = Modifier.fillMaxWidth())
        Action(t("Verify", "تحقق"), code.length == 6) { if (code == "123456") go("login") else error = true }
        if (error) Text(t("Incorrect test code", "الرمز التجريبي غير صحيح"), color = MaterialTheme.colorScheme.error)
    }
}
