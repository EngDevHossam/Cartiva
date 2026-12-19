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

@Composable fun NotificationsScreen(orders: List<Receipt>, enabled: Boolean, go: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(vertical = 12.dp)) {
        if (!enabled) {
            Text(t("Order inbox disabled", "إشعارات الطلبات معطلة"))
            TextButton({ go("settings") }) { Text(t("Open settings", "فتح الإعدادات")) }
        } else if (orders.isEmpty()) Text(t("You're all caught up!", "لا توجد إشعارات جديدة"))
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(orders, key = { it.number }) { order ->
                ElevatedCard(onClick = { go("order/${order.number}") }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Heading(t("Order confirmed", "تم تأكيد الطلب"), size = 18)
                        Text(t("Demo order #", "طلب تجريبي رقم ") + order.number.toString().takeLast(6))
                        Text(t("No payment was taken.", "لم يتم خصم أي مبلغ."))
                    }
                }
            }
        }
    }
}
