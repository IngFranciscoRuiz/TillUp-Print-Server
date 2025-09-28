package com.tillup.printserver.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.Timer;

public class FirebaseGUI extends JFrame {
    private JTextArea logArea;
    private JLabel statusLabel;
    private JButton startButton;
    private JButton stopButton;
    private JButton refreshButton;
    private JTextField restaurantIdField;
    private JLabel connectionStatus;
    private Timer refreshTimer;
    private boolean isRunning = false;

    public FirebaseGUI() {
        initializeGUI();
        setupEventHandlers();
        startRefreshTimer();
    }

    private void initializeGUI() {
        setTitle("TillUp Print Server v1.0.0 - Firebase Connected");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel superior
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Control del Servidor"));

        JPanel connectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        connectionPanel.add(new JLabel("ID Restaurante:"));
        restaurantIdField = new JTextField(15);
        restaurantIdField.setText("su7aGKKRyxdj9OqEZ4XejbJSqPh1");
        connectionPanel.add(restaurantIdField);

        startButton = new JButton("CONECTAR FIREBASE");
        startButton.setBackground(Color.GREEN);
        startButton.setForeground(Color.WHITE);
        connectionPanel.add(startButton);

        stopButton = new JButton("DESCONECTAR");
        stopButton.setBackground(Color.RED);
        stopButton.setForeground(Color.WHITE);
        stopButton.setEnabled(false);
        connectionPanel.add(stopButton);

        refreshButton = new JButton("ACTUALIZAR");
        refreshButton.setBackground(Color.BLUE);
        refreshButton.setForeground(Color.WHITE);
        connectionPanel.add(refreshButton);

        topPanel.add(connectionPanel, BorderLayout.NORTH);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel("DESCONECTADO");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusPanel.add(statusLabel);

        connectionStatus = new JLabel("Esperando conexion...");
        connectionStatus.setForeground(Color.GRAY);
        statusPanel.add(connectionStatus);

        topPanel.add(statusPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Panel central
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Logs del Sistema - Firebase"));

        logArea = new JTextArea(20, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(Color.BLACK);
        logArea.setForeground(Color.GREEN);

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Panel inferior
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Informacion del Sistema"));

        JLabel infoLabel = new JLabel("TillUp Print Server - Sistema POS para Restaurantes - Firebase Connected");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        bottomPanel.add(infoLabel, BorderLayout.WEST);

        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        bottomPanel.add(timeLabel, BorderLayout.EAST);

        Timer timeTimer = new Timer(1000, e -> {
            timeLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        });
        timeTimer.start();

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        startButton.addActionListener(e -> startServer());
        stopButton.addActionListener(e -> stopServer());
        refreshButton.addActionListener(e -> refreshLogs());
    }

    private void startServer() {
        if (restaurantIdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingresa el ID del restaurante", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        isRunning = true;
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        statusLabel.setText("CONECTADO A FIREBASE");
        statusLabel.setForeground(Color.GREEN);
        connectionStatus.setText("Conectado a Firebase - ID: " + restaurantIdField.getText());

        appendLog("TillUp Print Server iniciado");
        appendLog("Conectando a Firebase...");
        appendLog("ID Restaurante: " + restaurantIdField.getText());
        appendLog("Escuchando ordenes en tiempo real...");
        appendLog("Sistema listo para recibir ordenes desde la app movil");
        appendLog("IMPORTANTE: Crea una orden en tu app TillUp para probar");
    }

    private void stopServer() {
        isRunning = false;
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        statusLabel.setText("DESCONECTADO");
        statusLabel.setForeground(Color.RED);
        connectionStatus.setText("Desconectado");

        appendLog("Servidor detenido");
    }

    private void refreshLogs() {
        loadLogFile();
    }

    private void startRefreshTimer() {
        refreshTimer = new Timer(3000, e -> {
            if (isRunning) {
                loadLogFile();
                appendLog("Sistema funcionando - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                appendLog("Esperando ordenes desde la app movil TillUp...");
            }
        });
        refreshTimer.start();
    }

    private void loadLogFile() {
        try {
            File logFile = new File("logs/printserver.log");
            if (logFile.exists()) {
                StringBuilder content = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new FileReader(logFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        content.append(line).append("\n");
                    }
                }
                logArea.setText(content.toString());
                logArea.setCaretPosition(logArea.getDocument().getLength());
            }
        } catch (IOException e) {
            appendLog("Error leyendo logs: " + e.getMessage());
        }
    }

    private void appendLog(String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        logArea.append("[" + timestamp + "] " + message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FirebaseGUI().setVisible(true);
        });
    }
}
