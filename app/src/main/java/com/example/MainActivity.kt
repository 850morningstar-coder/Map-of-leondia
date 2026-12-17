package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.ui.screens.MapScreen
import com.example.ui.screens.RegionsScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.LeonidaMapTheme
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceCoralContainer
import com.example.viewmodel.MapViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            LeonidaMapTheme {
                LeonidaMapApp()
            }
        }
    }
}

@Composable
fun LeonidaMapApp(
    viewModel: MapViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        if (useNavigationRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = DeepObsidian,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("adaptive_navigation_rail")
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = uiState.currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tabIcon(tab, selected),
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ViceCoral,
                                selectedTextColor = ViceCoral,
                                indicatorColor = ViceCoralContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    ActiveTabContent(uiState = uiState, viewModel = viewModel)
                }
            }
        } else {
            Scaffold(
                containerColor = MidnightOcean,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    NavigationBar(
                        containerColor = DeepObsidian,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                        modifier = Modifier.testTag("bottom_navigation_bar")
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ViceCoral,
                                    selectedTextColor = ViceCoral,
                                    indicatorColor = ViceCoralContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    ActiveTabContent(uiState = uiState, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun ActiveTabContent(
    uiState: com.example.viewmodel.MapUiState,
    viewModel: MapViewModel
) {
    when (uiState.currentTab) {
        AppTab.MAP -> MapScreen(
            uiState = uiState,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onSearchActiveChange = viewModel::setSearchActive,
            onSelectCategoryQuick = viewModel::selectOnlyCategory,
            onToggleCategory = viewModel::toggleCategory,
            onShowAllCategories = viewModel::showAllCategories,
            onHideAllCategories = viewModel::hideAllCategories,
            onOpenFilters = { viewModel.setFilterSheetVisible(true) },
            onDismissFilters = { viewModel.setFilterSheetVisible(false) },
            onCycleLayer = viewModel::cycleMapLayer,
            onSelectLayer = viewModel::setMapLayer,
            onToggleGrid = viewModel::setShowGrid,
            onToggleHighways = viewModel::setShowHighways,
            onToggleRegionLabels = viewModel::setShowRegionLabels,
            onToggleHideDiscovered = viewModel::setHideDiscovered,
            onZoomIn = { viewModel.requestZoomBy(1.5f) },
            onZoomOut = { viewModel.requestZoomBy(0.67f) },
            onResetView = viewModel::resetCameraOverview,
            onPoiClick = { poi, flyTo -> viewModel.selectPoi(poi, flyTo = flyTo) },
            onDismissPoiDetail = viewModel::dismissPoiDetail,
            onSetRoute = viewModel::setRouteTo,
            onClearRoute = viewModel::clearRoute,
            onToggleDiscovered = viewModel::toggleDiscovered,
            onToggleBookmarked = viewModel::toggleBookmarked,
            onSetOrigin = viewModel::setOriginPoi,
            onMapLongPress = viewModel::onMapLongPress,
            onDismissCustomPin = viewModel::dismissCustomPinDialog,
            onSaveCustomPin = viewModel::saveCustomPin,
            onDeleteCustomPin = viewModel::deleteCustomPin,
            onViewportChanged = viewModel::onViewportChanged
        )

        AppTab.REGIONS -> RegionsScreen(
            regions = uiState.regions,
            allPois = uiState.allPois,
            discoveredIds = uiState.discoveredIds,
            onFlyToRegion = viewModel::flyToRegion,
            onBackToMap = { viewModel.selectTab(AppTab.MAP) }
        )

        AppTab.TRACKER -> TrackerScreen(
            allPois = uiState.combinedPois,
            discoveredIds = uiState.discoveredIds,
            bookmarkedIds = uiState.bookmarkedIds,
            discoveredOfficialCount = uiState.discoveredOfficialCount,
            totalOfficialCount = uiState.totalOfficialCount,
            activeFilter = uiState.trackerFilter,
            activeRegionFilter = uiState.trackerRegionFilter,
            onSelectFilter = viewModel::setTrackerFilter,
            onSelectRegionFilter = viewModel::setTrackerRegionFilter,
            onToggleDiscovered = viewModel::toggleDiscovered,
            onJumpToPoi = { poi -> viewModel.selectPoi(poi, flyTo = true) },
            onDeleteCustomPin = viewModel::deleteCustomPin,
            onBackToMap = { viewModel.selectTab(AppTab.MAP) }
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.MAP -> if (selected) Icons.Rounded.Map else Icons.Outlined.Map
    AppTab.REGIONS -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
    AppTab.TRACKER -> if (selected) Icons.Rounded.Checklist else Icons.Outlined.Checklist
}
