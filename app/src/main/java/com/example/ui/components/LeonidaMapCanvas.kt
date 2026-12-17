package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LeonidaRepository
import com.example.model.CameraTarget
import com.example.model.LeonidaRegion
import com.example.model.MapLayerStyle
import com.example.model.MapPoi
import com.example.model.RouteInfo
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MiamiCyan
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.ViceCoral
import kotlin.math.hypot
import kotlinx.coroutines.launch

private const val MAP_ASPECT_RATIO = 0.75f // 3:4 portrait Leonida atlas
private const val MIN_ZOOM = 1.0f
private const val MAX_ZOOM = 5.5f

@Composable
fun LeonidaMapCanvas(
    pois: List<MapPoi>,
    regions: List<LeonidaRegion>,
    selectedPoiId: String?,
    originPoiId: String,
    discoveredIds: Set<String>,
    bookmarkedIds: Set<String>,
    activeRoute: RouteInfo?,
    mapLayer: MapLayerStyle,
    showGrid: Boolean,
    showHighways: Boolean,
    showRegionLabels: Boolean,
    cameraTarget: CameraTarget?,
    onPoiClick: (MapPoi) -> Unit,
    onMapTapEmpty: () -> Unit,
    onMapLongPress: (Float, Float) -> Unit,
    onViewportChanged: (Float, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "map_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring"
    )
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 48f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "route_dash"
    )

    val latestPois by rememberUpdatedState(pois)
    val latestOnPoiClick by rememberUpdatedState(onPoiClick)
    val latestOnMapTapEmpty by rememberUpdatedState(onMapTapEmpty)
    val latestOnMapLongPress by rememberUpdatedState(onMapLongPress)
    val latestOnViewportChanged by rememberUpdatedState(onViewportChanged)

    val zoomAnim = remember { Animatable(1.45f) }
    val panXAnim = remember { Animatable(0f) }
    val panYAnim = remember { Animatable(0f) }

    var lastBaseW by remember { mutableFloatStateOf(1f) }
    var lastBaseH by remember { mutableFloatStateOf(1f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                when (mapLayer) {
                    MapLayerStyle.SATELLITE -> Color(0xFF0A2438)
                    MapLayerStyle.VICE_NEON -> MidnightOcean
                    MapLayerStyle.BLUEPRINT -> Color(0xFF061B33)
                }
            )
            .testTag("leonida_map_canvas"),
        contentAlignment = Alignment.Center
    ) {
        val viewportW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val viewportH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Fit full 3:4 Leonida peninsula inside viewport cleanly at zoom = 1.0f
        val baseW: Float
        val baseH: Float
        if (viewportW / viewportH > MAP_ASPECT_RATIO) {
            baseH = viewportH * 0.96f
            baseW = baseH * MAP_ASPECT_RATIO
        } else {
            baseW = viewportW * 0.98f
            baseH = baseW / MAP_ASPECT_RATIO
        }
        lastBaseW = baseW
        lastBaseH = baseH

        fun clampPan(px: Float, py: Float, z: Float): Pair<Float, Float> {
            val mapW = baseW * z
            val mapH = baseH * z
            val maxX = ((mapW - viewportW * 0.45f) / 2f).coerceAtLeast(viewportW * 0.15f)
            val maxY = ((mapH - viewportH * 0.45f) / 2f).coerceAtLeast(viewportH * 0.15f)
            return px.coerceIn(-maxX, maxX) to py.coerceIn(-maxY, maxY)
        }

        // Smooth camera fly-to when cameraTarget changes
        LaunchedEffect(cameraTarget?.requestId, baseW, baseH) {
            val target = cameraTarget ?: return@LaunchedEffect
            val z = target.zoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
            val rawPanX = (0.5f - target.x) * baseW * z
            val rawPanY = (0.5f - target.y) * baseH * z
            val (clampedX, clampedY) = clampPan(rawPanX, rawPanY, z)
            val animSpec = tween<Float>(durationMillis = 480, easing = FastOutSlowInEasing)
            launch { zoomAnim.animateTo(z, animSpec) }
            launch { panXAnim.animateTo(clampedX, animSpec) }
            launch { panYAnim.animateTo(clampedY, animSpec) }
        }

        val currentZoom = zoomAnim.value
        val currentPanX = panXAnim.value
        val currentPanY = panYAnim.value

        // Report normalized center coordinates to HUD
        LaunchedEffect(currentZoom, currentPanX, currentPanY, baseW, baseH) {
            val mapW = baseW * currentZoom
            val mapH = baseH * currentZoom
            val cx = 0.5f - (currentPanX / mapW)
            val cy = 0.5f - (currentPanY / mapH)
            latestOnViewportChanged(cx, cy, currentZoom)
        }

        val mapColorFilter = remember(mapLayer) {
            when (mapLayer) {
                MapLayerStyle.SATELLITE -> ColorFilter.colorMatrix(
                    ColorMatrix().apply { setToSaturation(1.12f) }
                )
                MapLayerStyle.VICE_NEON -> ColorFilter.colorMatrix(
                    ColorMatrix(
                        floatArrayOf(
                            0.38f, 0.04f, 0.14f, 0f, -12f,
                            0.05f, 0.36f, 0.22f, 0f, -8f,
                            0.18f, 0.20f, 0.62f, 0f, 18f,
                            0f, 0f, 0f, 1f, 0f
                        )
                    )
                )
                MapLayerStyle.BLUEPRINT -> ColorFilter.colorMatrix(
                    ColorMatrix(
                        floatArrayOf(
                            0.10f, 0.12f, 0.14f, 0f, 4f,
                            0.18f, 0.34f, 0.38f, 0f, 20f,
                            0.30f, 0.42f, 0.68f, 0f, 52f,
                            0f, 0f, 0f, 1f, 0f
                        )
                    )
                )
            }
        }

        val hitRadiusPx = with(density) { 30.dp.toPx() }
        val baseWDp = with(density) { baseW.toDp() }
        val baseHDp = with(density) { baseH.toDp() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(baseW, baseH, viewportW, viewportH) {
                    detectTransformGestures { centroid, pan, gestureZoom, _ ->
                        scope.launch {
                            val oldZ = zoomAnim.value
                            val newZ = (oldZ * gestureZoom).coerceIn(MIN_ZOOM, MAX_ZOOM)
                            val oldMapW = baseW * oldZ
                            val oldMapH = baseH * oldZ
                            val oldMapLeft = viewportW / 2f - oldMapW / 2f + panXAnim.value
                            val oldMapTop = viewportH / 2f - oldMapH / 2f + panYAnim.value
                            val normCx = (centroid.x - oldMapLeft) / oldMapW
                            val normCy = (centroid.y - oldMapTop) / oldMapH

                            val newMapW = baseW * newZ
                            val newMapH = baseH * newZ
                            val rawPanX = centroid.x - viewportW / 2f - (normCx - 0.5f) * newMapW + pan.x
                            val rawPanY = centroid.y - viewportH / 2f - (normCy - 0.5f) * newMapH + pan.y
                            val (clampedX, clampedY) = clampPan(rawPanX, rawPanY, newZ)

                            zoomAnim.snapTo(newZ)
                            panXAnim.snapTo(clampedX)
                            panYAnim.snapTo(clampedY)
                        }
                    }
                }
                .pointerInput(baseW, baseH, viewportW, viewportH) {
                    detectTapGestures(
                        onTap = { tapOffset ->
                            val z = zoomAnim.value
                            val mapW = baseW * z
                            val mapH = baseH * z
                            val mapLeft = viewportW / 2f - mapW / 2f + panXAnim.value
                            val mapTop = viewportH / 2f - mapH / 2f + panYAnim.value

                            var closestPoi: MapPoi? = null
                            var bestDist = hitRadiusPx
                            for (poi in latestPois) {
                                val sx = mapLeft + poi.x * mapW
                                val sy = mapTop + poi.y * mapH
                                val d = hypot(tapOffset.x - sx, tapOffset.y - sy)
                                if (d < bestDist) {
                                    bestDist = d
                                    closestPoi = poi
                                }
                            }
                            if (closestPoi != null) {
                                latestOnPoiClick(closestPoi)
                            } else {
                                latestOnMapTapEmpty()
                            }
                        },
                        onDoubleTap = { tapOffset ->
                            scope.launch {
                                val oldZ = zoomAnim.value
                                val mapW = baseW * oldZ
                                val mapH = baseH * oldZ
                                val mapLeft = viewportW / 2f - mapW / 2f + panXAnim.value
                                val mapTop = viewportH / 2f - mapH / 2f + panYAnim.value
                                val normX = ((tapOffset.x - mapLeft) / mapW).coerceIn(0.05f, 0.95f)
                                val normY = ((tapOffset.y - mapTop) / mapH).coerceIn(0.05f, 0.95f)

                                val targetZ = if (oldZ > 3.2f) 1.25f else (oldZ * 1.85f).coerceAtMost(4.5f)
                                val (clampedX, clampedY) = clampPan(
                                    (0.5f - normX) * baseW * targetZ,
                                    (0.5f - normY) * baseH * targetZ,
                                    targetZ
                                )
                                val spec = tween<Float>(340, easing = FastOutSlowInEasing)
                                launch { zoomAnim.animateTo(targetZ, spec) }
                                launch { panXAnim.animateTo(clampedX, spec) }
                                launch { panYAnim.animateTo(clampedY, spec) }
                            }
                        },
                        onLongPress = { pressOffset ->
                            val z = zoomAnim.value
                            val mapW = baseW * z
                            val mapH = baseH * z
                            val mapLeft = viewportW / 2f - mapW / 2f + panXAnim.value
                            val mapTop = viewportH / 2f - mapH / 2f + panYAnim.value
                            val normX = (pressOffset.x - mapLeft) / mapW
                            val normY = (pressOffset.y - mapTop) / mapH
                            if (normX in 0.0f..1.0f && normY in 0.0f..1.0f) {
                                latestOnMapLongPress(normX, normY)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Base Leonida Satellite Atlas Image
            Image(
                painter = painterResource(id = R.drawable.img_leonida_map_1797529905190),
                contentDescription = "Interactive Leonida State Map",
                contentScale = ContentScale.FillBounds,
                colorFilter = mapColorFilter,
                modifier = Modifier
                    .requiredSize(width = baseWDp, height = baseHDp)
                    .graphicsLayer {
                        scaleX = currentZoom
                        scaleY = currentZoom
                        translationX = currentPanX
                        translationY = currentPanY
                        transformOrigin = TransformOrigin.Center
                    }
            )

            // Crisp Resolution-Independent Vector Overlay (Grid, Highways, Labels, Route, POIs)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val mapW = lastBaseW * currentZoom
                val mapH = lastBaseH * currentZoom
                val mapLeft = size.width / 2f - mapW / 2f + currentPanX
                val mapTop = size.height / 2f - mapH / 2f + currentPanY

                fun toScreen(nx: Float, ny: Float): Offset =
                    Offset(mapLeft + nx * mapW, mapTop + ny * mapH)

                // 1. Tactical Coordinate Grid (A1 - F8)
                if (showGrid || mapLayer == MapLayerStyle.BLUEPRINT) {
                    drawTacticalGrid(
                        mapLeft = mapLeft,
                        mapTop = mapTop,
                        mapW = mapW,
                        mapH = mapH,
                        mapLayer = mapLayer,
                        textMeasurer = textMeasurer
                    )
                }

                // 2. Major Highway & Causeway Network
                if (showHighways) {
                    drawHighwayNetwork(
                        mapLayer = mapLayer,
                        zoom = currentZoom,
                        toScreen = ::toScreen
                    )
                }

                // 3. District & Region Typography Labels
                if (showRegionLabels) {
                    drawRegionLabels(
                        regions = regions,
                        zoom = currentZoom,
                        mapLayer = mapLayer,
                        textMeasurer = textMeasurer,
                        toScreen = ::toScreen
                    )
                }

                // 4. Active Animated GPS Route Line
                if (activeRoute != null) {
                    drawActiveRoute(
                        route = activeRoute,
                        dashPhase = dashPhase,
                        pulseProgress = pulseProgress,
                        toScreen = ::toScreen
                    )
                }

                // 5. Interactive POI Markers
                val sortedPois = pois.sortedBy { it.id == selectedPoiId }
                for (poi in sortedPois) {
                    val pos = toScreen(poi.x, poi.y)
                    if (pos.x < -80f || pos.x > size.width + 80f ||
                        pos.y < -80f || pos.y > size.height + 80f
                    ) {
                        continue
                    }
                    val isSelected = poi.id == selectedPoiId
                    val isOrigin = poi.id == originPoiId && activeRoute != null
                    val isDiscovered = poi.id in discoveredIds
                    val isBookmarked = poi.id in bookmarkedIds

                    drawPoiMarker(
                        poi = poi,
                        center = pos,
                        zoom = currentZoom,
                        isSelected = isSelected,
                        isOrigin = isOrigin,
                        isDiscovered = isDiscovered,
                        isBookmarked = isBookmarked,
                        pulseProgress = pulseProgress,
                        textMeasurer = textMeasurer
                    )
                }

                // 6. Subtle Edge Vignette for HUD Readability
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color(0x99070B14),
                        0.15f to Color.Transparent,
                        0.85f to Color.Transparent,
                        1.0f to Color(0x99070B14)
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawTacticalGrid(
    mapLeft: Float,
    mapTop: Float,
    mapW: Float,
    mapH: Float,
    mapLayer: MapLayerStyle,
    textMeasurer: TextMeasurer
) {
    val cols = 6
    val rows = 8
    val lineColor = when (mapLayer) {
        MapLayerStyle.SATELLITE -> Color.White.copy(alpha = 0.14f)
        MapLayerStyle.VICE_NEON -> MiamiCyan.copy(alpha = 0.22f)
        MapLayerStyle.BLUEPRINT -> Color(0xFF7DD3FC).copy(alpha = 0.34f)
    }
    val labelColor = when (mapLayer) {
        MapLayerStyle.SATELLITE -> Color.White.copy(alpha = 0.45f)
        MapLayerStyle.VICE_NEON -> MiamiCyan.copy(alpha = 0.65f)
        MapLayerStyle.BLUEPRINT -> Color(0xFFBAE6FD).copy(alpha = 0.85f)
    }
    val strokeWidth = if (mapLayer == MapLayerStyle.BLUEPRINT) 1.4f else 1f

    for (c in 0..cols) {
        val x = mapLeft + (c.toFloat() / cols) * mapW
        drawLine(
            color = lineColor,
            start = Offset(x, mapTop),
            end = Offset(x, mapTop + mapH),
            strokeWidth = strokeWidth
        )
    }
    for (r in 0..rows) {
        val y = mapTop + (r.toFloat() / rows) * mapH
        drawLine(
            color = lineColor,
            start = Offset(mapLeft, y),
            end = Offset(mapLeft + mapW, y),
            strokeWidth = strokeWidth
        )
    }

    val colLabels = listOf("A", "B", "C", "D", "E", "F")
    val style = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = labelColor
    )
    for (c in 0 until cols) {
        for (r in 0 until rows) {
            val cellX = mapLeft + (c.toFloat() / cols) * mapW + 6.dp.toPx()
            val cellY = mapTop + (r.toFloat() / rows) * mapH + 4.dp.toPx()
            if (cellX in -40f..size.width && cellY in -40f..size.height) {
                val tag = "${colLabels[c]}${r + 1}"
                drawText(
                    textMeasurer = textMeasurer,
                    text = tag,
                    topLeft = Offset(cellX, cellY),
                    style = style
                )
            }
        }
    }
}

private fun DrawScope.drawHighwayNetwork(
    mapLayer: MapLayerStyle,
    zoom: Float,
    toScreen: (Float, Float) -> Offset
) {
    val roadColor = when (mapLayer) {
        MapLayerStyle.SATELLITE -> SunsetGold.copy(alpha = 0.52f)
        MapLayerStyle.VICE_NEON -> ViceCoral.copy(alpha = 0.78f)
        MapLayerStyle.BLUEPRINT -> Color(0xFFE0F2FE).copy(alpha = 0.78f)
    }
    val bridgeColor = when (mapLayer) {
        MapLayerStyle.SATELLITE -> MiamiCyan.copy(alpha = 0.78f)
        MapLayerStyle.VICE_NEON -> MiamiCyan.copy(alpha = 0.92f)
        MapLayerStyle.BLUEPRINT -> SunsetGold.copy(alpha = 0.85f)
    }
    val roadWidth = (1.8f + zoom * 0.45f).dp.toPx()

    for (highway in LeonidaRepository.highways) {
        if (highway.points.size < 2) continue
        val path = Path().apply {
            val first = toScreen(highway.points[0].first, highway.points[0].second)
            moveTo(first.x, first.y)
            for (i in 1 until highway.points.size) {
                val pt = toScreen(highway.points[i].first, highway.points[i].second)
                lineTo(pt.x, pt.y)
            }
        }
        val color = if (highway.isBridge) bridgeColor else roadColor
        // Glow halo
        drawPath(
            path = path,
            color = color.copy(alpha = 0.24f),
            style = Stroke(
                width = roadWidth * 2.4f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        // Core highway stroke
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = roadWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = if (highway.isBridge) {
                    PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f)
                } else null
            )
        )
    }
}

private fun DrawScope.drawRegionLabels(
    regions: List<LeonidaRegion>,
    zoom: Float,
    mapLayer: MapLayerStyle,
    textMeasurer: TextMeasurer,
    toScreen: (Float, Float) -> Offset
) {
    val alpha = when {
        zoom < 1.8f -> 0.95f
        zoom < 3.0f -> 0.72f
        else -> 0.42f
    }
    val fontSize = (13f + (zoom - 1f).coerceIn(0f, 1.5f) * 2.5f).sp
    for (region in regions) {
        val pos = toScreen(region.centerX, region.centerY - 0.035f)
        if (pos.x < -140f || pos.x > size.width + 140f ||
            pos.y < -60f || pos.y > size.height + 60f
        ) continue

        val labelText = region.name.uppercase()
        val shadowStyle = TextStyle(
            fontFamily = BarlowCondensedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            letterSpacing = 2.2.sp,
            color = Color.Black.copy(alpha = alpha * 0.85f)
        )
        val fgColor = if (mapLayer == MapLayerStyle.BLUEPRINT) {
            Color(0xFFE0F2FE).copy(alpha = alpha)
        } else {
            Color.White.copy(alpha = alpha)
        }
        val mainStyle = shadowStyle.copy(color = fgColor)

        val measured = textMeasurer.measure(labelText, style = mainStyle)
        val topLeft = Offset(pos.x - measured.size.width / 2f, pos.y - measured.size.height / 2f)

        drawText(
            textMeasurer = textMeasurer,
            text = labelText,
            topLeft = topLeft + Offset(1.5f, 1.5f),
            style = shadowStyle
        )
        drawText(
            textMeasurer = textMeasurer,
            text = labelText,
            topLeft = topLeft,
            style = mainStyle
        )
    }
}

private fun DrawScope.drawActiveRoute(
    route: RouteInfo,
    dashPhase: Float,
    pulseProgress: Float,
    toScreen: (Float, Float) -> Offset
) {
    val start = toScreen(route.originX, route.originY)
    val end = toScreen(route.destinationX, route.destinationY)
    // Gentle curved arc for sleek GPS vector route feel
    val midX = (start.x + end.x) / 2f
    val midY = (start.y + end.y) / 2f
    val dx = end.x - start.x
    val dy = end.y - start.y
    val ctrl = Offset(midX - dy * 0.09f, midY + dx * 0.09f)

    val path = Path().apply {
        moveTo(start.x, start.y)
        quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
    }

    // Outer neon bloom
    drawPath(
        path = path,
        color = ViceCoral.copy(alpha = 0.28f),
        style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
    )
    // Inner glowing animated dashed line
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(MiamiCyan, ViceCoral),
            start = start,
            end = end
        ),
        style = Stroke(
            width = 3.5.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 14f), -dashPhase)
        )
    )

    // Origin beacon ring
    val originRingRadius = (10f + pulseProgress * 16f).dp.toPx()
    drawCircle(
        color = MiamiCyan.copy(alpha = (1f - pulseProgress) * 0.65f),
        radius = originRingRadius,
        center = start,
        style = Stroke(width = 2.dp.toPx())
    )
    drawCircle(
        color = MiamiCyan,
        radius = 6.dp.toPx(),
        center = start
    )
    drawCircle(
        color = MidnightOcean,
        radius = 2.5.dp.toPx(),
        center = start
    )

    // Destination beacon ring
    val destRingRadius = (12f + pulseProgress * 22f).dp.toPx()
    drawCircle(
        color = ViceCoral.copy(alpha = (1f - pulseProgress) * 0.75f),
        radius = destRingRadius,
        center = end,
        style = Stroke(width = 2.5.dp.toPx())
    )
}

private fun DrawScope.drawPoiMarker(
    poi: MapPoi,
    center: Offset,
    zoom: Float,
    isSelected: Boolean,
    isOrigin: Boolean,
    isDiscovered: Boolean,
    isBookmarked: Boolean,
    pulseProgress: Float,
    textMeasurer: TextMeasurer
) {
    val accent = poi.category.accentColor
    val baseRadius = (if (isSelected) 11.5f else 8.0f).dp.toPx()

    if (isSelected) {
        val pulseRadius = baseRadius + pulseProgress * 18.dp.toPx()
        drawCircle(
            color = accent.copy(alpha = (1f - pulseProgress) * 0.7f),
            radius = pulseRadius,
            center = center,
            style = Stroke(width = 2.4.dp.toPx())
        )
    }

    // Soft glow under pin
    drawCircle(
        color = accent.copy(alpha = if (isSelected) 0.42f else 0.25f),
        radius = baseRadius * 1.65f,
        center = center
    )

    // Dark ring frame
    drawCircle(
        color = MidnightOcean,
        radius = baseRadius + 2.dp.toPx(),
        center = center
    )

    // Main pin fill
    drawCircle(
        color = if (isDiscovered && !isSelected) accent.copy(alpha = 0.55f) else accent,
        radius = baseRadius,
        center = center
    )

    // Inner bright core or checkmark dot
    drawCircle(
        color = if (isDiscovered) PalmEmerald else Color.White,
        radius = baseRadius * 0.40f,
        center = center
    )

    // Origin badge ring
    if (isOrigin) {
        drawCircle(
            color = MiamiCyan,
            radius = baseRadius + 4.dp.toPx(),
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
    }

    // Bookmark gold dot indicator at top-right of pin
    if (isBookmarked) {
        val starOffset = Offset(center.x + baseRadius * 0.78f, center.y - baseRadius * 0.78f)
        drawCircle(color = MidnightOcean, radius = 4.2.dp.toPx(), center = starOffset)
        drawCircle(color = SunsetGold, radius = 2.8.dp.toPx(), center = starOffset)
    }

    // Show crisp pill label when zoomed in or when selected
    val showLabel = isSelected || zoom >= 2.25f || (zoom >= 1.65f && poi.category.ordinal <= 1)
    if (showLabel) {
        val labelStyle = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = if (isSelected) 11.5.sp else 10.sp,
            color = Color.White
        )
        val measured = textMeasurer.measure(poi.name, style = labelStyle)
        val padH = 6.dp.toPx()
        val padV = 2.5.dp.toPx()
        val boxW = measured.size.width + padH * 2f
        val boxH = measured.size.height + padV * 2f
        val topLeft = Offset(
            x = center.x - boxW / 2f,
            y = center.y + baseRadius + 4.dp.toPx()
        )
        drawRoundRect(
            color = Color(0xD90A101E),
            topLeft = topLeft,
            size = androidx.compose.ui.geometry.Size(boxW, boxH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
        )
        drawRoundRect(
            color = if (isSelected) accent else Color.White.copy(alpha = 0.18f),
            topLeft = topLeft,
            size = androidx.compose.ui.geometry.Size(boxW, boxH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx()),
            style = Stroke(width = if (isSelected) 1.5.dp.toPx() else 0.8.dp.toPx())
        )
        drawText(
            textMeasurer = textMeasurer,
            text = poi.name,
            topLeft = Offset(topLeft.x + padH, topLeft.y + padV),
            style = labelStyle
        )
    }
}
