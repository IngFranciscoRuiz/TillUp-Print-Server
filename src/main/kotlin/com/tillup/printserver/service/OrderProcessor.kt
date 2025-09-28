package com.tillup.printserver.service

import com.tillup.printserver.model.*
import com.tillup.printserver.ui.PrintServerGUI
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect
import java.time.LocalDateTime
import javax.swing.SwingUtilities

class OrderProcessor(
    private val firebaseService: FirebaseService,
    private val printerService: PrinterService,
    private val gui: PrintServerGUI? = null
) {
    private var isRunning = false
    private var processingJob: Job? = null
    
    fun start(restaurantId: String) {
        if (isRunning) {
            println("⚠️ OrderProcessor ya está ejecutándose")
            return
        }
        
        isRunning = true
        processingJob = CoroutineScope(Dispatchers.IO).launch {
            try {
                println("🚀 Iniciando procesamiento de órdenes para restaurante: $restaurantId")
                println("🔥 DEBUG: Iniciando listener de Firebase...")
                
                firebaseService.listenToOrders(restaurantId).collect { order ->
                    println("🔥 DEBUG: ✅ Orden recibida del listener: ${order.id}")
                    processOrder(order, restaurantId)
                }
            } catch (e: Exception) {
                println("❌ Error en procesamiento de órdenes: ${e.message}")
            }
        }
    }
    
    fun stop() {
        isRunning = false
        processingJob?.cancel()
        processingJob = null
        println("⏹️ OrderProcessor detenido")
    }
    
    private suspend fun processOrder(order: Order, restaurantId: String) {
        try {
            println("📋 Procesando orden #${order.id.takeLast(6)} - Mesa ${order.tableNumber}")
            
            // 🎨 ACTUALIZAR GUI - Agregar orden a la tabla
            gui?.let { gui ->
                SwingUtilities.invokeLater {
                    gui.addOrder(order)
                    gui.addLog("📋 Nueva orden recibida: #${order.id.takeLast(6)} - Mesa ${order.tableNumber}")
                }
            }
            
            // Verificar que la orden tenga items
            if (order.items.isEmpty()) {
                println("⚠️ Orden sin items, saltando...")
                gui?.let { gui ->
                    SwingUtilities.invokeLater {
                        gui.addLog("⚠️ Orden sin items, saltando...")
                    }
                }
                return
            }
            
            // Separar items por área
            val kitchenItems = order.items.filter { it.area == "KITCHEN" }
            val barItems = order.items.filter { it.area == "BAR" }
            
            // Verificar que hay impresoras disponibles
            val hasKitchenPrinter = printerService.getPrinters().any { 
                it.area == KitchenArea.KITCHEN && it.isActive 
            }
            val hasBarPrinter = printerService.getPrinters().any { 
                it.area == KitchenArea.BAR && it.isActive 
            }
            
            if (kitchenItems.isNotEmpty() && !hasKitchenPrinter) {
                println("⚠️ Items de cocina pero sin impresora de cocina configurada")
                gui?.let { gui ->
                    SwingUtilities.invokeLater {
                        gui.addLog("⚠️ Items de cocina pero sin impresora de cocina configurada")
                    }
                }
            }
            
            if (barItems.isNotEmpty() && !hasBarPrinter) {
                println("⚠️ Items de barra pero sin impresora de barra configurada")
                gui?.let { gui ->
                    SwingUtilities.invokeLater {
                        gui.addLog("⚠️ Items de barra pero sin impresora de barra configurada")
                    }
                }
            }
            
            // Imprimir tickets
            printerService.printOrder(order)
            
            // Actualizar estado de la orden a IN_PROGRESS
            firebaseService.updateOrderStatus(restaurantId, order.id, "IN_PROGRESS")
            
            // 🎨 ACTUALIZAR GUI - Actualizar estado de la orden
            gui?.let { gui ->
                SwingUtilities.invokeLater {
                    gui.updateOrderStatus(order.id, "PROCESSING")
                    gui.addLog("✅ Orden procesada exitosamente")
                }
            }
            
            println("✅ Orden procesada exitosamente")
            
        } catch (e: Exception) {
            println("❌ Error procesando orden ${order.id}: ${e.message}")
            gui?.let { gui ->
                SwingUtilities.invokeLater {
                    gui.addLog("❌ Error procesando orden ${order.id}: ${e.message}")
                }
            }
        }
    }
    
    fun getStatus(): String {
        return if (isRunning) "🟢 Ejecutándose" else "🔴 Detenido"
    }
}


