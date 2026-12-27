package shop.data

import androidx.room.Room
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import okhttp3.mockwebserver.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.Config
import shop.domain.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class RepositoryTest {
    private lateinit var db: ShopDb
    private val item = Product(7, "Bag", "bags", "", "", 100)

    @Before
    fun init() {
        db =
            Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), ShopDb::class.java)
                .allowMainThreadQueries()
                .build()
    }

    @After
    fun close() {
        db.close()
    }

    @Test
    fun cacheSurvivesServerFailure() {
        MockWebServer().use { server ->
            val repo = Repository(db.records(), mockApi(server)) { listOf(item) }
            server.enqueue(
                MockResponse()
                    .setBody(
                        """[{"id":7,"title":"Hat","cents":1999,"category":"wear","description":"Cap","thumbnail":"url"}]"""
                    )
            )
            server.enqueue(MockResponse().setResponseCode(500))
            runBlocking {
                repo.refresh()
                assertTrue(runCatching { repo.refresh() }.isFailure)
                assertEquals(1999L, repo.catalog.first().single().cents)
            }
        }
    }

    @Test
    fun separateProfilesAndSnapshots() {
        runBlocking {
            val dao = db.records()
            dao.catalog(listOf(item))
            val original = Basket().change(item, 2).toggle(7)
            dao.save("Guest", original)
            assertEquals(Basket(), dao.load("alice"))
            assertEquals(original, dao.load("Guest"))
            dao.save("Guest", original.complete(Order("order", original.lines, "Demo", 0)))
            dao.catalog(listOf(item.copy(cents = 300)))
            assertEquals(200L, dao.load("Guest").orders.single().lines.total())
        }
    }

    @Test
    fun rotatesTokenAfter401() {
        MockWebServer().use { server ->
            val repo = Repository(db.records(), mockApi(server)) { listOf(item) }
            for (i in listOf(0, 1, 2, 3)) server.enqueue(
                when (i) {
                    1 -> MockResponse().setResponseCode(401)
                    3 -> MockResponse().setBody("""{"lines":[],"saved":[],"orders":[]}""")
                    else ->
                        MockResponse()
                            .setBody("""{"username":"alice","access":"a$i","refresh":"r$i"}""")
                }
            )
            runBlocking { repo.load(repo.login("alice", "password")) }
            server.takeRequest()
            assertEquals("Bearer a0", server.takeRequest().getHeader("Authorization"))
            assertEquals("/auth/refresh", server.takeRequest().path)
            assertEquals("Bearer a2", server.takeRequest().getHeader("Authorization"))
        }
    }
}
