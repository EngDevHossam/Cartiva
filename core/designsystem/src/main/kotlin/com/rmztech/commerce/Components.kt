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
import android.graphics.Bitmap
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import coil.compose.AsyncImage
import com.rmztech.commerce.designsystem.R
import java.text.NumberFormat
import java.util.Locale

@Composable fun Photo(p: Product, modifier: Modifier) {
    val frame = modifier.clip(round).background(pale)
    if (p.id < 0) {
        val sheet = ImageBitmap.imageResource(R.drawable.collection)
        val tile = remember(sheet, p.id) {
            val index = -p.id - 1
            val w = sheet.width / 3
            val h = sheet.height / 2
            Bitmap.createBitmap(sheet.asAndroidBitmap(), index % 3 * w, index / 3 * h, w, h).asImageBitmap()
        }
        Image(tile, p.title, frame)
    } else {
        Box(frame, contentAlignment = Alignment.Center) {
            AsyncImage(p.thumbnail, p.title, Modifier.fillMaxSize(), error = androidx.compose.ui.res.painterResource(R.drawable.placeholder))
        }
    }
}

val arabic = compositionLocalOf { false }
@Composable fun t(en: String, ar: String) = if (arabic.current) ar else en
fun money(cents: Long) = NumberFormat.getCurrencyInstance(Locale.US).format(cents / 100.0)
val round = RoundedCornerShape(18.dp)
val green = Color(0xFF063F34)
val pale = Color(0xFFDDEEDD)

@Composable fun Heading(title: String, modifier: Modifier = Modifier, size: Int = 22) {
    Text(title, modifier, color = MaterialTheme.colorScheme.primary, fontSize = size.sp,
        lineHeight = (size + 5).sp, fontWeight = FontWeight.ExtraBold)
}
@Composable fun Action(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = 54.dp), enabled = enabled, shape = round) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}
