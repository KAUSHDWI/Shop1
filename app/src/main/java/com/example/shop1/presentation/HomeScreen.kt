package com.example.shop1.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.rememberAsyncImagePainter

// HomeScreen no longer has its own Scaffold. It's just the content.
@Composable
fun HomeScreen(navController: NavController, viewModel: HomeViewModel = viewModel()) {
    val flashSaleProducts by viewModel.flashSaleProducts.collectAsState()
    val suggestedProducts by viewModel.suggestedProducts.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        ShopSearchBar()
        Spacer(modifier = Modifier.height(24.dp))
        CategoriesSection()
        Spacer(modifier = Modifier.height(24.dp))
        PromoBannerPager()
        Spacer(modifier = Modifier.height(24.dp))
        ProductSection(
            title = "Flash Sale",
            navController = navController,
            products = flashSaleProducts
        )
        Spacer(modifier = Modifier.height(24.dp))
        ProductSection(
            title = "Suggested For You",
            navController = navController,
            products = suggestedProducts
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

// Top Bar with Profile Info and Action Icons - No changes here
@Composable
fun ShopTopAppBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = rememberAsyncImagePainter("https://i.imgur.com/2profile.png"),
                contentDescription = "User Profile",
                modifier = Modifier.size(40.dp).clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = "Hello,", fontSize = 14.sp, color = Color.Gray)
                Text(text = "Himanshu", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }
        }
        Row {
            IconButton(onClick = { /* Handle wishlist */ }) {
                Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Wishlist")
            }
            IconButton(onClick = { /* Handle notifications */ }) {
                Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
            }
            IconButton(onClick = { /* Handle cart */ }) {
                Icon(Icons.Outlined.ShoppingCart, contentDescription = "Shopping Cart")
            }
        }
    }
}


// The Bottom Navigation Bar is now intelligent
@Composable
fun ShopBottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val items = listOf(
        "home" to Icons.Default.Home,
        "categories" to Icons.Outlined.Category,
        "mall" to Icons.Outlined.Store,
        "my_orders" to Icons.Outlined.Inventory2
    )

    NavigationBar {
        items.forEach { (route, icon) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    navController.navigate(route) {
                        // Pop up to the start destination of the graph to avoid building up a large
                        // stack of destinations on the back stack as users select items
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        // Avoid multiple copies of the same destination when re-selecting the same item
                        launchSingleTop = true
                        // Restore state when re-selecting a previously selected item
                        restoreState = true
                    }
                },
                icon = { Icon(icon, contentDescription = route.replaceFirstChar { it.titlecase() }) },
                label = { Text(route.replaceFirstChar { it.titlecase() }) }
            )
        }
    }
}

// --- All other composables (ShopSearchBar, CategoriesSection, PromoBannerPager, ProductSection, ProductCard, SectionHeader) remain exactly the same. ---
// (The full code for them is omitted here for brevity, but they are still in your file)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopSearchBar() {
    OutlinedTextField(
        value = "",
        onValueChange = {},
        placeholder = { Text("Search by Keyword or Product ID", color = Color.Gray) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
        trailingIcon = {
            Row {
                IconButton(onClick = { /* Voice Search */ }) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice Search")
                }
                IconButton(onClick = { /* Image Search */ }) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Image Search")
                }
            }
        },
        shape = RoundedCornerShape(30.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
fun CategoriesSection() {
    val categories = listOf(
        "Trousers" to "https://i.imgur.com/vT8Zaw3.png",
        "Sherwani" to "https://i.imgur.com/bX0qf75.png",
        "Kids Wear" to "https://i.imgur.com/n35t1WX.png",
        "Shirts" to "https://i.imgur.com/h523u5h.png",
        "Pajamas" to "https://i.imgur.com/K3Z9m9K.png",
        "Sarees" to "https://i.imgur.com/PAnfP9C.png",
        "Kurtas" to "https://i.imgur.com/R21f3K9.png",
        "Shoes" to "https://i.imgur.com/X4y3nCV.png"
    )
    Column {
        SectionHeader(title = "Categories", onSeeMoreClick = { /* Handle See More */ })
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(categories) { category ->
                CategoryItem(name = category.first, imageUrl = category.second)
            }
        }
    }
}

@Composable
fun CategoryItem(name: String, imageUrl: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { /* Handle category click */ }
    ) {
        Image(
            painter = rememberAsyncImagePainter(imageUrl),
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = name, color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PromoBannerPager() {
    val banners = listOf(
        "https://i.imgur.com/Q2e0s7a.png",
        "https://i.imgur.com/gO2z7v2.png"
    )
    val pagerState = rememberPagerState(pageCount = { banners.size })

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) { page ->
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(banners[page]),
                    contentDescription = "Promo Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            repeat(banners.size) { iteration ->
                val color = if (pagerState.currentPage == iteration) MaterialTheme.colorScheme.primary else Color.LightGray
                Box(
                    modifier = Modifier
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(color)
                        .size(8.dp)
                )
            }
        }
    }
}

@Composable
fun ProductSection(title: String, navController: NavController, products: List<Product>) {
    Column {
        SectionHeader(title = title, onSeeMoreClick = { /* Handle See More */ })
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products) { product ->
                ProductCard(navController = navController, product = product)
            }
        }
    }
}

@Composable
fun ProductCard(navController: NavController, product: Product) {
    Card(
        onClick = { /* TODO: navController.navigate("product_detail/${product.id}") */ },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.width(160.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Image(
                painter = rememberAsyncImagePainter(product.imageUrl),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("₹${product.price}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "₹${product.originalPrice}",
                        color = Color.Gray,
                        textDecoration = TextDecoration.LineThrough,
                        fontSize = 12.sp
                    )
                }
                Text("(${product.stock} left)", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, onSeeMoreClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        TextButton(onClick = onSeeMoreClick) {
            Text("See more", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}