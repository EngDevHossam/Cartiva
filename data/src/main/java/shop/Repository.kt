package shop.data

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import shop.core.Network
import shop.domain.*

fun createStore(context: Context, base: String): Store {
    val db =
        Room.databaseBuilder(context.applicationContext, ShopDb::class.java, "cartiva-v2.db")
            .build()
    return Repository(db.records(), Network.create(base).create(Api::class.java)) {
        context.applicationContext.assets.open("catalog.json").bufferedReader().use {
            Gson().fromJson(it, Array<Product>::class.java).toList()
        }
    }
}

internal class Repository(
    private val local: Records,
    private val api: Api,
    private val seed: () -> List<Product>,
) : Store {
    private var session: Tokens? = null
    private val writes = Mutex()
    private val catalogLock = Mutex()
    override val catalog =
        local.products().map { list -> list.map { it.product() } }.flowOn(Dispatchers.Default)

    override suspend fun refresh() =
        catalogLock.withLock {
            if (catalog.first().isEmpty()) local.catalog(withContext(Dispatchers.IO) { seed() })
            val all = mutableListOf<Product>()
            do {
                val page = api.products(all.size)
                all.addAll(page)
                check(all.size <= 10000)
            } while (page.size == 8)
            check(all.isNotEmpty())
            local.catalog(all)
        }

    private suspend fun <T> authorized(call: suspend (String) -> T): T {
        val active = checkNotNull(session)
        return try {
            call("Bearer " + active.access)
        } catch (e: HttpException) {
            if (e.code() != 401) throw e
            val next = api.auth("refresh", mapOf("refresh" to active.refresh))
            session = next
            call("Bearer " + next.access)
        }
    }

    private suspend fun auth(op: String, user: String, password: String): String {
        val next = api.auth(op, mapOf("username" to user, "password" to password))
        session = next
        return next.username
    }

    override suspend fun login(username: String, password: String) =
        auth("login", username, password)

    override suspend fun register(username: String, password: String) =
        auth("register", username, password)

    override suspend fun logout() {
        val old = session
        session = null
        if (old != null)
            try {
                api.logout(mapOf("refresh" to old.refresh))
            } catch (e: java.io.IOException) {} catch (e: HttpException) {}
    }

    override suspend fun load(owner: String): Basket {
        if (owner == "Guest") return local.load(owner)
        val b = authorized { api.basket(it) }
        local.save(owner, b)
        return b
    }

    override suspend fun save(owner: String, basket: Basket) =
        writes.withLock {
            val next =
                if (owner == "Guest") basket
                else authorized { api.save(it, basket.copy(orders = emptyList())) }
            local.save(owner, next)
        }

    override suspend fun submit(owner: String, basket: Basket, order: Order): Basket {
        if (owner == "Guest") return super.submit(owner, basket, order)
        val next =
            if (order.method == "Demo") authorized { api.demo(it) }
            else authorized { api.basket(it) }
        local.save(owner, next)
        return next
    }

    override suspend fun start(lines: List<Line>) = authorized { api.checkout(it) }

    override suspend fun paid(id: String, amount: Long) =
        authorized { api.status(it, id) }.let { it.paid && it.amount == amount }
}
