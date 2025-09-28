# 🔥 CONFIGURACIÓN DE FIREBASE - PASO A PASO

## 📋 ¿Qué necesitas hacer?

### 1. **Ir a Firebase Console**
- Abre tu navegador
- Ve a: https://console.firebase.google.com/
- Selecciona tu proyecto TillUp

### 2. **Descargar Credenciales**
- Haz clic en el ⚙️ (Configuración del proyecto)
- Ve a la pestaña "Cuentas de servicio"
- Haz clic en "Generar nueva clave privada"
- Descarga el archivo JSON

### 3. **Colocar el archivo en tu proyecto**
- Renombra el archivo descargado a: `service-account.json`
- Colócalo en la carpeta: `D:\APLICACIONES_MOVILES\TillUP_PC\`

## ⚠️ IMPORTANTE
- El archivo debe llamarse exactamente: `service-account.json`
- Debe estar en la raíz del proyecto (donde está el build.gradle.kts)
- NO lo subas a GitHub (contiene información sensible)

## 🎯 Estructura que necesitas:
```
D:\APLICACIONES_MOVILES\TillUP_PC\
├── service-account.json  ← AQUÍ VA TU ARCHIVO
├── build.gradle.kts
├── src/
└── ...
```

## ✅ Verificación
Una vez que tengas el archivo, ejecuta:
```bash
dir service-account.json
```
Debería mostrar el archivo si está bien colocado.


