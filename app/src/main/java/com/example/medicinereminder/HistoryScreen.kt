
package com.example.medicinereminder

import androidx.compose.foundation.background

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    medicines: List<MedicineEntity>,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val database = remember {
        MedicineDatabase.getDatabase(context)
    }
    val doseDao = remember {
        database.dailyDoseDao()
    }

    val dateFormatter = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    val displayFormatter = remember {
        SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.US)
    }

    val shortDateFormatter = remember {
        SimpleDateFormat("EEE, dd MMM", Locale.US)
    }

    val todayKey = remember {
        dateFormatter.format(Date())
    }

    var selectedDate by remember {
        mutableStateOf(todayKey)
    }

    val takenIds by doseDao
        .getTakenMedicineIds(selectedDate)
        .collectAsState(initial = emptyList())

    val dates = remember {
        (0..30).map { daysAgo ->
            Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }.time.let { dateFormatter.format(it) }
        }
    }

    val takenMedicines = medicines.filter {
        it.id in takenIds
    }

    val backgroundColor = Color(0xFFF5F3ED)
    val teal = Color(0xFF155E68)
    val darkText = Color(0xFF173B3D)
    val secondaryText = Color(0xFF687477)
    val paleTeal = Color(0xFFDCEDEE)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            TextButton(onClick = onBack) {
                Text(
                    text = "← Back",
                    color = teal
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Medicine History",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Check your daily medicine records.",
                style = MaterialTheme.typography.bodyLarge,
                color = secondaryText
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Select a date",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(dates) { date ->
                    val isSelected = date == selectedDate

                    val parsedDate = remember(date) {
                        try {
                            dateFormatter.parse(date)
                        } catch (_: Exception) {
                            null
                        }
                    }

                    Card(
                        onClick = { selectedDate = date },
                        modifier = Modifier.width(100.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) teal else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (isSelected) 3.dp else 0.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (date == todayKey) {
                                    "Today"
                                } else {
                                    parsedDate?.let {
                                        SimpleDateFormat(
                                            "EEE",
                                            Locale.US
                                        ).format(it)
                                    } ?: ""
                                },
                                color = if (isSelected) Color.White else secondaryText,
                                style = MaterialTheme.typography.labelMedium
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = parsedDate?.let {
                                    SimpleDateFormat(
                                        "dd",
                                        Locale.US
                                    ).format(it)
                                } ?: "--",
                                color = if (isSelected) Color.White else darkText,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = parsedDate?.let {
                                    SimpleDateFormat(
                                        "MMM",
                                        Locale.US
                                    ).format(it)
                                } ?: "",
                                color = if (isSelected) Color.White else secondaryText,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "Daily summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = darkText
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = try {
                            displayFormatter.format(
                                dateFormatter.parse(selectedDate)!!
                            )
                        } catch (_: Exception) {
                            selectedDate
                        },
                        color = secondaryText
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${takenMedicines.size}",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = teal
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                text = if (takenMedicines.size == 1) {
                                    "Medicine taken"
                                } else {
                                    "Medicines taken"
                                },
                                fontWeight = FontWeight.SemiBold,
                                color = darkText
                            )

                            Text(
                                text = "Recorded for this date",
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryText
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Medicines taken",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(Modifier.height(12.dp))

            if (takenMedicines.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "💊",
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "No medicines recorded",
                            fontWeight = FontWeight.Bold,
                            color = darkText
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "No medicines were marked as taken on this date.",
                            color = secondaryText
                        )
                    }
                }
            } else {
                takenMedicines.forEach { medicine ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = medicine.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = darkText
                                    )

                                    Spacer(Modifier.height(4.dp))

                                    Text(
                                        text = "Dosage: ${medicine.dosage}",
                                        color = secondaryText
                                    )

                                    Spacer(Modifier.height(4.dp))

                                    Text(
                                        text = "Reminder: ${medicine.reminderTime}",
                                        color = teal,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = paleTeal
                                ) {
                                    Text(
                                        text = "✓ Taken",
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 7.dp
                                        ),
                                        color = teal,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
