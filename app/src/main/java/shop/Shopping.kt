package shop.cartiva

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date
import shop.domain.*

@Composable
fun Cart(s: State, vm: ShopViewModel) {
    val lines = s.basket.lines
    Column {
        if (lines.isEmpty()) {
            Text("Your cart is empty.")
            Button({ vm.go(Page.Discover) }) { Text("Explore products") }
            return@Column
        }
        LazyColumn(Modifier.weight(1f)) {
            items(lines, key = { it.item.id }) { (item, count) ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProductImage(
                        item,
                        Modifier.size(90.dp)
                            .background(Mist, MaterialTheme.shapes.large)
                            .padding(6.dp),
                    )
                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton({ vm.change(item, -1) }) { Text("−") }
                            Text(count.toString())
                            TextButton({ vm.change(item, 1) }) { Text("+") }
                        }
                        Text((item.cents * count).usd(), color = Jade)
                    }
                }
                HorizontalDivider()
            }
        }
        Surface(color = Mist, shape = MaterialTheme.shapes.large) {
            Column(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Order summary", fontWeight = FontWeight.Bold)
                Row {
                    Text("Shipping", Modifier.weight(1f))
                    Text("Free", color = Jade)
                }
                Row {
                    Text("Total", Modifier.weight(1f))
                    Text(lines.total().usd(), fontWeight = FontWeight.Bold)
                }
            }
        }
        Button({ vm.go(Page.Checkout) }, Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Text("Checkout  ·  ${lines.total().usd()}")
        }
    }
}

@Composable
fun Checkout(s: State, vm: ShopViewModel) {
    val handler = LocalUriHandler.current
    Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("TEST MODE   /   USD", color = Jade, style = MaterialTheme.typography.labelLarge)
        Text(s.basket.lines.total().usd(), style = MaterialTheme.typography.displaySmall)
        Text("No real charges. No items will be shipped.")
        s.basket.lines.forEach { line ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProductImage(
                    line.item,
                    Modifier.size(60.dp).background(Mist, MaterialTheme.shapes.medium).padding(4.dp),
                )
                Text("${line.count} × ${line.item.title}", Modifier.padding(10.dp).weight(1f))
                Text(line.subtotal.usd(), fontWeight = FontWeight.Bold)
            }
        }
        HorizontalDivider()
        val pending = s.session
        if (pending == null) {
            Button({ vm.dispatch(Action.Pay(true)) }, Modifier.fillMaxWidth(), enabled = !s.busy) {
                Text("Approve demo payment")
            }
            OutlinedButton(
                { vm.dispatch(Action.Pay(false)) },
                Modifier.fillMaxWidth(),
                enabled = !s.busy,
            ) {
                Text("Simulate decline")
            }
            if (s.owner != "Guest") {
                Text("Stripe sandbox · Test credentials only")
                OutlinedButton(vm::stripe, Modifier.fillMaxWidth(), enabled = !s.busy) {
                    Text("Create Stripe checkout")
                }
            }
        } else {
            Text("Complete the test in your browser, then return here to verify.")
            Button({
                runCatching { handler.openUri(pending.url) }
                    .onFailure { vm.message("Browser unavailable") }
            }) {
                Text("Open Stripe")
            }
            Button({ vm.dispatch(Action.Pay(true)) }, enabled = !s.busy) { Text("Verify payment") }
            TextButton(vm::cancel) { Text("Discard local session") }
        }
    }
}

@Composable
fun Orders(s: State) {
    if (s.basket.orders.isEmpty()) Text("Confirmed test orders will appear here.")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(s.basket.orders, key = { it.reference }) { order ->
            Surface(color = Mist, shape = MaterialTheme.shapes.large) {
                Column(
                    Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("${order.method}  ·  #${order.reference.takeLast(8)}", color = Jade)
                    Text(DateFormat.getDateTimeInstance().format(Date(order.time)))
                    order.lines.forEach { Text("${it.count} × ${it.item.title}") }
                    Text(order.lines.total().usd(), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun Account(s: State, vm: ShopViewModel) {
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(
        Modifier.verticalScroll(rememberScrollState()).imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Shopping as ${s.owner}", style = MaterialTheme.typography.titleLarge)
        Text("Guest orders stay here. Sign in to sync your personal cart and orders.")
        if (s.session != null) Text("Finish Stripe checkout before switching profiles.")
        else if (s.owner == "Guest") {
            Text(
                "Use a test username (3–32 letters, digits or underscores) and a password of 8+ characters."
            )
            OutlinedTextField(name, { name = it }, label = { Text("Username") }, singleLine = true)
            OutlinedTextField(
                password,
                { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
            )
            Button(
                { vm.login(name.trim(), password) },
                enabled = !s.busy && name.isNotBlank() && password.isNotEmpty(),
            ) {
                Text("Sign in")
            }
            OutlinedButton(
                { vm.login(name.trim(), password, true) },
                enabled = !s.busy && name.isNotBlank() && password.length >= 8,
            ) {
                Text("Create account")
            }
        } else Button({ vm.login("", "") }) { Text("Sign out") }
        TextButton(vm::refresh) { Text("Refresh catalog") }
    }
}
