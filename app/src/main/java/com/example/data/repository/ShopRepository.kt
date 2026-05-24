package com.example.data.repository

import com.example.data.db.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar

class ShopRepository(private val db: AppDatabase) {

    private val productDao = db.productDao()
    private val customerDao = db.customerDao()
    private val orderDao = db.orderDao()
    private val inventoryLogDao = db.inventoryLogDao()
    private val offerDao = db.offerDao()
    private val adminUserDao = db.adminUserDao()

    // --- Products ---
    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()
    val featuredProducts: Flow<List<ProductEntity>> = productDao.getFeaturedProducts()
    val newArrivals: Flow<List<ProductEntity>> = productDao.getNewArrivals()
    val lowStockProducts: Flow<List<ProductEntity>> = productDao.getLowStockProducts()

    fun getProductsByCategory(category: String): Flow<List<ProductEntity>> {
        return productDao.getProductsByCategory(category)
    }

    fun searchProducts(query: String): Flow<List<ProductEntity>> {
        return productDao.searchProducts(query)
    }

    suspend fun getProductByBarcode(barcode: String): ProductEntity? {
        return productDao.getProductByBarcode(barcode)
    }

    suspend fun getProductById(id: Int): ProductEntity? {
        return productDao.getProductById(id)
    }

    suspend fun insertProduct(product: ProductEntity) {
        productDao.insertProduct(product)
        // Log manual stock fill
        inventoryLogDao.insertLog(
            InventoryLogEntity(
                productId = product.id,
                productName = product.name,
                changeQty = product.stockQuantity,
                reason = "Inventory Setup / Add"
            )
        )
    }

    suspend fun updateProduct(product: ProductEntity) {
        val existing = productDao.getProductById(product.id)
        productDao.updateProduct(product)
        if (existing != null && existing.stockQuantity != product.stockQuantity) {
            val diff = product.stockQuantity - existing.stockQuantity
            inventoryLogDao.insertLog(
                InventoryLogEntity(
                    productId = product.id,
                    productName = product.name,
                    changeQty = diff,
                    reason = "Admin Manual Adjustment"
                )
            )
        }
    }

    suspend fun deleteProduct(product: ProductEntity) {
        productDao.deleteProduct(product)
    }

    // --- Customers & Loyalty ---
    val allCustomers: Flow<List<CustomerEntity>> = customerDao.getAllCustomers()

    suspend fun getCustomerByPhone(phone: String): CustomerEntity? {
        return customerDao.getCustomerByPhone(phone)
    }

    suspend fun insertCustomer(customer: CustomerEntity): Long {
        return customerDao.insertCustomer(customer)
    }

    suspend fun updateCustomerPoints(id: Int, points: Int) {
        customerDao.setPoints(id, points)
    }

    // --- Banners / Offers ---
    val allOffers: Flow<List<OfferEntity>> = offerDao.getAllOffers()

    suspend fun insertOffer(offer: OfferEntity) {
        offerDao.insertOffer(offer)
    }

    suspend fun deleteOffer(offer: OfferEntity) {
        offerDao.deleteOffer(offer)
    }

    // --- Order / Checkout Flow (Autosyncs inventory & points) ---
    val allOrders: Flow<List<OrderEntity>> = orderDao.getAllOrders()

    fun getOrdersByCustomerPhone(phone: String): Flow<List<OrderEntity>> {
        return orderDao.getOrdersByCustomerPhone(phone)
    }

    suspend fun insertOrderLocal(
        customerPhone: String,
        customerName: String,
        totalPrice: Double,
        discount: Double,
        tax: Double,
        items: List<CartItem>,
        paymentMethod: String,
        usedPoints: Int,
        itemsJson: String
    ): Long {
        // Calculate points gained: 1 point for every 10 PKR spent
        val pointsGained = (totalPrice / 10.0).toInt()

        // Create random validation receipt code
        val qrCodeData = "SMC-TX-${System.currentTimeMillis()}-${(1000..9999).random()}"

        // Create the order
        val order = OrderEntity(
            customerPhone = customerPhone,
            customerName = customerName,
            totalPrice = totalPrice,
            discount = discount,
            tax = tax,
            itemsJson = itemsJson,
            paymentMethod = paymentMethod,
            status = "Paid",
            earnedPoints = pointsGained,
            usedPoints = usedPoints,
            orderQrCode = qrCodeData
        )

        val orderId = orderDao.insertOrder(order).toInt()

        // Sync local storage inventory stock and log
        for (item in items) {
            val product = item.product
            val newQty = (product.stockQuantity - item.quantity).coerceAtLeast(0)
            productDao.updateStock(product.id, newQty)

            // Log stock deduction in inventory log
            inventoryLogDao.insertLog(
                InventoryLogEntity(
                    productId = product.id,
                    productName = product.name,
                    changeQty = -item.quantity,
                    reason = "POS Order Checkout"
                )
            )
        }

        // Adjust Loyalty Points if existing customer phone is present
        if (customerPhone.isNotEmpty()) {
            val customer = customerDao.getCustomerByPhone(customerPhone)
            if (customer != null) {
                val netPoints = (customer.points - usedPoints + pointsGained).coerceAtLeast(0)
                customerDao.setPoints(customer.id, netPoints)
            } else {
                // Pre-register nice helper guest to support rewards program even for walk-ins
                customerDao.insertCustomer(
                    CustomerEntity(
                        name = customerName.ifEmpty { "Walk-in Customer" },
                        phone = customerPhone,
                        email = "",
                        points = pointsGained
                    )
                )
            }
        }

        return orderId.toLong()
    }

    // --- Inventory logs ---
    val allInventoryLogs: Flow<List<InventoryLogEntity>> = inventoryLogDao.getAllLogs()

    // --- Admin Users ---
    suspend fun verifyAdminPin(pin: String): Boolean {
        // Enforce basic validation check
        if (adminUserDao.getAdminCount() == 0) {
            adminUserDao.insertAdmin(AdminUserEntity(username = "admin", pinHash = "1234"))
        }
        val admin = adminUserDao.getAdminByUsername("admin")
        return admin?.pinHash == pin
    }

    suspend fun updateAdminPin(newPin: String) {
        adminUserDao.insertAdmin(AdminUserEntity(id = 1, username = "admin", pinHash = newPin))
    }

    // --- Stats Dashboard calculations ---
    fun getSalesTodayFlow(): Flow<Double?> {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return orderDao.getSalesToday(calendar.timeInMillis)
    }

    fun getSalesThisMonthFlow(): Flow<Double?> {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return orderDao.getSalesThisMonth(calendar.timeInMillis)
    }

    fun getTotalOrdersCount(): Flow<Int> = orderDao.getTotalOrdersCount()
}
