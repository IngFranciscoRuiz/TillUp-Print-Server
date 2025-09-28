package com.tillup.printserver.model

import java.time.LocalDateTime

data class Order(
    val id: String = "",
    val restaurantId: String = "",
    val tableNumber: Int = 0,
    val waiterId: String = "",
    val waiterName: String = "",
    val items: List<OrderItem> = emptyList(),
    val total: Double = 0.0,
    val status: String = "PENDING", // Cambiado de OrderStatus a String para compatibilidad
    val createdAt: Long = 0L, // Cambiado de LocalDateTime a Long para compatibilidad
    val notes: String? = null
)

data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val category: String = "",
    val area: String = "KITCHEN", // Cambiado de KitchenArea a String para compatibilidad
    val quantity: Int = 0,
    val unitPrice: Double = 0.0,
    val totalPrice: Double = 0.0,
    val notes: String? = null
)

enum class OrderStatus {
    PENDING,
    IN_PROGRESS,
    READY,
    DELIVERED,
    CANCELLED
}

enum class KitchenArea {
    KITCHEN,
    BAR,
    BOTH
}

