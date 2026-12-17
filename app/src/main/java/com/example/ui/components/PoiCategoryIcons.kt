package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalActivity
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.model.PoiCategory

fun PoiCategory.icon(): ImageVector = when (this) {
    PoiCategory.LANDMARK -> Icons.Rounded.Place
    PoiCategory.PROPERTY -> Icons.Rounded.Home
    PoiCategory.COLLECTIBLE -> Icons.Rounded.AutoAwesome
    PoiCategory.STUNT_JUMP -> Icons.Rounded.DirectionsCar
    PoiCategory.ACTIVITY -> Icons.Rounded.LocalActivity
    PoiCategory.SERVICE -> Icons.Rounded.Build
    PoiCategory.VIEWPOINT -> Icons.Rounded.Visibility
    PoiCategory.CUSTOM -> Icons.Rounded.PushPin
}

fun defaultRegionIcon(): ImageVector = Icons.Rounded.Explore
