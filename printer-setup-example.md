# 🖨️ Configuración de Impresoras para TillUp Print Server

## 📋 Impresoras Recomendadas

### 1. Impresoras de Cocina
- **Epson TM-T20III** - Ideal para cocinas
- **Star TSP143III** - Resistente y confiable
- **Citizen CT-S310II** - Compacta y eficiente

### 2. Impresoras de Barra
- **Epson TM-T20III** - Misma que cocina
- **Star TSP143III** - Excelente para bares
- **Citizen CT-S310II** - Perfecta para espacios reducidos

## 🔧 Configuración de Red

### 1. Configuración IP Estática
```bash
# Ejemplo de configuración
Impresora Cocina:
- IP: 192.168.1.100
- Máscara: 255.255.255.0
- Gateway: 192.168.1.1
- Puerto: 9100

Impresora Barra:
- IP: 192.168.1.101
- Máscara: 255.255.255.0
- Gateway: 192.168.1.1
- Puerto: 9100
```

### 2. Verificar Conectividad
```bash
# Probar conexión
telnet 192.168.1.100 9100

# Si funciona, deberías ver:
# Trying 192.168.1.100...
# Connected to 192.168.1.100.
# Escape character is '^]'.
```

## ⚙️ Configuración por Marca

### Epson TM-T20III
1. **Configurar IP**
   - Menú → Configuración → Red → TCP/IP
   - IP: 192.168.1.100
   - Máscara: 255.255.255.0
   - Gateway: 192.168.1.1

2. **Configurar Puerto**
   - Puerto: 9100
   - Protocolo: RAW

3. **Probar Impresión**
   ```bash
   echo "Test de impresora" | nc 192.168.1.100 9100
   ```

### Star TSP143III
1. **Configurar IP**
   - Menú → Configuración → Red → TCP/IP
   - IP: 192.168.1.101
   - Máscara: 255.255.255.0
   - Gateway: 192.168.1.1

2. **Configurar Puerto**
   - Puerto: 9100
   - Protocolo: RAW

3. **Probar Impresión**
   ```bash
   echo "Test de impresora" | nc 192.168.1.101 9100
   ```

### Citizen CT-S310II
1. **Configurar IP**
   - Menú → Configuración → Red → TCP/IP
   - IP: 192.168.1.102
   - Máscara: 255.255.255.0
   - Gateway: 192.168.1.1

2. **Configurar Puerto**
   - Puerto: 9100
   - Protocolo: RAW

3. **Probar Impresión**
   ```bash
   echo "Test de impresora" | nc 192.168.1.102 9100
   ```

## 🔧 Configuración en Print Server

### 1. Agregar Impresoras
```kotlin
// En Main.kt - Configuración por defecto
printerService.addPrinter(
    Printer(
        id = "kitchen_printer",
        name = "Impresora Cocina",
        ipAddress = "192.168.1.100",
        port = 9100,
        area = KitchenArea.KITCHEN
    )
)

printerService.addPrinter(
    Printer(
        id = "bar_printer",
        name = "Impresora Barra",
        ipAddress = "192.168.1.101",
        port = 9100,
        area = KitchenArea.BAR
    )
)
```

### 2. Probar Conexión
1. Abrir Print Server
2. Hacer clic en "Test" para cada impresora
3. Verificar que muestre "Online"

## 🧪 Pruebas de Impresión

### 1. Test Básico
```bash
# Enviar texto simple
echo "Hola Mundo" | nc 192.168.1.100 9100
```

### 2. Test con Formato
```bash
# Crear archivo de prueba
cat > test.txt << EOF
========================================
           COCINA
========================================
Mesa: 5
Mesero: Juan Pérez
Hora: 15/01/2024 14:30
Orden: #123456
----------------------------------------
2x Hamburguesa Clásica
   Nota: Sin cebolla
   $25.00

========================================
EOF

# Enviar a impresora
nc 192.168.1.100 9100 < test.txt
```

### 3. Test desde Print Server
1. Abrir Print Server
2. Conectar a Firebase
3. Crear orden de prueba en app móvil
4. Verificar impresión automática

## 🚨 Solución de Problemas

### Error: "Connection refused"
```bash
# Verificar que la impresora esté encendida
ping 192.168.1.100

# Verificar que el puerto esté abierto
nmap -p 9100 192.168.1.100
```

### Error: "Timeout"
```bash
# Verificar conectividad de red
traceroute 192.168.1.100

# Verificar firewall
sudo ufw allow 9100
```

### Error: "Impresora no responde"
1. Verificar configuración IP
2. Confirmar que el puerto 9100 esté abierto
3. Revisar cables de red
4. Reiniciar impresora

## 📊 Monitoreo

### 1. Estado de Impresoras
- **Online**: Conectada y funcionando
- **Offline**: No responde
- **Error**: Problema de conexión

### 2. Logs de Impresión
```bash
# Ver logs de impresión
grep "Ticket enviado" logs/printserver.log

# Ver errores de impresión
grep "Error enviando" logs/printserver.log
```

### 3. Métricas
- **Tickets enviados**: Contador en logs
- **Tiempo de respuesta**: Latencia de impresión
- **Errores de conexión**: Fallos de red

## 🔧 Mantenimiento

### 1. Limpieza Regular
- Limpiar cabezal de impresión
- Verificar papel y tinta
- Revisar conexiones de red

### 2. Backup de Configuración
- Guardar configuración IP
- Documentar cambios
- Mantener logs de problemas

### 3. Actualizaciones
- Firmware de impresoras
- Drivers de red
- Configuración de Print Server

---

¡Con esta configuración, tus impresoras estarán listas para recibir tickets automáticamente! 🎉


