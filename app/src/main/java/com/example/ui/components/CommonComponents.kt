package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun RatingStars(
    rating: Float,
    reviewCount: Int? = null,
    starSize: Int = 16,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        repeat(5) { index ->
            val starRating = index + 1
            val icon = when {
                rating >= starRating -> Icons.Filled.Star
                rating >= starRating - 0.5f -> Icons.Filled.StarHalf
                else -> Icons.Outlined.Star
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = StarGold,
                modifier = Modifier.size(starSize.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = String.format("%.1f", rating),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (reviewCount != null) {
            Text(
                text = " ($reviewCount)",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ArtisanBadgeChip(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun SecurityGuaranteeBadge(
    modifier: Modifier = Modifier
) {
    Surface(
        color = SecurityGreenContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = SecurityGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "256-Bit SSL Encrypted Checkout",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecurityGreen
                )
                Text(
                    text = "PCI-DSS Compliant • Guaranteed Artisan Protection",
                    fontSize = 10.sp,
                    color = SecurityGreen.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun CustomBottomNavBar(
    currentRoute: String,
    cartBadgeCount: Int,
    onNavigateHome: () -> Unit,
    onNavigateWishlist: () -> Unit,
    onNavigateCart: () -> Unit,
    onNavigateOrders: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        modifier = modifier
    ) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = onNavigateHome,
            icon = { Icon(Icons.Filled.Storefront, contentDescription = "Shop") },
            label = { Text("Shop", fontSize = 11.sp) }
        )
        NavigationBarItem(
            selected = currentRoute == "wishlist",
            onClick = onNavigateWishlist,
            icon = { Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Saved") },
            label = { Text("Saved", fontSize = 11.sp) }
        )
        NavigationBarItem(
            selected = currentRoute == "cart",
            onClick = onNavigateCart,
            icon = {
                BadgedBox(
                    badge = {
                        if (cartBadgeCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ) {
                                Text("$cartBadgeCount")
                            }
                        }
                    }
                ) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = "Cart")
                }
            },
            label = { Text("Cart", fontSize = 11.sp) }
        )
        NavigationBarItem(
            selected = currentRoute == "orders",
            onClick = onNavigateOrders,
            icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = "Orders") },
            label = { Text("My Orders", fontSize = 11.sp) }
        )
    }
}
