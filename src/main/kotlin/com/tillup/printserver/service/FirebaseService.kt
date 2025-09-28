package com.tillup.printserver.service

import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.cloud.FirestoreClient
import com.google.auth.oauth2.GoogleCredentials
import com.google.cloud.firestore.*
import com.tillup.printserver.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import java.io.FileInputStream
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.*

class FirebaseService {
    var firestore: Firestore? = null
        private set
    
    // Control de duplicados
    private val processedOrderIds = mutableSetOf<String>()
    
    fun initialize(serviceAccountPath: String, projectId: String) {
        try {
            val serviceAccount = FileInputStream(serviceAccountPath)
            val credentials = GoogleCredentials.fromStream(serviceAccount)
            val options = FirebaseOptions.builder()
                .setCredentials(credentials)
                .setProjectId(projectId)
                .build()
            
            FirebaseApp.initializeApp(options)
            firestore = FirestoreClient.getFirestore()
            
            println("✅ Firebase inicializado correctamente")
        } catch (e: Exception) {
            println("❌ Error inicializando Firebase: ${e.message}")
            throw e
        }
    }
    
    fun listenToOrders(restaurantId: String): Flow<Order> = callbackFlow {
        val firestore = this@FirebaseService.firestore
            ?: throw IllegalStateException("Firebase no inicializado")
        
        println("🔥 DEBUG: Iniciando listener para restaurante: $restaurantId")
        println("🔥 DEBUG: Ruta: users/$restaurantId/orders")
        
        val listener = firestore
            .collection("users")
            .document(restaurantId)
            .collection("orders")
            .whereEqualTo("status", "PENDING")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("🔥 DEBUG: ❌ Error en listener: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                
                println("🔥 DEBUG: 📡 Snapshot recibido - Documentos: ${snapshot?.documents?.size ?: 0}")
                
                snapshot?.documents?.forEach { document ->
                    try {
                        println("🔥 DEBUG: 📄 Procesando documento: ${document.id}")
                        println("🔥 DEBUG: 📄 Datos: ${document.data}")
                        
                        val order = document.toObject(Order::class.java)
                        if (order != null) {
                            // Control de duplicados
                            if (!processedOrderIds.contains(order.id)) {
                                processedOrderIds.add(order.id)
                                println("🔥 DEBUG: ✅ Orden parseada exitosamente: ${order.id}")
                                trySend(order)
                            } else {
                                println("🔥 DEBUG: ⚠️ Orden duplicada ignorada: ${order.id}")
                            }
                        } else {
                            println("🔥 DEBUG: ❌ Error parseando orden: null")
                        }
                    } catch (e: Exception) {
                        println("🔥 DEBUG: ❌ Error procesando orden: ${e.message}")
                        e.printStackTrace()
                    }
                }
            }
        
        awaitClose { 
            println("🔥 DEBUG: 🔌 Cerrando listener")
            listener.remove() 
        }
    }
    
    suspend fun getProducts(restaurantId: String): List<Product> {
        val firestore = this.firestore
            ?: throw IllegalStateException("Firebase no inicializado")
        
        return try {
            val snapshot = firestore
                .collection("users")
                .document(restaurantId)
                .collection("products")
                .whereEqualTo("isActive", true)
                .get()
                .get()
            
            snapshot.documents.mapNotNull { document ->
                try {
                    document.toObject(Product::class.java)
                } catch (e: Exception) {
                    println("Error parseando producto ${document.id}: ${e.message}")
                    null
                }
            }
        } catch (e: Exception) {
            println("Error obteniendo productos: ${e.message}")
            emptyList()
        }
    }
    
    suspend fun getWaiters(restaurantId: String): List<Waiter> {
        val firestore = this.firestore
            ?: throw IllegalStateException("Firebase no inicializado")
        
        return try {
            val snapshot = firestore
                .collection("users")
                .document(restaurantId)
                .collection("meseros")
                .whereEqualTo("isActive", true)
                .get()
                .get()
            
            snapshot.documents.mapNotNull { document ->
                try {
                    document.toObject(Waiter::class.java)
                } catch (e: Exception) {
                    println("Error parseando mesero ${document.id}: ${e.message}")
                    null
                }
            }
        } catch (e: Exception) {
            println("Error obteniendo meseros: ${e.message}")
            emptyList()
        }
    }
    
    suspend fun updateOrderStatus(restaurantId: String, orderId: String, status: String) {
        val firestore = this.firestore
            ?: throw IllegalStateException("Firebase no inicializado")
        
        try {
            firestore
                .collection("users")
                .document(restaurantId)
                .collection("orders")
                .document(orderId)
                .update("status", if (status == "PROCESSING") "PROCESANDO" else if (status == "COMPLETED") "IMPRESO" else status)
        } catch (e: Exception) {
            println("Error actualizando estado de orden: ${e.message}")
        }
    }
}

