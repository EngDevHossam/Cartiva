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

@Composable fun OrderTrackingScreen(order: Receipt?) {
    Column(Modifier.fillMaxSize().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (order == null) Text(t("Order not found", "الطلب غير موجود"))
        else {
            Heading(t("Delivery timeline", "مراحل التوصيل"))
            Text(t("Demo status only. No real shipment exists.", "حالة تجريبية فقط. لا توجد شحنة حقيقية."))
            val steps = listOf(t("Order confirmed", "تم تأكيد الطلب"), t("Preparing", "قيد التجهيز"),
                t("On the way", "في الطريق"), t("Delivered", "تم التوصيل"))
            steps.forEachIndexed { index, label ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(32.dp).background(if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                        contentAlignment = Alignment.Center) { Text(if (index == 0) "✓" else "○", color = if (index == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant) }
                    Text(label)
                }
            }
        }
    }
}
