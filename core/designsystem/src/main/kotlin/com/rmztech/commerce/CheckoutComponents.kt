package com.rmztech.commerce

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
@Composable fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, round).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
}

@Composable fun PairRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable fun Totals(price: Pricing) {
    PairRow(t("Subtotal","المجموع الفرعي"), money(price.subtotal))
    if (price.discount > 0) PairRow("SAVE10", "−" + money(price.discount))
    PairRow(t("Delivery","الشحن"), if (price.shipping == 0L) t("Free","مجاني") else money(price.shipping))
    HorizontalDivider()
    Row {
        Heading(t("Total","الإجمالي"), Modifier.weight(1f))
        Heading(money(price.total))
    }
}

@Composable fun Summary(lines: List<Line>) {
    for ((p, quantity) in lines) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Photo(p, Modifier.size(62.dp))
            Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text(t(p.title, p.arabicTitle()), fontWeight = FontWeight.Bold)
                Text(t("Qty: ","الكمية: ") + quantity)
            }
            Text(money(p.cents * quantity))
        }
    }
}
