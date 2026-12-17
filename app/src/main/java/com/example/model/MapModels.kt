package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.MiamiCyan
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.PalmViolet
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.ViceCoral

enum class AppTab(val label: String) {
    MAP("Map"),
    REGIONS("Regions"),
    TRACKER("Tracker")
}

enum class MapLayerStyle(val displayName: String, val shortLabel: String) {
    SATELLITE("Satellite", "SAT"),
    VICE_NEON("Vice Neon", "NEON"),
    BLUEPRINT("Atlas Grid", "ATLAS")
}

enum class TrackerFilter(val displayName: String) {
    ALL("All"),
    REMAINING("Remaining"),
    DISCOVERED("Found"),
    BOOKMARKED("Saved"),
    CUSTOM_PINS("My Pins")
}

enum class PoiCategory(
    val displayName: String,
    val accentColor: Color
) {
    LANDMARK("Landmarks", ViceCoral),
    PROPERTY("Safehouses", MiamiCyan),
    COLLECTIBLE("Collectibles", SunsetGold),
    STUNT_JUMP("Stunt Jumps", BlazeOrange),
    ACTIVITY("Activities", PalmEmerald),
    SERVICE("Services", SkyAzure),
    VIEWPOINT("Viewpoints", PalmViolet),
    CUSTOM("Custom Pins", RoseCrimson)
}

enum class LeonidaRegionId(val displayName: String) {
    VICE_CITY("Vice City"),
    LEONIDA_KEYS("Leonida Keys"),
    GRASSRIVERS("Grassrivers"),
    PORT_GELLHORN("Port Gellhorn"),
    AMBROSIA("Ambrosia"),
    MOUNT_KALAGA("Mount Kalaga")
}

data class LeonidaRegion(
    val id: LeonidaRegionId,
    val name: String,
    val county: String,
    val tagline: String,
    val description: String,
    val centerX: Float,
    val centerY: Float,
    val recommendedZoom: Float,
    val accentColor: Color,
    @DrawableRes val bannerRes: Int,
    val highlights: List<String>
)

data class MapPoi(
    val id: String,
    val name: String,
    val subtitle: String,
    val region: LeonidaRegionId,
    val county: String,
    val category: PoiCategory,
    val x: Float, // Normalized 0f..1f across map image width
    val y: Float, // Normalized 0f..1f across map image height
    val description: String,
    val explorerTip: String,
    val highlights: List<String>,
    val isCustom: Boolean = false
)

data class CustomPin(
    val id: String,
    val name: String,
    val note: String,
    val x: Float,
    val y: Float,
    val createdAt: Long = System.currentTimeMillis()
)

data class HighwayPath(
    val name: String,
    val isBridge: Boolean = false,
    val points: List<Pair<Float, Float>>
)

data class RouteInfo(
    val originId: String,
    val originName: String,
    val originX: Float,
    val originY: Float,
    val destinationId: String,
    val destinationName: String,
    val destinationX: Float,
    val destinationY: Float,
    val distanceMiles: Double,
    val distanceKm: Double,
    val driveMinutes: Int,
    val chopperMinutes: Int
)

data class CameraTarget(
    val x: Float,
    val y: Float,
    val zoom: Float,
    val requestId: Long = System.nanoTime()
)
