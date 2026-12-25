
package com.example.medicinereminder.ui

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medicinereminder.MedicineEntity
import java.util.Locale

private val Teal = Color(0xFF12616C)
private val PageBackground = Color(0xFFF5F4EF)
private val BorderColor = Color(0xFFE3E2DC)
private val SecondaryText = Color(0xFF686B69)

@Composable
fun AddMedicineScreen(
    onBack: () -> Unit,
    onSaveMedicine: (String, String, String) -> Unit,
    initialMedicine: MedicineEntity? = null
) {
    val context = LocalContext.current
    val isEditing = initialMedicine != null

    var medicineName by remember(initialMedicine?.id) {
        mutableStateOf(initialMedicine?.name ?: "")
    }
    var strength by remember(initialMedicine?.id) {
        mutableStateOf(initialMedicine?.dosage ?: "")
    }
    var form by remember(initialMedicine?.id) {
        mutableStateOf("Tablet")
    }
    var frequency by remember(initialMedicine?.id) {
        mutableStateOf("Once daily")
    }

    var mealTiming by remember(initialMedicine?.id) {
        mutableStateOf("After breakfast")
    }
    var reminderTimes by remember(initialMedicine?.id) {
        mutableStateOf(
            listOf(initialMedicine?.reminderTime ?: "08:00")
        )
    }
    var remindersEnabled by remember(initialMedicine?.id) {
        mutableStateOf(true)
    }
    var showValidation by remember { mutableStateOf(false) }

    var snoozeMinutes by remember(initialMedicine?.id) {
        mutableIntStateOf(10)
    }

    var showSnoozeDialog by remember {
        mutableStateOf(false)
    }

    fun addReminderTime() {
        val existing = reminderTimes.toSet()
        var selectedTime = "09:00"
        var attempts = 0

        while (selectedTime in existing && attempts < 24) {
            val hour = (9 + attempts) % 24
            selectedTime = String.format(
                Locale.US, "%02d:00", hour
            )
            attempts++
        }

        if (selectedTime !in existing && reminderTimes.size < 10) {
            reminderTimes = reminderTimes + selectedTime
        }
    }

    fun pickTime(index: Int) {
        val current = reminderTimes[index].split(":")
        val hour = current[0].toInt()
        val minute = current[1].toInt()

        TimePickerDialog(
            context,
            { _, selectedHour, selectedMinute ->
                val selected = String.format(
                    Locale.US, "%02d:%02d",
                    selectedHour, selectedMinute
                )

                if (reminderTimes.withIndex().none {
                        it.index != index && it.value == selected
                    }) {
                    reminderTimes = reminderTimes.mapIndexed { i, time ->
                        if (i == index) selected else time
                    }.sorted()
                }
            },
            hour,
            minute,
            false
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                fontSize = 36.sp,
                color = Teal,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(horizontal = 8.dp)
            )
            Text(
                text = if (isEditing) "Edit medicine" else "Add medicine",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF263331)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FormLabel("Medicine name")

            OutlinedTextField(
                value = medicineName,
                onValueChange = { medicineName = it },
                placeholder = { Text("e.g. Lisinopril") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    FormLabel("Strength")
                    OutlinedTextField(
                        value = strength,
                        onValueChange = { strength = it },
                        placeholder = { Text("10 mg") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors()
                    )
                }

                Column(modifier = Modifier.weight(2f)) {
                    FormLabel("Form")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(
                                Color(0xFFECEADF),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Tablet", "Capsule", "Liquid").forEach {
                            ChoiceChip(
                                text = it,
                                selected = form == it,
                                modifier = Modifier.weight(1f),
                                onClick = { form = it }
                            )
                        }
                    }
                }
            }

            FormLabel("How often")

            FormLabel("When to take medicine")

            val mealOptions = listOf(
                "Before breakfast",
                "After breakfast",
                "Before lunch",
                "After lunch",
                "Before dinner",
                "After dinner",
                "Before bed"
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                mealOptions.chunked(2).forEach { rowOptions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowOptions.forEach { option ->
                            FilterChip(
                                selected = mealTiming == option,
                                onClick = { mealTiming = option },
                                label = {
                                    Text(option, fontSize = 11.sp)
                                },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Teal,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White,
                                    labelColor = Color(0xFF263331),
                                    selectedLeadingIconColor = Color.White,
                                    selectedTrailingIconColor = Color.White
                                )
                            )
                        }

                        if (rowOptions.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Once daily", "Twice daily", "As needed").forEach {
                    ChoiceChip(
                        text = it,
                        selected = frequency == it,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            frequency = it
                            if (it == "Once daily" && reminderTimes.size > 1) {
                                reminderTimes = listOf(reminderTimes.first())
                            }
                            if (it == "Twice daily" && reminderTimes.size < 2) {
                                addReminderTime()
                            }
                        }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Reminder times", color = SecondaryText, fontSize = 13.sp)

                    reminderTimes.forEachIndexed { index, time ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("◷", fontSize = 22.sp, color = Teal)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = displayTime(time),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { pickTime(index) },
                                fontSize = 17.sp,
                                color = Color(0xFF263331)
                            )
                            TextButton(
                                onClick = {
                                    if (reminderTimes.size > 1) {
                                        reminderTimes =
                                            reminderTimes.filterIndexed { i, _ ->
                                                i != index
                                            }
                                    }
                                },
                                enabled = reminderTimes.size > 1
                            ) {
                                Text("×", fontSize = 23.sp, color = SecondaryText)
                            }
                        }
                        HorizontalDivider(color = BorderColor)
                    }

                    TextButton(
                        onClick = { addReminderTime() },
                        enabled = reminderTimes.size < 10,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+  Add a time", color = Teal, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Remind me", fontWeight = FontWeight.SemiBold)
                            Text(
                                "Alert with sound and vibration",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        }
                        Switch(
                            checked = remindersEnabled,
                            onCheckedChange = { remindersEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Teal
                            )
                        )
                    }

                    HorizontalDivider(color = BorderColor)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSnoozeDialog = true }
                            .padding(top = 10.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Nudge again if missed",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "After $snoozeMinutes minutes",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        }
                        Text("›", fontSize = 25.sp, color = SecondaryText)
                    }
                }
            }

            if (showValidation) {
                Text(
                    "Enter the medicine name and strength.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(4.dp))
        }


        Button(
            onClick = {
                showValidation = medicineName.isBlank() || strength.isBlank()

                if (!showValidation && reminderTimes.isNotEmpty()) {
                    onSaveMedicine(
                        medicineName.trim(),
                        "${strength.trim()} • $form • $frequency • $mealTiming" +
                                if (remindersEnabled) "" else " • Reminders off",
                        reminderTimes.first()
                    )
                }
            },
            enabled = medicineName.isNotBlank() &&
                    strength.isNotBlank() &&
                    reminderTimes.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Teal,
                contentColor = Color.White,
                disabledContainerColor = Color(0xFFB7CDCE),
                disabledContentColor = Color(0xFF526D70)
            )
        ) {
            Text(
                if (isEditing) "Save changes" else "Save medicine",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (showSnoozeDialog) {
            AlertDialog(
                onDismissRequest = {
                    showSnoozeDialog = false
                },
                title = {
                    Text("Nudge again if missed")
                },
                text = {
                    Column {
                        listOf(5, 10, 15, 30).forEach { minutes ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        snoozeMinutes = minutes
                                        showSnoozeDialog = false
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = snoozeMinutes == minutes,
                                    onClick = {
                                        snoozeMinutes = minutes
                                        showSnoozeDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = Teal
                                    )
                                )

                                Spacer(Modifier.width(8.dp))

                                Text("After $minutes minutes")
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showSnoozeDialog = false
                        }
                    ) {
                        Text("Done", color = Teal)
                    }
                }
            )
        }


    }
}

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = Color(0xFF414946)
    )
}


@Composable
private fun ChoiceChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Teal else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold
                else FontWeight.Medium,
                color = if (selected) Color.White
                else Color(0xFF414946)
            )
        }
    }
}



@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Teal,
    unfocusedBorderColor = BorderColor,

    focusedTextColor = Color(0xFF263331),
    unfocusedTextColor = Color(0xFF263331),

    focusedPlaceholderColor = Color(0xFF929795),
    unfocusedPlaceholderColor = Color(0xFF929795),

    focusedLabelColor = Teal,
    unfocusedLabelColor = SecondaryText,

    cursorColor = Teal,

    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)


private fun displayTime(time: String): String {
    val parts = time.split(":")
    val hour = parts[0].toInt()
    val minute = parts[1].toInt()
    val amPm = if (hour < 12) "AM" else "PM"
    val displayHour = when (hour % 12) {
        0 -> 12
        else -> hour % 12
    }
    return String.format(Locale.US, "%d:%02d %s", displayHour, minute, amPm)


}


