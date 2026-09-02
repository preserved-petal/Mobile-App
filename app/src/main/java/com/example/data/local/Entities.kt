package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val title: String,
    val subtitle: String,
    val unitPrice: Double,
    val quantity: Int,
    val imageRes: Int,
    val customNotes: String = "",
    val isCommission: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "commission_orders")
data class CommissionOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val occasion: String,
    val flowerStatus: String,
    val shape: String,
    val inclusion: String,
    val engravingText: String,
    val fontStyle: String,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String = "",
    val specialNotes: String,
    val preservationNeeds: String = "",
    val flowerTypes: String = "",
    val photoUris: String = "",
    val totalPrice: Double,
    val urgencyLevel: String = "Standard Artisan",
    val statusStep: Int = 1, // 1: Request Submitted, 2: Cold Kit Dispatched, 3: Bouquet Received, 4: Silica Dehydration, 5: Resin Layering, 6: Curing & Polishing, 7: Shipped
    val statusDescription: String = "Commission request received. Master artisan reviewing floral preservation needs and uploaded photos.",
    val trackingNumber: String = "PP-892401",
    val dateCreated: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_items")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val addedAt: Long = System.currentTimeMillis()
)
