#!/bin/bash

echo "========================================"
echo "   TillUp Print Server v1.0.0"
echo "========================================"
echo

# Verificar que Java esté instalado
if ! command -v java &> /dev/null; then
    echo "ERROR: Java no está instalado o no está en el PATH"
    echo "Por favor instala Java 17 o superior"
    exit 1
fi

# Verificar que el archivo de credenciales existe
if [ ! -f "service-account.json" ]; then
    echo "ERROR: Archivo service-account.json no encontrado"
    echo "Por favor descarga las credenciales de Firebase y colócalas en la raíz del proyecto"
    exit 1
fi

echo "Iniciando TillUp Print Server..."
echo

# Ejecutar la aplicación
./gradlew run


