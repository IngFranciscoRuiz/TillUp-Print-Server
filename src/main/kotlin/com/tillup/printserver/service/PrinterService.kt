package com.tillup.printserver.service

import com.tillup.printserver.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.net.Socket
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.text.DecimalFormat

class PrinterService {
    private val printers = mutableMapOf<String, Printer>()
    private val printerStatus = mutableMapOf<String, PrinterStatus>()
    
    fun addPrinter(printer: Printer) {
        printers[printer.id] = printer
        printerStatus[printer.id] = PrinterStatus(
            printerId = printer.id,
            isOnline = false
        )
    }
    
    fun removePrinter(printerId: String) {
        printers.remove(printerId)
        printerStatus.remove(printerId)
    }
    
    fun getPrinters(): List<Printer> = printers.values.toList()
    
    fun getPrinterStatus(printerId: String): PrinterStatus? = printerStatus[printerId]
    
    suspend fun printOrder(order: Order) = withContext(Dispatchers.IO) {
        val kitchenItems = order.items.filter { it.area == "KITCHEN" }
        val barItems = order.items.filter { it.area == "BAR" }
        
        // Imprimir para cocina
        if (kitchenItems.isNotEmpty()) {
            val kitchenPrinter = printers.values.find { it.area == KitchenArea.KITCHEN && it.isActive }
            if (kitchenPrinter != null) {
                printToPrinter(kitchenPrinter, createKitchenTicket(order, kitchenItems))
            }
        }
        
        // Imprimir para barra
        if (barItems.isNotEmpty()) {
            val barPrinter = printers.values.find { it.area == KitchenArea.BAR && it.isActive }
            if (barPrinter != null) {
                printToPrinter(barPrinter, createBarTicket(order, barItems))
            }
        }
    }
    
    private suspend fun printToPrinter(printer: Printer, content: String) {
        try {
            // Para impresoras USB, usar el comando print de Windows
            if (printer.ipAddress.startsWith("USB") || printer.ipAddress.startsWith("COM") || printer.ipAddress.startsWith("POS")) {
                printToUSBPrinter(printer, content)
            } else {
                // Para impresoras de red, usar Socket
                printToNetworkPrinter(printer, content)
            }
            
        } catch (e: Exception) {
            val currentStatus = printerStatus[printer.id]
            if (currentStatus != null) {
                printerStatus[printer.id] = currentStatus.copy(
                    isOnline = false,
                    errorMessage = e.message
                )
            }
            println("❌ Error enviando a ${printer.name}: ${e.message}")
        }
    }
    
    private suspend fun printToUSBPrinter(printer: Printer, content: String) {
        try {
            // Crear archivo temporal para ESC/POS
            val tempFile = File.createTempFile("ticket_", ".bin")
            
            // Generar bytes ESC/POS simples y seguros
            val escPosBytes = buildSimpleEscPos(content)
            tempFile.writeBytes(escPosBytes)
            
            // Enviar archivo binario a la impresora usando PowerShell
            val process = ProcessBuilder("powershell", "-Command", 
                "Get-Content '${tempFile.absolutePath}' -Encoding Byte | Out-Printer -Name 'POS-80'")
                .redirectErrorStream(true)
                .start()
            
            val exitCode = process.waitFor()
            tempFile.delete()
            
            if (exitCode == 0) {
                val currentStatus = printerStatus[printer.id]
                if (currentStatus != null) {
                    printerStatus[printer.id] = currentStatus.copy(
                        isOnline = true,
                        lastPrintTime = LocalDateTime.now(),
                        errorMessage = null
                    )
                }
                println("✅ Ticket ESC/POS simple enviado a ${printer.name}")
            } else {
                throw Exception("Error enviando ESC/POS (código: $exitCode)")
            }
            
        } catch (e: Exception) {
            throw Exception("Error imprimiendo ESC/POS: ${e.message}")
        }
    }
    
    private fun buildSimpleEscPos(content: String): ByteArray {
        val bytes = mutableListOf<Byte>()
        
        // ESC @ - Inicializar impresora (RESET) - MUY IMPORTANTE
        bytes.add(27) // ESC
        bytes.add(64) // @
        
        // ESC a 0 - Alineación izquierda
        bytes.add(27) // ESC
        bytes.add(97) // a
        bytes.add(0) // 0 (izquierda)
        
        // GS W n - Establecer ancho de área de impresión (60 caracteres para 80mm)
        bytes.add(29) // GS
        bytes.add(87) // W
        bytes.add(60) // 60 caracteres
        
        // Convertir contenido línea por línea SIN comandos adicionales
        content.split("\n").forEach { line ->
            // Agregar línea tal como está
            line.forEach { char ->
                bytes.add(char.code.toByte())
            }
            // Agregar solo LF (no CR+LF)
            bytes.add(10) // LF
        }
        
        // ESC d 2 - Alimentar solo 2 líneas (no 3)
        bytes.add(27) // ESC
        bytes.add(100) // d
        bytes.add(2) // 2 líneas
        
        // GS V 66 0 - Cortar papel
        bytes.add(29) // GS
        bytes.add(86) // V
        bytes.add(66) // 66
        bytes.add(0) // 0
        
        return bytes.toByteArray()
    }
    
    private fun buildEscPos80mm(content: String): ByteArray {
        val bytes = mutableListOf<Byte>()
        
        // ESC @ - Inicializar impresora (RESET)
        bytes.add(27) // ESC
        bytes.add(64) // @
        
        // ESC C 0 - Configurar longitud de página (80mm)
        bytes.add(27) // ESC
        bytes.add(67) // C
        bytes.add(0) // 0 (80mm)
        
        // GS ! 0 - Configurar tamaño de fuente normal (1x1)
        bytes.add(29) // GS
        bytes.add(33) // !
        bytes.add(0) // 0 (normal)
        
        // ESC a 0 - Alineación izquierda
        bytes.add(27) // ESC
        bytes.add(97) // a
        bytes.add(0) // 0 (izquierda)
        
        // ESC M 0 - Fuente A (normal)
        bytes.add(27) // ESC
        bytes.add(77) // M
        bytes.add(0) // 0 (fuente A)
        
        // ESC E 0 - Sin énfasis
        bytes.add(27) // ESC
        bytes.add(69) // E
        bytes.add(0) // 0 (normal)
        
        // Convertir contenido línea por línea con wrap a 48 caracteres
        content.split("\n").forEach { line ->
            // Hacer wrap a 48 caracteres para impresora 80mm
            val wrappedLines = wrap(line, 48)
            wrappedLines.forEach { wrappedLine ->
                // Agregar línea
                wrappedLine.forEach { char ->
                    bytes.add(char.code.toByte())
                }
                // Agregar CR+LF
                bytes.add(13) // CR
                bytes.add(10) // LF
            }
        }
        
        // ESC d 3 - Alimentar 3 líneas
        bytes.add(27) // ESC
        bytes.add(100) // d
        bytes.add(3) // 3 líneas
        
        // GS V 66 0 - Cortar papel
        bytes.add(29) // GS
        bytes.add(86) // V
        bytes.add(66) // 66
        bytes.add(0) // 0
        
        return bytes.toByteArray()
    }
    
    private fun convertToEscPos(content: String): ByteArray {
        val bytes = mutableListOf<Byte>()
        
        // ESC @ - Inicializar impresora (RESET)
        bytes.add(27) // ESC
        bytes.add(64) // @
        
        // GS ! 0 - Configurar tamaño de fuente normal (1x1)
        bytes.add(29) // GS
        bytes.add(33) // !
        bytes.add(0) // 0 (normal)
        
        // ESC a 0 - Alineación izquierda
        bytes.add(27) // ESC
        bytes.add(97) // a
        bytes.add(0) // 0 (izquierda)
        
        // ESC M 0 - Fuente A (normal)
        bytes.add(27) // ESC
        bytes.add(77) // M
        bytes.add(0) // 0 (fuente A)
        
        // ESC E 0 - Sin énfasis
        bytes.add(27) // ESC
        bytes.add(69) // E
        bytes.add(0) // 0 (normal)
        
        // Convertir contenido línea por línea
        content.split("\n").forEach { line ->
            // Agregar línea
            line.forEach { char ->
                bytes.add(char.code.toByte())
            }
            // Agregar CR+LF
            bytes.add(13) // CR
            bytes.add(10) // LF
        }
        
        // ESC d 3 - Cortar papel (3 líneas)
        bytes.add(27) // ESC
        bytes.add(100) // d
        bytes.add(3) // 3
        
        return bytes.toByteArray()
    }
    
    private fun buildEscPos(content: String, columns: Int = 32, codepage: Int = 16): ByteArray {
        val out = mutableListOf<Byte>()

        // Reset de impresora POS (igual que TillUp)
        out += 27; out += 64            // ESC @
        
        // Configuración POS específica (igual que TillUp)
        out += 27; out += 50            // ESC 2 - Interlineado por defecto
        out += 27; out += 77; out += 0  // ESC M 0 - Fuente A
        out += 29; out += 33; out += 0  // GS ! 0 - Tamaño normal
        out += 27; out += 97; out += 0  // ESC a 0 - Alineación izquierda
        
        // Configuración específica para POS (igual que TillUp)
        out += 27; out += 116; out += 16.toByte() // ESC t 16 - Codepage Windows-1252
        
        // Imprime línea a línea con wrap duro a 'columns' (32 para 58mm)
        val norm = normalizeAccents(content)
        norm.lines().forEach { raw ->
            wrap(raw, columns).forEach { line ->
                line.forEach { ch -> out += ch.code.toByte() }
                out += 13; out += 10        // CR LF
            }
        }

        // Comandos POS para finalizar (igual que TillUp)
        out += 27; out += 100; out += 3     // ESC d 3 - Alimentar 3 líneas
        out += 29; out += 86; out += 66; out += 0  // GS V 66 0 - Cortar papel

        return out.toByteArray()
    }
    
    // Word-wrap simple
    private fun wrap(text: String, width: Int): List<String> {
        if (text.length <= width) return listOf(text)
        val out = mutableListOf<String>()
        var i = 0
        while (i < text.length) {
            val end = (i + width).coerceAtMost(text.length)
            out += text.substring(i, end)
            i = end
        }
        return out
    }
    
    // Mapea caracteres no soportados por la codepage
    private fun normalizeAccents(s: String) = s
        .replace('€', 'E')
        .replace('ñ', 'n')
        .replace('á', 'a')
        .replace('é', 'e')
        .replace('í', 'i')
        .replace('ó', 'o')
        .replace('ú', 'u')
        .replace('ü', 'u')
        .replace('¿', '?')
        .replace('¡', '!')
    
    private fun updateOnline(id: String) {
        printerStatus[id]?.let {
            printerStatus[id] = it.copy(isOnline = true, lastPrintTime = LocalDateTime.now(), errorMessage = null)
        }
    }
    
    private suspend fun printToNetworkPrinter(printer: Printer, content: String) {
        try {
            Socket(printer.ipAddress, printer.port).use { socket ->
                val esc = buildEscPos(content, columns = 32)
                socket.getOutputStream().use { os ->
                    os.write(esc)
                    os.flush()
                }
            }
            updateOnline(printer.id)
            println("✅ Ticket ESC/POS enviado a ${printer.name} (${printer.ipAddress})")
        } catch (e: Exception) {
            throw Exception("Error ESC/POS por red: ${e.message}")
        }
    }
    
    private fun createKitchenTicket(order: Order, items: List<OrderItem>): String {
        val sb = StringBuilder()
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SS")
        
        // Formato exacto solicitado para impresoras térmicas 80mm
        sb.append("TEST DE IMPRESION - TillUp Print Server\n")
        sb.append("Fecha: ${LocalDateTime.ofEpochSecond(order.createdAt / 1000, 0, java.time.ZoneOffset.UTC).format(formatter)}\n")
        sb.append("Impresora: POS-80\n")
        sb.append("Puerto: USB001\n")
        sb.append("\n")
        sb.append("============================================================\n")
        sb.append("                          COCINA\n")
        sb.append("============================================================\n")
        sb.append("Mesa: ${order.tableNumber}\n")
        sb.append("Mesero: ${order.waiterName}\n")
        sb.append("Hora: ${LocalDateTime.ofEpochSecond(order.createdAt / 1000, 0, java.time.ZoneOffset.UTC).format(formatter)}\n")
        sb.append("Orden: #${order.id.takeLast(6)}\n")
        sb.append("------------------------------------------------------------\n")
        
        items.forEach { item ->
            sb.append("${item.quantity}x ${item.productName}\n")
            if (!item.notes.isNullOrBlank()) {
                sb.append("   Nota: ${item.notes}\n")
            }
            sb.append("   $${DecimalFormat("#0.00").format(item.totalPrice)}\n")
            sb.append("\n")
        }
        
        if (!order.notes.isNullOrBlank()) {
            sb.append("NOTAS GENERALES:\n")
            sb.append(order.notes).append("\n")
        }
        
        // Calcular total
        val total = items.sumOf { it.totalPrice }
        sb.append("============================================================\n")
        sb.append("Total: $${DecimalFormat("#0.00").format(total)}\n")
        sb.append("============================================================\n")
        sb.append("\n")
        
        return sb.toString()
    }
    
    private fun createBarTicket(order: Order, items: List<OrderItem>): String {
        val sb = StringBuilder()
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SS")
        
        // Formato exacto solicitado para impresoras térmicas 80mm
        sb.append("TEST DE IMPRESION - TillUp Print Server\n")
        sb.append("Fecha: ${LocalDateTime.ofEpochSecond(order.createdAt / 1000, 0, java.time.ZoneOffset.UTC).format(formatter)}\n")
        sb.append("Impresora: POS-80\n")
        sb.append("Puerto: USB001\n")
        sb.append("\n")
        sb.append("============================================================\n")
        sb.append("          BARRA\n")
        sb.append("============================================================\n")
        sb.append("Mesa: ${order.tableNumber}\n")
        sb.append("Mesero: ${order.waiterName}\n")
        sb.append("Hora: ${LocalDateTime.ofEpochSecond(order.createdAt / 1000, 0, java.time.ZoneOffset.UTC).format(formatter)}\n")
        sb.append("Orden: #${order.id.takeLast(6)}\n")
        sb.append("------------------------------------------------------------\n")
        
        items.forEach { item ->
            sb.append("${item.quantity}x ${item.productName}\n")
            if (!item.notes.isNullOrBlank()) {
                sb.append("   Nota: ${item.notes}\n")
            }
            sb.append("   $${DecimalFormat("#0.00").format(item.totalPrice)}\n")
            sb.append("\n")
        }
        
        if (!order.notes.isNullOrBlank()) {
            sb.append("NOTAS GENERALES:\n")
            sb.append(order.notes).append("\n")
        }
        
        // Calcular total
        val total = items.sumOf { it.totalPrice }
        sb.append("============================================================\n")
        sb.append("Total: $${DecimalFormat("#0.00").format(total)}\n")
        sb.append("============================================================\n")
        sb.append("\n")
        
        return sb.toString()
    }
    
    suspend fun testPrinter(printerId: String): Boolean {
        val printer = printers[printerId] ?: return false
        
        return try {
            val socket = Socket(printer.ipAddress, printer.port)
            socket.close()
            
            val currentStatus = printerStatus[printerId]
            if (currentStatus != null) {
                printerStatus[printerId] = currentStatus.copy(
                    isOnline = true,
                    errorMessage = null
                )
            }
            true
        } catch (e: Exception) {
            val currentStatus = printerStatus[printerId]
            if (currentStatus != null) {
                printerStatus[printerId] = currentStatus.copy(
                    isOnline = false,
                    errorMessage = e.message
                )
            }
            false
        }
    }
}

// Extensión para repetir strings
private operator fun String.times(count: Int): String = this.repeat(count)

