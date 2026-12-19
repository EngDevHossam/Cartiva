package com.rmztech.commerce

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rmztech.commerce.domain.*

@Composable fun CategoriesScreen(products: List<Product>, select: (String) -> Unit) {
    val categories = products.groupBy { it.category }.toSortedMap()
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)) {
        items(categories.entries.toList(), key = { it.key }) { entry ->
            ElevatedCard(onClick = { select(entry.key) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Photo(entry.value.first(), Modifier.size(80.dp))
                    Column(Modifier.weight(1f)) {
                        Heading(entry.key.replace('-', ' ').replaceFirstChar { it.uppercase() }, size = 20)
                        Text(t("${entry.value.size} products", "${entry.value.size} منتج"))
                    }
                    Text("›")
                }
            }
        }
    }
}
