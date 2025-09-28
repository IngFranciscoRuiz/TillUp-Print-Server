package com.tillup.printserver.ui

import com.tillup.printserver.model.KitchenArea
import com.tillup.printserver.model.Printer
import java.awt.*
import java.awt.event.ActionEvent
import java.awt.event.ActionListener
import javax.swing.*

class ConfigDialog(parent: JFrame) : JDialog(parent, "Configuración del Print Server", true) {
    
    private val restaurantIdField = JTextField("su7aGKKRyxdj9OqEZ4XejbJSqPh1", 30)
    private val kitchenIpField = JTextField("192.168.1.100", 15)
    private val kitchenPortField = JTextField("9100", 5)
    private val barIpField = JTextField("192.168.1.101", 15)
    private val barPortField = JTextField("9100", 5)
    
    private var configSaved = false
    
    init {
        setupDialog()
        setupLayout()
        setupActions()
        loadConfigFromFile()
    }
    
    private fun setupDialog() {
        defaultCloseOperation = DISPOSE_ON_CLOSE
        setSize(500, 400)
        setLocationRelativeTo(parent)
        isResizable = false
    }
    
    private fun setupLayout() {
        layout = BorderLayout()
        rootPane.border = BorderFactory.createEmptyBorder(20, 20, 20, 20)
        
        // Panel principal
        val mainPanel = JPanel()
        mainPanel.layout = BoxLayout(mainPanel, BoxLayout.Y_AXIS)
        
        // Título
        val titleLabel = JLabel("Configuración del Print Server")
        titleLabel.font = Font("Arial", Font.BOLD, 16)
        titleLabel.alignmentX = Component.CENTER_ALIGNMENT
        mainPanel.add(titleLabel)
        mainPanel.add(Box.createVerticalStrut(20))
        
        // Configuración del restaurante
        val restaurantPanel = createRestaurantPanel()
        mainPanel.add(restaurantPanel)
        mainPanel.add(Box.createVerticalStrut(20))
        
        // Configuración de impresoras
        val printersPanel = createPrintersPanel()
        mainPanel.add(printersPanel)
        mainPanel.add(Box.createVerticalStrut(20))
        
        // Botones
        val buttonsPanel = createButtonsPanel()
        mainPanel.add(buttonsPanel)
        
        add(mainPanel, BorderLayout.CENTER)
    }
    
    private fun createRestaurantPanel(): JPanel {
        val panel = JPanel()
        panel.layout = BoxLayout(panel, BoxLayout.Y_AXIS)
        panel.border = BorderFactory.createTitledBorder("Configuración del Restaurante")
        
        val label = JLabel("ID del Restaurante:")
        label.font = Font("Arial", Font.BOLD, 12)
        panel.add(label)
        panel.add(Box.createVerticalStrut(5))
        
        restaurantIdField.font = Font("Arial", Font.PLAIN, 12)
        panel.add(restaurantIdField)
        panel.add(Box.createVerticalStrut(10))
        
        val helpLabel = JLabel("<html><i>Este ID debe coincidir con el ID del restaurante en Firebase</i></html>")
        helpLabel.font = Font("Arial", Font.ITALIC, 10)
        helpLabel.foreground = Color.GRAY
        panel.add(helpLabel)
        
        return panel
    }
    
    private fun createPrintersPanel(): JPanel {
        val panel = JPanel()
        panel.layout = BoxLayout(panel, BoxLayout.Y_AXIS)
        panel.border = BorderFactory.createTitledBorder("Configuración de Impresoras")
        
        // Impresora de cocina
        val kitchenPanel = createPrinterPanel("Impresora de Cocina", kitchenIpField, kitchenPortField)
        panel.add(kitchenPanel)
        panel.add(Box.createVerticalStrut(15))
        
        // Impresora de barra
        val barPanel = createPrinterPanel("Impresora de Barra", barIpField, barPortField)
        panel.add(barPanel)
        
        return panel
    }
    
    private fun createPrinterPanel(title: String, ipField: JTextField, portField: JTextField): JPanel {
        val panel = JPanel()
        panel.layout = FlowLayout(FlowLayout.LEFT)
        
        val label = JLabel("$title:")
        label.font = Font("Arial", Font.BOLD, 12)
        label.preferredSize = Dimension(120, 25)
        panel.add(label)
        
        val ipLabel = JLabel("IP:")
        panel.add(ipLabel)
        ipField.font = Font("Arial", Font.PLAIN, 12)
        panel.add(ipField)
        
        val portLabel = JLabel("Puerto:")
        panel.add(portLabel)
        portField.font = Font("Arial", Font.PLAIN, 12)
        panel.add(portField)
        
        return panel
    }
    
    private fun createButtonsPanel(): JPanel {
        val panel = JPanel()
        panel.layout = FlowLayout(FlowLayout.CENTER)
        
        val saveButton = JButton("Guardar Configuración")
        saveButton.font = Font("Arial", Font.BOLD, 12)
        saveButton.background = Color(76, 175, 80)
        saveButton.foreground = Color.WHITE
        saveButton.addActionListener { saveConfiguration() }
        
        val cancelButton = JButton("Cancelar")
        cancelButton.font = Font("Arial", Font.BOLD, 12)
        cancelButton.background = Color(244, 67, 54)
        cancelButton.foreground = Color.WHITE
        cancelButton.addActionListener { dispose() }
        
        panel.add(saveButton)
        panel.add(Box.createHorizontalStrut(10))
        panel.add(cancelButton)
        
        return panel
    }
    
    private fun setupActions() {
        // Enter en cualquier campo guarda la configuración
        val saveAction = object : AbstractAction() {
            override fun actionPerformed(e: ActionEvent) {
                saveConfiguration()
            }
        }
        
        restaurantIdField.addActionListener(saveAction)
        kitchenIpField.addActionListener(saveAction)
        kitchenPortField.addActionListener(saveAction)
        barIpField.addActionListener(saveAction)
        barPortField.addActionListener(saveAction)
    }
    
    private fun saveConfiguration() {
        try {
            // Validar campos
            if (restaurantIdField.text.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El ID del restaurante no puede estar vacío", "Error", JOptionPane.ERROR_MESSAGE)
                return
            }
            
            val kitchenPort = kitchenPortField.text.toIntOrNull()
            val barPort = barPortField.text.toIntOrNull()
            
            if (kitchenPort == null || kitchenPort <= 0 || kitchenPort > 65535) {
                JOptionPane.showMessageDialog(this, "El puerto de cocina debe ser un número entre 1 y 65535", "Error", JOptionPane.ERROR_MESSAGE)
                return
            }
            
            if (barPort == null || barPort <= 0 || barPort > 65535) {
                JOptionPane.showMessageDialog(this, "El puerto de barra debe ser un número entre 1 y 65535", "Error", JOptionPane.ERROR_MESSAGE)
                return
            }
            
            // Guardar configuración en archivo
            saveConfigToFile()
            
            configSaved = true
            JOptionPane.showMessageDialog(this, "Configuración guardada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE)
            dispose()
            
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(this, "Error al guardar la configuración: ${e.message}", "Error", JOptionPane.ERROR_MESSAGE)
        }
    }
    
    private fun saveConfigToFile() {
        val configFile = java.io.File("printserver.config")
        val config = """
            restaurant_id=${restaurantIdField.text.trim()}
            kitchen_ip=${kitchenIpField.text.trim()}
            kitchen_port=${kitchenPortField.text.trim()}
            bar_ip=${barIpField.text.trim()}
            bar_port=${barPortField.text.trim()}
        """.trimIndent()
        
        configFile.writeText(config)
        println("✅ Configuración guardada en: ${configFile.absolutePath}")
    }
    
    private fun loadConfigFromFile() {
        try {
            val configFile = java.io.File("printserver.config")
            if (configFile.exists()) {
                val lines = configFile.readLines()
                lines.forEach { line ->
                    val parts = line.split("=")
                    if (parts.size == 2) {
                        when (parts[0].trim()) {
                            "restaurant_id" -> restaurantIdField.text = parts[1].trim()
                            "kitchen_ip" -> kitchenIpField.text = parts[1].trim()
                            "kitchen_port" -> kitchenPortField.text = parts[1].trim()
                            "bar_ip" -> barIpField.text = parts[1].trim()
                            "bar_port" -> barPortField.text = parts[1].trim()
                        }
                    }
                }
                println("✅ Configuración cargada desde: ${configFile.absolutePath}")
            }
        } catch (e: Exception) {
            println("⚠️ No se pudo cargar la configuración: ${e.message}")
        }
    }
    
    fun getRestaurantId(): String = restaurantIdField.text.trim()
    
    fun getKitchenPrinter(): Printer? {
        val ip = kitchenIpField.text.trim()
        val port = kitchenPortField.text.toIntOrNull() ?: return null
        return if (ip.isNotEmpty()) Printer("kitchen", "Impresora de Cocina", ip, port, KitchenArea.KITCHEN, true) else null
    }
    
    fun getBarPrinter(): Printer? {
        val ip = barIpField.text.trim()
        val port = barPortField.text.toIntOrNull() ?: return null
        return if (ip.isNotEmpty()) Printer("bar", "Impresora de Barra", ip, port, KitchenArea.BAR, true) else null
    }
    
    fun isConfigSaved(): Boolean = configSaved
}
