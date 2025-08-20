package com.example.shop1.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

// Data class to represent a single category
data class Category(
    val id: String,
    val name: String,
    val imageUrl: String? = null,
    val description: String? = null,
    val backgroundColor: Color = Color.LightGray
)

// Sample data for categories
fun getSampleCategories(): List<Category> {
    return listOf(
        Category("1", "Electronics", "https://i.imgur.com/2n5x2F1.png", "Gadgets, devices, and more.", Color(0xFFC8E6C9)),
        Category("2", "Clothing", "https://i.imgur.com/vT8Zaw3.png", "Fashion for men, women, and kids.", Color(0xFFBBDEFB)),
        Category("3", "Home Goods", "https://i.imgur.com/n35t1WX.png", "Decor, furniture, and kitchenware.", Color(0xFFFFCCBC)),
        Category("4", "Books", "https://i.imgur.com/h523u5h.png", "Novels, non-fiction, and textbooks.", Color(0xFFFFF9C4)),
        Category("5", "Sports & Outdoors", "https://i.imgur.com/K3Z9m9K.png", "Gear for all your adventures.", Color(0xFFE1BEE7)),
        Category("6", "Beauty & Personal Care", "https://i.imgur.com/Q2e0s7a.png", "Skincare, makeup, and haircare.", Color(0xFFFFCDD2)),
        Category("7", "Toys & Games", "https://i.imgur.com/bX0qf75.png", "Fun for all ages.", Color(0xFFD1C4E9)),
        Category("8", "Groceries", "https://i.imgur.com/PAnfP9C.png", "Fresh produce, pantry staples.", Color(0xFFB2EBF2)),
        Category("9", "Automotive", "https://i.imgur.com/R21f3K9.png", "Parts, accessories, and tools.", Color(0xFFF0F4C3)),
        Category("10", "Health", "https://i.imgur.com/X4y3nCV.png", "Vitamins, supplements, and wellness.", Color(0xFFCFD8DC)),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(navController: NavController) {
    val categories = getSampleCategories()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Shop Categories",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant, // A slightly different color for the top bar
                ),
                // --- FIX 1: Use navigationIcon for back arrows/menus on the left ---
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                // --- FIX 2: Use `actions` for icons on the right side ---
                actions = {
                    IconButton(onClick = { /* TODO: Navigate to cart */ }) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Shopping Cart"
                        )
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->
        // --- FIX 3: Removed the redundant Box and applied padding directly ---
        if (categories.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("No categories available.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues), // Apply padding from Scaffold here
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp) // Padding for the content itself
            ) {
                items(categories) { category ->
                    CategoryCard(category = category) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Clicked on ${category.name}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryCard(category: Category, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth() // The LazyColumn's padding will handle the spacing
            .height(180.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Image Box
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                // --- FIX 4: Simplified Image Loading with a consistent placeholder ---
                val fallback = @Composable {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(category.backgroundColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.name.take(2), // Use first two letters
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black.copy(alpha = 0.6f)
                        )
                    }
                }

                AsyncImage(
                    model = category.imageUrl,
                    contentDescription = "Image for ${category.name}",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = @androidx.compose.runtime.Composable { fallback() } as Painter?, // Use the same fallback for loading
                    error = @androidx.compose.runtime.Composable { fallback() } as Painter? // and for errors
                )
            }

            // Text content
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                category.description?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}