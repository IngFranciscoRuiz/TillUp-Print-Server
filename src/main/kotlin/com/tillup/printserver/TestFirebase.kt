package com.tillup.printserver

fun main() {
    println("🔥 TEST SIMPLE - Verificando conexión...")
    
    try {
        println("✅ Test simple ejecutado correctamente")
        println("🔍 Verificando archivos...")
        
        // Verificar archivos
        val serviceAccountExists = java.io.File("service-account.json").exists()
        println("📁 service-account.json existe: $serviceAccountExists")
        
        val buildGradleExists = java.io.File("build.gradle.kts").exists()
        println("📁 build.gradle.kts existe: $buildGradleExists")
        
        val srcExists = java.io.File("src").exists()
        println("📁 src/ existe: $srcExists")
        
        println("\n✅ Test completado sin errores")
        
    } catch (e: Exception) {
        println("❌ Error: ${e.message}")
        e.printStackTrace()
    }
}
