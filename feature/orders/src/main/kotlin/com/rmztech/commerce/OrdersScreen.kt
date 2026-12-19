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

@Composable fun OrdersScreen(orders: List<Receipt>, go: (String) -> Unit) {
    if (orders.isEmpty()) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            Heading(t("No orders yet", "لا توجد طلبات بعد"))
            Action(t("Browse products", "تصفح المنتجات")) { go("home") }
        }
    } else LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
        items(orders, key = { it.number }) { order ->
            ElevatedCard(onClick = { go("order/${order.number}") }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Heading(t("Order #", "طلب رقم ") + order.number.toString().takeLast(6), size = 20)
                    Text(t("Confirmed · simulation", "مؤكد · محاكاة"))
                    Text("${order.lines.sumOf { it.quantity }} · ${money(order.pricing.total)}")
                    Text(t("View details", "عرض التفاصيل"))
                }
            }
        }
    }
}
