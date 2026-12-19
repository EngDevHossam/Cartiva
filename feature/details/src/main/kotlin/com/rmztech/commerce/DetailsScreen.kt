package com.rmztech.commerce

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.semantics.*
import androidx.compose.foundation.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.rmztech.commerce.domain.*
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*

@Composable fun DetailsScreen(original: Product, state: ShopState, model: ShopModel) {
    val vm: DetailsViewModel = viewModel()
    val ui by vm.state.collectAsStateWithLifecycle()
    val p = collection.find { it.id == ui.selected } ?: original
    val show = ui.reviews
    Column {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box {
                val photos = p.images.orEmpty().ifEmpty { listOf(p.thumbnail) }
                if (photos.size > 1) {
                    val pager = rememberPagerState { photos.size }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        HorizontalPager(state = pager) { index ->
                            Photo(p.copy(thumbnail = photos[index]), Modifier.fillMaxWidth().height(285.dp))
                        }
                        Text("${pager.currentPage + 1} / ${photos.size}", Modifier.padding(top = 6.dp))
                    }
                } else {
                    Crossfade(p, label = "variant") { Photo(it, Modifier.fillMaxWidth().height(285.dp)) }
                }
                Box(Modifier.align(Alignment.TopEnd)) { Heart(p, state, model) }
            }
            Heading(t(p.title, p.arabicTitle()), size = 27)
            Row {
                Heading(money(p.cents), Modifier.weight(1f))
                Text("★ ${p.rating}  (${p.reviews.size})")
            }
            Text(t(p.description, p.arabicDescription()))
            if (p.id in -4..-1) {
                Text(t("Color","اللون") + " · " + t(p.title.substringBefore(' '), p.arabicTitle().substringAfter(' ')))
                Row {
                    listOf(0xFF8EA783,0xFF202020,0xFFEDDDBE,0xFFC26231).forEachIndexed { i, hex ->
                        val id = -i-1
                        IconToggleButton(p.id == id, { vm.onAction(DetailsUiAction.Color(id)) }) {
                            Spacer(Modifier.size(38.dp).border(if (p.id == id) 2.dp else 0.dp,
                                if (p.id == id) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape)
                                .padding(4.dp).background(Color(hex), CircleShape)
                                .semantics { contentDescription = collection.first { it.id == id }.title })
                        }
                    }
                }
            }
            HorizontalDivider()
            TextButton({ vm.onAction(DetailsUiAction.Reviews) }) { Text(t("Reviews","التقييمات") + " (${p.reviews.size}) " + if (show) "−" else "+") }
            if (show) p.reviews.forEachIndexed { index, comment ->
                val review = if (p.id > 0) comment else t(comment, if (index == 0) "تشطيب جميل ومطابق للصورة." else "جودة ممتازة مقابل السعر.")
                Text(review, Modifier.padding(bottom = 12.dp)) }
        }
        Box(Modifier.padding(vertical = 12.dp)) { Add(p, state, model) }
    }
}
