package shop.cartiva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val vm: ShopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null)
            intent.data?.lastPathSegment?.toIntOrNull()?.let(vm::openProduct)
        setContent { Shop(vm) }
    }
}

val Ink: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface
val Jade: Color
    @Composable get() = MaterialTheme.colorScheme.primary
val Mist: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant

@Composable
fun Shop(vm: ShopViewModel, dark: Boolean = isSystemInDarkTheme()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val bars = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.effects.collect { if (it is Effect.Notice) bars.showSnackbar(it.message) }
    }
    val tabs =
        listOf(
            Page.Discover to Icons.Default.Home,
            Page.Saved to Icons.Default.Favorite,
            Page.Cart to Icons.Default.ShoppingCart,
            Page.Orders to Icons.AutoMirrored.Filled.List,
        )
    fun back() = vm.go(if (s.page == Page.Checkout) Page.Cart else Page.Discover)
    BackHandler(s.page != Page.Discover) { back() }
    MaterialTheme(
        colorScheme =
            if (dark)
                darkColorScheme(
                    primary = Color(0xFF7DE8C8),
                    surface = Color(0xFF111E21),
                    background = Color(0xFF111E21),
                    surfaceVariant = Color(0xFF263539),
                    secondaryContainer = Color(0xFF165744),
                )
            else
                lightColorScheme(
                    surfaceVariant = Color(0xFFF1F4F5),
                    primary = Color(0xFF006B58),
                    onSurface = Color(0xFF162C32),
                    background = Color.White,
                    surface = Color.White,
                    secondaryContainer = Color(0xFFB6F4DD),
                    onSecondaryContainer = Color(0xFF162C32),
                )
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(bars) },
            bottomBar = {
                if (tabs.any { it.first == s.page })
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        tabs.forEach { (page, icon) ->
                            NavigationBarItem(
                                selected = s.page == page,
                                onClick = { vm.dispatch(Action.Navigate(page)) },
                                icon = { Icon(icon, null) },
                                label = {
                                    Text(
                                        page.name +
                                            if (page == Page.Cart)
                                                " (${s.basket.lines.sumOf { it.count }})"
                                            else ""
                                    )
                                },
                            )
                        }
                    }
            },
        ) { insets ->
            Column(Modifier.padding(insets).padding(horizontal = 18.dp).fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().height(62.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (tabs.none { it.first == s.page })
                        IconButton({ back() }) {
                            Text("‹", style = MaterialTheme.typography.headlineLarge)
                        }
                    Text(
                        if (s.page == Page.Discover) "Cartiva." else s.page.name,
                        Modifier.weight(1f),
                        color = Ink,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                    )
                    if (s.page != Page.Account)
                        TextButton({ vm.go(Page.Account) }) {
                            Icon(Icons.Default.Person, null)
                            Text(s.owner.take(12))
                        }
                }
                if (s.syncing || s.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (s.offline)
                    TextButton({ vm.dispatch(Action.Reload) }) {
                        Text("Offline collection · Retry")
                    }
                Crossfade(targetState = s.page, label = "destination") { destination ->
                    when (destination) {
                        Page.Discover,
                        Page.Saved -> Column(Modifier.fillMaxSize()) { Catalog(s, vm) }
                        Page.Details -> s.selected?.let { Details(it, s, vm) }
                        Page.Cart -> Cart(s, vm)
                        Page.Checkout -> Checkout(s, vm)
                        Page.Account -> Account(s, vm)
                        Page.Orders -> Orders(s)
                    }
                }
            }
        }
    }
}
