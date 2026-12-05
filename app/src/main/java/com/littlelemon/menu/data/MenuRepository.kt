package com.littlelemon.menu.data

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.room.Room
import androidx.room.withTransaction
import com.littlelemon.menu.R
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

enum class MenuCategory(val label: String) {
    APPETIZERS("Appetizers"), SALADS("Salads"), BEVERAGES("Beverages")
}

enum class MenuSortOption(val label: String) {
    DEFAULT("Recommended"), NAME("Name (A–Z)"), PRICE("Price (low to high)")
}

data class Dish(
    val id: String,
    val name: String,
    val summary: String,
    val description: String,
    val priceCents: Int,
    val category: MenuCategory,
    val ingredients: List<String>,
    val allergens: String,
    @DrawableRes val imageRes: Int
) {
    companion object {
        const val CURRENCY_CODE = "USD"
        const val CENTS_PER_UNIT = 100
    }

    val formattedPrice: String
        get() = NumberFormat.getCurrencyInstance(Locale.US).apply {
            currency = Currency.getInstance(CURRENCY_CODE)
        }.format(priceCents.toDouble() / CENTS_PER_UNIT)
}

/** HTTP -> deserialization -> Room. Both menu and details observe the stored rows. */
object MenuRepository {
    const val MENU_URL = "https://raw.githubusercontent.com/Meta-Mobile-Developer-PC/Working-With-Data-API/main/menu-items-by-category.json"
    private const val DATABASE_NAME = "little-lemon-menu.db"
    private val json = Json { ignoreUnknownKeys = true }
    private val client = HttpClient(Android) {
        expectSuccess = true
        engine {
            connectTimeout = 15_000
            socketTimeout = 15_000
        }
    }

    @Volatile private var instance: MenuDatabase? = null

    private fun database(context: Context): MenuDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, MenuDatabase::class.java, DATABASE_NAME
            ).build().also { instance = it }
        }

    fun observeDishes(context: Context): Flow<List<Dish>> =
        database(context).menuDao().observeAll().map { rows -> rows.map { it.toDish() } }

    suspend fun refresh(context: Context) {
        // Raw GitHub serves text/plain; explicitly decode the received JSON text.
        val response = json.decodeFromString<MenuResponse>(client.get(MENU_URL).bodyAsText())
        val rows = response.menu.map { item ->
            val category = MenuCategory.entries.first { it.label == item.category.title }
            val cents = item.price.toBigDecimal().movePointRight(2).intValueExact()
            require(cents >= 0) { "Invalid menu price" }
            MenuItemEntity(item.id, item.title, cents, category.name)
        }
        require(rows.map { it.id }.distinct().size == rows.size) { "Duplicate menu IDs" }
        val db = database(context)
        // Parse first, then replace atomically so failures leave cached data intact.
        db.withTransaction {
            db.menuDao().clear()
            db.menuDao().insertAll(rows)
        }
    }

    fun findById(id: String?, source: List<Dish>): Dish? = source.firstOrNull { it.id == id }

    fun searchByName(query: String, source: List<Dish>): List<Dish> =
        source.filter { it.name.contains(query.trim(), ignoreCase = true) }

    fun inCategories(categories: Set<MenuCategory>, source: List<Dish>): List<Dish> =
        source.filter { categories.isEmpty() || it.category in categories }

    fun sortDishes(source: List<Dish>, order: MenuSortOption): List<Dish> = when (order) {
        MenuSortOption.DEFAULT -> source
        MenuSortOption.NAME -> source.sortedBy { it.name.lowercase(Locale.ROOT) }
        MenuSortOption.PRICE -> source.sortedBy { it.priceCents }
    }

    private fun MenuItemEntity.toDish(): Dish = Dish(
        id = id.toString(),
        name = title,
        summary = when (MenuCategory.valueOf(category)) {
            MenuCategory.APPETIZERS -> "A flavorful start to your meal."
            MenuCategory.SALADS -> "A fresh salad to brighten your day."
            MenuCategory.BEVERAGES -> "A refreshing drink to enjoy with your meal."
        },
        description = "",
        priceCents = priceCents,
        category = MenuCategory.valueOf(category),
        ingredients = emptyList(),
        allergens = "",
        // The API supplies no images. Reuse matching existing photos, otherwise the logo.
        imageRes = when (title.lowercase(Locale.ROOT)) {
            "hummus" -> R.drawable.hummus
            "greek", "greek salad" -> R.drawable.greek_salad
            else -> R.drawable.lemon_icon
        }
    )
}
