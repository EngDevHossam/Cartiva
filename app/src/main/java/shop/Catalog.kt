package shop.cartiva

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.*
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import java.util.Locale
import shop.domain.Product

fun Long.usd() = String.format(Locale.US, "$%,d.%02d", this / 100, this % 100)

@Composable
fun ProductImage(p: Product, modifier: Modifier) {
    val asset =
        when (p.id) {
            78 -> R.drawable.p78
            79 -> R.drawable.p79
            80 -> R.drawable.p80
            81 -> R.drawable.p81
            82 -> R.drawable.p82
            83 -> R.drawable.p83
            84 -> R.drawable.p84
            85 -> R.drawable.p85
            86 -> R.drawable.p86
            87 -> R.drawable.p87
            88 -> R.drawable.p88
            89 -> R.drawable.p89
            90 -> R.drawable.p90
            91 -> R.drawable.p91
            92 -> R.drawable.p92
            93 -> R.drawable.p93
            94 -> R.drawable.p94
            95 -> R.drawable.p95
            96 -> R.drawable.p96
            97 -> R.drawable.p97
            98 -> R.drawable.p98
            99 -> R.drawable.p99
            100 -> R.drawable.p100
            else -> null
        }
    if (asset != null) Image(painterResource(asset), p.title, modifier)
    else AsyncImage(p.thumbnail, p.title, modifier)
}

@Composable
fun Photo(p: Product, s: State, vm: ShopViewModel, height: Int) {
    Box(Modifier.fillMaxWidth().height(height.dp).background(Mist, RoundedCornerShape(20.dp))) {
        ProductImage(p, Modifier.fillMaxSize().padding(16.dp))
        IconButton({ vm.dispatch(Action.Bookmark(p)) }, Modifier.align(Alignment.TopEnd)) {
            val saved = p.id in s.basket.saved
            Icon(
                if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                if (saved) "Unsave" else "Save",
                tint = if (saved) Jade else Ink,
            )
        }
    }
}

@Composable
fun Catalog(s: State, vm: ShopViewModel) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }
    val visible =
        s.items.filter {
            (s.page != Page.Saved || it.id in s.basket.saved) &&
                it.title.contains(query.trim(), true) &&
                (category == "All" || it.category == category)
        }
    val products =
        remember(visible) {
                Pager(PagingConfig(pageSize = 6, initialLoadSize = 8, enablePlaceholders = false)) {
                        CatalogPage(visible)
                    }
                    .flow
            }
            .collectAsLazyPagingItems()
    OutlinedTextField(
        query,
        { query = it },
        Modifier.fillMaxWidth(),
        singleLine = true,
        leadingIcon = { Icon(Icons.Default.Search, null) },
        placeholder = { Text("Search products") },
        shape = RoundedCornerShape(18.dp),
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(listOf("All") + s.items.map { it.category }.distinct()) { name ->
            FilterChip(
                category == name,
                { category = name },
                { Text(name.replace('-', ' ').replaceFirstChar { it.uppercase() }) },
            )
        }
    }
    if (visible.isEmpty() && !s.syncing)
        Text(if (s.page == Page.Saved) "No saved items match." else "No products match.")
    if (s.page == Page.Discover && query.isBlank() && category == "All" && s.items.isNotEmpty()) {
        val feature = s.items.firstOrNull { it.id == 90 } ?: s.items.first()
        Row(
            Modifier.fillMaxWidth()
                .padding(vertical = 5.dp)
                .background(Color(0xFF123E38), RoundedCornerShape(22.dp))
                .clickable { vm.dispatch(Action.Navigate(Page.Details, feature)) }
                .padding(start = 19.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "THE EDIT    /    01",
                    color = Color(0xFFAAF2C9),
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "In motion",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                )
                Text("Shop the look  ↗", color = Color.White, fontSize = 13.sp)
            }
            ProductImage(feature, Modifier.size(128.dp))
        }
    }
    Row(
        Modifier.fillMaxWidth().padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (s.page == Page.Saved) "Your picks"
            else if (query.isBlank()) "Collection" else "Matches",
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Text("${visible.size} items", color = Jade, style = MaterialTheme.typography.labelLarge)
    }
    LazyVerticalGrid(
        GridCells.Adaptive(145.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
    ) {
        items(products.itemCount, key = products.itemKey { it.id }) { index ->
            val p = products[index] ?: return@items
            Column(Modifier.clickable { vm.dispatch(Action.Navigate(Page.Details, p)) }) {
                Photo(p, s, vm, 155)
                Text(
                    p.title,
                    Modifier.padding(top = 9.dp),
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        p.cents.usd(),
                        Modifier.weight(1f),
                        fontWeight = FontWeight.Bold,
                        color = Jade,
                    )
                    FilledIconButton({ vm.dispatch(Action.Quantity(p, 1)) }) {
                        Icon(Icons.Default.Add, "Add ${p.title}")
                    }
                }
            }
        }
    }
}

@Composable
fun Details(p: Product, s: State, vm: ShopViewModel) {
    Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Photo(p, s, vm, 290)
        Text(p.category.uppercase(), color = Jade, style = MaterialTheme.typography.labelMedium)
        Text(p.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(p.description, style = MaterialTheme.typography.bodyLarge)
        Button({ vm.dispatch(Action.Quantity(p, 1)) }, Modifier.fillMaxWidth(), enabled = !s.busy) {
            Text("Add to cart  ·  ${p.cents.usd()}")
        }
        OutlinedButton({ vm.go(Page.Cart) }, Modifier.fillMaxWidth()) {
            Text("View cart (${s.basket.lines.sumOf { it.count }})")
        }
    }
}
