package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LeonidaRepository
import com.example.model.LeonidaRegionId
import com.example.model.MapPoi
import com.example.model.TrackerFilter
import com.example.ui.components.icon
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MiamiCyan
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.ViceCoral
import kotlin.math.roundToInt

@Composable
fun TrackerScreen(
    allPois: List<MapPoi>,
    discoveredIds: Set<String>,
    bookmarkedIds: Set<String>,
    discoveredOfficialCount: Int,
    totalOfficialCount: Int,
    activeFilter: TrackerFilter,
    activeRegionFilter: LeonidaRegionId?,
    onSelectFilter: (TrackerFilter) -> Unit,
    onSelectRegionFilter: (LeonidaRegionId?) -> Unit,
    onToggleDiscovered: (String) -> Unit,
    onJumpToPoi: (MapPoi) -> Unit,
    onDeleteCustomPin: (String) -> Unit,
    onBackToMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToMap() }

    val completionRatio = if (totalOfficialCount == 0) 0f else {
        discoveredOfficialCount.toFloat() / totalOfficialCount.toFloat()
    }
    val completionPercent = (completionRatio * 100f).roundToInt()

    val filteredPois = allPois.filter { poi ->
        val matchesTab = when (activeFilter) {
            TrackerFilter.ALL -> !poi.isCustom
            TrackerFilter.REMAINING -> !poi.isCustom && poi.id !in discoveredIds
            TrackerFilter.DISCOVERED -> poi.id in discoveredIds
            TrackerFilter.BOOKMARKED -> poi.id in bookmarkedIds
            TrackerFilter.CUSTOM_PINS -> poi.isCustom
        }
        val matchesRegion = activeRegionFilter == null || poi.region == activeRegionFilter
        matchesTab && matchesRegion
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightOcean),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding()
                .testTag("tracker_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + 100% Completion Hero Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "COMPLETION CHECKLIST",
                            style = MaterialTheme.typography.labelMedium,
                            color = ViceCoral
                        )
                        Text(
                            text = "LEONIDA TRACKER",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                    }

                    Surface(
                        color = DeepObsidian,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderGlow, RoundedCornerShape(22.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(76.dp)
                            ) {
                                CircularProgressIndicator(
                                    progress = { completionRatio },
                                    color = ViceCoral,
                                    trackColor = ElevatedSlate,
                                    strokeWidth = 7.dp,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Text(
                                    text = "$completionPercent%",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "$discoveredOfficialCount of $totalOfficialCount Discovered",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    StatMini(
                                        label = "SAVED",
                                        value = "${bookmarkedIds.size}",
                                        color = SunsetGold
                                    )
                                    StatMini(
                                        label = "MY PINS",
                                        value = "${allPois.count { it.isCustom }}",
                                        color = MiamiCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary Tracker Filter Tabs
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("tracker_filter_row")
                ) {
                    items(TrackerFilter.entries) { filter ->
                        val selected = filter == activeFilter
                        Surface(
                            color = if (selected) ViceCoral else DeepObsidian,
                            shape = RoundedCornerShape(100.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .border(
                                    1.dp,
                                    if (selected) ViceCoral else BorderGlow,
                                    RoundedCornerShape(100.dp)
                                )
                                .clickable { onSelectFilter(filter) }
                                .testTag("tracker_filter_${filter.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = filter.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MidnightOcean else Color.White,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Secondary Region Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        RegionFilterPill(
                            label = "All Regions",
                            selected = activeRegionFilter == null,
                            onClick = { onSelectRegionFilter(null) }
                        )
                    }
                    items(LeonidaRegionId.entries) { regionId ->
                        RegionFilterPill(
                            label = regionId.displayName,
                            selected = activeRegionFilter == regionId,
                            onClick = {
                                onSelectRegionFilter(if (activeRegionFilter == regionId) null else regionId)
                            }
                        )
                    }
                }
            }

            // Empty State
            if (filteredPois.isEmpty()) {
                item {
                    Surface(
                        color = DeepObsidian,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderGlow, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (activeFilter == TrackerFilter.CUSTOM_PINS) {
                                    Icons.Rounded.PushPin
                                } else {
                                    Icons.Rounded.Explore
                                },
                                contentDescription = null,
                                tint = MiamiCyan,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = when (activeFilter) {
                                    TrackerFilter.CUSTOM_PINS -> "No custom pins yet"
                                    TrackerFilter.BOOKMARKED -> "No bookmarked locations yet"
                                    TrackerFilter.DISCOVERED -> "Start exploring Leonida"
                                    TrackerFilter.REMAINING -> "All locations discovered!"
                                    TrackerFilter.ALL -> "No locations in this filter"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = when (activeFilter) {
                                    TrackerFilter.CUSTOM_PINS -> "Long-press anywhere on the Map tab to drop your own waypoint."
                                    else -> "Tap any pin on the map or check off items here to track your 100% progress."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // POI Checklist Rows
            items(filteredPois, key = { it.id }) { poi ->
                val isDiscovered = poi.id in discoveredIds
                val isBookmarked = poi.id in bookmarkedIds

                Surface(
                    color = DeepObsidian,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            1.dp,
                            if (isDiscovered) PalmEmerald.copy(alpha = 0.45f) else BorderGlow,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { onJumpToPoi(poi) }
                        .testTag("tracker_item_${poi.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Accessible 48dp check-off button
                        IconButton(
                            onClick = { onToggleDiscovered(poi.id) },
                            modifier = Modifier.testTag("tracker_check_${poi.id}")
                        ) {
                            Icon(
                                imageVector = if (isDiscovered) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.RadioButtonUnchecked
                                },
                                contentDescription = if (isDiscovered) {
                                    "Mark ${poi.name} undiscovered"
                                } else {
                                    "Mark ${poi.name} discovered"
                                },
                                tint = if (isDiscovered) PalmEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }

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

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = poi.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isDiscovered) Color.White.copy(alpha = 0.72f) else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isBookmarked) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bookmark,
                                        contentDescription = "Bookmarked",
                                        tint = SunsetGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${poi.region.displayName} • ${poi.category.displayName} • ${LeonidaRepository.formatGridSector(poi.x, poi.y)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (poi.isCustom) {
                            IconButton(
                                onClick = { onDeleteCustomPin(poi.id) },
                                modifier = Modifier.testTag("tracker_delete_${poi.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete ${poi.name}",
                                    tint = ViceCoral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RegionFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) MiamiCyan.copy(alpha = 0.22f) else ElevatedSlate,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(
                1.dp,
                if (selected) MiamiCyan else Color.Transparent,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MiamiCyan else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
