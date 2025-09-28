package com.tillup.printserver

import com.tillup.printserver.service.FirebaseService
import com.tillup.printserver.service.OrderProcessor
import com.tillup.printserver.service.PrinterService
import com.tillup.printserver.ui.PrintServerGUI
import com.tillup.printserver.model.Printer
import com.tillup.printserver.model.KitchenArea
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect
import java.awt.EventQueue
import javax.swing.SwingUtilities
import java.io.File

fun main() = runBlocking {
    println("🚀 TillUp Print Server - Iniciando...")
    
    try {
        // Inicializar servicios
        println("🔧 Inicializando servicios...")
        val firebaseService = FirebaseService()
        val printerService = PrinterService()
        println("✅ Servicios inicializados")
        
        // Configurar Firebase
        println("📡 Inicializando Firebase...")
        try {
            firebaseService.initialize(
                serviceAccountPath = "service-account.json",
                projectId = "tillup-e768f"
            )
            println("✅ Firebase inicializado correctamente")
        } catch (e: Exception) {
            println("❌ Error inicializando Firebase: ${e.message}")
            e.printStackTrace()
            println("⏹️ Presiona Enter para continuar...")
            readLine()
            return@runBlocking
        }
        
        // 🎨 CREAR INTERFAZ GRÁFICA
        println("🎨 Iniciando interfaz gráfica...")
        val gui = PrintServerGUI()
        
        // Configurar la GUI
        SwingUtilities.invokeLater {
            gui.isVisible = true
            gui.updateStatus("CONECTADO - Escuchando órdenes...", java.awt.Color(76, 175, 80))
            gui.addLog("🚀 TillUp Print Server iniciado correctamente")
            gui.addLog("📡 Conectado a Firebase")
            gui.addLog("🔥 Listener de órdenes activo")
        }
        
        // Crear OrderProcessor con referencia a la GUI
        val orderProcessor = OrderProcessor(firebaseService, printerService, gui)
        
        // 🔥 INICIAR LISTENER DE FIREBASE
        println("🔥 Iniciando listener de Firebase...")
        
        // Leer configuración guardada
        val config = loadConfiguration()
        val restaurantId = config["restaurant_id"] ?: "su7aGKKRyxdj9OqEZ4XejbJSqPh1"
        println("🔍 Escuchando órdenes en: users/$restaurantId/orders")
        
        // Configurar impresoras desde la configuración
        configurePrinters(printerService, config)
        
        try {
            // 🚀 CAMBIO CRÍTICO: Iniciar el OrderProcessor con listener
            orderProcessor.start(restaurantId)
            println("✅ Listener iniciado correctamente")
            
            // Actualizar GUI
            SwingUtilities.invokeLater {
                gui.addLog("✅ Listener de Firebase iniciado correctamente")
                gui.addLog("🔍 Escuchando órdenes en: users/$restaurantId/orders")
            }
        } catch (e: Exception) {
            println("❌ Error iniciando listener: ${e.message}")
            e.printStackTrace()
            SwingUtilities.invokeLater {
                gui.addLog("❌ Error iniciando listener: ${e.message}")
            }
            println("⏹️ Presiona Enter para continuar...")
            readLine()
            return@runBlocking
        }
        
        println("📡 Escuchando órdenes en tiempo real...")
        println("⏹️ Presiona Ctrl+C para detener")
        
        // 🔥 ESPERAR A QUE EL LISTENER SE ESTABLEZCA
        println("⏳ Esperando a que se establezca la conexión...")
        delay(2000) // Esperar 2 segundos para que se establezca la conexión
        println("✅ Conexión establecida")
        
        // Actualizar GUI
        SwingUtilities.invokeLater {
            gui.addLog("✅ Conexión establecida")
            gui.addLog("📡 Sistema funcionando - Esperando órdenes...")
        }
        
        // Mantener el programa ejecutándose
        var counter = 0
        while (true) {
            delay(5000) // Cambiar a 5 segundos para menos spam
            counter++
            println("📡 Sistema funcionando - Esperando órdenes... (${counter})")
            
            // Actualizar GUI cada 10 iteraciones
            if (counter % 10 == 0) {
                SwingUtilities.invokeLater {
                    gui.addLog("📡 Sistema funcionando - Esperando órdenes... (${counter})")
                }
            }
        }
        
    } catch (e: Exception) {
        println("❌ Error general: ${e.message}")
        e.printStackTrace()
        println("⏹️ Presiona Enter para continuar...")
        readLine()
    }
}

fun loadConfiguration(): Map<String, String> {
    val config = mutableMapOf<String, String>()
    try {
        val configFile = File("printserver.config")
        if (configFile.exists()) {
            val lines = configFile.readLines()
            lines.forEach { line ->
                val parts = line.split("=")
                if (parts.size == 2) {
                    config[parts[0].trim()] = parts[1].trim()
                }
            }
            println("✅ Configuración cargada desde: ${configFile.absolutePath}")
        } else {
            println("⚠️ Archivo de configuración no encontrado, usando valores por defecto")
        }
    } catch (e: Exception) {
        println("⚠️ Error cargando configuración: ${e.message}")
    }
    return config
}

fun configurePrinters(printerService: PrinterService, config: Map<String, String>) {
    try {
        // Configurar impresora de cocina
        val kitchenIp = config["kitchen_ip"]
        val kitchenPort = config["kitchen_port"]?.toIntOrNull()
        
        if (kitchenIp != null && kitchenPort != null) {
            val kitchenPrinter = Printer(
                id = "kitchen",
                name = "Impresora de Cocina",
                ipAddress = kitchenIp,
                port = kitchenPort,
                area = KitchenArea.KITCHEN,
                isActive = true
            )
            printerService.addPrinter(kitchenPrinter)
            println("✅ Impresora de cocina configurada: $kitchenIp:$kitchenPort")
        }
        
        // Configurar impresora de barra
        val barIp = config["bar_ip"]
        val barPort = config["bar_port"]?.toIntOrNull()
        
        if (barIp != null && barPort != null) {
            val barPrinter = Printer(
                id = "bar",
                name = "Impresora de Barra",
                ipAddress = barIp,
                port = barPort,
                area = KitchenArea.BAR,
                isActive = true
            )
            printerService.addPrinter(barPrinter)
            println("✅ Impresora de barra configurada: $barIp:$barPort")
        }
        
    } catch (e: Exception) {
        println("❌ Error configurando impresoras: ${e.message}")
    }
}
