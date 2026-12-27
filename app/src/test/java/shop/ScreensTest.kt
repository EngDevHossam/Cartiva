package shop.cartiva

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.activity.ComponentActivity
import com.google.gson.Gson
import java.io.File
import kotlinx.coroutines.flow.flowOf
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.*
import shop.domain.*

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "en-rUS-w412dp-h915dp-420dpi")
class ScreensTest {
    @get:Rule val screen = createAndroidComposeRule<ComponentActivity>()

    private fun shot(name: String) {
        screen.waitForIdle()
        val image = screen.runOnIdle {
            val view = screen.activity.findViewById<android.view.View>(android.R.id.content)!!
            Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888).also { view.draw(android.graphics.Canvas(it)) }
        }
        val out = File(System.getProperty("cartiva.images"), "$name.png")
        out.parentFile!!.mkdirs()
        out.outputStream().use { check(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test
    fun shopping() {
        val products =
            RuntimeEnvironment.getApplication().assets.open("catalog.json").bufferedReader().use {
                Gson().fromJson(it, Array<Product>::class.java).toList()
            }
        val first = products.first()
        val store =
            object : Store {
                override val catalog = flowOf(products)

                override suspend fun refresh() = Unit

                override suspend fun login(username: String, password: String) = username

                override suspend fun load(owner: String) =
                    Basket().toggle(first.id).toggle(products[2].id)

                override suspend fun save(owner: String, basket: Basket) = Unit

                override suspend fun start(lines: List<Line>): Session = error("Unexpected payment")

                override suspend fun paid(id: String, amount: Long) = false
            }
        val vm = screen.runOnUiThread { ShopViewModel(store) }
        val dark = androidx.compose.runtime.mutableStateOf(false)
        screen.setContent { Shop(vm, dark.value) }
        screen.waitUntil(10000) {
            screen.onAllNodesWithText(first.title).fetchSemanticsNodes().isNotEmpty()
        }
        shot("discover")
        val hero=screen.onNodeWithText("In motion").fetchSemanticsNode().boundsInRoot
        val product=screen.onNodeWithText(first.title).fetchSemanticsNode().boundsInRoot
        Assert.assertTrue("Grid overlaps hero",product.top > hero.bottom)
        screen.runOnIdle { dark.value=true }
        shot("dark")
        screen.runOnIdle { dark.value=false }
        screen.onNodeWithText(first.title).performClick()
        screen.onNodeWithText("Add to cart", substring = true).assertExists()
        shot("product")
        screen.onNodeWithText("Add to cart", substring = true).performScrollTo().performClick()
        screen.onNodeWithText("View cart (1)").performScrollTo().performClick()
        screen.runOnIdle { vm.change(products[2], 1) }
        shot("cart")
        screen.onNodeWithText("Checkout", substring = true).performClick()
        shot("checkout")
        screen.onNodeWithText("Approve demo payment").performScrollTo().performClick()
        screen.onNodeWithText("1 × " + first.title).assertExists()
    }
}
