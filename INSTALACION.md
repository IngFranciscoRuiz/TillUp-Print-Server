# 🚀 Guía de Instalación - TillUp Print Server

## 📋 Requisitos Previos

### 1. Java 17 o Superior
```bash
# Verificar versión de Java
java -version

# Si no tienes Java 17+, descárgalo desde:
# https://adoptium.net/
```

### 2. Firebase Project Configurado
- Proyecto Firebase activo
- Firestore habilitado
- Estructura de datos configurada

## 🔧 Instalación Paso a Paso

### Paso 1: Configurar Firebase

1. **Ir a Firebase Console**
   - Ve a [console.firebase.google.com](https://console.firebase.google.com)
   - Selecciona tu proyecto TillUp

2. **Generar Credenciales**
   - Ve a "Configuración del proyecto" (⚙️)
   - Pestaña "Cuentas de servicio"
   - Clic en "Generar nueva clave privada"
   - Descarga el archivo JSON

3. **Colocar Credenciales**
   ```bash
   # Renombrar el archivo descargado
   mv ~/Downloads/tillup-firebase-adminsdk-xxxxx.json service-account.json
   
   # Mover a la raíz del proyecto
   mv service-account.json /ruta/a/TillUp-Print-Server/
   ```

### Paso 2: Configurar Impresoras

1. **Conectar Impresoras a la Red**
   - Configurar IP estática (ej: 192.168.1.100, 192.168.1.101)
   - Verificar puerto 9100 abierto
   - Probar conectividad: `telnet 192.168.1.100 9100`

2. **Impresoras Recomendadas**
   - **Epson TM-T20III** (Cocina)
   - **Star TSP143III** (Barra)
   - **Citizen CT-S310II** (Ambas)

### Paso 3: Ejecutar la Aplicación

#### Windows:
```cmd
# Ejecutar script de inicio
start.bat

# O manualmente
gradlew.bat run
```

#### Linux/Mac:
```bash
# Dar permisos de ejecución
chmod +x start.sh

# Ejecutar
./start.sh

# O manualmente
./gradlew run
```

## ⚙️ Configuración Inicial

### 1. Primera Ejecución

1. **Abrir la aplicación**
2. **Ingresar ID del restaurante** (debe coincidir con Firebase)
3. **Hacer clic en "Conectar"**
4. **Verificar estado**: Debe mostrar "🟢 Conectado"

### 2. Configurar Impresoras

1. **Agregar Impresora de Cocina**
   - Nombre: "Impresora Cocina"
   - IP: 192.168.1.100
   - Área: KITCHEN

2. **Agregar Impresora de Barra**
   - Nombre: "Impresora Barra"
   - IP: 192.168.1.101
   - Área: BAR

3. **Probar Conexión**
   - Clic en "Test" para cada impresora
   - Debe mostrar "Online" si está conectada

## 🧪 Pruebas

### 1. Probar Conexión Firebase
```bash
# Verificar logs
tail -f logs/printserver.log

# Debe mostrar:
# ✅ Firebase inicializado correctamente
# 🚀 Iniciando procesamiento de órdenes
```

### 2. Probar Impresión
1. **Crear orden de prueba** en la app móvil
2. **Verificar que aparezca** en el Print Server
3. **Confirmar impresión** en las impresoras

### 3. Verificar Separación por Áreas
- **Items de cocina** → Solo en impresora KITCHEN
- **Items de barra** → Solo en impresora BAR
- **Items mixtos** → En ambas impresoras

## 🔧 Solución de Problemas

### Error: "Firebase no inicializado"
```bash
# Verificar archivo de credenciales
ls -la service-account.json

# Verificar permisos
chmod 644 service-account.json
```

### Error: "Impresora no responde"
```bash
# Probar conectividad
telnet 192.168.1.100 9100

# Verificar firewall
sudo ufw allow 9100
```

### Error: "No se reciben órdenes"
1. Verificar ID del restaurante
2. Confirmar estructura de datos en Firebase
3. Revisar logs de la aplicación móvil

## 📊 Monitoreo

### Logs Importantes
```bash
# Ver logs en tiempo real
tail -f logs/printserver.log

# Buscar errores
grep "ERROR" logs/printserver.log

# Ver órdenes procesadas
grep "Procesando orden" logs/printserver.log
```

### Métricas Clave
- **Órdenes procesadas**: Contador en logs
- **Impresoras online**: Estado en UI
- **Errores de conexión**: Logs de error

## 🚀 Producción

### Configuración Recomendada
1. **Servidor dedicado** con Windows/Linux
2. **Impresoras en red separada** (VLAN)
3. **Backup de configuración** regular
4. **Monitoreo 24/7** con alertas

### Optimizaciones
- **Conexiones persistentes** a impresoras
- **Cache de productos** para mejor rendimiento
- **Retry automático** en fallos de impresión

## 📞 Soporte

Si encuentras problemas:

1. **Revisar logs** en `logs/printserver.log`
2. **Verificar conectividad** de red
3. **Contactar soporte**: soporte@tillup.com
4. **Incluir logs** en el reporte

---

¡Listo! Tu Print Server está configurado y funcionando. 🎉


