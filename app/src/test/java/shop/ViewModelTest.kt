package shop.cartiva

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*
import shop.domain.*

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {
    @Before fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun release() = Dispatchers.resetMain()

    private val item = Product(1, "Bag", "", "", "", 500)
    private val store =
        object : Store {
            override val catalog = flowOf(listOf(item))

            override suspend fun refresh() = Unit

            override suspend fun login(username: String, password: String) = username

            override suspend fun load(owner: String) = Basket().change(item, 1)

            override suspend fun save(owner: String, basket: Basket) = Unit

            override suspend fun start(lines: List<Line>) =
                Session("s", "https://checkout.stripe.com/test")

            override suspend fun paid(id: String, amount: Long) = false
        }

    @Test
    fun declineRetainsCart() {
        val vm = ShopViewModel(store)
        vm.pay(false)
        assertEquals(500L, vm.state.value.basket.lines.total())
        assertTrue(vm.state.value.basket.orders.isEmpty())
    }

    @Test
    fun duplicateTapCreatesOneOrder() {
        val vm = ShopViewModel(store)
        vm.pay()
        vm.pay()
        assertEquals(1, vm.state.value.basket.orders.size)
    }

    @Test
    fun pendingStripeCannotBecomeDemo() {
        val vm = ShopViewModel(store)
        vm.stripe()
        vm.pay()
        assertTrue(vm.state.value.basket.orders.isEmpty())
        assertNotNull(vm.state.value.session)
    }
}
