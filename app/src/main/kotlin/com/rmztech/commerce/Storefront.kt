package com.rmztech.commerce

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.rmztech.commerce.domain.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import androidx.navigation.navDeepLink
import android.net.Uri
import android.os.Build
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

@Composable
fun Storefront(model: ShopModel, auth: AuthViewModel, settingsModel: SettingsViewModel, settings: ShopSettings, ar: Boolean) {
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val account by auth.account.collectAsStateWithLifecycle()
    val authUi by auth.state.collectAsStateWithLifecycle()
    val orders by model.orders.collectAsStateWithLifecycle()
    val start = rememberSaveable { if (settings.onboarded) "home" else "onboarding" }
    val state by model.state.collectAsStateWithLifecycle()
    val receipt by model.lastOrder.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: start
    val tabs = Routes.tabs
    val analytics = remember { Analytics { pattern ->
        if (BuildConfig.DEBUG) android.util.Log.d("CommerceAnalytics", "screen=" + pattern)
    } }
    LaunchedEffect(route) { analytics.screen(route) }
    val titles = listOf(t("Home","الرئيسية"), t("Search","البحث"), t("Saved","المفضلة"), t("Bag","السلة"), t("Account","الحساب"))
    val icons = listOf(Icons.Default.Home, Icons.Default.Search, Icons.Default.FavoriteBorder, Icons.Default.ShoppingCart, Icons.Default.Person)
    var code by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("24 Palm Street, Alexandria") }
    var custom by rememberSaveable { mutableStateOf("") }
    var express by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf(false) }
    var card by rememberSaveable { mutableStateOf(false) }
    val price = Pricing(state.total, express, code, card)
    fun go(target: String) {
        nav.navigate(target) {
            if (route == "onboarding" && target == "home") popUpTo("onboarding") { inclusive = true }
            else if (target in tabs || target == "confirmed") popUpTo("home")
            launchSingleTop = true
        }
    }
    val title = when (route) {
        "home" -> "Commerce"
        "search" -> titles[1]
        "saved" -> titles[2]
        "bag" -> t("My bag","سلتي")
        "delivery" -> t("Delivery","التوصيل")
        "review" -> t("Review order","مراجعة الطلب")
        "profile" -> t("My account", "حسابي")
        "settings" -> t("Settings", "الإعدادات")
        "login" -> t("Sign in", "الدخول")
        "register" -> t("Register", "التسجيل")
        "forgot" -> t("Reset password", "استعادة كلمة المرور")
        "otp" -> t("Verification", "التحقق")
        "categories", "category/{name}" -> t("Categories", "الفئات")
        "orders" -> t("Orders", "الطلبات")
        "order/{id}" -> t("Order details", "تفاصيل الطلب")
        "tracking/{id}" -> t("Tracking", "التتبع")
        "notifications" -> t("Notifications", "الإشعارات")
        "payment" -> t("Payment", "الدفع")
        "product/{id}" -> t("Product", "المنتج")
        else -> ""
    }
    Scaffold(topBar = {
        if (route !in listOf("confirmed", "onboarding")) Row(Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp,6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (route !in tabs) IconButton({ nav.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, t("Back","رجوع"))
            }
            Heading(title, Modifier.weight(1f), if (route in tabs) 29 else 23)
            if (route == "home") TextButton({ settingsModel.dispatch(SettingsAction.Language(!ar)) }) { Text(t("عربي","EN")) }
            if (route == "home" || route == "product/{id}") IconButton({ go("bag") }) {
                BadgedBox(badge = { if (state.count > 0) Badge { Text(state.count.toString()) } }) {
                    Icon(Icons.Default.ShoppingCart, titles[3])
                }
            }
        }
    }, bottomBar = {
        if (route in tabs) NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
            tabs.forEachIndexed { i, tab ->
                NavigationBarItem(route == tab, { if (route != tab) go(tab) },
                    icon = { Icon(icons[i], null) }, label = { Text(titles[i]) })
            }
        }
    }) { padding ->
        NavHost(nav, start, Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            composable("onboarding") { OnboardingScreen { settingsModel.dispatch(SettingsAction.FinishIntro); go("home") } }
            composable("home") { HomeScreen(state, model, ::go) }
            composable("profile") {
                ProfileScreen(account, authUi.busy, authUi.failed, { auth.dispatch(AuthAction.Clear); go("login") },
                    { auth.dispatch(AuthAction.Logout) }, { auth.dispatch(AuthAction.Refresh) }, ::go)
            }
            composable("login") { LoginScreen(auth, ::go) }
            composable("register") { RegisterScreen(auth, ::go) }
            composable("forgot") { ForgotPasswordScreen(::go) }
            composable("otp") { OtpScreen(::go) }
            composable("settings") {
                Column(Modifier.fillMaxSize()) {
                    if (Build.VERSION.SDK_INT >= 33) TextButton({
                        permission.launch("android.permission.POST_NOTIFICATIONS")
                    }) { Text(t("Allow system order notifications", "السماح بإشعارات الطلبات")) }
                    SettingsScreen(settings, ar, settingsModel)
                }
            }
            composable("categories") { CategoriesScreen(state.catalog.products) { go("category/" + Uri.encode(it)) } }
            composable("category/{name}") { dest -> SearchScreen(state, model, ::go, dest.arguments?.getString("name")) }
            composable("orders") { OrdersScreen(orders, ::go) }
            composable("order/{id}") { dest -> OrderDetailsScreen(orders.find { it.number == dest.arguments?.getString("id")?.toLongOrNull() }, ::go) }
            composable("tracking/{id}") { dest -> OrderTrackingScreen(orders.find { it.number == dest.arguments?.getString("id")?.toLongOrNull() }) }
            composable("notifications") { NotificationsScreen(orders, settings.orderAlerts, ::go) }
            composable("search") { SearchScreen(state, model, ::go) }
            composable("saved") { WishlistScreen(state, model, ::go) }
            composable(Routes.PRODUCT, deepLinks = listOf(navDeepLink { uriPattern = Routes.PRODUCT_LINK })) { dest ->
                val id = dest.arguments?.getString("id")?.toIntOrNull()
                val product = state.catalog.products.find { it.id == id }
                if (product != null) DetailsScreen(product, state, model)
                else Text(t("Product unavailable","المنتج غير متاح"))
            }
            composable("bag") { CartScreen(state, model, price, { code = it }, ::go) }
            composable("delivery") {
                DeliveryScreen(address, custom, express, { address = it }, { custom = it }, { express = it }) {
                    error = false
                    go("payment")
                }
            }
            composable("payment") { PaymentScreen(card, { card = it }) { go("review") } }
            composable("review") {
                ReviewScreen(state, price, address, error, { nav.popBackStack("delivery", false) }, { nav.popBackStack() }) {
                    model.checkout(state, address, it) { success ->
                        if (success) {
                            code = ""
                            express = false
                            card = false
                            if (settings.orderAlerts) model.lastOrder.value?.let {
                                runCatching { OrderNotifier.show(context, it, ar) }
                            }
                            go("confirmed")
                        } else error = true
                    }
                }
            }
            composable("confirmed") { ConfirmationScreen(receipt) { go("home") } }
        }
    }
}
