package com.rmztech.commerce

import androidx.compose.ui.semantics.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import com.rmztech.commerce.domain.*
import androidx.compose.animation.core.*

@Composable fun Heart(p: Product, s: ShopState, model: ShopModel) {
    val active = p.id.toString() in s.favorites
    IconToggleButton(active, { model.favorite(p.id.toString()) }) {
        Icon(if (active) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            t("Save ","حفظ ") + p.title, tint = green, modifier = Modifier.background(pale.copy(alpha = .85f), CircleShape).padding(2.dp))
    }
}

@Composable fun Add(p: Product, state: ShopState, model: ShopModel) {
    val qty = state.basket.items[p.id] ?: 0
    val label = when {
        p.stock == 0 -> t("Sold out","نفد المخزون")
        qty >= p.stock -> t("Stock limit","بلغت حد المخزون")
        else -> t("Add to bag","أضف للسلة") + if (qty > 0) "  ($qty)" else ""
    }
    Action(label, qty < p.stock) { model.change(p, 1) }
}
