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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.rmztech.commerce.domain.*
@Composable fun CartScreen(state: ShopState, model: ShopModel, price: Pricing, promo: (String) -> Unit, go: (String) -> Unit) {
    val vm: CartViewModel = viewModel()
    val ui by vm.state.collectAsStateWithLifecycle()
    val draft = ui.code ?: price.code
    val invalid = ui.invalid
    val last by model.lastOrder.collectAsState()
    Column {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 12.dp)) {
            if (state.missing.isNotEmpty()) item {
                Text(t("Some products are unavailable.","بعض المنتجات غير متاحة."))
                TextButton({ model.clearUnavailable(state.missing) }) { Text(t("Remove unavailable items","احذف غير المتاح")) }
            }
            if (state.adjusted.isNotEmpty()) item {
                Text(t("Stock changed. Confirm the available quantities.", "المخزون اتغيّر. أكّد الكميات المتاحة."))
                TextButton({ state.adjusted.forEach { model.change(it.product, 0) } }) {
                    Text(t("Accept quantities","تأكيد الكميات"))
                }
            }
            if (state.lines.isEmpty()) item {
                Text(t("Your bag is empty.","سلتك فارغة."))
                TextButton({ go("home") }) { Text(t("Browse products","تصفّح المنتجات")) }
                if (last != null) TextButton({ go("confirmed") }) { Text(t("View last demo order","عرض آخر طلب تجريبي")) }
            }
            items(state.lines, key = { it.product.id }) { line ->
                val p = line.product
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Photo(p, Modifier.size(84.dp).clickable { go("product/${p.id}") })
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(t(p.title, p.arabicTitle()), fontWeight = FontWeight.Bold)
                            Text(money(line.subtotal))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton({ model.change(p,-1) }, Modifier.weight(1f)) { Text("−", fontSize = 22.sp) }
                                Text(line.quantity.toString())
                                IconButton({ model.change(p,1) }, Modifier.weight(1f), enabled = line.quantity < p.stock) { Text("+", fontSize = 22.sp) }
                                IconButton({ model.change(p,-p.stock) }, Modifier.weight(1f)) {
                                    Icon(Icons.Default.Delete, t("Remove ","حذف ") + p.title)
                                }
                            }
                        }
                    }
                }
            }
            if (state.lines.isNotEmpty()) item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(draft, { vm.onAction(CartUiAction.Edit(it)) }, Modifier.weight(1f), shape = round,
                            singleLine = true, label = { Text(t("Promo code","كود الخصم")) }, isError = invalid)
                        TextButton({
                            vm.onAction(CartUiAction.Apply(draft))
                            if (!vm.state.value.invalid) promo("SAVE10")
                        }) { Text(t("Apply","تطبيق")) }
                    }
                    if (invalid) Text(t("Invalid code. Try SAVE10.","كود غير صحيح. جرّب SAVE10."), color = MaterialTheme.colorScheme.error)
                    if (price.code.isNotBlank()) TextButton({ promo(""); vm.onAction(CartUiAction.Edit("")) }) { Text(t("Remove discount","إلغاء الخصم")) }
                    Totals(price)
                }
            }
        }
        if (state.lines.isNotEmpty()) Action(t("Checkout","متابعة الطلب"), state.ready) { go("delivery") }
    }
}
