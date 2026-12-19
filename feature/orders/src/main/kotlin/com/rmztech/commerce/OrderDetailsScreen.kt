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

@Composable fun OrderDetailsScreen(order: Receipt?, go: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (order == null) Text(t("Order not found", "الطلب غير موجود"))
        else {
            Heading(t("Order #", "طلب رقم ") + order.number.toString().takeLast(6))
            Panel { Summary(order.lines); Totals(order.pricing) }
            Panel {
                Heading(t("Delivery", "التوصيل"), size = 18)
                Text(if (order.pricing.express) t("Express delivery", "توصيل سريع") else t("Standard delivery", "توصيل عادي"))
                Text(t("Order tracking is simulated.", "تتبع الطلب محاكاة."))
            }
            Action(t("Track order", "تتبع الطلب")) { go("tracking/${order.number}") }
        }
    }
}
