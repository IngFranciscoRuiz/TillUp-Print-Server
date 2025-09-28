package com.tillup.printserver.model

data class Waiter(
    val id: String,
    val name: String,
    val isActive: Boolean = true,
    val assignedTables: List<Int> = emptyList()
)

