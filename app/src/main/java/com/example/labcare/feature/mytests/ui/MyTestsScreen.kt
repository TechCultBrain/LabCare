package com.example.labcare.feature.mytests.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.labcare.data.catalog.BookedItem
import com.example.labcare.ui.theme.spacing
import org.koin.androidx.compose.koinViewModel
import java.text.DateFormat
import java.util.Date

@Composable
fun MyTestsScreen(
    onOpenBooking: (String, String, String) -> Unit = { _, _, _ -> },
    viewModel: MyTestsViewModel = koinViewModel()
) {
    val padding= MaterialTheme.spacing
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    var selectedStage by remember { mutableStateOf(BookingStage.ALL) }
    val visibleBookings =
        bookings.filter { selectedStage == BookingStage.ALL || it.stage() == selectedStage }
    Column(
        modifier = Modifier
            .fillMaxSize().padding(horizontal = 16.dp)
    ) {
        com.example.labcare.ui.components.LabCareHeader(
            title = "My Tests",
            subtitle = "View your tests and packages",
            leadingIcon = painterResource(com.example.labcare.R.drawable.lab_medical_test_svgrepo_com),
            leadingIconDescription = "My Tests"
        )
        LazyRow(
            contentPadding = PaddingValues(padding.large),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(BookingStage.entries) { stage ->
                FilterChip(
                    selected = selectedStage == stage,
                    onClick = { selectedStage = stage },
                    label = { Text(stage.label) }
                )
            }
        }
        if (bookings.isEmpty()) {
            Text(
                "No bookings yet. Add a test or package to your cart to get started.",
                modifier = Modifier.padding(top = 32.dp)
            )
        } else if (visibleBookings.isEmpty()) {
            Text("No bookings in this stage.", modifier = Modifier.padding(top = 32.dp))
        } else {
            LazyColumn(
                modifier = Modifier.padding(top = 12.dp,bottom=12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    visibleBookings,
                    key = { "${it.order.orderId}:${it.item.itemType}:${it.item.itemId}" }) { booking ->
                    Card(
                        onClick = {
                            onOpenBooking(
                                booking.order.orderId,
                                booking.item.itemType,
                                booking.item.itemId
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (booking.item.itemType == "PACKAGE") Icons.Outlined.Inventory2 else Icons.Outlined.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    booking.item.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "${if (booking.item.itemType == "PACKAGE") "Package" else "Test"} · Booked ${
                                        date(
                                            booking.order.createdAtEpochMillis
                                        )
                                    }",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    booking.stage().label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

private enum class BookingStage(val label: String) {
    ALL("All"),
    BOOKED("Booked"),
    SAMPLE_COLLECTED("Sample collected"),
    REPORT_READY("Report ready")
}

private fun BookedItem.stage(): BookingStage = when {
    item.reportReadyAtEpochMillis != null || item.status == "REPORT_READY" -> BookingStage.REPORT_READY
    item.sampleCollectedAtEpochMillis != null || item.status == "SAMPLE_COLLECTED" -> BookingStage.SAMPLE_COLLECTED
    else -> BookingStage.BOOKED
}

@Composable
fun BookingDetailsScreen(
    orderId: String,
    itemType: String,
    itemId: String,
    onBack: () -> Unit,
    viewModel: MyTestsViewModel = koinViewModel()
) {
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val booking = bookings.firstOrNull {
        it.order.orderId == orderId && it.item.itemType == itemType && it.item.itemId == itemId
    }
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        com.example.labcare.ui.components.LabCareHeader(
            title = "Booking details",
            onBack = onBack
        )
        if (booking == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Booking unavailable.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            booking.item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                booking.item.itemType,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "Order ${booking.order.orderId.take(8).uppercase()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Timeline",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            TimelineStep("Booked", booking.order.createdAtEpochMillis)
                            val sampleCollectedTime = booking.item.sampleCollectedAtEpochMillis
                                ?: if (booking.item.status == "SAMPLE_COLLECTED" || booking.item.status == "REPORT_READY" || booking.item.status == "DELIVERED") booking.order.createdAtEpochMillis else null
                            TimelineStep("Sample collected", sampleCollectedTime)

                            val reportReadyTime = booking.item.reportReadyAtEpochMillis
                                ?: if (booking.item.status == "REPORT_READY" || booking.item.status == "DELIVERED") booking.order.createdAtEpochMillis else null
                            TimelineStep("Report ready", reportReadyTime)
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Booking Info",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Booked on",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    date(booking.order.createdAtEpochMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            booking.item.expectedReportAtEpochMillis?.let { expected ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Expected report",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        date(expected),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    val reportUri = booking.item.reportUri?.takeIf(String::isNotBlank)
                    if (booking.item.reportReadyAtEpochMillis != null && reportUri != null) {
                        Button(
                            onClick = {
                                try {
                                    val uri = Uri.parse(reportUri)
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            uri
                                        ).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    )
                                } catch (_: ActivityNotFoundException) {
                                    Toast.makeText(
                                        context,
                                        "No app can open this report.",
                                        Toast.LENGTH_SHORT
                                    )
                                        .show()
                                } catch (_: SecurityException) {
                                    Toast.makeText(
                                        context,
                                        "Report access is unavailable.",
                                        Toast.LENGTH_SHORT
                                    )
                                        .show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Open report")
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                    alpha = 0.5f
                                )
                            )
                        ) {
                            Text(
                                "Report will be available here when it is ready.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineStep(label: String, completedAt: Long?) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (completedAt == null) "○" else "●", color = MaterialTheme.colorScheme.primary)
        Column {
            Text(label, fontWeight = FontWeight.SemiBold)
            Text(
                if (completedAt == null) "Pending" else date(completedAt),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun date(epochMillis: Long): String = DateFormat.getDateTimeInstance(
    DateFormat.MEDIUM,
    DateFormat.SHORT
).format(Date(epochMillis))
