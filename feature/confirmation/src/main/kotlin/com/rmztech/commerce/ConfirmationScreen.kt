package com.rmztech.commerce

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import com.rmztech.commerce.domain.*
@Composable fun ConfirmationScreen(receipt: Receipt?, home: () -> Unit) {
    val vm: ConfirmationViewModel = viewModel()
    val ui by vm.state.collectAsStateWithLifecycle()
    Column {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (receipt != null) {
                Icon(Icons.Default.Check, null, Modifier.size(90.dp).background(pale, CircleShape).padding(18.dp), tint = green)
                Heading(t("Order confirmed","تم تأكيد الطلب"), size = 28)
                Text(t("Demo order #","طلب تجريبي رقم ") + receipt.number.toString().takeLast(6))
                Text(t("No payment was taken","لم يتم خصم أي مبلغ"), Modifier.background(pale, CircleShape).padding(16.dp,8.dp), color = green)
                Panel {
                    Heading(t("Order summary","ملخص الطلب"))
                    Summary(receipt.lines)
                    Totals(receipt.pricing)
                    Text(if (receipt.pricing.demoCard) t("Simulated card • 4242","بطاقة تجريبية • 4242")
                         else t("Cash on delivery","الدفع عند الاستلام"))
                }
                Panel {
                    Heading(t("Delivery address","عنوان التوصيل"), size = 18)
                    Text(if (ui.hidden) "••••••" else receipt.address)
                    TextButton({ vm.onAction(ConfirmationUiAction.MaskAddress) }) {
                        Text(if (ui.hidden) t("Show address","عرض العنوان") else t("Hide address","إخفاء العنوان"))
                    }
                }
            }
        }
        Box(Modifier.padding(vertical = 12.dp)) { Action(t("Continue shopping","متابعة التسوّق"), onClick = home) }
    }
}
