package com.rmztech.commerce

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.semantics.*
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
import androidx.compose.animation.core.*

@Composable fun WishlistScreen(state: ShopState, model: ShopModel, go: (String) -> Unit) {
    val vm: WishlistViewModel = viewModel()
    val ui by vm.state.collectAsStateWithLifecycle()
    val products = state.catalog.products.filter { it.id.toString() in state.favorites }
    val saved = if (ui.byPrice) products.sortedBy { it.cents } else products
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text(t("${saved.size} saved items","${saved.size} منتجات محفوظة")) }
        if (saved.size > 1) item {
            FilterChip(ui.byPrice, { vm.onAction(WishlistUiAction.ToggleSort) }, { Text(t("Lowest price first","الأرخص أولًا")) })
        }
        if (saved.isEmpty()) item { Action(t("Browse products","تصفّح المنتجات")) { go("home") } }
        items(saved, key = { it.id }) { p ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Photo(p, Modifier.fillParentMaxWidth(.34f).aspectRatio(1f).clickable { go("product/${p.id}") })
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(t(p.title, p.arabicTitle()), Modifier.weight(1f).clickable { go("product/${p.id}") }, fontWeight = FontWeight.Bold)
                        Heart(p, state, model)
                    }
                    Text(money(p.cents), Modifier.padding(bottom = 8.dp))
                    Add(p, state, model)
                }
            }
        }
    }
}
