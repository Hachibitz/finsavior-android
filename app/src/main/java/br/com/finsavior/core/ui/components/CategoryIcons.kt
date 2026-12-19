package br.com.finsavior.core.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIcons {
    val AVAILABLE_ICONS = listOf(
        "home",
        "utensils",
        "car",
        "shopping-bag",
        "gamepad-2",
        "heart-pulse",
        "graduation-cap",
        "zap",
        "briefcase",
        "smartphone",
        "coffee",
        "plane",
        "shield-check"
    )

    val AVAILABLE_COLORS = listOf(
        "#3b82f6", "#f59e0b", "#ef4444", "#ec4899", "#8b5cf6", "#10b981",
        "#6366f1", "#eab308", "#22c55e", "#64748b", "#06b6d4", "#f43f5e",
        "#f97316", "#0d9488", "#db2777", "#0891b2", "#ca8a04"
    )

    fun resolve(iconName: String?): ImageVector = when (iconName?.lowercase()) {
        "home" -> Icons.Rounded.Home
        "utensils", "food" -> Icons.Rounded.Restaurant
        "car", "transport" -> Icons.Rounded.DirectionsCar
        "shopping-bag", "shopping" -> Icons.Rounded.ShoppingBag
        "gamepad-2", "entertainment" -> Icons.Rounded.SportsEsports
        "heart-pulse", "health" -> Icons.Rounded.Favorite
        "graduation-cap", "education" -> Icons.Rounded.School
        "zap", "energy", "utilities" -> Icons.Rounded.Bolt
        "briefcase", "salary", "freelance" -> Icons.Rounded.Work
        "smartphone", "internet", "subscriptions", "services" -> Icons.Rounded.Smartphone
        "plane", "travel" -> Icons.Rounded.Flight
        "shield-check", "insurance" -> Icons.Rounded.Shield
        else -> Icons.Rounded.Coffee
    }
}
