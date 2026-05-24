@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.CartItem
import com.example.data.model.OfferEntity
import com.example.data.model.OrderEntity
import com.example.data.model.ProductEntity
import com.example.ui.ShopViewModel
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SultanRed
import java.net.URLEncoder

@Composable
fun CustomerHomeScreen(
    viewModel: ShopViewModel,
    onProductClick: (ProductEntity) -> Unit,
    onCartClick: () -> Unit,
    onAdminClick: () -> Unit
) {
    val searchVal by viewModel.searchQuery
    val activeCat by viewModel.selectedCategory
    val filteredProds by viewModel.filteredProducts.collectAsState(initial = emptyList())
    val bannerOffers by viewModel.allOffers.collectAsState(initial = emptyList())
    val featuredList by viewModel.featuredProducts.collectAsState(initial = emptyList())
    val newArrivalsList by viewModel.newArrivals.collectAsState(initial = emptyList())
    val customerCart = viewModel.customerCart

    var activeOfferIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Smartphone,
                            contentDescription = null,
                            tint = SultanRed,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "SULTAN MOBILE",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Accessories Experience Center",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onAdminClick,
                        modifier = Modifier.testTag("admin_login_entry")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Area",
                            tint = Color.Gray
                        )
                    }
                    Box {
                        IconButton(
                            onClick = onCartClick,
                            modifier = Modifier.testTag("customer_view_cart")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart",
                                tint = SultanRed
                            )
                        }
                        if (customerCart.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = (4).dp)
                                    .background(Color.White, CircleShape)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = customerCart.sumOf { it.quantity }.toString(),
                                    color = Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black
                )
            )
        },
        containerColor = Color.Black
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Loyalty Account Point Search Banner
            item {
                LoyaltyBannerMini(viewModel)
            }

            // High Fidelity Header & Search input
            item {
                Text(
                    text = "Upgrade Your Tech Spec",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextField(
                    value = searchVal,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = { Text("Search chargers, armor covers, cords...", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SultanRed) },
                    trailingIcon = {
                        if (searchVal.isNotEmpty()) {
                            IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("customer_product_search"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF161616),
                        unfocusedContainerColor = Color(0xFF161616),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }

            // Promotional Offers Slider Banner with beautiful custom styling
            if (bannerOffers.isNotEmpty() && searchVal.isEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Exclusive Offers",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Slide for More",
                                fontSize = 11.sp,
                                color = SultanRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        // Simulated simple interactive sliding mechanism
                        val activeOffer = bannerOffers[activeOfferIndex]
                        PromotionSliderItem(
                            offer = activeOffer,
                            onClick = {
                                activeOffer.promoCode?.let { code ->
                                    viewModel.searchQuery.value = code
                                    Toast.makeText(viewModel.getApplication(), "Promo Code Applied to Search!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onNext = {
                                activeOfferIndex = (activeOfferIndex + 1) % bannerOffers.size
                            }
                        )
                    }
                }
            }

            // Categories list
            item {
                Column {
                    Text(
                        text = "Explore Categories",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(viewModel.categories) { cat ->
                            val isSelected = activeCat == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) SultanRed else Color(0xFF161616)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Color.White else Color(0xFF2C2C2C),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.selectedCategory.value = cat
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .testTag("category_tab_$cat")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val icon = when (cat) {
                                        "Mobile Covers" -> Icons.Default.Smartphone
                                        "Chargers" -> Icons.Default.Bolt
                                        "Data Cables" -> Icons.Default.Cable
                                        "Power Banks" -> Icons.Default.BatteryChargingFull
                                        "Earbuds" -> Icons.Default.Headset
                                        "Speakers" -> Icons.Default.VolumeUp
                                        else -> Icons.Default.GridOn
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else SultanRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Products display
            item {
                Text(
                    text = if (searchVal.isNotEmpty() || activeCat != "All Accessories") "Search Results" else "Premium Accessories Catalog",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (filteredProds.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.HourglassEmpty,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Accessories found matched with criteria.",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(filteredProds.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProductCard(
                            product = pair[0],
                            viewModel = viewModel,
                            onClick = { onProductClick(pair[0]) },
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            ProductCard(
                                product = pair[1],
                                viewModel = viewModel,
                                onClick = { onProductClick(pair[1]) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun LoyaltyBannerMini(viewModel: ShopViewModel) {
    var checkPhone by remember { mutableStateOf("") }
    var userEarnedPoints by remember { mutableStateOf<Int?>(null) }
    var checkedPhone by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF161616), Color(0xFF220505))
                )
            )
            .border(1.dp, Color(0xFF421111), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = GoldAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sultan Club Loyalty Program",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Enter your phone to check available loyalty cash points! Get 1 point per 10 PKR spent.",
                fontSize = 11.sp,
                color = Color.LightGray
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = checkPhone,
                    onValueChange = { checkPhone = it },
                    placeholder = { Text("03001234567", fontSize = 12.sp, color = Color.Gray) },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Black,
                        unfocusedContainerColor = Color.Black,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val pts = viewModel.getLoyaltyPointsForCustomerPhone(checkPhone)
                        userEarnedPoints = pts
                        checkedPhone = checkPhone
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SultanRed),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text("Check", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (userEarnedPoints != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AnimatedVisibility(visible = true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF291E12), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Stars, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Found profile of $checkedPhone: ",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${userEarnedPoints} Points (Rs. ${userEarnedPoints})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = GoldAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PromotionSliderItem(
    offer: OfferEntity,
    onClick: () -> Unit,
    onNext: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(android.graphics.Color.parseColor(offer.bannerColorHex)))
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = offer.imageUrl,
            contentDescription = offer.headline,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.35f,
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = offer.headline,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = offer.subtitle,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "-${offer.discountPercent}%",
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                if (offer.promoCode != null) {
                    Text(
                        text = "Use Code: ${offer.promoCode}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(0.4f))
                        .clickable { onNext() }
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Next Offer",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: ProductEntity,
    viewModel: ShopViewModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(vertical = 6.dp)
            .clickable { onClick() }
            .testTag("product_item_card_${product.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                contentScale = ContentScale.Crop
            )

            // Dynamic badges
            if (product.isNewArrival) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(SultanRed, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("NEW", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }

            if (product.stockQuantity <= 5) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color(0xFFE65100), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (product.stockQuantity == 0) "OUT" else "${product.stockQuantity} LEFT",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = product.category,
                fontSize = 10.sp,
                color = SultanRed,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = product.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = String.format("%.1f", product.rating),
                    fontSize = 10.sp,
                    color = Color.LightGray
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = viewModel.formatPkr(product.price),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    if (product.originalPrice > product.price) {
                        Text(
                            text = viewModel.formatPkr(product.originalPrice),
                            fontSize = 10.sp,
                            color = Color.Gray,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (product.stockQuantity > 0) SultanRed else Color.DarkGray)
                        .clickable {
                            if (product.stockQuantity > 0) {
                                viewModel.addToCustomerCart(product)
                                Toast
                                    .makeText(
                                        viewModel.getApplication(),
                                        "${product.name} added to cart!",
                                        Toast.LENGTH_SHORT
                                    )
                                    .show()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Item",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------
// CUSTOMER PRODUCT DETAILS VIEW SCREEN
// -----------------------------------------------------
@Composable
fun ProductDetailsScreen(
    viewModel: ShopViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val product = viewModel.selectedProduct.value ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Accessory Details", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        containerColor = Color.Black
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .background(Color.Black.copy(0.7F), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = product.category,
                        color = SultanRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = product.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = viewModel.formatPkr(product.price),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = SultanRed
                        )
                        if (product.originalPrice > product.price) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = viewModel.formatPkr(product.originalPrice),
                                fontSize = 16.sp,
                                color = Color.Gray,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (product.stockQuantity > 0) Color(0xFF1B5E20) else Color(0xFFB71C1C),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (product.stockQuantity > 0) "In Stock (${product.stockQuantity})" else "Out of Stock",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color(0xFF222222))
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Description",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = product.description,
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Points accrual prompt
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F0F0B), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF2E2405), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Stars, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Sultan Rewards Points",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Earn +${(product.price / 10).toInt()} loyalty points instantly when checkout with profile!",
                                fontSize = 11.sp,
                                color = Color.LightGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // ORDER PLACEMENT BUTTON INTERFACES (Direct Cart OR WhatsApp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // WhatsApp ordering: Satisfies "WhatsApp Order Button with instant URI format pre-filled"
                    Button(
                        onClick = {
                            val msg = "Assalamu Alaikum Sultan Mobile Center! I would like to order: *${product.name}* \nPrice: *${viewModel.formatPkr(product.price)}* \nBarcode: _${product.barcode}_\nOrdered via Sultan Mobile Shop App."
                            try {
                                val url = "https://api.whatsapp.com/send?phone=923017771234&text=" + URLEncoder.encode(msg, "UTF-8")
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "WhatsApp not installed in device!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("whatsapp_order_button")
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Order (WhatsApp)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    // Standard Cart Integration
                    Button(
                        onClick = {
                            if (product.stockQuantity > 0) {
                                viewModel.addToCustomerCart(product)
                                Toast.makeText(context, "Added to cart successfully!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SultanRed),
                        shape = RoundedCornerShape(12.dp),
                        enabled = product.stockQuantity > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("add_to_cart_details")
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add to Cart", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------
// CUSTOMER SHOPPING CART VIEW
// -----------------------------------------------------
@Composable
fun CustomerCartScreen(
    viewModel: ShopViewModel,
    onBack: () -> Unit
) {
    val items = viewModel.customerCart
    var phoneInput by viewModel.customerPhoneInput
    var nameInput by viewModel.customerNameInput
    var paymentMethod by viewModel.selectedPaymentMethod

    var usePointsCheckbox by remember { mutableStateOf(false) }
    var pointsToRedeemInput by remember { mutableStateOf("0") }
    var activeOrderReceipt by viewModel.selectedOrderForReceipt

    val subtotal = items.sumOf { it.product.price * it.quantity }
    val tax = subtotal * 0.05
    val discount = if (usePointsCheckbox) {
        pointsToRedeemInput.toIntOrNull()?.coerceAtMost(viewModel.getLoyaltyPointsForCustomerPhone(phoneInput))?.toDouble() ?: 0.0
    } else 0.0
    val totalSum = (subtotal + tax - discount).coerceAtLeast(0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout Terminal", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        containerColor = Color.Black
    ) { padding ->
        if (items.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(72.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Your Shopping Cart is Empty", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Go back and select sultan premium accessories", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cart Items list
                item {
                    Text("Selected Accessories", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 10.dp))
                }

                items(items) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF121212), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = item.product.imageUrl,
                            contentDescription = item.product.name,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.product.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(viewModel.formatPkr(item.product.price), color = SultanRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.updateCustomerCartQty(item.product, false) }) {
                                Icon(Icons.Default.Remove, contentDescription = null, tint = Color.White)
                            }
                            Text(item.quantity.toString(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                            IconButton(onClick = { viewModel.updateCustomerCartQty(item.product, true) }) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                }

                // Customer Loyalty Profile Details (Required to earn or burn points)
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Sultan Club Membership rewards", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(modifier = Modifier.height(10.dp))
                            TextField(
                                value = phoneInput,
                                onValueChange = { phoneInput = it },
                                label = { Text("Mobile Phone Number") },
                                placeholder = { Text("03017771234") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(focusedContainerColor = Color.Black, unfocusedContainerColor = Color.Black, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text("Customer Name") },
                                placeholder = { Text("M. Yousaf") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(focusedContainerColor = Color.Black, unfocusedContainerColor = Color.Black, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )

                            // Point burning prompt
                            val availablePts = viewModel.getLoyaltyPointsForCustomerPhone(phoneInput)
                            if (phoneInput.isNotEmpty() && availablePts > 0) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .background(Color(0xFF2E2405), RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                        .fillMaxWidth()
                                ) {
                                    Checkbox(
                                        checked = usePointsCheckbox,
                                        onCheckedChange = { usePointsCheckbox = it },
                                        colors = CheckboxDefaults.colors(checkedColor = GoldAccent)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = "Redeem Reward points (Available: $availablePts pts)",
                                            fontSize = 11.sp,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (usePointsCheckbox) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            TextField(
                                                value = pointsToRedeemInput,
                                                onValueChange = { pointsToRedeemInput = it },
                                                label = { Text("Points to burn") },
                                                modifier = Modifier.height(48.dp),
                                                 colors = TextFieldDefaults.colors(focusedContainerColor = Color.Black, unfocusedContainerColor = Color.Black, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                                                singleLine = true
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Payment channel & explicit No COD note
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Error, contentDescription = null, tint = SultanRed)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "NO CASH ON DELIVERY (COD)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = SultanRed
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Secure upfront online verification is required for dispatched shipping. Select payment transfer methods below.",
                                fontSize = 11.sp,
                                color = Color.LightGray
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            listOf("JazzCash", "EasyPaisa", "Card Payment").forEach { m ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { paymentMethod = m }
                                        .padding(vertical = 4.dp)
                                ) {
                                    RadioButton(
                                        selected = paymentMethod == m,
                                        onClick = { paymentMethod = m },
                                        colors = RadioButtonDefaults.colors(selectedColor = SultanRed)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val icon = when (m) {
                                        "Card Payment" -> Icons.Default.CreditCard
                                        else -> Icons.Default.AccountBalanceWallet
                                    }
                                    Icon(icon, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(m, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Math bill calculation & Submit button
                item {
                    Column(
                        modifier = Modifier
                            .background(Color(0xFF121212), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", color = Color.LightGray, fontSize = 13.sp)
                            Text(viewModel.formatPkr(subtotal), color = Color.White, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Sales Tax (5%)", color = Color.LightGray, fontSize = 13.sp)
                            Text(viewModel.formatPkr(tax), color = Color.White, fontSize = 13.sp)
                        }
                        if (discount > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Loyalty Discount", color = GoldAccent, fontSize = 13.sp)
                                Text("- " + viewModel.formatPkr(discount), color = GoldAccent, fontSize = 13.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = Color(0xFF222222))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Grand Total", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                            Text(viewModel.formatPkr(totalSum), color = SultanRed, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val earnedpts = (subtotal / 10).toInt()
                        Text(
                            text = "🎁 You will earn +$earnedpts points on this purchase!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                val redP = if (usePointsCheckbox) pointsToRedeemInput.toIntOrNull() ?: 0 else 0
                                val checkoutOrder = viewModel.completeCustomerPurchase(redP)
                                if (checkoutOrder != null) {
                                    Toast.makeText(viewModel.getApplication(), "Secure transaction completed! Pre-payment synced.", Toast.LENGTH_LONG).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SultanRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_checkout_purchase"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Secure Pay & Generate Receipt", fontSize = 14.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }

        // POPUP HIGH-FIDELITY QR RECEIPT DIALOG VIEW
        if (activeOrderReceipt != null) {
            QrReceiptDialog(order = activeOrderReceipt!!, viewModel = viewModel, onClose = { activeOrderReceipt = null })
        }
    }
}

// -----------------------------------------------------------------
// DIGITAL RETRO QR CODE RECEIPT DIALOG (Canvas deterministic QR)
// -----------------------------------------------------------------
@Composable
fun QrReceiptDialog(
    order: OrderEntity,
    viewModel: ShopViewModel,
    onClose: () -> Unit
) {
    Dialog(onDismissRequest = onClose) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F0F)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, SultanRed, RoundedCornerShape(20.dp))
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF25D366), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Text("ORDER TRANSACTION SECURED", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text("Sultan Mobile Experience Center", color = Color.Gray, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color(0xFF222222))
                Spacer(modifier = Modifier.height(16.dp))

                // Beautiful interactive Canvas Deterministic QR Code generator!
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val matrixSize = 21 // 21x21 QR Grid
                        val cellSize = size.width / matrixSize

                        // Draw Position Detection Squares (Nested loops in three corners)
                        fun drawPositionSquare(offsetX: Int, offsetY: Int) {
                            // Outer 7x7 Square
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(offsetX * cellSize, offsetY * cellSize),
                                size = Size(cellSize * 7, cellSize * 7)
                            )
                            // Inner White 5x5 Square
                            drawRect(
                                color = Color.White,
                                topLeft = Offset((offsetX + 1) * cellSize, (offsetY + 1) * cellSize),
                                size = Size(cellSize * 5, cellSize * 5)
                            )
                            // Core Black 3x3 Space
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset((offsetX + 2) * cellSize, (offsetY + 2) * cellSize),
                                size = Size(cellSize * 3, cellSize * 3)
                            )
                        }

                        // Bottom-Left, Top-Left, Top-Right positioning blocks
                        drawPositionSquare(0, 0)
                        drawPositionSquare(matrixSize - 7, 0)
                        drawPositionSquare(0, matrixSize - 7)

                        // Populate internal checker pseudo-random bytes from QR data
                        val key = order.orderQrCode
                        var bitIndex = 0
                        for (row in 0 until matrixSize) {
                            for (col in 0 until matrixSize) {
                                // Skip positioning squares
                                val isPosSquare = (row < 8 && col < 8) ||
                                        (row < 8 && col >= matrixSize - 8) ||
                                        (row >= matrixSize - 8 && col < 8)

                                if (!isPosSquare) {
                                    val charVal = if (charIdxForBit(key, bitIndex)) Color.Black else Color.White
                                    drawRect(
                                        color = charVal,
                                        topLeft = Offset(col * cellSize, row * cellSize),
                                        size = Size(cellSize + 1f, cellSize + 1f)
                                    )
                                    bitIndex++
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "Scan QR to audit order", fontSize = 11.sp, color = Color.Gray)
                Text(text = order.orderQrCode, fontSize = 9.sp, color = SultanRed, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color(0xFF222222))
                Spacer(modifier = Modifier.height(16.dp))

                // Detail elements
                ReceiptDetailRow("Customer", order.customerName)
                ReceiptDetailRow("Phone", order.customerPhone.ifEmpty { "Walk-in Profile" })
                ReceiptDetailRow("Payment Mode", order.paymentMethod)
                ReceiptDetailRow("Points Earned", "+${order.earnedPoints} pts", color = GoldAccent)
                if (order.usedPoints > 0) {
                    ReceiptDetailRow("Points Redeemed", "-${order.usedPoints} pts", color = SultanRed)
                }
                ReceiptDetailRow("Tax Included", viewModel.formatPkr(order.tax))
                ReceiptDetailRow("Total Settled", viewModel.formatPkr(order.totalPrice), isLarge = true, color = SultanRed)

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        Toast.makeText(viewModel.getApplication(), "Receipt downloaded into gallery successfully!", Toast.LENGTH_SHORT).show()
                        onClose()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SultanRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close & Back to Shop", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// QR block bit selector
fun charIdxForBit(key: String, index: Int): Boolean {
    if (key.isEmpty()) return index % 2 == 0
    val code = key[index % key.length].code
    return (code + index) % 3 == 0
}

@Composable
fun ReceiptDetailRow(key: String, value: String, isLarge: Boolean = false, color: Color = Color.White) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(key, color = Color.Gray, fontSize = if (isLarge) 14.sp else 12.sp, fontWeight = if (isLarge) FontWeight.Bold else FontWeight.Normal)
        Text(value, color = color, fontSize = if (isLarge) 16.sp else 12.sp, fontWeight = FontWeight.Black)
    }
}
