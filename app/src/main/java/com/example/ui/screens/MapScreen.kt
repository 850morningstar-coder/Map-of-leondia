package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LeonidaRepository
import com.example.model.MapPoi
import com.example.model.PoiCategory
import com.example.model.RouteInfo
import com.example.ui.components.CustomPinDialog
import com.example.ui.components.FilterAndLayersSheet
import com.example.ui.components.LeonidaMapCanvas
import com.example.ui.components.PoiDetailSheet
import com.example.ui.components.icon
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.MiamiCyan
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.ViceCoral
import com.example.viewmodel.MapUiState

@Composable
fun MapScreen(
    uiState: MapUiState,
    onSearchQueryChange: (String) -> Unit,
    onSearchActiveChange: (Boolean) -> Unit,
    onSelectCategoryQuick: (PoiCategory?) -> Unit,
    onToggleCategory: (PoiCategory) -> Unit,
    onShowAllCategories: () -> Unit,
    onHideAllCategories: () -> Unit,
    onOpenFilters: () -> Unit,
    onDismissFilters: () -> Unit,
    onCycleLayer: () -> Unit,
    onSelectLayer: (com.example.model.MapLayerStyle) -> Unit,
    onToggleGrid: (Boolean) -> Unit,
    onToggleHighways: (Boolean) -> Unit,
    onToggleRegionLabels: (Boolean) -> Unit,
    onToggleHideDiscovered: (Boolean) -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onResetView: () -> Unit,
    onPoiClick: (MapPoi, Boolean) -> Unit,
    onDismissPoiDetail: () -> Unit,
    onSetRoute: (MapPoi) -> Unit,
    onClearRoute: () -> Unit,
    onToggleDiscovered: (String) -> Unit,
    onToggleBookmarked: (String) -> Unit,
    onSetOrigin: (MapPoi) -> Unit,
    onMapLongPress: (Float, Float) -> Unit,
    onDismissCustomPin: () -> Unit,
    onSaveCustomPin: (String, String) -> Unit,
    onDeleteCustomPin: (String) -> Unit,
    onViewportChanged: (Float, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.isSearchActive) {
        BackHandler { onSearchActiveChange(false) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Interactive Full-Bleed Map Canvas
        LeonidaMapCanvas(
            pois = uiState.visibleMapPois,
            regions = uiState.regions,
            selectedPoiId = uiState.selectedPoiId,
            originPoiId = uiState.originPoiId,
            discoveredIds = uiState.discoveredIds,
            bookmarkedIds = uiState.bookmarkedIds,
            activeRoute = uiState.activeRoute,
            mapLayer = uiState.mapLayer,
            showGrid = uiState.showGrid,
            showHighways = uiState.showHighways,
            showRegionLabels = uiState.showRegionLabels,
            cameraTarget = uiState.cameraTarget,
            onPoiClick = { poi -> onPoiClick(poi, false) },
            onMapTapEmpty = {
                if (uiState.isSearchActive) onSearchActiveChange(false)
                if (uiState.selectedPoiId != null) onDismissPoiDetail()
            },
            onMapLongPress = onMapLongPress,
            onViewportChanged = onViewportChanged
        )

        // 2. Top Floating Search Bar + Quick Category Filter Strip + Live Region Telemetry
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .statusBarsPadding()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search & Filter Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = GlassPanel,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .border(
                            width = 1.dp,
                            color = if (uiState.isSearchActive) MiamiCyan else BorderGlow,
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 14.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = ViceCoral,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (uiState.searchQuery.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = uiState.searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                                cursorBrush = SolidColor(MiamiCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("map_search_input")
                            )
                        }
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchActiveChange(false) },
                                modifier = Modifier.testTag("map_search_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Filter Drawer / Layers Button (48dp+)
                Surface(
                    color = GlassPanel,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(50.dp)
                        .border(
                            width = 1.dp,
                            color = if (uiState.activeCategories.size < PoiCategory.entries.size || uiState.hideDiscovered) {
                                ViceCoral
                            } else {
                                BorderGlow
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    IconButton(
                        onClick = onOpenFilters,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("map_filters_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.cd_open_filters),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Instant Search Results Dropdown
            AnimatedVisibility(
                visible = uiState.isSearchActive && uiState.searchQuery.isNotBlank(),
                enter = fadeIn() + slideInVertically { -it / 4 },
                exit = fadeOut() + slideOutVertically { -it / 4 }
            ) {
                Surface(
                    color = DeepObsidian.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .heightIn(max = 280.dp)
                        .border(1.dp, BorderGlow, RoundedCornerShape(18.dp))
                ) {
                    if (uiState.searchResults.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No matching Leonida locations",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.testTag("search_results_list")) {
                            items(uiState.searchResults, key = { it.id }) { poi ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPoiClick(poi, true) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(poi.category.accentColor.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = poi.category.icon(),
                                            contentDescription = null,
                                            tint = poi.category.accentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = poi.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${poi.region.displayName} • ${poi.category.displayName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    Text(
                                        text = LeonidaRepository.formatGridSector(poi.x, poi.y),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MiamiCyan
                                    )
                                }
                                HorizontalDivider(color = BorderGlow.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }

            // Quick Category Filter Bar (Horizontal Scroll)
            if (!uiState.isSearchActive || uiState.searchQuery.isBlank()) {
                val allActive = uiState.activeCategories.size == PoiCategory.entries.size
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("quick_category_strip")
                ) {
                    item {
                        QuickFilterChip(
                            label = "${stringResource(R.string.filter_all)} (${uiState.visibleMapPois.size})",
                            accent = ViceCoral,
                            selected = allActive,
                            onClick = { onSelectCategoryQuick(null) },
                            tag = "chip_category_all"
                        )
                    }
                    items(PoiCategory.entries) { category ->
                        val isSolo = uiState.activeCategories == setOf(category)
                        QuickFilterChip(
                            label = category.displayName,
                            accent = category.accentColor,
                            selected = isSolo,
                            onClick = { onSelectCategoryQuick(category) },
                            tag = "chip_category_${category.name.lowercase()}"
                        )
                    }
                }
            }
        }

        // 3. Right-Side Tactical Floating Controls (Layer Switch, Zoom +, Zoom -, Reset)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Map Layer Pill Button
            Surface(
                color = GlassPanel,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .width(50.dp)
                    .height(54.dp)
                    .border(1.dp, MiamiCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onCycleLayer)
                    .testTag("map_layer_cycle_button")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = stringResource(R.string.cd_switch_layer),
                        tint = MiamiCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = uiState.mapLayer.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Zoom Stack
            Surface(
                color = GlassPanel,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .width(50.dp)
                    .border(1.dp, BorderGlow, RoundedCornerShape(14.dp))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onZoomIn,
                        modifier = Modifier.testTag("map_zoom_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_zoom_in),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    HorizontalDivider(
                        color = BorderGlow,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(
                        onClick = onZoomOut,
                        modifier = Modifier.testTag("map_zoom_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = stringResource(R.string.cd_zoom_out),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    HorizontalDivider(
                        color = BorderGlow,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(
                        onClick = onResetView,
                        modifier = Modifier.testTag("map_reset_view_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = stringResource(R.string.cd_reset_view),
                            tint = ViceCoral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 4. Bottom HUD: Active GPS Route Card OR Live Region & Coordinates Telemetry Pill
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val route = uiState.activeRoute
            if (route != null) {
                ActiveRouteBanner(
                    route = route,
                    onClear = onClearRoute
                )
            } else {
                val region = uiState.activeCenterRegion
                val sector = LeonidaRepository.formatGridSector(
                    uiState.viewportCenterX,
                    uiState.viewportCenterY
                )
                val gps = LeonidaRepository.formatGpsCoordinates(
                    uiState.viewportCenterX,
                    uiState.viewportCenterY
                )
                Surface(
                    color = GlassPanel,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderGlow, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(region.accentColor)
                            )
                            Column {
                                Text(
                                    text = "${region.name.uppercase()} • $sector",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$gps  •  ${stringResource(R.string.long_press_hint)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            color = ViceCoral.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${uiState.discoveredOfficialCount}/${uiState.totalOfficialCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ViceCoral,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheet: POI Inspector
    val selectedPoi = uiState.selectedPoi
    if (selectedPoi != null) {
        PoiDetailSheet(
            poi = selectedPoi,
            isDiscovered = selectedPoi.id in uiState.discoveredIds,
            isBookmarked = selectedPoi.id in uiState.bookmarkedIds,
            isOrigin = selectedPoi.id == uiState.originPoiId,
            onDismiss = onDismissPoiDetail,
            onSetRoute = onSetRoute,
            onToggleDiscovered = onToggleDiscovered,
            onToggleBookmarked = onToggleBookmarked,
            onSetOrigin = onSetOrigin,
            onDeleteCustomPin = onDeleteCustomPin
        )
    }

    // Modal Bottom Sheet: Filters & Layers
    if (uiState.showFilterSheet) {
        FilterAndLayersSheet(
            allPois = uiState.combinedPois,
            activeCategories = uiState.activeCategories,
            mapLayer = uiState.mapLayer,
            showGrid = uiState.showGrid,
            showHighways = uiState.showHighways,
            showRegionLabels = uiState.showRegionLabels,
            hideDiscovered = uiState.hideDiscovered,
            onDismiss = onDismissFilters,
            onToggleCategory = onToggleCategory,
            onShowAll = onShowAllCategories,
            onHideAll = onHideAllCategories,
            onSelectMapLayer = onSelectLayer,
            onToggleGrid = onToggleGrid,
            onToggleHighways = onToggleHighways,
            onToggleRegionLabels = onToggleRegionLabels,
            onToggleHideDiscovered = onToggleHideDiscovered
        )
    }

    // Dialog: Drop Custom Pin on Long Press
    val pendingPin = uiState.pendingCustomPin
    if (pendingPin != null) {
        CustomPinDialog(
            pending = pendingPin,
            onDismiss = onDismissCustomPin,
            onSave = onSaveCustomPin
        )
    }
}

@Composable
private fun QuickFilterChip(
    label: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        color = if (selected) accent else GlassPanel,
        shape = RoundedCornerShape(100.dp),
        shadowElevation = 4.dp,
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(100.dp))
            .border(
                width = 1.dp,
                color = if (selected) accent else BorderGlow,
                shape = RoundedCornerShape(100.dp)
            )
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!selected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MidnightOcean else Color.White,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ActiveRouteBanner(
    route: RouteInfo,
    onClear: () -> Unit
) {
    Surface(
        color = DeepObsidian.copy(alpha = 0.95f),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, ViceCoral.copy(alpha = 0.75f), RoundedCornerShape(18.dp))
            .testTag("active_route_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = ViceCoral,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${route.originName} → ${route.destinationName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format("%.1f mi (%.1f km)", route.distanceMiles, route.distanceKm),
                        style = MaterialTheme.typography.labelMedium,
                        color = MiamiCyan
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = SunsetGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${route.driveMinutes}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flight,
                            contentDescription = null,
                            tint = ViceCoral,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${route.chopperMinutes}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }
            IconButton(
                onClick = onClear,
                modifier = Modifier.testTag("clear_route_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_clear_route),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
