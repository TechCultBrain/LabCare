package com.example.labcare.feature.myhealth.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.labcare.R
import com.example.labcare.data.catalog.HealthReading
import com.example.labcare.ui.components.LabCareHeader
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class HealthType(val label: String, val unit: String, val tint: Color) {
    BP("Blood pressure", "mmHg", Color(0xFFCCF5DC)),
    GLUCOSE("Glucose level", "mg/dL", Color(0xFFF9D9EE)),
    TEMPERATURE("Temperature", "°F", Color(0xFFF9E6D4)),
    WATER("Water intake", "ml", Color(0xFFC5EEFF))
}
private enum class HealthRange(val label: String, val days: Int) {
    TODAY("Today", 1), WEEK("This week", 7), MONTH("Month", 30), CUSTOM("Custom", 0)
}

@Composable
fun MyHealthScreen(viewModel: MyHealthViewModel = koinViewModel()) {
    val readings by viewModel.readings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var range by remember { mutableStateOf(HealthRange.WEEK) }
    var selectedType by remember { mutableStateOf(HealthType.BP) }
    var selectedDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var customStart by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showEntry by remember { mutableStateOf(false) }
    val day = Calendar.getInstance().apply { timeInMillis = selectedDate; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
    val start = if (range == HealthRange.CUSTOM) customStart else day - (range.days - 1) * 86_400_000L
    val end = day + 86_400_000L
    val visible = readings.filter { it.recordedAtEpochMillis in start until end }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Scaffold(
        floatingActionButton = { FloatingActionButton(onClick = { showEntry = true }, containerColor = MaterialTheme.colorScheme.primary) { Icon(Icons.Default.Add, contentDescription = "Add health reading", tint = MaterialTheme.colorScheme.onPrimary) } }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
            LabCareHeader(title = "My Health", subtitle = "Your daily health, at a glance", leadingIcon = painterResource(R.drawable.pulse_oximeter_svgrepo_com), leadingIconDescription = "LabCare")
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Health overview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        val c = Calendar.getInstance().apply { timeInMillis = selectedDate }
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                selectedDate = Calendar.getInstance()
                                    .apply { set(y, m, d, 12, 0) }.timeInMillis
                            },
                            c.get(Calendar.YEAR),
                            c.get(Calendar.MONTH),
                            c.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }) {
                        Text(dateFormat.format(Date(selectedDate))); Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = "Choose report date",
                        modifier = Modifier.padding(start = 6.dp)
                    )
                    }
                }
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HealthRange.entries.forEach { option ->
                        FilterChip(selected = range == option, onClick = {
                            range = option
                            if (option == HealthRange.CUSTOM) {
                                val c = Calendar.getInstance()
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        customStart = Calendar.getInstance()
                                            .apply { set(y, m, d, 0, 0) }.timeInMillis
                                    },
                                    c.get(Calendar.YEAR),
                                    c.get(Calendar.MONTH),
                                    c.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                        }, label = { Text(option.label) })
                    }
                }
                Spacer(Modifier.height(16.dp))
                ElevatedCard(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            "${selectedType.label} trend",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${dateFormat.format(Date(start))} – ${dateFormat.format(Date(day))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(16.dp))
                        val points = visible.filter { it.type == selectedType.name }
                            .sortedBy { it.recordedAtEpochMillis }
                        if (points.isEmpty()) Box(
                            Modifier.fillMaxWidth().height(170.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No readings for this period",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        else HealthChart(points, Modifier.fillMaxWidth().height(170.dp))
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    "Parameters",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))
                HealthType.entries.forEach { type ->
                    val latest = visible.filter { it.type == type.name }
                        .maxByOrNull { it.recordedAtEpochMillis }
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 10.dp)
                            .background(type.tint, RoundedCornerShape(20.dp))
                            .clickable { selectedType = type }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(48.dp).background(Color.White, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                type.label.take(1),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF075E85)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                type.label,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF17212B)
                            ); Text(
                            if (latest == null) "No input found" else "Latest reading",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF46515A)
                        )
                        }
                        if (latest != null) Text(
                            if (type == HealthType.BP) "${latest.value.toInt()}/${latest.secondaryValue?.toInt() ?: 0} ${type.unit}" else "${latest.value} ${type.unit}",
                            color = Color(0xFF17212B),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(Modifier.height(72.dp))
            }

    }
    if (showEntry) HealthEntryDialog(onDismiss = { showEntry = false }, onSave = { type, value, second, date -> viewModel.save(type.name, value, second, date); selectedType = type; showEntry = false })
}

@Composable
private fun HealthChart(points: List<HealthReading>, modifier: Modifier = Modifier) {
    val lineColor = Color(0xFF00B7AD)
    Canvas(modifier) {
        val values = points.map { it.value.toFloat() }
        val min = values.minOrNull() ?: 0f
        val max = values.maxOrNull() ?: min
        val span = (max - min).coerceAtLeast(1f)
        val coords = values.mapIndexed { index, value -> Offset(if (values.size == 1) size.width / 2 else index * size.width / (values.size - 1), size.height - 16.dp.toPx() - ((value - min) / span) * (size.height - 32.dp.toPx())) }
        coords.zipWithNext().forEach { (a, b) -> drawLine(lineColor, a, b, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round) }
        coords.forEach { drawCircle(lineColor, radius = 5.dp.toPx(), center = it) }
    }
}

@Composable
private fun HealthEntryDialog(onDismiss: () -> Unit, onSave: (HealthType, Double, Double?, Long) -> Unit) {
    val context = LocalContext.current
    var type by remember { mutableStateOf(HealthType.BP) }
    var value by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var date by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val valid = value.toDoubleOrNull()?.let { it > 0 && (type != HealthType.BP || (second.toDoubleOrNull() ?: 0.0) > 0) } == true
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Add health reading") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) { HealthType.entries.forEach { item -> FilterChip(selected = type == item, onClick = { type = item; value = ""; second = "" }, label = { Text(item.label) }) } }
            OutlinedTextField(value = value, onValueChange = { value = it }, label = { Text(if (type == HealthType.BP) "Systolic (mmHg)" else "${type.label} (${type.unit})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            if (type == HealthType.BP) OutlinedTextField(value = second, onValueChange = { second = it }, label = { Text("Diastolic (mmHg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            TextButton(onClick = { val c = Calendar.getInstance().apply { timeInMillis = date }; DatePickerDialog(context, { _, y, m, d -> date = Calendar.getInstance().apply { set(y, m, d, 12, 0) }.timeInMillis }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show() }) { Icon(Icons.Default.CalendarMonth, contentDescription = null); Text(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(date))) }
        }
    }, confirmButton = { TextButton(enabled = valid, onClick = { onSave(type, value.toDouble(), second.toDoubleOrNull(), date) }) { Text("Save") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
