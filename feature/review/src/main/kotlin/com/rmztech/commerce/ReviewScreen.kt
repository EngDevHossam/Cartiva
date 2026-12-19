package com.rmztech.commerce

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.rmztech.commerce.domain.*
@Composable fun ReviewScreen(state: ShopState, price: Pricing, address: String, error: Boolean, edit: () -> Unit, editPayment: () -> Unit, place: (Pricing) -> Unit) {
    val vm: ReviewViewModel = viewModel()
    val ui by vm.state.collectAsStateWithLifecycle()
    Column {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Panel {
                Heading(t("Items","المنتجات") + " (${state.count})")
                TextButton({ vm.onAction(ReviewUiAction.ToggleItems) }) {
                    Text(if (ui.expanded) t("Hide items","إخفاء المنتجات") else t("Show items","عرض المنتجات"))
                }
                if (ui.expanded) Summary(state.lines)
            }
            Panel {
                Heading(t("Delivery address","عنوان التوصيل"), size = 18)
                Text(address)
                Text(if (price.express) t("Express · 1–2 days","سريع · يوم أو يومان") else t("Standard · 3–5 days","عادي · ٣–٥ أيام"))
                TextButton(edit) { Text(t("Edit delivery","تعديل التوصيل")) }
                HorizontalDivider()
                Text(t("Payment method · demo only","طريقة الدفع · تجريبية فقط"), fontWeight = FontWeight.Bold)
                Text(if (price.demoCard) t("Simulated card • 4242","بطاقة تجريبية • 4242")
                    else t("Cash on delivery","الدفع عند الاستلام"))
                TextButton(editPayment) { Text(t("Edit payment","تعديل الدفع")) }
            }
            Totals(price)
            if (error) Text(t("Could not save. Check your bag and retry.","تعذر الحفظ. راجع السلة وحاول مجدداً."), color = MaterialTheme.colorScheme.error)
        }
        Box(Modifier.padding(vertical = 12.dp)) {
            Action(t("Place demo order","تأكيد الطلب التجريبي"), state.ready) { place(price) }
        }
    }
}
