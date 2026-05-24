package com.example.data.db

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Int): ProductEntity?

    @Query("SELECT * FROM products WHERE barcode = :barcode")
    suspend fun getProductByBarcode(barcode: String): ProductEntity?

    @Query("SELECT * FROM products WHERE isFeatured = 1")
    fun getFeaturedProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isNewArrival = 1")
    fun getNewArrivals(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE category = :category ORDER BY name ASC")
    fun getProductsByCategory(category: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun searchProducts(query: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE stockQuantity <= 5 ORDER BY stockQuantity ASC")
    fun getLowStockProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("UPDATE products SET stockQuantity = :stock WHERE id = :id")
    suspend fun updateStock(id: Int, stock: Int)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE phone = :phone")
    suspend fun getCustomerByPhone(phone: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Query("UPDATE customers SET points = points + :pointsGained WHERE id = :id")
    suspend fun addPoints(id: Int, pointsGained: Int)

    @Query("UPDATE customers SET points = :points WHERE id = :id")
    suspend fun setPoints(id: Int, points: Int)

    @Delete
    suspend fun deleteCustomer(customer: CustomerEntity)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getOrderById(id: Int): OrderEntity?

    @Query("SELECT * FROM orders WHERE customerPhone = :phone ORDER BY timestamp DESC")
    fun getOrdersByCustomerPhone(phone: String): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    // Daily Sales statistics
    @Query("SELECT SUM(totalPrice) FROM orders WHERE timestamp >= :startOfDay")
    fun getSalesToday(startOfDay: Long): Flow<Double?>

    @Query("SELECT SUM(totalPrice) FROM orders WHERE timestamp >= :startOfMonth")
    fun getSalesThisMonth(startOfMonth: Long): Flow<Double?>

    @Query("SELECT COUNT(*) FROM orders")
    fun getTotalOrdersCount(): Flow<Int>
}

@Dao
interface InventoryLogDao {
    @Query("SELECT * FROM inventory_logs ORDER BY timestamp DESC LIMIT 50")
    fun getAllLogs(): Flow<List<InventoryLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: InventoryLogEntity)
}

@Dao
interface OfferDao {
    @Query("SELECT * FROM offers")
    fun getAllOffers(): Flow<List<OfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: OfferEntity)

    @Delete
    suspend fun deleteOffer(offer: OfferEntity)
}

@Dao
interface AdminUserDao {
    @Query("SELECT * FROM admin_users WHERE username = :username LIMIT 1")
    suspend fun getAdminByUsername(username: String): AdminUserEntity?

    @Query("SELECT COUNT(*) FROM admin_users")
    suspend fun getAdminCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdmin(admin: AdminUserEntity)
}

@Database(
    entities = [
        ProductEntity::class,
        CustomerEntity::class,
        OrderEntity::class,
        InventoryLogEntity::class,
        OfferEntity::class,
        PaymentEntity::class,
        AdminUserEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun orderDao(): OrderDao
    abstract fun inventoryLogDao(): InventoryLogDao
    abstract fun offerDao(): OfferDao
    abstract fun adminUserDao(): AdminUserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sultan_mobile_db"
                )
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val database = getDatabase(context)
                populateDefaultData(database)
            }
        }

        private suspend fun populateDefaultData(database: AppDatabase) {
            // Populate Premium Products
            val defaultProducts = listOf(
                ProductEntity(
                    name = "Sultan Premium Leather Cover (iPhone 15 Pro Max)",
                    price = 1500.0,
                    originalPrice = 2500.0,
                    category = "Mobile Covers",
                    imageUrl = "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?auto=format&fit=crop&q=80&w=400",
                    description = "Ultra sleek luxury genuine protective leather sleeve with magsafe alignment, hand sewing threads, and a soft velvet interior lining.",
                    stockQuantity = 15,
                    isFeatured = true,
                    isNewArrival = true,
                    barcode = "11110001",
                    rating = 4.9
                ),
                ProductEntity(
                    name = "Magsafe Clear Armor Shield (Samsung S24 Ultra)",
                    price = 1200.0,
                    originalPrice = 1800.0,
                    category = "Mobile Covers",
                    imageUrl = "https://images.unsplash.com/photo-1541807084-5c52b6b3adef?auto=format&fit=crop&q=80&w=400",
                    description = "Premium anti-yellowing hybrid translucent protection with impact-absorbing air-cushion corner bumpers.",
                    stockQuantity = 22,
                    isFeatured = false,
                    isNewArrival = true,
                    barcode = "11110002",
                    rating = 4.7
                ),
                ProductEntity(
                    name = "Sultan 65W GaN Dual USB-C SuperVOOC Charger",
                    price = 2800.0,
                    originalPrice = 3800.0,
                    category = "Chargers",
                    imageUrl = "https://images.unsplash.com/photo-1583863788434-e58a36330cf0?auto=format&fit=crop&q=80&w=400",
                    description = "High efficiency Gallium Nitride technology supporting Power Delivery 3.0, SuperVOOC, fast heating protection, and adaptive split system.",
                    stockQuantity = 8,
                    isFeatured = true,
                    isNewArrival = false,
                    barcode = "11110003",
                    rating = 4.8
                ),
                ProductEntity(
                    name = "Sultan 3-in-1 Premium Nylon Braided Kevlar Cable (1.5m)",
                    price = 750.0,
                    originalPrice = 1200.0,
                    category = "Data Cables",
                    imageUrl = "https://images.unsplash.com/photo-1611186871348-b1ce696e52c9?auto=format&fit=crop&q=80&w=400",
                    description = "Heavy duty double braided copper wiring core matching Type-C, Lightning, and Micro USB devices in a single premium wire harness.",
                    stockQuantity = 40,
                    isFeatured = false,
                    isNewArrival = true,
                    barcode = "11110004",
                    rating = 4.6
                ),
                ProductEntity(
                    name = "Sultan PowerCore 20000mAh Ultra-Slim 22.5W Power Bank",
                    price = 4500.0,
                    originalPrice = 6000.0,
                    category = "Power Banks",
                    imageUrl = "https://images.unsplash.com/photo-1609592424109-dd7738bc93a9?auto=format&fit=crop&q=80&w=400",
                    description = "High density polymer core with modern carbon fiber textured outer shell, two way type-C fast injection, and LED battery capacity dynamic percentage.",
                    stockQuantity = 4, // Low Stock Alert demonstration!
                    isFeatured = true,
                    isNewArrival = false,
                    barcode = "11110005",
                    rating = 4.9
                ),
                ProductEntity(
                    name = "Sultan BassBuds Pro Active ANC Earbuds",
                    price = 3500.0,
                    originalPrice = 5500.0,
                    category = "Earbuds",
                    imageUrl = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&q=80&w=400",
                    description = "32dB Ambient cancellation algorithm, spatial sound with 11mm dynamic copper diaphragm, 35 hour overall backup with case, fast type-C charging.",
                    stockQuantity = 12,
                    isFeatured = true,
                    isNewArrival = true,
                    barcode = "11110006",
                    rating = 4.8
                ),
                ProductEntity(
                    name = "Sultan MegaBlast Waterproof Bluetooth Speaker",
                    price = 6500.0,
                    originalPrice = 9000.0,
                    category = "Speakers",
                    imageUrl = "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&q=80&w=400",
                    description = "IPX7 completely waterproof visual structure, 20W stereo surrounding woofers, premium mesh cloth shell, red pulsing LED rings sync to rhythms.",
                    stockQuantity = 3, // Low Stock Alert demonstration!
                    isFeatured = false,
                    isNewArrival = false,
                    barcode = "11110007",
                    rating = 4.7
                )
            )

            for (p in defaultProducts) {
                database.productDao().insertProduct(p)
            }

            // Populate Default Offers
            val defaultOffers = listOf(
                OfferEntity(
                    headline = "MEGA EID FESTIVAL",
                    subtitle = "Flat 20% OFF on all premium leather series cables & covers!",
                    promoCode = "EIDSULTAN",
                    discountPercent = 20,
                    imageUrl = "https://images.unsplash.com/photo-1555529669-e69e7aa0ba9a?auto=format&fit=crop&q=80&w=400",
                    bannerColorHex = "#D32F2F" // Dark Crimson Red
                ),
                OfferEntity(
                    headline = "CHARGER MADNESS",
                    subtitle = "Upgrade to ultra fast GaN charging. Flat 15% OFF!",
                    promoCode = "GAN65W",
                    discountPercent = 15,
                    imageUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&q=80&w=400",
                    bannerColorHex = "#1565C0" // Royal Blue
                )
            )

            for (o in defaultOffers) {
                database.offerDao().insertOffer(o)
            }

            // Populate Default Customers
            val defaultCustomers = listOf(
                CustomerEntity(name = "M. Yousaf Khan", phone = "03017771234", email = "m.yousaf.khan.0301@gmail.com", points = 1250),
                CustomerEntity(name = "Zayn Malik", phone = "03214567890", email = "zayn@sultanmobile.com", points = 350),
                CustomerEntity(name = "Ayesha Omer", phone = "03331112223", email = "ayesha.o@outlook.com", points = 500)
            )

            for (c in defaultCustomers) {
                database.customerDao().insertCustomer(c)
            }

            // Populate Admin PIN system
            // Simple default PIN: "1234"
            database.adminUserDao().insertAdmin(
                AdminUserEntity(username = "admin", pinHash = "1234")
            )
        }
    }
}
