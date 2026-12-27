package shop.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import shop.domain.*

@Entity
data class Article(
    @PrimaryKey val id: Int,
    val rank: Int,
    val title: String,
    val category: String,
    val description: String,
    val thumbnail: String,
    val cents: Long,
) {
    fun product() = Product(id, title, category, description, thumbnail, cents)
}

@Entity(
    primaryKeys = ["owner", "productId"],
    indices = [Index("productId")],
    foreignKeys =
        [ForeignKey(entity = Article::class, parentColumns = ["id"], childColumns = ["productId"])],
)
data class CartRow(val owner: String, val productId: Int, val quantity: Int)

@Entity(
    primaryKeys = ["owner", "productId"],
    indices = [Index("productId")],
    foreignKeys =
        [ForeignKey(entity = Article::class, parentColumns = ["id"], childColumns = ["productId"])],
)
data class Star(val owner: String, val productId: Int)

@Entity
data class Receipt(
    @PrimaryKey val ref: String,
    val owner: String,
    val method: String,
    val time: Long,
)

@Entity(
    primaryKeys = ["receipt", "productId"],
    foreignKeys =
        [
            ForeignKey(
                entity = Receipt::class,
                parentColumns = ["ref"],
                childColumns = ["receipt"],
                onDelete = ForeignKey.CASCADE,
            )
        ],
)
data class Purchased(
    val receipt: String,
    val productId: Int,
    val title: String,
    val cents: Long,
    val thumbnail: String,
    val quantity: Int,
)

data class History(
    @Embedded val order: Receipt,
    @Relation(parentColumn = "ref", entityColumn = "receipt") val items: List<Purchased>,
)

data class InCart(@Embedded val article: Article, val quantity: Int)

@Dao
abstract class Records {
    @Query("SELECT * FROM Article WHERE rank>=0 ORDER BY rank")
    abstract fun products(): Flow<List<Article>>

    @Query("UPDATE Article SET rank=-1") abstract suspend fun hide()

    @Upsert abstract suspend fun put(rows: List<Article>)

    @Transaction
    open suspend fun catalog(products: List<Product>) {
        hide()
        put(
            products.mapIndexed { i, p ->
                Article(p.id, i, p.title, p.category, p.description, p.thumbnail, p.cents)
            }
        )
    }

    @Query(
        "SELECT a.*,c.quantity FROM CartRow c JOIN Article a ON c.productId=a.id WHERE owner=:user ORDER BY a.id"
    )
    abstract suspend fun lines(user: String): List<InCart>

    @Query("SELECT productId FROM Star WHERE owner=:user")
    abstract suspend fun saved(user: String): List<Int>

    @Transaction
    @Query("SELECT * FROM Receipt WHERE owner=:user ORDER BY time DESC")
    abstract suspend fun history(user: String): List<History>

    @Query("DELETE FROM CartRow WHERE owner=:user") abstract suspend fun clearCart(user: String)

    @Query("DELETE FROM Star WHERE owner=:user") abstract suspend fun clearStars(user: String)

    @Query("DELETE FROM Receipt WHERE owner=:user") abstract suspend fun clearHistory(user: String)

    @Insert abstract suspend fun addCart(rows: List<CartRow>)

    @Insert abstract suspend fun addStars(rows: List<Star>)

    @Insert abstract suspend fun receipt(row: Receipt)

    @Insert abstract suspend fun bought(rows: List<Purchased>)

    @Transaction
    open suspend fun load(user: String) =
        Basket(
            lines(user).map { Line(it.article.product(), it.quantity) },
            saved(user).toSet(),
            history(user).map { h ->
                Order(
                    h.order.ref,
                    h.items.map {
                        Line(
                            Product(it.productId, it.title, "", "", it.thumbnail, it.cents),
                            it.quantity,
                        )
                    },
                    h.order.method,
                    h.order.time,
                )
            },
        )

    @Transaction
    open suspend fun save(user: String, b: Basket) {
        clearCart(user)
        clearStars(user)
        clearHistory(user)
        addCart(b.lines.map { CartRow(user, it.item.id, it.count) })
        addStars(b.saved.map { Star(user, it) })
        b.orders.forEach { o ->
            receipt(Receipt(o.reference, user, o.method, o.time))
            bought(
                o.lines.map {
                    Purchased(
                        o.reference,
                        it.item.id,
                        it.item.title,
                        it.item.cents,
                        it.item.thumbnail,
                        it.count,
                    )
                }
            )
        }
    }
}

@Database(
    entities = [Article::class, CartRow::class, Star::class, Receipt::class, Purchased::class],
    version = 1,
    exportSchema = false,
)
abstract class ShopDb : RoomDatabase() {
    abstract fun records(): Records
}
