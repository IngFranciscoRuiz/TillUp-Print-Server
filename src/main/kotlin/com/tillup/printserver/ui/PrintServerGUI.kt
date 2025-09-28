package com.tillup.printserver.ui

import com.tillup.printserver.model.Order
import com.tillup.printserver.model.OrderItem
import java.awt.*
import java.awt.event.ActionEvent
import java.awt.event.ActionListener
import java.text.SimpleDateFormat
import java.util.*
import javax.swing.*
import javax.swing.border.EmptyBorder
import javax.swing.border.TitledBorder
import javax.swing.table.DefaultTableModel

class PrintServerGUI : JFrame("TillUp Print Server v2.0") {
    
    private val statusLabel = JLabel("DESCONECTADO", SwingConstants.CENTER)
    private val logsArea = JTextArea()
    private val ordersTable = JTable()
    private val ordersModel = DefaultTableModel()
    private val statusBar = JLabel("TillUp Print Server - Sistema POS para Restaurantes")
    private val timeLabel = JLabel()
    private val statsLabel = JLabel("Órdenes: 0 | Procesadas: 0 | Errores: 0")
    
    // Contadores para estadísticas
    private var totalOrders = 0
    private var processedOrders = 0
    private var errorOrders = 0
    
    // Set para evitar duplicados
    private val processedOrderIds = mutableSetOf<String>()
    
    // Colores
    private val colorConnected = Color(76, 175, 80)
    private val colorDisconnected = Color(244, 67, 54)
    private val colorProcessing = Color(255, 152, 0)
    
    init {
        setupGUI()
        setupStatusBar()
        setupOrdersTable()
        setupLogsArea()
        updateTime()
    }
    
    private fun setupGUI() {
        defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        setSize(1200, 800)
        setLocationRelativeTo(null)
        layout = BorderLayout()
        
        // Panel principal
        val mainPanel = JPanel()
        mainPanel.layout = BorderLayout()
        mainPanel.border = EmptyBorder(10, 10, 10, 10)
        
        // Panel superior - Estado del servidor
        val statusPanel = createStatusPanel()
        mainPanel.add(statusPanel, BorderLayout.NORTH)
        
        // Panel central - Tabla de órdenes y logs
        val centerPanel = JPanel()
        centerPanel.layout = BorderLayout()
        centerPanel.border = EmptyBorder(10, 0, 10, 0)
        
        // Panel de órdenes
        val ordersPanel = createOrdersPanel()
        centerPanel.add(ordersPanel, BorderLayout.CENTER)
        
        // Panel de logs
        val logsPanel = createLogsPanel()
        centerPanel.add(logsPanel, BorderLayout.SOUTH)
        
        mainPanel.add(centerPanel, BorderLayout.CENTER)
        
        add(mainPanel)
    }
    
    private fun createStatusPanel(): JPanel {
        val panel = JPanel()
        panel.layout = BorderLayout()
        panel.border = TitledBorder("Estado del Servidor")
        
        // Panel izquierdo con estado
        val leftPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        statusLabel.font = Font("Arial", Font.BOLD, 16)
        statusLabel.foreground = colorDisconnected
        statusLabel.text = "DESCONECTADO - Esperando conexión..."
        leftPanel.add(statusLabel)
        
        // Panel derecho con botón de configuración
        val rightPanel = JPanel(FlowLayout(FlowLayout.RIGHT))
        val configButton = JButton("⚙️ Configurar")
        configButton.font = Font("Arial", Font.BOLD, 12)
        configButton.background = Color(33, 150, 243)
        configButton.foreground = Color.WHITE
        configButton.addActionListener { openConfiguration() }
        rightPanel.add(configButton)
        
        panel.add(leftPanel, BorderLayout.WEST)
        panel.add(rightPanel, BorderLayout.EAST)
        
        return panel
    }
    
    private fun createOrdersPanel(): JPanel {
        val panel = JPanel()
        panel.layout = BorderLayout()
        panel.border = TitledBorder("Órdenes en Tiempo Real")
        
        // Configurar tabla de órdenes
        ordersTable.model = ordersModel
        ordersTable.selectionModel.selectionMode = ListSelectionModel.SINGLE_SELECTION
        ordersTable.rowHeight = 25
        ordersTable.font = Font("Arial", Font.PLAIN, 12)
        
        // Columnas de la tabla
        val columns = arrayOf("ID", "Mesa", "Mesero", "Items", "Total", "Estado", "Hora")
        ordersModel.setColumnIdentifiers(columns)
        
        // Scroll para la tabla
        val scrollPane = JScrollPane(ordersTable)
        scrollPane.preferredSize = Dimension(800, 300)
        panel.add(scrollPane, BorderLayout.CENTER)
        
        return panel
    }
    
    private fun createLogsPanel(): JPanel {
        val panel = JPanel()
        panel.layout = BorderLayout()
        panel.border = TitledBorder("Logs del Sistema")
        
        // Área de logs
        logsArea.isEditable = false
        logsArea.font = Font("Consolas", Font.PLAIN, 11)
        logsArea.background = Color(30, 30, 30)
        logsArea.foreground = Color(200, 200, 200)
        
        val scrollPane = JScrollPane(logsArea)
        scrollPane.preferredSize = Dimension(800, 200)
        panel.add(scrollPane, BorderLayout.CENTER)
        
        return panel
    }
    
    private fun setupStatusBar() {
        val statusPanel = JPanel()
        statusPanel.layout = BorderLayout()
        statusPanel.border = EmptyBorder(5, 10, 5, 10)
        statusPanel.background = Color(240, 240, 240)
        
        // Panel izquierdo con estadísticas
        val leftPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        leftPanel.add(statusBar)
        leftPanel.add(Box.createHorizontalStrut(20))
        leftPanel.add(statsLabel)
        
        // Panel derecho con hora
        val rightPanel = JPanel(FlowLayout(FlowLayout.RIGHT))
        rightPanel.add(timeLabel)
        
        statusPanel.add(leftPanel, BorderLayout.WEST)
        statusPanel.add(rightPanel, BorderLayout.EAST)
        
        add(statusPanel, BorderLayout.SOUTH)
    }
    
    private fun setupOrdersTable() {
        // Configurar renderer para colorear filas
        ordersTable.setDefaultRenderer(Object::class.java, object : javax.swing.table.DefaultTableCellRenderer() {
            override fun getTableCellRendererComponent(table: JTable, value: Any?, isSelected: Boolean, hasFocus: Boolean, row: Int, column: Int): Component {
                val component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column)
                
                if (isSelected) {
                    component.background = Color(100, 150, 255)
                    component.foreground = Color.WHITE
                } else {
                    when (column) {
                        5 -> { // Columna Estado
                            when (value.toString()) {
                                "PENDING" -> {
                                    component.background = Color(255, 193, 7)
                                    component.foreground = Color.BLACK
                                }
                                "PROCESSING" -> {
                                    component.background = Color(76, 175, 80)
                                    component.foreground = Color.WHITE
                                }
                                "COMPLETED" -> {
                                    component.background = Color(33, 150, 243)
                                    component.foreground = Color.WHITE
                                }
                                else -> {
                                    component.background = Color.WHITE
                                    component.foreground = Color.BLACK
                                }
                            }
                        }
                        else -> {
                            component.background = Color.WHITE
                            component.foreground = Color.BLACK
                        }
                    }
                }
                
                return component
            }
        })
    }
    
    private fun setupLogsArea() {
        // Configurar auto-scroll
        logsArea.caret.addChangeListener {
            logsArea.caretPosition = logsArea.document.length
        }
    }
    
    private fun updateTime() {
        val timer = javax.swing.Timer(1000) {
            val formatter = SimpleDateFormat("HH:mm:ss")
            timeLabel.text = formatter.format(Date())
        }
        timer.start()
    }
    
    // Métodos públicos para actualizar la interfaz
    fun updateStatus(status: String, color: Color) {
        SwingUtilities.invokeLater {
            statusLabel.text = status
            statusLabel.foreground = color
        }
    }
    
    fun addLog(message: String) {
        SwingUtilities.invokeLater {
            val timestamp = SimpleDateFormat("HH:mm:ss").format(Date())
            val logMessage = "[$timestamp] $message\n"
            logsArea.append(logMessage)
            logsArea.caretPosition = logsArea.document.length
            
            // Limitar logs a 50 líneas para evitar spam
            if (logsArea.lineCount > 50) {
                val lines = logsArea.text.split("\n")
                val newText = lines.drop(10).joinToString("\n")
                logsArea.text = newText
            }
        }
    }
    
    fun addOrder(order: Order) {
        SwingUtilities.invokeLater {
            // Solo procesar órdenes con items y total > 0
            if (order.items.isNotEmpty() && order.total > 0) {
                // Evitar duplicados
                if (!processedOrderIds.contains(order.id)) {
                    processedOrderIds.add(order.id)
                    totalOrders++
                    
                    val formatter = SimpleDateFormat("HH:mm:ss")
                    val time = formatter.format(Date(order.createdAt))
                    
                    val itemsText = order.items.joinToString(", ") { "${it.quantity}x ${it.productName}" }
                    
                    val row = arrayOf(
                        order.id.takeLast(6), // Solo últimos 6 caracteres del ID
                        order.tableNumber.toString(),
                        order.waiterName,
                        itemsText,
                        "$${String.format("%.2f", order.total)}",
                        order.status,
                        time
                    )
                    
                    ordersModel.addRow(row)
                    
                    // Auto-scroll a la última fila
                    ordersTable.scrollRectToVisible(ordersTable.getCellRect(ordersTable.rowCount - 1, 0, true))
                    
                    // Actualizar estadísticas
                    updateStats()
                }
            }
        }
    }
    
    fun updateOrderStatus(orderId: String, newStatus: String) {
        SwingUtilities.invokeLater {
            for (i in 0 until ordersModel.rowCount) {
                if (ordersModel.getValueAt(i, 0).toString().contains(orderId.takeLast(6))) {
                    ordersModel.setValueAt(newStatus, i, 5)
                    
                    // Actualizar contadores
                    when (newStatus) {
                        "PROCESSING" -> processedOrders++
                        "ERROR" -> errorOrders++
                    }
                    updateStats()
                    break
                }
            }
        }
    }
    
    private fun updateStats() {
        statsLabel.text = "Órdenes: $totalOrders | Procesadas: $processedOrders | Errores: $errorOrders"
    }
    
    private fun openConfiguration() {
        val configDialog = ConfigDialog(this)
        configDialog.isVisible = true
        
        if (configDialog.isConfigSaved()) {
            addLog("⚙️ Configuración actualizada")
            addLog("🆔 ID del restaurante: ${configDialog.getRestaurantId()}")
            
            val kitchenPrinter = configDialog.getKitchenPrinter()
            val barPrinter = configDialog.getBarPrinter()
            
            if (kitchenPrinter != null) {
                addLog("🍳 Impresora de cocina: ${kitchenPrinter.ipAddress}:${kitchenPrinter.port}")
            }
            
            if (barPrinter != null) {
                addLog("🍺 Impresora de barra: ${barPrinter.ipAddress}:${barPrinter.port}")
            }
        }
    }
    
    fun clearOrders() {
        SwingUtilities.invokeLater {
            ordersModel.rowCount = 0
        }
    }
    
    fun clearLogs() {
        SwingUtilities.invokeLater {
            logsArea.text = ""
        }
    }
}
