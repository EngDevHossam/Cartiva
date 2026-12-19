package com.rmztech.commerce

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.rmztech.commerce.domain.*
import androidx.compose.animation.core.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import androidx.paging.LoadState

@Composable private fun Loading() {
    val transition = rememberInfiniteTransition(label = "loading")
    val x by transition.animateFloat(-500f, 1500f, infiniteRepeatable(tween(1150), RepeatMode.Restart), label = "shine")
    Spacer(Modifier.fillMaxWidth().height(10.dp).clip(round).background(
        androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(pale, Color.White, pale), x, x + 450f)))
}

@Composable fun ProductGrid(state: ShopState, model: ShopModel, go: (String) -> Unit,
    params: Search, showCategories: Boolean, selectCategory: (String?) -> Unit,
    search: Boolean, header: @Composable () -> Unit) {
    val cat = params.category
    val catalog = state.catalog
    val matches = remember(catalog.products, params) { model.pages(params) }.collectAsLazyPagingItems()
    val grid = rememberLazyGridState()
    LaunchedEffect(params) { if (grid.firstVisibleItemIndex > 0) grid.scrollToItem(0) }
    LazyVerticalGrid(GridCells.Adaptive(145.dp), state = grid, contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                header()
                if (showCategories) LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(cat == null, { selectCategory(null) }, { Text(t("All","الكل")) }) }
                    items(catalog.products.map { it.category }.distinct()) { name ->
                        FilterChip(cat == name, { selectCategory(name) }, { Text(when (name) {
                            "Tech" -> t(name,"تقنية")
                            "Style" -> t(name,"أناقة")
                            else -> name.replace('-', ' ')
                        }) })
                    }
                }
                if (catalog.busy) Loading()
                else if (catalog.failure != null) Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(failureLabel(catalog.failure), Modifier.weight(1f))
                    TextButton(model::refresh) { Text(t("Retry","إعادة المحاولة")) }
                }
                Heading(if (search) t("${matches.itemCount} results","${matches.itemCount} نتيجة") else t("Popular picks","مختاراتنا"))
                if (matches.loadState.refresh is LoadState.Error || matches.loadState.append is LoadState.Error)
                    TextButton({ matches.retry() }) { Text(t("Retry loading products","إعادة تحميل المنتجات")) }
                else if (matches.itemCount == 0 && matches.loadState.refresh is LoadState.NotLoading && !catalog.busy) Text(t("No matches. Try another search or filter.","لا توجد نتائج. غيّر البحث أو الفلتر."))
            }
        }
        items(count = matches.itemCount, key = matches.itemKey { it.id }) { index ->
            val p = matches[index]
            if (p == null) {
                Spacer(Modifier.fillMaxWidth().aspectRatio(1f).background(pale, round))
                return@items
            }
            Column(Modifier.clip(round).clickable { go("product/${p.id}") }) {
                Box {
                    Photo(p, Modifier.fillMaxWidth().aspectRatio(1f))
                    Box(Modifier.align(Alignment.TopEnd)) { Heart(p, state, model) }
                }
                Text(t(p.title, p.arabicTitle()), Modifier.padding(top = 7.dp, start = 4.dp), maxLines = 2,
                    overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Text(money(p.cents), Modifier.padding(start = 4.dp))
            }
        }
    }
}

@Composable private fun failureLabel(failure: com.rmztech.commerce.common.Failure) = when (failure) {
    com.rmztech.commerce.common.Failure.OFFLINE -> t("Offline catalog","كتالوج بدون إنترنت")
    com.rmztech.commerce.common.Failure.TIMEOUT -> t("Connection timed out","انتهت مهلة الاتصال")
    com.rmztech.commerce.common.Failure.SERVER -> t("Server unavailable","الخادم غير متاح")
    com.rmztech.commerce.common.Failure.RATE_LIMIT -> t("Try again later","حاول لاحقًا")
    com.rmztech.commerce.common.Failure.INVALID_RESPONSE -> t("Invalid catalog data","بيانات المنتجات غير صالحة")
    com.rmztech.commerce.common.Failure.STORAGE -> t("Could not update local data","تعذر تحديث البيانات")
}
