# 🔥 Configuración de Firebase para TillUp Print Server

## 📋 Estructura de Datos Requerida

### 1. Colección de Órdenes
```
users/{restaurantId}/orders/{orderId}
```

**Estructura del documento:**
```json
{
  "id": "order_123456",
  "restaurantId": "rest_789",
  "tableNumber": 5,
  "waiterId": "waiter_001",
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
    },
    {
      "productId": "prod_002",
      "productName": "Cerveza Corona",
      "category": "Bebidas",
      "area": "BAR",
      "quantity": 2,
      "unitPrice": 4.00,
      "totalPrice": 8.00,
      "notes": "Bien fría"
    }
  ],
  "total": 33.00,
  "status": "PENDING",
  "createdAt": "2024-01-15T14:30:00.000Z",
  "notes": "Cliente alérgico a mariscos"
}
```

### 2. Colección de Productos
```
users/{restaurantId}/products/{productId}
```

**Estructura del documento:**
```json
{
  "id": "prod_001",
  "name": "Hamburguesa Clásica",
  "category": "Platos Principales",
  "area": "KITCHEN",
  "price": 12.50,
  "isActive": true,
  "description": "Hamburguesa con carne, lechuga, tomate y queso"
}
```

### 3. Colección de Meseros
```
users/{restaurantId}/meseros/{waiterId}
```

**Estructura del documento:**
```json
{
  "id": "waiter_001",
  "name": "Juan Pérez",
  "isActive": true,
  "assignedTables": [1, 2, 3, 4, 5]
}
```

## 🔧 Configuración de Firestore

### 1. Reglas de Seguridad
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Permitir lectura/escritura para usuarios autenticados
    match /users/{restaurantId}/{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 2. Índices Requeridos
Crear los siguientes índices compuestos en Firestore:

**Para consulta de órdenes:**
- Campo: `status` (Ascending)
- Campo: `createdAt` (Ascending)

**Para consulta de productos:**
- Campo: `isActive` (Ascending)
- Campo: `area` (Ascending)

## 🚀 Configuración del Proyecto

### 1. Habilitar Firestore
1. Ve a Firebase Console
2. Selecciona tu proyecto
3. Ve a "Firestore Database"
4. Clic en "Crear base de datos"
5. Selecciona "Modo de producción"
6. Elige una ubicación (preferiblemente cercana a tu región)

### 2. Configurar Autenticación
1. Ve a "Authentication"
2. Pestaña "Sign-in method"
3. Habilita "Email/Password" o el método que uses
4. Configura dominios autorizados

### 3. Generar Credenciales de Servicio
1. Ve a "Configuración del proyecto" (⚙️)
2. Pestaña "Cuentas de servicio"
3. Clic en "Generar nueva clave privada"
4. Descarga el archivo JSON
5. Renómbralo a `service-account.json`

## 📱 Integración con App Móvil

### 1. Estructura de Datos en la App
Asegúrate de que tu app móvil TillUp esté enviando los datos con esta estructura exacta:

```kotlin
// Ejemplo en Android/Kotlin
data class Order(
    val id: String = UUID.randomUUID().toString(),
    val restaurantId: String,
    val tableNumber: Int,
    val waiterId: String,
    val waiterName: String,
    val items: List<OrderItem>,
    val total: Double,
    val status: String = "PENDING",
    val createdAt: Timestamp = Timestamp.now(),
    val notes: String? = null
)

data class OrderItem(
    val productId: String,
    val productName: String,
    val category: String,
    val area: String, // "KITCHEN" o "BAR"
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double,
    val notes: String? = null
)
```

### 2. Envío de Órdenes
```kotlin
// En tu app móvil
fun sendOrderToFirebase(order: Order) {
    val orderRef = firestore
        .collection("users")
        .document(order.restaurantId)
        .collection("orders")
        .document(order.id)
    
    orderRef.set(order)
        .addOnSuccessListener {
            Log.d("Firebase", "Orden enviada exitosamente")
        }
        .addOnFailureListener { e ->
            Log.e("Firebase", "Error enviando orden", e)
        }
}
```

## 🔍 Verificación

### 1. Probar Conexión
```bash
# Ejecutar Print Server
./gradlew run

# Verificar logs
tail -f logs/printserver.log

# Debe mostrar:
# ✅ Firebase inicializado correctamente
# 🚀 Iniciando procesamiento de órdenes para restaurante: rest_789
```

### 2. Probar con Orden de Prueba
1. Crear una orden en la app móvil
2. Verificar que aparezca en Firebase Console
3. Confirmar que el Print Server la procese
4. Verificar impresión en las impresoras

## 🚨 Troubleshooting

### Error: "Permission denied"
- Verificar reglas de Firestore
- Confirmar que la cuenta de servicio tenga permisos
- Revisar que el `restaurantId` sea correcto

### Error: "No se reciben órdenes"
- Verificar que el `status` sea "PENDING"
- Confirmar estructura de datos
- Revisar logs de Firebase

### Error: "Firebase no inicializado"
- Verificar archivo `service-account.json`
- Confirmar `projectId` correcto
- Revisar permisos del archivo

---

¡Con esta configuración, tu Print Server estará listo para recibir órdenes en tiempo real! 🎉


