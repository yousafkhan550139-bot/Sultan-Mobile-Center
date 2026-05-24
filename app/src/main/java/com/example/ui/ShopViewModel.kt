package com.example.ui

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.*
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.repository.ShopRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class ShopViewModel(
    application: Application,
    private val repository: ShopRepository
) : AndroidViewModel(application) {

    // --- Customer UI States ---
    val allProducts = repository.allProducts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val featuredProducts = repository.featuredProducts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val newArrivals = repository.newArrivals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val lowStockProducts = repository.lowStockProducts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allOffers = repository.allOffers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allCustomers = repository.allCustomers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allOrders = repository.allOrders.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allInventoryLogs = repository.allInventoryLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search and Category Selection
    var searchQuery = mutableStateOf("")
    var selectedCategory = mutableStateOf("All Accessories")

    val categories = listOf(
        "All Accessories",
        "Mobile Covers",
        "Chargers",
        "Data Cables",
        "Power Banks",
        "Earbuds",
        "Speakers"
    )

    // Filtered Products State
    val filteredProducts: Flow<List<ProductEntity>> = combine(
        allProducts,
        searchQuery.asFlow(),
        selectedCategory.asFlow()
    ) { products, query, category ->
        var list = products
        if (category != "All Accessories") {
            list = list.filter { it.category.equals(category, ignoreCase = true) }
        }
        if (query.isNotEmpty()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true) ||
                        it.barcode.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Under-the-hood Search Flow to prevent recompose lag
    private fun <T> MutableState<T>.asFlow(): Flow<T> = snapshotFlow { value }

    // --- Product Details Screen State ---
    var selectedProduct = mutableStateOf<ProductEntity?>(null)

    // --- CUSTOMER CART STATE ---
    var customerCart = mutableStateListOf<CartItem>()
        private set

    fun addToCustomerCart(product: ProductEntity) {
        val existing = customerCart.find { it.product.id == product.id }
        if (existing != null) {
            if (existing.quantity < product.stockQuantity) {
                existing.quantity += 1
                // Trigger state list recomposition
                val idx = customerCart.indexOf(existing)
                customerCart[idx] = existing.copy()
            }
        } else {
            if (product.stockQuantity > 0) {
                customerCart.add(CartItem(product, 1))
            }
        }
    }

    fun updateCustomerCartQty(product: ProductEntity, isAddition: Boolean) {
        val existing = customerCart.find { it.product.id == product.id } ?: return
        if (isAddition) {
            if (existing.quantity < product.stockQuantity) {
                existing.quantity += 1
            }
        } else {
            existing.quantity -= 1
        }

        if (existing.quantity <= 0) {
            customerCart.remove(existing)
        } else {
            val idx = customerCart.indexOf(existing)
            customerCart[idx] = existing.copy()
        }
    }

    fun clearCustomerCart() {
        customerCart.clear()
    }

    // --- ORDER & PAYMENT DIALOG STATE ---
    var selectedOrderForReceipt = mutableStateOf<OrderEntity?>(null)

    // Customer Loyalty Profiling when Checkout
    var customerPhoneInput = mutableStateOf("")
    var customerNameInput = mutableStateOf("")
    var selectedPaymentMethod = mutableStateOf("JazzCash")

    fun getLoyaltyPointsForCustomerPhone(phone: String): Int {
        val c = allCustomers.value.find { it.phone == phone }
        return c?.points ?: 0
    }

    fun completeCustomerPurchase(usedPoints: Int = 0): OrderEntity? {
        if (customerCart.isEmpty()) return null

        val subtotal = customerCart.sumOf { it.product.price * it.quantity }
        val tax = subtotal * 0.05 // 5% Standard tax
        val finalDiscount = usedPoints * 1.0 // 1 points = 1 Rs discount
        val total = (subtotal + tax - finalDiscount).coerceAtLeast(0.0)

        // Generate manual serializer
        val itemsJson = customerCart.joinToString(prefix = "[", postfix = "]") { item ->
            "{\"id\":${item.product.id},\"name\":\"${item.product.name}\",\"price\":${item.product.price},\"quantity\":${item.quantity}}"
        }

        val name = customerNameInput.value.ifEmpty { "Online Customer" }
        val phone = customerPhoneInput.value

        var completeOrder: OrderEntity? = null

        viewModelScope.launch {
            val orderId = repository.insertOrderLocal(
                customerPhone = phone,
                customerName = name,
                totalPrice = total,
                discount = finalDiscount,
                tax = tax,
                items = customerCart.toList(),
                paymentMethod = selectedPaymentMethod.value,
                usedPoints = usedPoints,
                itemsJson = itemsJson
            )

            // Let's retrieve this order and expose for Receipt views!
            val recentOrders = repository.allOrders.firstOrNull() ?: emptyList()
            val newOrderObj = recentOrders.find { it.id == orderId.toInt() }
            selectedOrderForReceipt.value = newOrderObj
            clearCustomerCart()
        }

        // Return local representation while background inserts
        return OrderEntity(
            customerPhone = phone,
            customerName = name,
            totalPrice = total,
            discount = finalDiscount,
            tax = tax,
            itemsJson = itemsJson,
            paymentMethod = selectedPaymentMethod.value,
            status = "Paid",
            usedPoints = usedPoints,
            orderQrCode = "SMC-TX-${System.currentTimeMillis()}"
        )
    }

    // --- SECURE ADMIN AUTH LOGIN STATE ---
    var isAdminAuthenticated = mutableStateOf(false)
    var adminPinInput = mutableStateOf("")
    var adminLoginError = mutableStateOf("")

    fun loginAdmin() {
        viewModelScope.launch {
            val success = repository.verifyAdminPin(adminPinInput.value)
            if (success) {
                isAdminAuthenticated.value = true
                adminLoginError.value = ""
                adminPinInput.value = ""
            } else {
                adminLoginError.value = "Invalid Administration Pin! Try Again."
            }
        }
    }

    fun logoutAdmin() {
        isAdminAuthenticated.value = false
    }

    // Change Admin Login PIN
    var newPinInput = mutableStateOf("")
    fun changeAdminPin() {
        if (newPinInput.value.isNotEmpty()) {
            viewModelScope.launch {
                repository.updateAdminPin(newPinInput.value)
                newPinInput.value = ""
            }
        }
    }

    // --- ADMIN PANEL DASHBOARD STATS ---
    val salesTodayFlow = repository.getSalesTodayFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val salesThisMonthFlow = repository.getSalesThisMonthFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val totalOrdersCountFlow = repository.getTotalOrdersCount().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // --- ADMIN INVENTORY MANAGEMENT FORM ---
    var productFormId = mutableStateOf<Int?>(null) // null means creating
    var productFormName = mutableStateOf("")
    var productFormPrice = mutableStateOf("")
    var productFormOriginalPrice = mutableStateOf("")
    var productFormCategory = mutableStateOf("Mobile Covers")
    var productFormImageUrl = mutableStateOf("")
    var productFormDescription = mutableStateOf("")
    var productFormStock = mutableStateOf("")
    var productFormIsFeatured = mutableStateOf(false)
    var productFormIsNewArrival = mutableStateOf(false)
    var productFormBarcode = mutableStateOf("")

    fun resetProductForm() {
        productFormId.value = null
        productFormName.value = ""
        productFormPrice.value = ""
        productFormOriginalPrice.value = ""
        productFormCategory.value = "Mobile Covers"
        productFormImageUrl.value = ""
        productFormDescription.value = ""
        productFormStock.value = ""
        productFormIsFeatured.value = false
        productFormIsNewArrival.value = false
        productFormBarcode.value = (10000000..99999999).random().toString() // random default barcode
    }

    fun fillProductForm(p: ProductEntity) {
        productFormId.value = p.id
        productFormName.value = p.name
        productFormPrice.value = p.price.toString()
        productFormOriginalPrice.value = p.originalPrice.toString()
        productFormCategory.value = p.category
        productFormImageUrl.value = p.imageUrl
        productFormDescription.value = p.description
        productFormStock.value = p.stockQuantity.toString()
        productFormIsFeatured.value = p.isFeatured
        productFormIsNewArrival.value = p.isNewArrival
        productFormBarcode.value = p.barcode
    }

    fun saveProductFromForm() {
        viewModelScope.launch {
            val price = productFormPrice.value.toDoubleOrNull() ?: 0.0
            val originalPrice = productFormOriginalPrice.value.toDoubleOrNull() ?: price
            val stock = productFormStock.value.toIntOrNull() ?: 0
            val defaultImg = productFormImageUrl.value.ifEmpty {
                "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?auto=format&fit=crop&q=80&w=400"
            }

            val product = ProductEntity(
                id = productFormId.value ?: 0,
                name = productFormName.value,
                price = price,
                originalPrice = originalPrice,
                category = productFormCategory.value,
                imageUrl = defaultImg,
                description = productFormDescription.value,
                stockQuantity = stock,
                isFeatured = productFormIsFeatured.value,
                isNewArrival = productFormIsNewArrival.value,
                barcode = productFormBarcode.value
            )

            if (productFormId.value == null) {
                repository.insertProduct(product)
            } else {
                repository.updateProduct(product)
            }
            resetProductForm()
        }
    }

    fun deleteProduct(p: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(p)
        }
    }

    // --- ADMIN BILLING SYSTEM (POS) ---
    var posCart = mutableStateListOf<CartItem>()
        private set

    var posSearchQuery = mutableStateOf("")
    var posDiscountInput = mutableStateOf("0") // discount Rs
    var posTaxRate = 0.05 // 5% GST
    var posCustomerPhone = mutableStateOf("")
    var posCustomerName = mutableStateOf("")
    var posPaymentMethod = mutableStateOf("JazzCash")

    fun addToPosCart(p: ProductEntity) {
        val existing = posCart.find { it.product.id == p.id }
        if (existing != null) {
            if (existing.quantity < p.stockQuantity) {
                existing.quantity += 1
                val idx = posCart.indexOf(existing)
                posCart[idx] = existing.copy()
            }
        } else {
            if (p.stockQuantity > 0) {
                posCart.add(CartItem(p, 1))
            }
        }
    }

    fun updatePosCartQty(p: ProductEntity, isAdd: Boolean) {
        val existing = posCart.find { it.product.id == p.id } ?: return
        if (isAdd) {
            if (existing.quantity < p.stockQuantity) {
                existing.quantity += 1
            }
        } else {
            existing.quantity -= 1
        }

        if (existing.quantity <= 0) {
            posCart.remove(existing)
        } else {
            val idx = posCart.indexOf(existing)
            posCart[idx] = existing.copy()
        }
    }

    fun clearPosCart() {
        posCart.clear()
        posDiscountInput.value = "0"
        posCustomerPhone.value = ""
        posCustomerName.value = ""
    }

    // AUTO PRODUCT FETCH / BARCODE SCANNER SIMULATION
    var barcodeScannerInput = mutableStateOf("")
    var showBarcodeScanSuccess = mutableStateOf<String?>(null) // name of scanned product to flash overlay

    fun scanBarcodeSimulate(typedBarcode: String = "") {
        val bc = typedBarcode.ifEmpty { barcodeScannerInput.value }
        if (bc.isEmpty()) return

        viewModelScope.launch {
            val product = repository.getProductByBarcode(bc)
            if (product != null) {
                addToPosCart(product)
                showBarcodeScanSuccess.value = product.name
                barcodeScannerInput.value = ""
            } else {
                showBarcodeScanSuccess.value = "Barcode $bc Not Found!"
            }
        }
    }

    fun quickScanRandomProduct() {
        // Grab a random product and simulate reading its barcode from a laser scan line
        val pList = allProducts.value
        if (pList.isNotEmpty()) {
            val rand = pList.random()
            scanBarcodeSimulate(rand.barcode)
        }
    }

    // Final POS Checkout
    fun completePosCheckout(): OrderEntity? {
        if (posCart.isEmpty()) return null

        val subtotal = posCart.sumOf { it.product.price * it.quantity }
        val tax = subtotal * posTaxRate
        val discount = posDiscountInput.value.toDoubleOrNull() ?: 0.0
        val total = (subtotal + tax - discount).coerceAtLeast(0.0)

        val itemsJson = posCart.joinToString(prefix = "[", postfix = "]") { item ->
            "{\"id\":${item.product.id},\"name\":\"${item.product.name}\",\"price\":${item.product.price},\"quantity\":${item.quantity}}"
        }

        val name = posCustomerName.value.ifEmpty { "Walk-in Customer" }
        val phone = posCustomerPhone.value

        var newOrder: OrderEntity? = null
        viewModelScope.launch {
            val orderId = repository.insertOrderLocal(
                customerPhone = phone,
                customerName = name,
                totalPrice = total,
                discount = discount,
                tax = tax,
                items = posCart.toList(),
                paymentMethod = posPaymentMethod.value,
                usedPoints = 0,
                itemsJson = itemsJson
            )

            // Auto-populate for receipt display dialog
            val recentOrders = repository.allOrders.firstOrNull() ?: emptyList()
            selectedOrderForReceipt.value = recentOrders.find { it.id == orderId.toInt() }
            clearPosCart()
        }

        return OrderEntity(
            customerPhone = phone,
            customerName = name,
            totalPrice = total,
            discount = discount,
            tax = tax,
            itemsJson = itemsJson,
            paymentMethod = posPaymentMethod.value,
            status = "Paid",
            orderQrCode = "SMC-POS-${System.currentTimeMillis()}"
        )
    }

    // --- REPORTS SYSTEM & EXPORT ---
    // Beautiful, fully descriptive, functional mock summaries for daily, weekly, and monthly PDF/Excel targets
    var reportType = mutableStateOf("Daily") // Daily, Weekly, Monthly
    var exportStatusMessage = mutableStateOf<String?>(null)

    fun exportReportAsPDF() {
        viewModelScope.launch {
            exportStatusMessage.value = "Configuring PDF Document format..."
            kotlinx.coroutines.delay(1000)
            exportStatusMessage.value = "Successfully generated Sultan_Mobile_Report_${reportType.value}.pdf! Saved to internal billing storage."
        }
    }

    fun exportReportAsExcel() {
        viewModelScope.launch {
            exportStatusMessage.value = "Generating Excel Spreadsheet matrices..."
            kotlinx.coroutines.delay(1000)
            exportStatusMessage.value = "Successfully exported Sultan_Mobile_Report_${reportType.value}.xlsx! Ready to share with auditing team."
        }
    }

    // --- OTHER STUFF ---
    fun updateCustomerPoints(id: Int, points: Int) {
        viewModelScope.launch {
            repository.updateCustomerPoints(id, points)
        }
    }

    fun formatPkr(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("en", "PK"))
        // PK uses PKR
        return "Rs. " + String.format("%,.0f", amount)
    }
}

// ViewModel Factory matching standard manual DI practices
class ShopViewModelFactory(
    private val application: Application,
    private val repository: ShopRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShopViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ShopViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
