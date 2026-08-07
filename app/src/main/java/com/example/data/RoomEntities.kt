package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val userName: String,
    val rating: Int,
    val date: String,
    val title: String,
    val content: String,
    val craftTags: String, // Comma separated, e.g. "Sturdy,Eco-Friendly,Beautiful Finish"
    val isVerifiedPurchase: Boolean = true,
    val helpfulCount: Int = 0
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val title: String,
    val price: Double,
    val imageRes: Int,
    val artisanName: String,
    val quantity: Int = 1,
    val customizationNotes: String = ""
)

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val productId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val totalAmount: Double,
    val itemCount: Int,
    val status: String, // "Processing", "Handcrafting in Studio", "Shipped", "Delivered"
    val shippingAddress: String,
    val paymentMethodMasked: String,
    val itemsSummary: String // JSON or text list of purchased goods
)
