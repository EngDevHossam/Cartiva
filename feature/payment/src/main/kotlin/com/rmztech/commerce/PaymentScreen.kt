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

@Composable fun PaymentScreen(card: Boolean, select: (Boolean) -> Unit, next: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Heading(t("Payment method", "طريقة الدفع"), size = 28)
        Text(t("Simulation only: no payment SDK, card information or real charge.", "محاكاة فقط: لا توجد بيانات بطاقة أو خصم حقيقي."))
        Panel {
            listOf(false to t("Cash on delivery", "الدفع عند الاستلام"), true to t("Demo card • 4242", "بطاقة تجريبية • 4242")).forEach { (method, label) ->
                Row(Modifier.fillMaxWidth().clickable { select(method) }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(card == method, { select(method) }); Text(label)
                }
            }
        }
        Action(t("Review order", "مراجعة الطلب"), onClick = next)
    }
}
