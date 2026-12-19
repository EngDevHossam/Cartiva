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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.rmztech.commerce.domain.*
import androidx.compose.animation.core.*

@Composable fun HomeScreen(state: ShopState, model: ShopModel, go: (String) -> Unit) {
    val vm: HomeViewModel = viewModel()
    val ui by vm.state.collectAsStateWithLifecycle()
    ProductGrid(state, model, go, Search("", ui.category, 0, false), true,
        { vm.onAction(HomeUiAction.SelectCategory(it)) }, false) {
        OutlinedButton({ go("search") }, Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = round) {
            Icon(Icons.Default.Search, null)
            Text(t("  Search products and more","  ابحث عن المنتجات"), Modifier.weight(1f))
        }
        TextButton({ go("categories") }) { Text(t("Browse all categories", "تصفح كل الفئات")) }
        Row(Modifier.fillMaxWidth().clip(round).background(pale).clickable { go("product/-1") },
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(16.dp)) {
                Text(t("Sound\nin style","صوت\nبأناقة"), color = green, fontWeight = FontWeight.Black,
                    fontSize = 28.sp, lineHeight = 31.sp)
                Spacer(Modifier.height(12.dp))
                Text(t("Shop now","تسوّق الآن"), Modifier.background(green, CircleShape).padding(14.dp,9.dp),
                    color = Color.White, fontWeight = FontWeight.Bold)
            }
            Photo(collection.first(), Modifier.weight(1.1f).aspectRatio(1f))
        }
    }
}
