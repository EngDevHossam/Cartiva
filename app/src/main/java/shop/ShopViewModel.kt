package shop.cartiva

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import shop.domain.*

enum class Page {
    Discover,
    Saved,
    Cart,
    Orders,
    Details,
    Checkout,
    Account,
}

data class State(
    val page: Page = Page.Discover,
    val owner: String = "Guest",
    val basket: Basket = Basket(),
    val items: List<Product> = emptyList(),
    val selected: Product? = null,
    val busy: Boolean = true,
    val syncing: Boolean = false,
    val offline: Boolean = false,
    val session: Session? = null,
)

@dagger.hilt.android.lifecycle.HiltViewModel
class ShopViewModel @javax.inject.Inject constructor(private val store: Store) : ViewModel() {
    private val model = MutableStateFlow(State())
    val state = model.asStateFlow()
    private val current
        get() = model.value

    init {
        viewModelScope.launch {
            store.catalog.collect { list -> model.update { it.copy(items = list) } }
        }
        task { switch("Guest") }
        refresh()
    }

    fun refresh() {
        if (current.syncing) return
        model.update { it.copy(syncing = true) }
        viewModelScope.launch {
            try {
                store.refresh()
                model.update { it.copy(offline = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                model.update { it.copy(offline = true) }
            } finally {
                model.update { it.copy(syncing = false) }
            }
        }
    }

    private fun task(error: String = "Could not save changes.", block: suspend () -> Unit) {
        model.update { it.copy(busy = true) }
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message(error)
            } finally {
                model.update { it.copy(busy = false) }
            }
        }
    }

    private val notices =
        kotlinx.coroutines.channels.Channel<Effect>(kotlinx.coroutines.channels.Channel.BUFFERED)
    val effects = notices.receiveAsFlow()

    fun message(text: String) {
        notices.trySend(Effect.Notice(text))
    }

    fun dispatch(action: Action) {
        when (action) {
            is Action.Navigate -> go(action.page, action.item)
            is Action.Quantity -> change(action.item, action.delta)
            is Action.Bookmark -> save(action.item)
            is Action.Pay -> pay(action.approved)
            Action.Reload -> refresh()
        }
    }

    fun openProduct(id: Int) {
        viewModelScope.launch {
            val product =
                state.first { it.items.isNotEmpty() && !it.busy }.items.find { it.id == id }
            if (product != null) go(Page.Details, product) else message("Product unavailable")
        }
    }

    fun go(page: Page, item: Product? = null) {
        if (!current.busy) model.update { it.copy(page = page, selected = item) }
    }

    private suspend fun switch(owner: String) {
        val previous = store.load(owner)
        model.update { it.copy(owner = owner, basket = previous, page = Page.Discover) }
    }

    fun login(name: String, password: String, register: Boolean = false) {
        if (!current.busy && current.session == null)
            task("Check username, password and API connection.") {
                if (name.isEmpty()) {
                    store.logout()
                    switch("Guest")
                } else
                    switch(
                        if (register) store.register(name, password)
                        else store.login(name, password)
                    )
            }
    }

    private suspend fun persist(next: Basket) {
        store.save(current.owner, next)
        model.update { it.copy(basket = next) }
    }

    fun change(item: Product, delta: Int) {
        if (current.session != null) return message("Finish or cancel Stripe checkout first.")
        if (!current.busy) task { persist(current.basket.change(item, delta)) }
    }

    fun save(item: Product) {
        if (!current.busy) task { persist(current.basket.toggle(item.id)) }
    }

    fun cancel() {
        if (!current.busy) model.update { it.copy(session = null) }
    }

    fun stripe() {
        if (current.busy || current.basket.lines.isEmpty() || current.session != null) return
        task("Check the Stripe test server and refresh product prices.") {
            val session = store.start(current.basket.lines)
            check(session.url.startsWith("https://checkout.stripe.com/"))
            model.update { it.copy(session = session) }
        }
    }

    fun pay(approved: Boolean = true) {
        val before = current
        if (before.busy || before.basket.lines.isEmpty()) return
        if (!approved) return message("Test payment declined. Cart kept.")
        task("Payment unconfirmed. Check status again.") {
            val session = before.session
            if (session != null) check(store.paid(session.id, before.basket.lines.total()))
            val order =
                Order(
                    session?.id ?: UUID.randomUUID().toString(),
                    before.basket.lines,
                    if (session == null) "Demo" else "Stripe test",
                    System.currentTimeMillis(),
                )
            val completed = store.submit(before.owner, before.basket, order)
            model.update { it.copy(page = Page.Orders, session = null, basket = completed) }
        }
    }
}
