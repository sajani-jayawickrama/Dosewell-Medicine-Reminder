
package com.example.medicinereminder

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ReminderTeal = Color(0xFF0D4146)
private val ReminderMutedTeal = Color(0xFF285D62)
private val ReminderWhite = Color.White

@Composable
fun ReminderScreen(
    medicineName: String,
    reminderTime: String,
    dosage: String,
    nextReminderText: String = "No other reminders scheduled",
    snoozeMinutes: Int = 10,
    onMarkTaken: () -> Unit,
    onSnooze: () -> Unit,
    onSkipDose: () -> Unit
) {
    Scaffold(
        containerColor = ReminderTeal
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ReminderTeal)
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(34.dp))

            Text(
                text = "Medicine reminder",
                fontSize = 16.sp,
                color = Color(0xFFD5E7E8),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = reminderTime,
                fontSize = 48.sp,
                lineHeight = 56.sp,
                color = ReminderWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(44.dp))

            // Circular medicine icon
            Box(
                modifier = Modifier
                    .size(176.dp)
                    .clip(CircleShape)
                    .background(ReminderMutedTeal),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .background(ReminderWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier.size(58.dp)
                    ) {
                        val pillWidth = size.width * 0.78f
                        val pillHeight = size.height * 0.38f
                        val left = (size.width - pillWidth) / 2
                        val top = (size.height - pillHeight) / 2

                        rotate(degrees = -45f) {
                            drawRoundRect(
                                color = ReminderTeal,
                                topLeft = Offset(left, top),
                                size = Size(pillWidth, pillHeight),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                                    pillHeight / 2
                                ),
                                style = Stroke(width = 3.5.dp.toPx())
                            )

                            drawLine(
                                color = ReminderTeal,
                                start = Offset(
                                    size.width / 2,
                                    top + 1.dp.toPx()
                                ),
                                end = Offset(
                                    size.width / 2,
                                    top + pillHeight - 1.dp.toPx()
                                ),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "Time for $medicineName",
                fontSize = 27.sp,
                lineHeight = 34.sp,
                color = ReminderWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = dosage,
                fontSize = 17.sp,
                lineHeight = 25.sp,
                color = Color(0xFFD5E7E8),
                textAlign = TextAlign.Center
            )

            // Keep the actions near the bottom of the screen.
            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onMarkTaken,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ReminderWhite,
                    contentColor = ReminderTeal
                )
            ) {
                Text(
                    text = "✓   Mark as taken",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onSnooze,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ReminderWhite
                    )
                ) {
                    Text(
                        text = "Snooze $snoozeMinutes min",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                OutlinedButton(
                    onClick = onSkipDose,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ReminderWhite
                    )
                ) {
                    Text(
                        text = "Skip this dose",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = nextReminderText,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = Color(0xFFD5E7E8),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}


@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true,
    device = "spec:width=393dp,height=852dp"
)
@Composable
private fun ReminderScreenPreview() {
    ReminderScreen(
        medicineName = "Lisinopril",
        reminderTime = "8:00 PM",
        dosage = "10 mg · 1 tablet · take with water",
        nextReminderText = "Next: Atorvastatin 20 mg at 10:00 PM",
        snoozeMinutes = 10,
        onMarkTaken = {},
        onSnooze = {},
        onSkipDose = {}
    )
}

