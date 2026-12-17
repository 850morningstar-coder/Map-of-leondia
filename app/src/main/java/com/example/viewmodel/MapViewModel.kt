package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LeonidaRepository
import com.example.data.MapPreferencesStore
import com.example.model.AppTab
import com.example.model.CameraTarget
import com.example.model.CustomPin
import com.example.model.LeonidaRegion
import com.example.model.LeonidaRegionId
import com.example.model.MapLayerStyle
import com.example.model.MapPoi
import com.example.model.PoiCategory
import com.example.model.RouteInfo
import com.example.model.TrackerFilter
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PendingPinLocation(
    val x: Float,
    val y: Float,
    val sector: String,
    val gpsLabel: String,
    val nearestRegion: LeonidaRegion
)

data class MapUiState(
    val currentTab: AppTab = AppTab.MAP,
    val allPois: List<MapPoi> = LeonidaRepository.pois,
    val regions: List<LeonidaRegion> = LeonidaRepository.regions,
    val activeCategories: Set<PoiCategory> = PoiCategory.entries.toSet(),
    val selectedRegionFilter: LeonidaRegionId? = null,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val selectedPoiId: String? = null,
    val originPoiId: String = "vc_ocean_beach",
    val activeRoute: RouteInfo? = null,
    val mapLayer: MapLayerStyle = MapLayerStyle.SATELLITE,
    val showGrid: Boolean = true,
    val showHighways: Boolean = true,
    val showRegionLabels: Boolean = true,
    val hideDiscovered: Boolean = false,
    val discoveredIds: Set<String> = emptySet(),
    val bookmarkedIds: Set<String> = emptySet(),
    val customPins: List<CustomPin> = emptyList(),
    val trackerFilter: TrackerFilter = TrackerFilter.ALL,
    val trackerRegionFilter: LeonidaRegionId? = null,
    val cameraTarget: CameraTarget? = CameraTarget(x = 0.60f, y = 0.56f, zoom = 1.45f),
    val viewportCenterX: Float = 0.60f,
    val viewportCenterY: Float = 0.56f,
    val currentZoom: Float = 1.45f,
    val showFilterSheet: Boolean = false,
    val pendingCustomPin: PendingPinLocation? = null
) {
    val combinedPois: List<MapPoi>
        get() = allPois + customPins.map { pin ->
            val nearest = LeonidaRepository.nearestRegion(pin.x, pin.y)
            MapPoi(
                id = pin.id,
                name = pin.name,
                subtitle = "Custom Pin • ${nearest.name}",
                region = nearest.id,
                county = nearest.county,
                category = PoiCategory.CUSTOM,
                x = pin.x,
                y = pin.y,
                description = pin.note.ifBlank { "Custom user marker dropped in ${nearest.name}." },
                explorerTip = "Long-press anywhere on the Leonida map to drop additional custom waypoints.",
                highlights = listOf("Custom Waypoint", LeonidaRepository.formatGridSector(pin.x, pin.y)),
                isCustom = true
            )
        }

    val visibleMapPois: List<MapPoi>
        get() = combinedPois.filter { poi ->
            val categoryMatch = poi.category in activeCategories
            val regionMatch = selectedRegionFilter == null || poi.region == selectedRegionFilter
            val discoveredMatch = !hideDiscovered || poi.id !in discoveredIds || poi.id == selectedPoiId
            categoryMatch && regionMatch && discoveredMatch
        }

    val searchResults: List<MapPoi>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return emptyList()
            return combinedPois.filter { poi ->
                poi.name.lowercase().contains(q) ||
                    poi.subtitle.lowercase().contains(q) ||
                    poi.region.displayName.lowercase().contains(q) ||
                    poi.county.lowercase().contains(q) ||
                    poi.category.displayName.lowercase().contains(q)
            }.take(12)
        }

    val selectedPoi: MapPoi?
        get() = selectedPoiId?.let { id -> combinedPois.firstOrNull { it.id == id } }

    val activeCenterRegion: LeonidaRegion
        get() = LeonidaRepository.nearestRegion(viewportCenterX, viewportCenterY)

    val discoveredOfficialCount: Int
        get() = allPois.count { it.id in discoveredIds }

    val totalOfficialCount: Int
        get() = allPois.size
}

class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsStore = MapPreferencesStore(application.applicationContext)

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsStore.stateFlow.collect { saved ->
                _uiState.update { current ->
                    val updatedRoute = current.activeRoute?.let { route ->
                        val stillExists = (current.allPois.any { it.id == route.destinationId } ||
                            saved.customPins.any { it.id == route.destinationId })
                        if (stillExists) route else null
                    }
                    current.copy(
                        discoveredIds = saved.discoveredIds,
                        bookmarkedIds = saved.bookmarkedIds,
                        customPins = saved.customPins,
                        mapLayer = saved.mapLayer,
                        showGrid = saved.showGrid,
                        showHighways = saved.showHighways,
                        showRegionLabels = saved.showRegionLabels,
                        hideDiscovered = saved.hideDiscovered,
                        activeRoute = updatedRoute
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, isSearchActive = false) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query, isSearchActive = true) }
    }

    fun setSearchActive(active: Boolean) {
        _uiState.update {
            it.copy(
                isSearchActive = active,
                searchQuery = if (!active) "" else it.searchQuery
            )
        }
    }

    fun toggleCategory(category: PoiCategory) {
        _uiState.update { current ->
            val updated = current.activeCategories.toMutableSet()
            if (!updated.add(category)) {
                updated.remove(category)
            }
            current.copy(activeCategories = updated)
        }
    }

    fun selectOnlyCategory(category: PoiCategory?) {
        _uiState.update { current ->
            if (category == null) {
                current.copy(activeCategories = PoiCategory.entries.toSet())
            } else if (current.activeCategories == setOf(category)) {
                current.copy(activeCategories = PoiCategory.entries.toSet())
            } else {
                current.copy(activeCategories = setOf(category))
            }
        }
    }

    fun showAllCategories() {
        _uiState.update { it.copy(activeCategories = PoiCategory.entries.toSet(), selectedRegionFilter = null) }
    }

    fun hideAllCategories() {
        _uiState.update { it.copy(activeCategories = emptySet()) }
    }

    fun setRegionFilter(regionId: LeonidaRegionId?) {
        _uiState.update { it.copy(selectedRegionFilter = regionId) }
    }

    fun selectPoi(poi: MapPoi, flyTo: Boolean = false) {
        _uiState.update { current ->
            val ensureCategory = current.activeCategories + poi.category
            current.copy(
                currentTab = AppTab.MAP,
                selectedPoiId = poi.id,
                isSearchActive = false,
                searchQuery = "",
                activeCategories = ensureCategory,
                cameraTarget = if (flyTo) {
                    CameraTarget(x = poi.x, y = poi.y, zoom = maxOf(current.currentZoom, 2.75f))
                } else {
                    current.cameraTarget
                }
            )
        }
    }

    fun dismissPoiDetail() {
        _uiState.update { it.copy(selectedPoiId = null) }
    }

    fun flyToRegion(region: LeonidaRegion) {
        _uiState.update {
            it.copy(
                currentTab = AppTab.MAP,
                selectedPoiId = null,
                isSearchActive = false,
                cameraTarget = CameraTarget(
                    x = region.centerX,
                    y = region.centerY,
                    zoom = region.recommendedZoom
                )
            )
        }
    }

    fun resetCameraOverview() {
        _uiState.update {
            it.copy(
                cameraTarget = CameraTarget(x = 0.50f, y = 0.50f, zoom = 1.08f)
            )
        }
    }

    fun requestZoomBy(multiplier: Float) {
        _uiState.update { current ->
            val targetZoom = (current.currentZoom * multiplier).coerceIn(1.0f, 5.5f)
            current.copy(
                cameraTarget = CameraTarget(
                    x = current.viewportCenterX,
                    y = current.viewportCenterY,
                    zoom = targetZoom
                )
            )
        }
    }

    fun onViewportChanged(centerX: Float, centerY: Float, zoom: Float) {
        _uiState.update { current ->
            if (kotlin.math.abs(current.viewportCenterX - centerX) < 0.002f &&
                kotlin.math.abs(current.viewportCenterY - centerY) < 0.002f &&
                kotlin.math.abs(current.currentZoom - zoom) < 0.01f
            ) {
                current
            } else {
                current.copy(
                    viewportCenterX = centerX.coerceIn(0f, 1f),
                    viewportCenterY = centerY.coerceIn(0f, 1f),
                    currentZoom = zoom
                )
            }
        }
    }

    fun setRouteTo(destination: MapPoi) {
        _uiState.update { current ->
            val origin = current.combinedPois.firstOrNull { it.id == current.originPoiId }
                ?: LeonidaRepository.pois.first()
            val effectiveOrigin = if (origin.id == destination.id) {
                LeonidaRepository.pois.firstOrNull { it.id != destination.id } ?: origin
            } else {
                origin
            }
            val route = LeonidaRepository.calculateRoute(
                originId = effectiveOrigin.id,
                originName = effectiveOrigin.name,
                originX = effectiveOrigin.x,
                originY = effectiveOrigin.y,
                destId = destination.id,
                destName = destination.name,
                destX = destination.x,
                destY = destination.y
            )
            val midX = (effectiveOrigin.x + destination.x) / 2f
            val midY = (effectiveOrigin.y + destination.y) / 2f
            val span = kotlin.math.hypot(
                (destination.x - effectiveOrigin.x).toDouble(),
                (destination.y - effectiveOrigin.y).toDouble()
            ).toFloat()
            val fitZoom = when {
                span > 0.55f -> 1.25f
                span > 0.35f -> 1.65f
                span > 0.18f -> 2.35f
                else -> 3.0f
            }
            current.copy(
                activeRoute = route,
                selectedPoiId = null,
                cameraTarget = CameraTarget(x = midX, y = midY, zoom = fitZoom)
            )
        }
    }

    fun setOriginPoi(poi: MapPoi) {
        _uiState.update { current ->
            val updatedRoute = current.activeRoute?.let { existing ->
                if (existing.destinationId == poi.id) {
                    null
                } else {
                    LeonidaRepository.calculateRoute(
                        originId = poi.id,
                        originName = poi.name,
                        originX = poi.x,
                        originY = poi.y,
                        destId = existing.destinationId,
                        destName = existing.destinationName,
                        destX = existing.destinationX,
                        destY = existing.destinationY
                    )
                }
            }
            current.copy(originPoiId = poi.id, activeRoute = updatedRoute)
        }
    }

    fun clearRoute() {
        _uiState.update { it.copy(activeRoute = null) }
    }

    fun toggleDiscovered(poiId: String) {
        viewModelScope.launch {
            prefsStore.toggleDiscovered(poiId)
        }
    }

    fun toggleBookmarked(poiId: String) {
        viewModelScope.launch {
            prefsStore.toggleBookmarked(poiId)
        }
    }

    fun cycleMapLayer() {
        val styles = MapLayerStyle.entries
        val next = styles[(_uiState.value.mapLayer.ordinal + 1) % styles.size]
        setMapLayer(next)
    }

    fun setMapLayer(style: MapLayerStyle) {
        viewModelScope.launch { prefsStore.setMapLayer(style) }
    }

    fun setShowGrid(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setShowGrid(enabled) }
    }

    fun setShowHighways(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setShowHighways(enabled) }
    }

    fun setShowRegionLabels(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setShowRegionLabels(enabled) }
    }

    fun setHideDiscovered(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setHideDiscovered(enabled) }
    }

    fun setFilterSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showFilterSheet = visible) }
    }

    fun onMapLongPress(normX: Float, normY: Float) {
        val x = normX.coerceIn(0.03f, 0.97f)
        val y = normY.coerceIn(0.03f, 0.97f)
        _uiState.update {
            it.copy(
                pendingCustomPin = PendingPinLocation(
                    x = x,
                    y = y,
                    sector = LeonidaRepository.formatGridSector(x, y),
                    gpsLabel = LeonidaRepository.formatGpsCoordinates(x, y),
                    nearestRegion = LeonidaRepository.nearestRegion(x, y)
                )
            )
        }
    }

    fun dismissCustomPinDialog() {
        _uiState.update { it.copy(pendingCustomPin = null) }
    }

    fun saveCustomPin(name: String, note: String) {
        val pending = _uiState.value.pendingCustomPin ?: return
        val cleanName = name.trim().ifBlank { "Waypoint ${pending.sector}" }
        val newPin = CustomPin(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            note = note.trim(),
            x = pending.x,
            y = pending.y
        )
        _uiState.update {
            it.copy(
                pendingCustomPin = null,
                activeCategories = it.activeCategories + PoiCategory.CUSTOM
            )
        }
        viewModelScope.launch {
            prefsStore.addCustomPin(newPin)
        }
    }

    fun deleteCustomPin(pinId: String) {
        _uiState.update { current ->
            current.copy(
                selectedPoiId = if (current.selectedPoiId == pinId) null else current.selectedPoiId
            )
        }
        viewModelScope.launch {
            prefsStore.deleteCustomPin(pinId)
        }
    }

    fun setTrackerFilter(filter: TrackerFilter) {
        _uiState.update { it.copy(trackerFilter = filter) }
    }

    fun setTrackerRegionFilter(regionId: LeonidaRegionId?) {
        _uiState.update { it.copy(trackerRegionFilter = regionId) }
    }
}
