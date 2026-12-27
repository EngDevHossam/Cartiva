package shop.cartiva

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import shop.domain.*

class CheckoutTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun productToReceipt() {
        val item = Product(1, "Canvas bag", "bags", "Cotton", "", 1250)
        val store =
            object : Store {
                override val catalog = flowOf(listOf(item))

                override suspend fun refresh() = Unit

                override suspend fun login(username: String, password: String) = username

                override suspend fun load(owner: String) = Basket()

                override suspend fun save(owner: String, basket: Basket) = Unit

                override suspend fun start(lines: List<Line>): Session =
                    error("Unexpected remote checkout")

                override suspend fun paid(id: String, amount: Long) = false
            }
        val vm = compose.runOnUiThread { ShopViewModel(store) }
        compose.setContent { Shop(vm) }
        compose.onNodeWithText("Canvas bag").performClick()
        compose.onNodeWithText("Add to cart", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("View cart (1)").performScrollTo().performClick()
        compose.onNodeWithText("Checkout", substring = true).performClick()
        compose.onNodeWithText("Approve demo payment").performScrollTo().performClick()
        compose.onNodeWithText("1 × Canvas bag").assertIsDisplayed()
    }
}
