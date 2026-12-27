package shop.domain

import kotlinx.coroutines.flow.Flow

data class Product(
    val id: Int,
    val title: String,
    val category: String,
    val description: String,
    val thumbnail: String,
    val cents: Long,
)

data class Line(val item: Product, val count: Int) {
    init {
        require(count in 1..99 && item.cents > 0)
    }

    val subtotal
        get() = item.cents * count
}

fun List<Line>.total() = sumOf { it.subtotal }

data class Order(val reference: String, val lines: List<Line>, val method: String, val time: Long)

data class Basket(
    val lines: List<Line> = emptyList(),
    val saved: Set<Int> = emptySet(),
    val orders: List<Order> = emptyList(),
) {
    fun change(item: Product, delta: Int): Basket {
        val n = ((lines.find { it.item.id == item.id }?.count ?: 0) + delta).coerceIn(0, 99)
        val rest = lines.filterNot { it.item.id == item.id }
        return copy(lines = if (n == 0) rest else (rest + Line(item, n)).sortedBy { it.item.id })
    }

    fun toggle(id: Int) = copy(saved = if (id in saved) saved - id else saved + id)

    fun complete(order: Order): Basket {
        require(
            lines.isNotEmpty() &&
                order.lines == lines &&
                orders.none { it.reference == order.reference }
        )
        return copy(lines = emptyList(), orders = listOf(order) + orders)
    }
}

data class Session(val id: String, val url: String)

interface Store {
    val catalog: Flow<List<Product>>

    suspend fun refresh()

    suspend fun register(username: String, password: String): String =
        error("Registration unavailable")

    suspend fun logout() {}

    suspend fun submit(owner: String, basket: Basket, order: Order): Basket =
        basket.complete(order).also { save(owner, it) }

    suspend fun login(username: String, password: String): String

    suspend fun load(owner: String): Basket

    suspend fun save(owner: String, basket: Basket)

    suspend fun start(lines: List<Line>): Session

    suspend fun paid(id: String, amount: Long): Boolean
}
