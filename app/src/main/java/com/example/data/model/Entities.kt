package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double,
    val originalPrice: Double, // For cross-out sale price
    val category: String,
    val imageUrl: String,
    val description: String,
    val stockQuantity: Int,
    val isFeatured: Boolean,
    val isNewArrival: Boolean,
    val barcode: String,
    val rating: Double = 4.8
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String,
    val points: Int = 0,
    val joinDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerPhone: String,
    val customerName: String,
    val totalPrice: Double,
    val discount: Double,
    val tax: Double,
    val itemsJson: String, // JSON array of items: id, name, price, quantity
    val paymentMethod: String, // JazzCash, EasyPaisa, Card Payment
    val status: String, // "Paid", "Completed", "Pending"
    val timestamp: Long = System.currentTimeMillis(),
    val earnedPoints: Int = 0,
    val usedPoints: Int = 0,
    val orderQrCode: String // Simulated QR token for receipt verification
)

@Entity(tableName = "inventory_logs")
data class InventoryLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productName: String,
    val changeQty: Int, // e.g., -2 or +10
    val reason: String, // "POS Sale", "Admin Stock Fill", "Return"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val headline: String,
    val subtitle: String,
    val promoCode: String?,
    val discountPercent: Int,
    val imageUrl: String,
    val bannerColorHex: String = "#c62828" // default styling color
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val paymentMethod: String,
    val transactionRef: String,
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SUCCESS"
)

@Entity(tableName = "admin_users")
data class AdminUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val pinHash: String, // PIN password code
    val lastLogin: Long = System.currentTimeMillis()
)

// Helper class for parsing / representing items in active Cart/Billing State
data class CartItem(
    val product: ProductEntity,
    var quantity: Int
)
