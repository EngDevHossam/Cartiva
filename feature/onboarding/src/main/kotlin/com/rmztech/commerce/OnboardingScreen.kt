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

@Composable fun OnboardingScreen(done: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val headings = listOf(t("Discover your favorites", "اكتشف مفضلاتك"), t("Shop even offline", "تسوّق دون اتصال"), t("Checkout confidently", "أكمل الشراء بثقة"))
    val descriptions = listOf(t("Explore curated products and save what you love.", "استكشف المنتجات واحفظ ما تحب."),
        t("Your cached catalog, bag and favorites stay on your device.", "تبقى المنتجات المخزنة والسلة والمفضلة على جهازك."),
        t("Try delivery and simulated checkout. No real charges.", "جرّب التوصيل والدفع التجريبي دون خصم حقيقي."))
    Column(Modifier.fillMaxSize().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(done) { Text(t("Skip", "تخطي")) }
        }
        Photo(collection[page], Modifier.fillMaxWidth().weight(1f))
        LinearProgressIndicator(progress = { (page + 1) / 3f }, modifier = Modifier.fillMaxWidth())
        Heading(headings[page], size = 28)
        Text(descriptions[page])
        Action(if (page == 2) t("Start shopping", "ابدأ التسوق") else t("Next", "التالي")) {
            if (page == 2) done() else page++
        }
    }
}
