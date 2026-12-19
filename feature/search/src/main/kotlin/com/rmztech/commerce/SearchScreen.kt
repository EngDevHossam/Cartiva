package com.rmztech.commerce

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

@Composable fun SearchScreen(state: ShopState, model: ShopModel, go: (String) -> Unit, initialCategory: String? = null) {
    val vm: SearchViewModel = viewModel()
    val ui by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(initialCategory) { if (initialCategory != null) vm.onAction(SearchUiAction.Category(initialCategory)) }
    val (query, applied, cat, sort, stock, filters) = ui
    var sortMenu by remember { mutableStateOf(false) }
    val sorts = listOf(t("Relevance","الصلة"), t("Price ↑","السعر ↑"), t("Price ↓","السعر ↓"), t("Rating","التقييم"))
    ProductGrid(state, model, go, Search(applied, cat, sort, stock), filters,
        { vm.onAction(SearchUiAction.Category(it)) }, true) {
        OutlinedTextField(query, { vm.onAction(SearchUiAction.Text(it)) }, Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text(t("Search products","ابحث عن منتجات")) }, shape = round,
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = { IconButton({ vm.onAction(SearchUiAction.Text("")) }) { Icon(Icons.Default.Close, t("Clear","مسح")) } })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) {
                OutlinedButton({ sortMenu = true }, Modifier.fillMaxWidth()) { Text(sorts[sort]) }
                DropdownMenu(sortMenu, { sortMenu = false }) {
                    sorts.forEachIndexed { i, title ->
                        DropdownMenuItem({ Text(title) }, { vm.onAction(SearchUiAction.Sort(i)); sortMenu = false })
                    }
                }
            }
            OutlinedButton({ vm.onAction(SearchUiAction.Filters) }, Modifier.weight(1f)) {
                Text(t("Filter","تصفية") + if (stock || cat != null) " •" else "")
            }
        }
        if (filters) FilterChip(stock, { vm.onAction(SearchUiAction.Stock) }, { Text(t("In stock only","المتاح فقط")) })
    }
}
