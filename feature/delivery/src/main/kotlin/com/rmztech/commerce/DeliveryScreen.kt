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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.rmztech.commerce.domain.*
@Composable private fun Choice(label: String, hint: String, selected: Boolean, select: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().clip(round).border(1.dp, if (selected) colors.primary else colors.outlineVariant, round)
        .background(if (selected) colors.primary.copy(alpha = .07f) else Color.Transparent)
        .clickable(onClick = select).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, fontWeight = FontWeight.Bold)
            Text(hint, style = MaterialTheme.typography.bodyMedium)
        }
        RadioButton(selected, null)
    }
}

@Composable fun DeliveryScreen(address: String, custom: String, express: Boolean, select: (String) -> Unit,
    save: (String) -> Unit, speed: (Boolean) -> Unit, next: () -> Unit) {
    val vm: DeliveryViewModel = viewModel()
    val ui by vm.state.collectAsStateWithLifecycle()
    val open = ui.open
    val draft = ui.draft ?: custom
    Column {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Heading(t("Delivery address","عنوان التوصيل"))
            val home = "24 Palm Street, Alexandria"
            val work = "16 Lake Drive, Alexandria"
            Choice(t("Home","المنزل"), home, address == home) { select(home) }
            Choice(t("Work","العمل"), work, address == work) { select(work) }
            if (custom.isNotBlank()) Choice(t("Other","آخر"), custom, address == custom) { select(custom) }
            OutlinedButton({ vm.onAction(DeliveryUiAction.Open(custom)) }, Modifier.fillMaxWidth()) { Text(t("+  Add or edit address","إضافة أو تعديل عنوان")) }
            Heading(t("Delivery speed","سرعة التوصيل"))
            Choice(t("Standard · Free","عادي · مجاني"), t("3–5 business days","٣–٥ أيام عمل"), !express) { speed(false) }
            Choice(t("Express","سريع") + " · " + money(800), t("1–2 business days","يوم أو يومان عمل"), express) { speed(true) }
        }
        Box(Modifier.padding(vertical = 12.dp)) { Action(t("Continue","متابعة"), address.isNotBlank(), next) }
    }
    if (open) AlertDialog(onDismissRequest = { vm.onAction(DeliveryUiAction.Close) }, title = { Text(t("Demo address","عنوان تجريبي")) },
        text = { OutlinedTextField(draft, { vm.onAction(DeliveryUiAction.Edit(it)) }, label = { Text(t("Street and city","الشارع والمدينة")) }) },
        confirmButton = { TextButton({ save(draft.trim()); select(draft.trim()); vm.onAction(DeliveryUiAction.Close) }, enabled = draft.trim().length >= 5) {
            Text(t("Save","حفظ"))
        } }, dismissButton = { TextButton({ vm.onAction(DeliveryUiAction.Close) }) { Text(t("Cancel","إلغاء")) } })
}
