package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveRide
import com.example.model.AppMode
import com.example.model.NearbyVehicle
import com.example.model.RideStatus
import com.example.ui.theme.*
import kotlin.math.*

enum class MapLayerMode(val label: String) {
    DARK_NAV("Navegação"),
    LIVE_TRAFFIC("Tráfego"),
    HYBRID("Satélite")
}

/**
 * Componente de Mapa Interativo BAKALA
 * 
 * Funcionalidades:
 * - Exibição da localização em tempo real do motorista com rotação do rumo e tag flutuante com velocidade
 * - Trajeto / Rota em tempo real com curva suave, beacons de partida e destino
 * - Camadas de visualização: Navegação Noturna, Tráfego em Tempo Real em Luanda e Visão Satélite
 * - Controles interativos integrados: Zoom In / Out, Recentrar no motorista e Seletor de Camadas
 * - Banner de Navegação passo-a-passo (Turn-by-turn HUD)
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun BakalaInteractiveMap(
    modifier: Modifier = Modifier,
    appMode: AppMode = AppMode.PASSENGER,
    activeRide: ActiveRide? = null,
    nearbyVehicles: List<NearbyVehicle> = emptyList(),
    isSearching: Boolean = false,
    showAdminFleet: Boolean = false,
    showControls: Boolean = true
) {
    // Map State: Zoom, Pan Offset and Layer mode
    var zoomLevel by remember { mutableFloatStateOf(1.0f) }
    var panOffsetX by remember { mutableFloatStateOf(0f) }
    var panOffsetY by remember { mutableFloatStateOf(0f) }
    var layerMode by remember { mutableStateOf(MapLayerMode.DARK_NAV) }
    var showLayerMenu by remember { mutableStateOf(false) }

    // Pulse animation for GPS and beacons
    val infiniteTransition = rememberInfiniteTransition(label = "map_infinite")
    
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    val radarAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar"
    )

    val dashOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dash"
    )

    val carPulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "car_pulse"
    )

    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                when (layerMode) {
                    MapLayerMode.DARK_NAV -> MapLandColor
                    MapLayerMode.LIVE_TRAFFIC -> Color(0xFF0F172A)
                    MapLayerMode.HYBRID -> Color(0xFF131E2A)
                }
            )
            .testTag("bakala_interactive_map_view")
    ) {
        // Interactive Canvas with Pan & Zoom Gestures
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        zoomLevel = (zoomLevel * zoom).coerceIn(0.75f, 2.5f)
                        panOffsetX = (panOffsetX + pan.x).coerceIn(-400f, 400f)
                        panOffsetY = (panOffsetY + pan.y).coerceIn(-400f, 400f)
                    }
                }
        ) {
            val width = size.width
            val height = size.height

            // Apply transformations for pan & zoom centered on viewport
            drawContext.canvas.save()
            drawContext.canvas.translate(panOffsetX + (width / 2f), panOffsetY + (height / 2f))
            drawContext.canvas.scale(zoomLevel, zoomLevel)
            drawContext.canvas.translate(-(width / 2f), -(height / 2f))

            // 1. Draw Stylized Coastline & Ocean (Luanda Atlantic Coast & Ilha)
            drawLuandaCoastline(width, height, layerMode)

            // 2. Draw Road Grid & Arterials with Traffic Congestion Layers
            drawLuandaRoadNetwork(width, height, layerMode)

            // 3. Draw District Landmarks & Names
            drawDistrictLabels(width, height, textMeasurer, layerMode)

            // 4. If Admin mode: Draw Fleet Density Heatmap / Nodes
            if (showAdminFleet || appMode == AppMode.ADMIN) {
                drawAdminFleetNodes(width, height, pulseScale, pulseAlpha)
            } else {
                // Draw nearby roaming taxis across Luanda
                nearbyVehicles.forEach { vehicle ->
                    val vx = vehicle.x * width
                    val vy = vehicle.y * height
                    drawVehicleMarker(vx, vy, vehicle.angle, BakalaAmber)
                }
            }

            // 5. If Route is active (Searching, Driver Assigned, In Progress, Confirmation)
            if (activeRide != null && activeRide.status != RideStatus.IDLE) {
                val origX = activeRide.origin.normX * width
                val origY = activeRide.origin.normY * height
                val destX = activeRide.destination.normX * width
                val destY = activeRide.destination.normY * height

                // Route Curve Path (Bezier passing through Luanda arterial hubs)
                val ctrlX = (origX + destX) / 2f + (width * 0.08f)
                val ctrlY = (origY + destY) / 2f
                val routePath = Path().apply {
                    moveTo(origX, origY)
                    quadraticTo(ctrlX, ctrlY, destX, destY)
                }

                // Glowing background route corridor
                drawPath(
                    path = routePath,
                    color = when (layerMode) {
                        MapLayerMode.LIVE_TRAFFIC -> BakalaEmerald.copy(alpha = 0.35f)
                        else -> BakalaAmberDark.copy(alpha = 0.35f)
                    },
                    style = Stroke(width = 18f, cap = StrokeCap.Round)
                )

                // Animated dashed route line
                drawPath(
                    path = routePath,
                    color = when (layerMode) {
                        MapLayerMode.LIVE_TRAFFIC -> BakalaEmerald
                        else -> BakalaAmber
                    },
                    style = Stroke(
                        width = 6f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(24f, 16f),
                            dashOffset
                        )
                    )
                )

                // Origin Pickup Beacon (Green Glowing Target)
                drawCircle(
                    color = BakalaEmerald.copy(alpha = pulseAlpha),
                    radius = 26f * pulseScale,
                    center = Offset(origX, origY)
                )
                drawCircle(
                    color = BakalaEmerald,
                    radius = 11f,
                    center = Offset(origX, origY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.5f,
                    center = Offset(origX, origY)
                )
                drawMapPinLabel(
                    center = Offset(origX, origY - 20f),
                    label = "Partida",
                    textMeasurer = textMeasurer,
                    badgeColor = BakalaEmerald
                )

                // Destination Arrival Beacon (Crimson / Gold Target)
                drawCircle(
                    color = BakalaCrimson.copy(alpha = 0.25f),
                    radius = 22f,
                    center = Offset(destX, destY)
                )
                drawCircle(
                    color = BakalaCrimson,
                    radius = 12f,
                    center = Offset(destX, destY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.5f,
                    center = Offset(destX, destY)
                )
                drawMapPinLabel(
                    center = Offset(destX, destY - 20f),
                    label = "Destino",
                    textMeasurer = textMeasurer,
                    badgeColor = BakalaCrimson
                )

                // Active Driver Live Location & Heading Marker
                if (activeRide.status == RideStatus.IN_PROGRESS || activeRide.status == RideStatus.DRIVER_ASSIGNED) {
                    val progress = activeRide.progress.coerceIn(0f, 1f)
                    
                    // Point on quadratic Bezier: B(t) = (1-t)^2*P0 + 2(1-t)t*P1 + t^2*P2
                    val carX = (1 - progress) * (1 - progress) * origX + 2 * (1 - progress) * progress * ctrlX + progress * progress * destX
                    val carY = (1 - progress) * (1 - progress) * origY + 2 * (1 - progress) * progress * ctrlY + progress * progress * destY

                    // Tangent vector for driver car heading angle: B'(t) = 2(1-t)(P1-P0) + 2t(P2-P1)
                    val tangentX = 2 * (1 - progress) * (ctrlX - origX) + 2 * progress * (destX - ctrlX)
                    val tangentY = 2 * (1 - progress) * (ctrlY - origY) + 2 * progress * (destY - ctrlY)
                    val angleDeg = (atan2(tangentY.toDouble(), tangentX.toDouble()) * 180.0 / Math.PI).toFloat() + 90f

                    // Traveled trajectory trail
                    val trailPath = Path().apply {
                        moveTo(origX, origY)
                        val subCtrlX = (origX + carX) / 2f
                        val subCtrlY = (origY + carY) / 2f
                        quadraticTo(subCtrlX, subCtrlY, carX, carY)
                    }
                    drawPath(
                        path = trailPath,
                        color = BakalaAmber,
                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                    )

                    // Driver Radar pulse circle
                    drawCircle(
                        color = BakalaAmber.copy(alpha = carPulseAlpha),
                        radius = 32f,
                        center = Offset(carX, carY)
                    )
                    drawCircle(
                        color = BakalaAmber.copy(alpha = 0.35f),
                        radius = 20f,
                        center = Offset(carX, carY)
                    )

                    // Driver Vehicle Marker with real-time heading
                    drawVehicleMarker(carX, carY, angleDeg, Color.White, size = 20f)

                    // Real-time Driver Floating Tag
                    drawDriverTelemetryTag(
                        center = Offset(carX, carY + 24f),
                        driverName = activeRide.driver.name.split(" ").firstOrNull() ?: "Carlos",
                        plate = activeRide.driver.plate,
                        speedKmh = 42,
                        textMeasurer = textMeasurer
                    )
                }

                // If searching, draw radar scanner centered on pickup point
                if (isSearching || activeRide.status == RideStatus.SEARCHING) {
                    drawRadarScanner(origX, origY, radarAngle, width * 0.35f)
                }
            }

            drawContext.canvas.restore()
        }

        // Top Navigation Cue HUD (Turn-by-turn banner when ride is in progress)
        if (activeRide != null && (activeRide.status == RideStatus.IN_PROGRESS || activeRide.status == RideStatus.DRIVER_ASSIGNED)) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .testTag("map_navigation_cue_banner"),
                shape = RoundedCornerShape(16.dp),
                color = BakalaSurfaceDark.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, BakalaCardBorderDark),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BakalaAmber.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            tint = BakalaAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (activeRide.status == RideStatus.DRIVER_ASSIGNED) "Motorista a aproximar-se da sua localização" else "Em 350m, continue na Av. 21 de Janeiro",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "Rumo a: ${activeRide.destination.name} • ETA ${activeRide.timeRemainingMin} min",
                            color = BakalaTextMutedDark,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BakalaEmerald.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${activeRide.distanceRemainingKm} km",
                            color = BakalaEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Floating Map Controls Panel (Right Side: Zoom, Layers, Recenter)
        if (showControls) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
                    .testTag("map_interactive_controls"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Compass / GPS Accuracy Chip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BakalaSurfaceDark.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, BakalaCardBorderDark)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(BakalaEmerald)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "GPS Luanda",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Layer Switcher Button
                Box {
                    IconButton(
                        onClick = { showLayerMenu = !showLayerMenu },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(BakalaSurfaceDark.copy(alpha = 0.92f))
                            .border(1.dp, BakalaCardBorderDark, CircleShape)
                            .testTag("map_layer_toggle_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = "Mudar camada do mapa",
                            tint = BakalaAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showLayerMenu,
                        onDismissRequest = { showLayerMenu = false },
                        modifier = Modifier.background(BakalaSurfaceDark)
                    ) {
                        MapLayerMode.values().forEach { mode ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = mode.label,
                                        color = if (layerMode == mode) BakalaAmber else Color.White,
                                        fontWeight = if (layerMode == mode) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    layerMode = mode
                                    showLayerMenu = false
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when (mode) {
                                            MapLayerMode.DARK_NAV -> Icons.Default.Nightlight
                                            MapLayerMode.LIVE_TRAFFIC -> Icons.Default.Traffic
                                            MapLayerMode.HYBRID -> Icons.Default.Satellite
                                        },
                                        contentDescription = null,
                                        tint = if (layerMode == mode) BakalaAmber else BakalaTextMutedDark
                                    )
                                }
                            )
                        }
                    }
                }

                // Zoom In (+)
                IconButton(
                    onClick = {
                        zoomLevel = (zoomLevel + 0.25f).coerceAtMost(2.5f)
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(BakalaSurfaceDark.copy(alpha = 0.92f))
                        .border(1.dp, BakalaCardBorderDark, CircleShape)
                        .testTag("map_zoom_in_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Aumentar zoom",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Zoom Out (-)
                IconButton(
                    onClick = {
                        zoomLevel = (zoomLevel - 0.25f).coerceAtLeast(0.75f)
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(BakalaSurfaceDark.copy(alpha = 0.92f))
                        .border(1.dp, BakalaCardBorderDark, CircleShape)
                        .testTag("map_zoom_out_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Diminuir zoom",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Recenter to Driver / Pickup (Reset pan & zoom)
                IconButton(
                    onClick = {
                        zoomLevel = 1.0f
                        panOffsetX = 0f
                        panOffsetY = 0f
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(BakalaAmber)
                        .shadow(4.dp, CircleShape)
                        .testTag("map_recenter_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Recentrar localização",
                        tint = BakalaObsidian,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTextApi::class)
private fun DrawScope.drawMapPinLabel(
    center: Offset,
    label: String,
    textMeasurer: TextMeasurer,
    badgeColor: Color
) {
    val textLayout = textMeasurer.measure(
        text = AnnotatedString(label),
        style = TextStyle(
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    )
    val textWidth = textLayout.size.width.toFloat()
    val textHeight = textLayout.size.height.toFloat()

    val bgRect = androidx.compose.ui.geometry.Rect(
        left = center.x - (textWidth / 2f) - 6f,
        top = center.y - (textHeight / 2f) - 3f,
        right = center.x + (textWidth / 2f) + 6f,
        bottom = center.y + (textHeight / 2f) + 3f
    )

    drawRoundRect(
        color = BakalaSurfaceDark,
        topLeft = Offset(bgRect.left, bgRect.top),
        size = androidx.compose.ui.geometry.Size(bgRect.width, bgRect.height),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = badgeColor,
        topLeft = Offset(bgRect.left, bgRect.top),
        size = androidx.compose.ui.geometry.Size(bgRect.width, bgRect.height),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
        style = Stroke(width = 1.5f)
    )
    drawText(
        textLayoutResult = textLayout,
        topLeft = Offset(center.x - (textWidth / 2f), center.y - (textHeight / 2f))
    )
}

@OptIn(ExperimentalTextApi::class)
private fun DrawScope.drawDriverTelemetryTag(
    center: Offset,
    driverName: String,
    plate: String,
    speedKmh: Int,
    textMeasurer: TextMeasurer
) {
    val tagText = "$driverName • $speedKmh km/h"
    val textLayout = textMeasurer.measure(
        text = AnnotatedString(tagText),
        style = TextStyle(
            color = BakalaAmber,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    )
    val textWidth = textLayout.size.width.toFloat()
    val textHeight = textLayout.size.height.toFloat()

    val bgRect = androidx.compose.ui.geometry.Rect(
        left = center.x - (textWidth / 2f) - 8f,
        top = center.y - 2f,
        right = center.x + (textWidth / 2f) + 8f,
        bottom = center.y + textHeight + 4f
    )

    drawRoundRect(
        color = BakalaObsidian.copy(alpha = 0.88f),
        topLeft = Offset(bgRect.left, bgRect.top),
        size = androidx.compose.ui.geometry.Size(bgRect.width, bgRect.height),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = BakalaAmber.copy(alpha = 0.6f),
        topLeft = Offset(bgRect.left, bgRect.top),
        size = androidx.compose.ui.geometry.Size(bgRect.width, bgRect.height),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
        style = Stroke(width = 1.2f)
    )
    drawText(
        textLayoutResult = textLayout,
        topLeft = Offset(center.x - (textWidth / 2f), center.y + 1f)
    )
}

private fun DrawScope.drawLuandaCoastline(width: Float, height: Float, layerMode: MapLayerMode) {
    val waterColor = when (layerMode) {
        MapLayerMode.DARK_NAV -> MapWaterColor
        MapLayerMode.LIVE_TRAFFIC -> Color(0xFF070E1A)
        MapLayerMode.HYBRID -> Color(0xFF0A1828)
    }

    // Ocean background patch on upper-left (Luanda Bay & Atlantic Ocean)
    val oceanPath = Path().apply {
        moveTo(0f, 0f)
        lineTo(width * 0.65f, 0f)
        cubicTo(
            width * 0.55f, height * 0.12f,
            width * 0.48f, height * 0.25f,
            width * 0.42f, height * 0.35f
        )
        cubicTo(
            width * 0.32f, height * 0.48f,
            width * 0.22f, height * 0.65f,
            width * 0.15f, height
        )
        lineTo(0f, height)
        close()
    }
    drawPath(oceanPath, color = waterColor)

    // Coastline glowing shoreline
    drawPath(
        oceanPath,
        color = if (layerMode == MapLayerMode.LIVE_TRAFFIC) Color(0xFF1E293B) else Color(0xFF1E3A5F),
        style = Stroke(width = 4f)
    )

    // Ilha de Luanda sandbar strip
    val ilhaPath = Path().apply {
        moveTo(width * 0.46f, height * 0.26f)
        lineTo(width * 0.58f, height * 0.10f)
        lineTo(width * 0.61f, height * 0.12f)
        lineTo(width * 0.48f, height * 0.29f)
        close()
    }
    drawPath(ilhaPath, color = if (layerMode == MapLayerMode.HYBRID) Color(0xFF263A29) else Color(0xFF1C2D42))
}

private fun DrawScope.drawLuandaRoadNetwork(width: Float, height: Float, layerMode: MapLayerMode) {
    val roadStrokeMajor = Stroke(width = 6.5f, cap = StrokeCap.Round)
    val roadStrokeMinor = Stroke(width = 3f, cap = StrokeCap.Round)

    val majorColor = when (layerMode) {
        MapLayerMode.LIVE_TRAFFIC -> BakalaEmerald // Green for free-flow traffic
        MapLayerMode.HYBRID -> Color(0xFF334155)
        else -> MapRoadMajorColor
    }

    // 1. Marginal & Av. 4 de Fevereiro
    drawLine(
        color = majorColor,
        start = Offset(width * 0.40f, height * 0.30f),
        end = Offset(width * 0.55f, height * 0.20f),
        strokeWidth = 7f,
        cap = StrokeCap.Round
    )

    // 2. Av. Deolinda Rodrigues (Radial East) - High traffic corridor
    drawLine(
        color = if (layerMode == MapLayerMode.LIVE_TRAFFIC) BakalaAmber else majorColor,
        start = Offset(width * 0.45f, height * 0.35f),
        end = Offset(width * 0.95f, height * 0.50f),
        strokeWidth = 8f,
        cap = StrokeCap.Round
    )

    // 3. Av. 21 de Janeiro (South to Talatona / Morro Bento) - Moderate traffic
    val av21Path = Path().apply {
        moveTo(width * 0.46f, height * 0.38f)
        quadraticTo(
            width * 0.42f, height * 0.52f,
            width * 0.35f, height * 0.72f
        )
    }
    drawPath(
        av21Path,
        color = if (layerMode == MapLayerMode.LIVE_TRAFFIC) BakalaAmber else majorColor,
        style = roadStrokeMajor
    )

    // 4. Via Expressa Luanda Sul (Kilamba / Viana / Aeroporto) - Fast free-flowing
    val viaExpressa = Path().apply {
        moveTo(width * 0.18f, height * 0.92f)
        lineTo(width * 0.38f, height * 0.82f)
        lineTo(width * 0.85f, height * 0.76f)
    }
    drawPath(
        viaExpressa,
        color = if (layerMode == MapLayerMode.LIVE_TRAFFIC) BakalaEmerald else majorColor,
        style = roadStrokeMajor
    )

    // 5. Corredor do Porto de Luanda (Congested segment in traffic mode)
    drawLine(
        color = if (layerMode == MapLayerMode.LIVE_TRAFFIC) BakalaCrimson else MapRoadMinorColor,
        start = Offset(width * 0.50f, height * 0.24f),
        end = Offset(width * 0.58f, height * 0.18f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )

    // Secondary connecting grid lines
    val minorRoads = listOf(
        Pair(Offset(width * 0.32f, height * 0.45f), Offset(width * 0.55f, height * 0.42f)),
        Pair(Offset(width * 0.28f, height * 0.58f), Offset(width * 0.65f, height * 0.55f)),
        Pair(Offset(width * 0.30f, height * 0.68f), Offset(width * 0.50f, height * 0.72f)),
        Pair(Offset(width * 0.50f, height * 0.35f), Offset(width * 0.52f, height * 0.65f)),
        Pair(Offset(width * 0.62f, height * 0.45f), Offset(width * 0.70f, height * 0.80f)),
        Pair(Offset(width * 0.35f, height * 0.72f), Offset(width * 0.26f, height * 0.88f))
    )

    minorRoads.forEach { (start, end) ->
        drawLine(
            color = if (layerMode == MapLayerMode.LIVE_TRAFFIC) Color(0xFF334155) else MapRoadMinorColor,
            start = start,
            end = end,
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }
}

@OptIn(ExperimentalTextApi::class)
private fun DrawScope.drawDistrictLabels(
    width: Float,
    height: Float,
    textMeasurer: TextMeasurer,
    layerMode: MapLayerMode
) {
    val districts = listOf(
        Triple("MAIANGA", Offset(width * 0.46f, height * 0.39f), Color(0xFFE2E8F0)),
        Triple("TALATONA", Offset(width * 0.34f, height * 0.69f), Color(0xFFFBBF24)),
        Triple("INGOMBOTA", Offset(width * 0.48f, height * 0.27f), Color(0xFFCBD5E1)),
        Triple("KILAMBA", Offset(width * 0.24f, height * 0.87f), Color(0xFF94A3B8)),
        Triple("MORRO BENTO", Offset(width * 0.39f, height * 0.57f), Color(0xFF94A3B8)),
        Triple("NOVO AEROPORTO", Offset(width * 0.76f, height * 0.74f), Color(0xFF60A5FA))
    )

    districts.forEach { (name, pos, color) ->
        val textLayout = textMeasurer.measure(
            text = AnnotatedString(name),
            style = TextStyle(
                color = color.copy(alpha = if (layerMode == MapLayerMode.DARK_NAV) 0.75f else 0.9f),
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        drawText(
            textLayoutResult = textLayout,
            topLeft = Offset(pos.x - (textLayout.size.width / 2f), pos.y + 12f)
        )
    }
}

private fun DrawScope.drawVehicleMarker(
    cx: Float,
    cy: Float,
    angle: Float,
    tint: Color,
    size: Float = 14f
) {
    rotate(degrees = angle, pivot = Offset(cx, cy)) {
        // Car chassis rounded rect
        val carPath = Path().apply {
            moveTo(cx - size * 0.5f, cy - size * 0.8f)
            lineTo(cx + size * 0.5f, cy - size * 0.8f)
            lineTo(cx + size * 0.6f, cy + size * 0.8f)
            lineTo(cx - size * 0.6f, cy + size * 0.8f)
            close()
        }
        drawPath(carPath, color = tint)

        // Windshield
        drawLine(
            color = BakalaObsidian,
            start = Offset(cx - size * 0.35f, cy - size * 0.2f),
            end = Offset(cx + size * 0.35f, cy - size * 0.2f),
            strokeWidth = size * 0.25f,
            cap = StrokeCap.Round
        )

        // Headlights
        drawCircle(
            color = Color(0xFFFFE082),
            radius = size * 0.12f,
            center = Offset(cx - size * 0.35f, cy - size * 0.75f)
        )
        drawCircle(
            color = Color(0xFFFFE082),
            radius = size * 0.12f,
            center = Offset(cx + size * 0.35f, cy - size * 0.75f)
        )
    }
}

private fun DrawScope.drawRadarScanner(
    cx: Float,
    cy: Float,
    angle: Float,
    radius: Float
) {
    // Concentric scanner rings
    drawCircle(
        color = BakalaAmber.copy(alpha = 0.15f),
        radius = radius * 0.4f,
        center = Offset(cx, cy),
        style = Stroke(width = 2f)
    )
    drawCircle(
        color = BakalaAmber.copy(alpha = 0.12f),
        radius = radius * 0.75f,
        center = Offset(cx, cy),
        style = Stroke(width = 2f)
    )
    drawCircle(
        color = BakalaAmber.copy(alpha = 0.08f),
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = 2f)
    )

    // Rotating sweep arc
    rotate(degrees = angle, pivot = Offset(cx, cy)) {
        drawArc(
            brush = Brush.sweepGradient(
                listOf(
                    Color.Transparent,
                    BakalaAmber.copy(alpha = 0.0f),
                    BakalaAmber.copy(alpha = 0.35f)
                ),
                center = Offset(cx, cy)
            ),
            startAngle = 0f,
            sweepAngle = 70f,
            useCenter = true,
            topLeft = Offset(cx - radius, cy - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
        )
    }
}

private fun DrawScope.drawAdminFleetNodes(
    width: Float,
    height: Float,
    pulseScale: Float,
    pulseAlpha: Float
) {
    // 🟢 Available drivers (Green clusters across Luanda)
    val availablePoints = listOf(
        Offset(width * 0.45f, height * 0.38f),
        Offset(width * 0.48f, height * 0.32f),
        Offset(width * 0.36f, height * 0.68f),
        Offset(width * 0.38f, height * 0.62f),
        Offset(width * 0.28f, height * 0.85f),
        Offset(width * 0.42f, height * 0.52f),
        Offset(width * 0.52f, height * 0.44f),
        Offset(width * 0.60f, height * 0.48f)
    )

    availablePoints.forEach { pt ->
        drawCircle(
            color = BakalaEmerald.copy(alpha = pulseAlpha * 0.6f),
            radius = 16f * pulseScale,
            center = pt
        )
        drawCircle(color = BakalaEmerald, radius = 6f, center = pt)
    }

    // 🔵 Trips in progress (Blue)
    val inTripPoints = listOf(
        Offset(width * 0.42f, height * 0.48f),
        Offset(width * 0.32f, height * 0.74f),
        Offset(width * 0.55f, height * 0.38f)
    )
    inTripPoints.forEach { pt ->
        drawCircle(color = BakalaBlue, radius = 7f, center = pt)
        drawCircle(color = Color.White, radius = 2.5f, center = pt)
    }

    // 🟠 High demand requests (Orange)
    val requestPoints = listOf(
        Offset(width * 0.49f, height * 0.26f), // Marginal / Port
        Offset(width * 0.33f, height * 0.71f)  // Talatona Mall
    )
    requestPoints.forEach { pt ->
        drawCircle(
            color = BakalaAmber.copy(alpha = pulseAlpha),
            radius = 22f * pulseScale,
            center = pt
        )
        drawCircle(color = BakalaAmber, radius = 8f, center = pt)
    }
}
