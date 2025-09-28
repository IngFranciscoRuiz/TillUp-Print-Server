package com.tillup.printserver.model

data class Product(
    val id: String,
    val name: String,
    val category: String,
    val area: KitchenArea,
    val price: Double,
    val isActive: Boolean = true,
    val description: String? = null
)

