package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class ProductCategory(val displayName: String, val iconName: String) {
    ALL("All Goods", "grid_view"),
    CERAMICS("Pottery & Ceramics", "coffee"),
    LEATHER("Leathercraft", "work"),
    WOODWORK("Woodwork", "park"),
    FIBER_ART("Fiber & Textiles", "content_cut"),
    JEWELRY("Handmade Jewelry", "diamond"),
    HOME_DECOR("Home Decor", "home")
}

data class Artisan(
    val id: String,
    val name: String,
    val title: String,
    val location: String,
    val bio: String,
    @DrawableRes val avatarRes: Int,
    val memberSince: String,
    val rating: Float,
    val totalSales: Int,
    val craftSpecialty: String,
    val story: String,
    val badges: List<String>
)

data class Product(
    val id: String,
    val title: String,
    val subtitle: String,
    val price: Double,
    val originalPrice: Double? = null,
    val rating: Float,
    val reviewCount: Int,
    val category: ProductCategory,
    val artisan: Artisan,
    val description: String,
    val materials: List<String>,
    val dimensions: String,
    @DrawableRes val imageRes: Int,
    val galleryImages: List<Int>,
    val isEcoFriendly: Boolean = true,
    val isCustomizable: Boolean = false,
    val inStockCount: Int = 8,
    val craftTimeDays: Int = 3
)
