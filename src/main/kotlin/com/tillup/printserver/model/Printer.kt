package com.tillup.printserver.model

data class Printer(
    val id: String,
    val name: String,
    val ipAddress: String,
    val port: Int = 9100,
    val area: KitchenArea,
    val isActive: Boolean = true,
    val isOnline: Boolean = false,
    val lastSeen: java.time.LocalDateTime? = null
)

data class PrinterStatus(
    val printerId: String,
    val isOnline: Boolean,
    val lastPrintTime: java.time.LocalDateTime? = null,
    val errorMessage: String? = null
)

