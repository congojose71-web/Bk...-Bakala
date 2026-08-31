package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppMode
import com.example.ui.theme.*

/**
 * Global Loading Overlay component providing a smooth, branded loading animation
 * during navigation transitions between Passenger, Driver, and Admin screens in BAKALA.
 */
@Composable
fun BakalaGlobalLoadingOverlay(
    visible: Boolean,
    message: String = "A alternar ecossistema BAKALA...",
    targetMode: AppMode? = null,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.95f, animationSpec = tween(220)),
        exit = fadeOut(animationSpec = tween(250)) + scaleOut(targetScale = 1.05f, animationSpec = tween(250)),
        modifier = modifier.testTag("global_loading_overlay")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BakalaObsidian.copy(alpha = 0.88f)),
            contentAlignment = Alignment.Center
        ) {
            // Background subtle radial glow
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                BakalaTechBlue.copy(alpha = 0.25f),
                                BakalaCyan.copy(alpha = 0.10f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Animated Center Card
            Surface(
                modifier = Modifier
                    .padding(32.dp)
                    .widthIn(max = 340.dp)
                    .testTag("loading_card"),
                shape = RoundedCornerShape(24.dp),
                color = BakalaSurfaceDark.copy(alpha = 0.96f),
                tonalElevation = 12.dp,
                border = BorderStroke(1.dp, BakalaTechBlue.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Pulsing Branded Animation Beacon
                    BrandedPulseBeacon(targetMode = targetMode)

                    Spacer(modifier = Modifier.height(20.dp))

                    // Brand Title with Angola Mobility Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "BAKALA",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 2.sp
                            ),
                            color = Color.White
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BakalaTechBlue.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, BakalaTechBlue.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "LUANDA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    letterSpacing = 1.sp
                                ),
                                color = BakalaTechBlueLight,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Transition Status Message
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp
                        ),
                        color = BakalaTextMutedDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Sleek Indeterminate Linear Progress Bar
                    IndeterminateTechProgressBar()

                    Spacer(modifier = Modifier.height(12.dp))

                    // Telemetry Subtext
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = null,
                            tint = BakalaEmerald,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Sincronização em tempo real (Luanda)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp
                            ),
                            color = BakalaEmerald
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable Embedded Loading State Component for use inside cards, lists, tabs, or modal sheets.
 */
@Composable
fun BakalaLoadingStateView(
    message: String = "A carregar dados...",
    subtext: String? = "Conexão aos servidores BAKALA em Luanda",
    modifier: Modifier = Modifier,
    size: Dp = 60.dp
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp)
            .testTag("bakala_embedded_loading_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BakalaPulseLoader(size = size)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            textAlign = TextAlign.Center
        )

        if (subtext != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtext,
                style = MaterialTheme.typography.bodySmall,
                color = BakalaTextMutedDark,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Compact pulsating circular loader with BAKALA branding colors.
 */
@Composable
fun BakalaPulseLoader(
    modifier: Modifier = Modifier,
    size: Dp = 50.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "PulseLoaderTransition")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "LoaderRotation"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LoaderPulse"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(pulse),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(rotation)
                .border(
                    width = 2.5.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            BakalaAmber,
                            BakalaTechBlue,
                            BakalaCyan,
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Surface(
            modifier = Modifier.size(size * 0.65f),
            shape = CircleShape,
            color = BakalaCardDark
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = "Carregando",
                    tint = BakalaAmber,
                    modifier = Modifier.size(size * 0.38f)
                )
            }
        }
    }
}

/**
 * Animated Pulse Beacon featuring rotating tech rings and the active target screen icon.
 */
@Composable
private fun BrandedPulseBeacon(
    targetMode: AppMode?,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "BeaconTransition")

    // Rotation animation for outer dashed/gradient ring
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RingAngle"
    )

    // Pulse scale animation
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    // Target mode styling
    val (icon, iconTint, accentGlow) = when (targetMode) {
        AppMode.PASSENGER -> Triple(Icons.Default.DirectionsCar, BakalaAmber, BakalaAmber.copy(alpha = 0.3f))
        AppMode.DRIVER -> Triple(Icons.Default.LocalTaxi, BakalaTechBlueLight, BakalaTechBlue.copy(alpha = 0.3f))
        AppMode.ADMIN -> Triple(Icons.Default.Dashboard, BakalaCyan, BakalaCyan.copy(alpha = 0.3f))
        null -> Triple(Icons.Default.DirectionsCar, BakalaAmber, BakalaTechBlue.copy(alpha = 0.3f))
    }

    Box(
        modifier = modifier
            .size(90.dp)
            .scale(pulseScale),
        contentAlignment = Alignment.Center
    ) {
        // Outer rotating gradient ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(angle)
                .border(
                    width = 2.5.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            BakalaTechBlue,
                            BakalaCyan,
                            BakalaAmber,
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Middle soft glow halo
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(accentGlow)
        )

        // Inner solid badge with icon
        Surface(
            modifier = Modifier.size(54.dp),
            shape = CircleShape,
            color = BakalaCardDark,
            tonalElevation = 6.dp,
            border = BorderStroke(1.5.dp, BakalaCardBorderDark)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Carregando",
                    tint = iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

/**
 * Sleek, modern glowing progress bar for tech transitions.
 */
@Composable
private fun IndeterminateTechProgressBar(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "ProgressBarTransition")

    val progressOffset by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ProgressOffset"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(BakalaCardBorderDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.45f)
                .align(Alignment.CenterStart)
                .offset(x = (progressOffset * 220).dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            BakalaTechBlue,
                            BakalaCyan,
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

