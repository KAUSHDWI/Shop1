package com.example.shop1.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch



class HomeViewModel : ViewModel() {
    private val db = Firebase.firestore

    // State for flash sale products
    private val _flashSaleProducts = MutableStateFlow<List<Product>>(emptyList())
    val flashSaleProducts: StateFlow<List<Product>> = _flashSaleProducts

    // State for suggested products
    private val _suggestedProducts = MutableStateFlow<List<Product>>(emptyList())
    val suggestedProducts: StateFlow<List<Product>> = _suggestedProducts

    init {
        fetchFlashSaleProducts()
        fetchSuggestedProducts()
    }

    private fun fetchFlashSaleProducts() {
        viewModelScope.launch {
            db.collection("products") // Assuming "products" collection
                .limit(10) // Get the first 10 products for the sale
                .get()
                .addOnSuccessListener { documents ->
                    val productList = documents.map { doc ->
                        Product(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            price = doc.getLong("price") ?: 0,
                            originalPrice = doc.getLong("originalPrice") ?: 0,
                            stock = doc.getLong("stock") ?: 0,
                            imageUrl = doc.getString("imageUrl") ?: ""
                        )
                    }
                    _flashSaleProducts.value = productList
                }
                .addOnFailureListener {
                    // Handle the error
                }
        }
    }

    // You can create a similar function for suggested products with different logic
    private fun fetchSuggestedProducts() {
        // For now, we'll just reuse the same logic
        fetchFlashSaleProducts() // Replace with different logic later
        _suggestedProducts.value = _flashSaleProducts.value.shuffled() // Example
    }
}