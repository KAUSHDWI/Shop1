package com.example.shop1.presentation

data class Product(
    val id: String = "",
    val name: String = "",
    val price: Long = 0,
    val originalPrice: Long = 0,
    val stock: Long = 0,
    val imageUrl: String = ""
)