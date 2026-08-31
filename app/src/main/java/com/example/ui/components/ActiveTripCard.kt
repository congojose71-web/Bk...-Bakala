package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.ActiveRide
import com.example.model.DriverProfile
import com.example.model.RideCategory
import com.example.model.RideStatus
import com.example.ui.theme.*

/**
 * Componente Reutilizável de Cartão para Viagem Ativa (BAKALA Active Trip Card).
 *
 * Apresenta:
 * - Status em tempo real da viagem com badge animado
 * - Detalhes completos do motorista (Nome, Avaliação, Foto e Contactos)
 * - Dados da Viatura (Marca/Modelo, Matrícula de Luanda, Cor e PIN de Segurança)
 * - Trajeto com Origem e Destino
 * - Telemetria de rota (Distância, Tempo estimado, Progresso e Tarifa em Kwanzas)
 * - Ações rápidas (Ligar, Mensagem, Partilhar e Botão Seguro de Cancelamento com Diálogo)
 */
@Composable
fun BakalaActiveTripCard(
    modifier: Modifier = Modifier,
    activeRide: ActiveRide? = null,
    driverName: String = activeRide?.driver?.name ?: "Carlos Manuel",
    driverRating: Double = activeRide?.driver?.rating ?: 4.9,
    driverTrips: Int = activeRide?.driver?.completedTrips ?: 428,
    driverPhone: String = activeRide?.driver?.phone ?: "+244 924 112 334",
    driverPhotoRes: Int = activeRide?.driver?.photoDrawable ?: R.drawable.avatar_carlos_1788170404621,
    vehicleModel: String = activeRide?.driver?.vehicleModel ?: activeRide?.driver?.vehicle ?: "Toyota Corolla",
    vehiclePlate: String = activeRide?.driver?.plate ?: "LD-24-88-HA",
    vehicleColor: String = activeRide?.driver?.vehicleColor ?: "Prata",
    securityPin: String = activeRide?.securityPin ?: "7394",
    originName: String = activeRide?.origin?.name ?: "Aeroporto 4 de Fevereiro",
    destinationName: String = activeRide?.destination?.name ?: "Talatona Shopping",
    categoryTitle: String = activeRide?.category?.title ?: "BAKALA Go",
    priceKz: Long = activeRide?.priceKz ?: 2500L,
    timeRemainingMin: Int = activeRide?.timeRemainingMin ?: 8,
    distanceRemainingKm: Double = activeRide?.distanceRemainingKm ?: 4.2,
    progress: Float = activeRide?.progress ?: 0.45f,
    rideStatus: RideStatus = activeRide?.status ?: RideStatus.IN_PROGRESS,
    onCancelTrip: () -> Unit = {},
    onCallDriver: (() -> Unit)? = null,
    onMessageDriver: (() -> Unit)? = null,
    onShareTrip: (() -> Unit)? = null,
    onSosClick: (() -> Unit)? = null,
    compact: Boolean = false
) {
    var showCancelDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_trip_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BakalaSurfaceDark),
        border = BorderStroke(1.dp, BakalaCardBorderDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compact) 14.dp else 18.dp)
        ) {
            // Header: Status Badge & ETA / Category
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                when (rideStatus) {
                                    RideStatus.DRIVER_ASSIGNED, RideStatus.DRIVER_ARRIVED -> BakalaAmber
                                    RideStatus.IN_PROGRESS -> BakalaEmerald
                                    RideStatus.COMPLETED -> BakalaTechBlue
                                    else -> BakalaAmber
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (rideStatus) {
                            RideStatus.DRIVER_ASSIGNED -> "Motorista a caminho"
                            RideStatus.DRIVER_ARRIVED -> "Motorista no local"
                            RideStatus.IN_PROGRESS -> "Viagem em andamento"
                            RideStatus.COMPLETED -> "Viagem concluída"
                            else -> "Viagem ativa"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = when (rideStatus) {
                            RideStatus.IN_PROGRESS -> BakalaEmerald
                            else -> BakalaAmber
                        }
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BakalaTechBlue.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, BakalaTechBlue.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = categoryTitle,
                        color = BakalaTechBlueLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Driver & Vehicle Profile Highlight Section
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("driver_info_row"),
                shape = RoundedCornerShape(16.dp),
                color = BakalaCardDark,
                border = BorderStroke(1.dp, BakalaCardBorderDark)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Driver Avatar
                    Box(modifier = Modifier.size(54.dp)) {
                        Image(
                            painter = painterResource(id = driverPhotoRes),
                            contentDescription = driverName,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .border(2.dp, BakalaAmber, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Driver info & Vehicle
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = driverName,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = BakalaAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "$driverRating",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• $driverTrips viagens",
                                color = BakalaTextMutedDark,
                                fontSize = 11.sp
                            )
                        }

                        // Vehicle Line
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.testTag("vehicle_info_badge")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                tint = BakalaAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$vehicleModel ($vehicleColor)",
                                color = BakalaAmber,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Plate & PIN Box
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Matrícula badge
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF1E2633),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Text(
                                text = vehiclePlate,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                letterSpacing = 0.5.sp
                            )
                        }

                        // PIN Badge
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BakalaAmber.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, BakalaAmber.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PIN ",
                                    color = BakalaTextMutedDark,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = securityPin,
                                    color = BakalaAmber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }

            if (!compact) {
                Spacer(modifier = Modifier.height(12.dp))

                // Route Origin & Destination
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = BakalaCardDark.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, BakalaCardBorderDark.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(BakalaEmerald)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = originName,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .padding(start = 3.dp, top = 2.dp, bottom = 2.dp)
                                .height(10.dp)
                                .width(2.dp)
                                .background(BakalaCardBorderDark)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(BakalaAmber)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = destinationName,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar & Telemetry Metrics
                Column(modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = BakalaAmber,
                        trackColor = BakalaCardBorderDark
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = BakalaAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$timeRemainingMin min",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "($distanceRemainingKm km)",
                                color = BakalaTextMutedDark,
                                fontSize = 11.sp
                            )
                        }

                        Text(
                            text = "%,d Kz".format(priceKz).replace(",", "."),
                            color = BakalaEmerald,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Row: Contact Shortcuts + Prominent Cancel Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onCallDriver != null) {
                    IconButton(
                        onClick = onCallDriver,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BakalaCardDark)
                            .border(1.dp, BakalaCardBorderDark, RoundedCornerShape(12.dp))
                            .testTag("call_driver_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Ligar ao motorista",
                            tint = BakalaEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (onMessageDriver != null) {
                    IconButton(
                        onClick = onMessageDriver,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BakalaCardDark)
                            .border(1.dp, BakalaCardBorderDark, RoundedCornerShape(12.dp))
                            .testTag("message_driver_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "Mensagem ao motorista",
                            tint = BakalaTechBlueLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (onShareTrip != null) {
                    IconButton(
                        onClick = onShareTrip,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BakalaCardDark)
                            .border(1.dp, BakalaCardBorderDark, RoundedCornerShape(12.dp))
                            .testTag("share_trip_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Partilhar viagem",
                            tint = BakalaAmber,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Prominent Cancellation Button
                Button(
                    onClick = { showCancelDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("cancel_active_trip_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BakalaCrimson.copy(alpha = 0.16f),
                        contentColor = BakalaCrimson
                    ),
                    border = BorderStroke(1.dp, BakalaCrimson.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = BakalaCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cancelar Viagem",
                            color = BakalaCrimson,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Modal Confirmation Dialog for Trip Cancellation
    if (showCancelDialog) {
        Dialog(onDismissRequest = { showCancelDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("cancel_trip_dialog"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = BakalaSurfaceDark),
                border = BorderStroke(1.dp, BakalaCardBorderDark)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(BakalaCrimson.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = BakalaCrimson,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Cancelar esta viagem?",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "O motorista $driverName ($vehicleModel - $vehiclePlate) já está alocado para o seu trajeto.",
                        color = BakalaTextMutedDark,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Cancellation Action Buttons
                    Button(
                        onClick = {
                            showCancelDialog = false
                            onCancelTrip()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("confirm_cancel_trip_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BakalaCrimson)
                    ) {
                        Text(
                            text = "Sim, Cancelar Viagem",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { showCancelDialog = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("dismiss_cancel_trip_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, BakalaCardBorderDark)
                    ) {
                        Text(
                            text = "Manter Viagem",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
