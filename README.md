# TillUp Print Server

Servidor de impresión para el sistema POS TillUp que conecta la aplicación móvil con impresoras Ethernet en tiempo real.

## 🚀 Características

- **Conexión en tiempo real** con Firebase
- **Impresión automática** de tickets por área (Cocina/Barra)
- **Gestión de impresoras** Ethernet
- **Interfaz gráfica** moderna con Compose Desktop
- **Monitoreo de estado** en tiempo real

## 📋 Requisitos

- Java 17 o superior
- Impresoras Ethernet compatibles con protocolo RAW
- Archivo de credenciales de Firebase (service-account.json)
- Proyecto Firebase configurado

## 🛠️ Instalación

1. **Clonar el repositorio**
```bash
git clone <repository-url>
cd TillUp-Print-Server
```

2. **Configurar Firebase**
   - Descargar el archivo `service-account.json` desde Firebase Console
   - Colocarlo en la raíz del proyecto
   - Actualizar el `projectId` en el código

3. **Ejecutar la aplicación**
```bash
./gradlew run
```

## ⚙️ Configuración

### Firebase Setup

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Selecciona tu proyecto TillUp
3. Ve a "Configuración del proyecto" > "Cuentas de servicio"
4. Genera una nueva clave privada
5. Descarga el archivo JSON y renómbralo a `service-account.json`

### Impresoras Ethernet

El sistema soporta impresoras que acepten conexiones TCP/IP en puerto 9100 (protocolo RAW).

**Impresoras recomendadas:**
- Epson TM-T20III
- Star TSP143III
- Citizen CT-S310II

## 🏗️ Estructura del Proyecto

```
src/main/kotlin/com/tillup/printserver/
├── model/           # Modelos de datos
│   ├── Order.kt
│   ├── Product.kt
│   ├── Waiter.kt
│   └── Printer.kt
├── service/         # Servicios principales
│   ├── FirebaseService.kt
│   ├── PrinterService.kt
│   └── OrderProcessor.kt
├── ui/              # Interfaz de usuario
│   └── MainWindow.kt
└── Main.kt          # Punto de entrada
```

## 🔄 Flujo de Trabajo

1. **Mesero toma orden** en la app móvil TillUp
2. **Orden se envía** a Firebase en tiempo real
3. **Print Server escucha** los cambios en Firebase
4. **Sistema separa** items por área (Cocina/Barra)
5. **Tickets se imprimen** automáticamente en impresoras correspondientes
6. **Estado se actualiza** en Firebase

## 📱 Estructura de Datos Firebase

### Órdenes
```json
{
  "id": "order_123",
  "restaurantId": "rest_456",
  "tableNumber": 5,
  "waiterId": "waiter_789",
  "waiterName": "Juan Pérez",
  "items": [
    {
      "productId": "prod_001",
      "productName": "Hamburguesa Clásica",
      "category": "Platos Principales",
      "area": "KITCHEN",
      "quantity": 2,
      "unitPrice": 12.50,
      "totalPrice": 25.00,
      "notes": "Sin cebolla"
    }
  ],
  "total": 25.00,
  "status": "PENDING",
  "createdAt": "2024-01-15T14:30:00",
  "notes": "Cliente alérgico a mariscos"
}
```

## 🖨️ Formato de Tickets

### Ticket de Cocina
```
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
```

### Ticket de Barra
```
========================================
            BARRA
========================================
Mesa: 5
Mesero: Juan Pérez
Hora: 15/01/2024 14:30
Orden: #123456
----------------------------------------
2x Cerveza Corona
   $8.00

========================================
```

## 🔧 Configuración de Impresoras

1. **Abrir la aplicación**
2. **Ingresar ID del restaurante**
3. **Hacer clic en "Conectar"**
4. **Agregar impresoras** con sus IPs correspondientes
5. **Probar conexión** con cada impresora

## 🐛 Solución de Problemas

### Error de conexión Firebase
- Verificar que el archivo `service-account.json` esté en la raíz
- Confirmar que el `projectId` sea correcto
- Revisar permisos de la cuenta de servicio

### Impresoras no responden
- Verificar que la IP sea correcta
- Confirmar que el puerto 9100 esté abierto
- Probar conectividad con `telnet <ip> 9100`

### Tickets no se imprimen
- Verificar que las impresoras estén "Online"
- Revisar que los items tengan el `area` correcto
- Confirmar que Firebase esté recibiendo las órdenes

## 📞 Soporte

Para soporte técnico o consultas:
- Email: soporte@tillup.com
- Documentación: [docs.tillup.com](https://docs.tillup.com)

## 📄 Licencia

Copyright © 2024 TillUp. Todos los derechos reservados.


