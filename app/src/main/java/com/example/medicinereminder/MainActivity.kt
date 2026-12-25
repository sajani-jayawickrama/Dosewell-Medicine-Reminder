
package com.example.medicinereminder
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.NotificationsNone

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.unit.dp
import com.example.medicinereminder.ui.AddMedicineScreen
import com.example.medicinereminder.ui.theme.MedicineReminderTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.delay
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MedicineReminderTheme {
                val database = remember {
                    MedicineDatabase.getDatabase(applicationContext)
                }

                var showTonePanel by remember {
                    mutableStateOf(false)
                }

                var isLoggedIn by remember {
                    mutableStateOf(
                        FirebaseAuth.getInstance().currentUser != null
                    )
                }

                val medicineDao = remember {
                    database.medicineDao()
                }

                val dailyDoseDao = remember {
                    database.dailyDoseDao()
                }

// Load medicines saved in Room
                val medicines by medicineDao.getAllMedicines()
                    .collectAsState(initial = emptyList())

// Today's date, used to separate each day's progress
                val todayKey = remember {
                    java.text.SimpleDateFormat(
                        "yyyy-MM-dd",
                        java.util.Locale.US
                    ).format(java.util.Date())
                }

// Load medicines marked as taken today
                val takenMedicineIds by dailyDoseDao
                    .getTakenMedicineIds(todayKey)
                    .collectAsState(initial = emptyList())

                val takenCount = medicines.count { medicine ->
                    medicine.id in takenMedicineIds
                }

                val coroutineScope = rememberCoroutineScope()

                var showAddMedicine by remember {
                    mutableStateOf(false)
                }
                var medicineToEdit by remember {
                    mutableStateOf<MedicineEntity?>(null)
                }

                var medicineToDelete by remember {
                    mutableStateOf<MedicineEntity?>(null)
                }

                if (medicineToDelete != null) {
                    AlertDialog(
                        onDismissRequest = {
                            medicineToDelete = null
                        },
                        title = {
                            Text("Delete medicine?")
                        },
                        text = {
                            Text(
                                "Are you sure you want to delete " +
                                        "${medicineToDelete?.name}? " +
                                        "Its daily history records will be retained."
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    val medicine = medicineToDelete

                                    if (medicine != null) {
                                        coroutineScope.launch {
                                            MedicineAlarm.cancel(
                                                context = applicationContext,
                                                medicineId = medicine.id
                                            )

                                            medicineDao.deleteMedicine(medicine)

                                            medicineToDelete = null
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    "Delete",
                                    color = Color(0xFFB42318)
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    medicineToDelete = null
                                }
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }


                var showHistory by remember { mutableStateOf(false) }
                var showSettings by remember { mutableStateOf(false) }

                val context = LocalContext.current


                var currentTime by remember {
                    mutableStateOf(
                        java.text.SimpleDateFormat(
                            "HH:mm",
                            java.util.Locale.US
                        ).format(java.util.Date())
                    )
                }

                LaunchedEffect(Unit) {
                    while (true) {
                        currentTime = java.text.SimpleDateFormat(
                            "HH:mm",
                            java.util.Locale.US
                        ).format(java.util.Date())

                        delay(15_000)
                    }
                }


                LaunchedEffect(Unit) {
                    MedicineNotification.createChannel(context)
                }

                val notificationPermissionLauncher =
                    rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { isGranted ->
                        // Permission result will be handled here.
                    }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notificationPermissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    MedicineNotification.createChannel(context)
                }



                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notificationPermissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        }
                    }
                }

                val preferences = remember {
                    applicationContext.getSharedPreferences(
                        "dosewell_preferences",
                        android.content.Context.MODE_PRIVATE
                    )
                }


                var onboardingCompleted by remember {
                    mutableStateOf(
                        applicationContext
                            .getSharedPreferences(
                                "dosewell_preferences",
                                android.content.Context.MODE_PRIVATE
                            )
                            .getBoolean("onboarding_completed", false)
                    )
                }
                if (!onboardingCompleted) {

                    OnboardingScreens(
                        onFinished = {
                            preferences.edit()
                                .putBoolean("onboarding_completed", true)
                                .apply()

                            onboardingCompleted = true
                        }
                    )
                } else if (!isLoggedIn) {
                    AuthScreens(
                        onAuthenticated = {
                            isLoggedIn = true
                        }
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {

                        Box(modifier = Modifier.weight(1f)) {
                            if (showSettings) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFFF5F3ED))
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    TextButton(
                                        onClick = { showSettings = false }
                                    ) {
                                        Text("← Back")
                                    }

                                    AlarmToneSettings()
                                }
                            } else if (showHistory) {
                                HistoryScreen(
                                    medicines = medicines,
                                    onBack = { showHistory = false }
                                )
                            } else if (showAddMedicine) {
                                AddMedicineScreen(
                                    onBack = {
                                        showAddMedicine = false
                                        medicineToEdit = null
                                    },
                                    initialMedicine = medicineToEdit,
                                    onSaveMedicine = { name, dosage, reminderTime ->
                                        coroutineScope.launch {
                                            val existingMedicine = medicineToEdit

                                            if (existingMedicine != null) {
                                                val updatedMedicine = existingMedicine.copy(
                                                    name = name,
                                                    dosage = dosage,
                                                    reminderTime = reminderTime
                                                )

                                                MedicineAlarm.cancel(
                                                    context = applicationContext,
                                                    medicineId = existingMedicine.id
                                                )

                                                medicineDao.updateMedicine(updatedMedicine)

                                                MedicineAlarm.schedule(
                                                    context = applicationContext,
                                                    medicineId = existingMedicine.id,
                                                    medicineName = name,
                                                    dosage = dosage,
                                                    time = reminderTime
                                                )
                                            } else {
                                                val medicine = MedicineEntity(
                                                    name = name,
                                                    dosage = dosage,
                                                    reminderTime = reminderTime
                                                )

                                                val savedId =
                                                    medicineDao.insertMedicine(medicine)

                                                MedicineAlarm.schedule(
                                                    context = applicationContext,
                                                    medicineId = savedId.toInt(),
                                                    medicineName = name,
                                                    dosage = dosage,
                                                    time = reminderTime
                                                )
                                            }

                                            showAddMedicine = false
                                            medicineToEdit = null
                                        }
                                    }
                                )


                            } else {

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFFF5F3ED))
                                ) {
                                    val teal = Color(0xFF155E68)
                                    val mist = Color(0xFFDCEDEE)

                                    val currentMinutes = currentTime
                                        .split(":")
                                        .let { parts ->
                                            parts[0].toInt() * 60 + parts[1].toInt()
                                        }

                                    val featuredMedicine = medicines
                                        .filterNot { it.id in takenMedicineIds }
                                        .minByOrNull { medicine ->
                                            val parts = medicine.reminderTime.split(":")
                                            val reminderMinutes =
                                                parts[0].toInt() * 60 + parts[1].toInt()

                                            if (reminderMinutes >= currentMinutes) {
                                                reminderMinutes
                                            } else {
                                                reminderMinutes + 24 * 60
                                            }
                                        }
                                    val otherMedicines =
                                        medicines.filter { it.id != featuredMedicine?.id }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .verticalScroll(rememberScrollState())
                                            .padding(horizontal = 20.dp, vertical = 16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = java.text.SimpleDateFormat(
                                                        "EEEE, d MMMM",
                                                        java.util.Locale.getDefault()
                                                    ).format(java.util.Date()),
                                                    color = Color(0xFF687477)
                                                )

                                                Text(
                                                    text = "Today",
                                                    style = MaterialTheme.typography.displaySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF1C3032)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    showSettings = true
                                                    showHistory = false
                                                    showAddMedicine = false
                                                    medicineToEdit = null
                                                },
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .background(
                                                        Color.White,
                                                        RoundedCornerShape(50)
                                                    )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.NotificationsNone,
                                                    contentDescription = "Alarm tone settings",
                                                    tint = Color(0xFF155E68),
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(16.dp))

                                        // Daily summary card


                                        // Daily progress card
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(24.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = Color.White
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(20.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier.size(96.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    CircularProgressIndicator(
                                                        progress = {
                                                            if (medicines.isEmpty()) 0f
                                                            else takenCount.toFloat() / medicines.size
                                                        },
                                                        modifier = Modifier.fillMaxSize(),
                                                        color = Color(0xFF155E68),
                                                        trackColor = Color(0xFFDCEDEE),
                                                        strokeWidth = 9.dp
                                                    )

                                                    Text(
                                                        text = "$takenCount/${medicines.size}",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF1C3032)
                                                    )
                                                }

                                                Spacer(Modifier.width(18.dp))

                                                Column {
                                                    Text(
                                                        text = "$takenCount of ${medicines.size} doses taken",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF1C3032)
                                                    )

                                                    Spacer(Modifier.height(6.dp))

                                                    Text(
                                                        text = if (medicines.isEmpty()) {
                                                            "Add a medicine to get started"
                                                        } else {
                                                            "Your progress for today"
                                                        },
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = Color(0xFF687477)
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = "Next reminder",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF536164)
                                        )

                                        Spacer(Modifier.height(10.dp))


                                        // Featured medicine card
                                        if (featuredMedicine != null) {
                                            val isFeaturedTaken =
                                                featuredMedicine.id in takenMedicineIds

                                            val reminderMinutes = featuredMedicine.reminderTime
                                                .split(":")
                                                .let { parts ->
                                                    parts[0].toInt() * 60 + parts[1].toInt()
                                                }


                                            val reminderStatus = when {
                                                isFeaturedTaken -> "Taken"
                                                currentMinutes < reminderMinutes -> "Upcoming"
                                                currentMinutes == reminderMinutes -> "Due now"
                                                else -> "Overdue"
                                            }

                                            val statusColor = when (reminderStatus) {
                                                "Taken" -> Color(0xFFDCEFE3)
                                                "Upcoming" -> Color(0xFFDCEDEE)
                                                "Due now" -> Color(0xFFFFE2B8)
                                                else -> Color(0xFFFBE4E4)
                                            }

                                            val statusTextColor = when (reminderStatus) {
                                                "Taken" -> Color(0xFF216E45)
                                                "Upcoming" -> Color(0xFF155E68)
                                                "Due now" -> Color(0xFF8A4B08)
                                                else -> Color(0xFFB42318)
                                            }

                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(24.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = teal
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(16.dp)
                                                ) {
                                                    // Heading, status, Edit and Delete

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "YOUR MEDICINE",
                                                            color = Color(0xFFFFD9A8),
                                                            fontWeight = FontWeight.Bold,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            modifier = Modifier.weight(1f),
                                                            maxLines = 1
                                                        )

                                                        Surface(
                                                            shape = RoundedCornerShape(50),
                                                            color = statusColor
                                                        ) {
                                                            Text(
                                                                text = reminderStatus,
                                                                modifier = Modifier.padding(
                                                                    horizontal = 6.dp,
                                                                    vertical = 4.dp
                                                                ),
                                                                color = statusTextColor,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                maxLines = 1
                                                            )
                                                        }

                                                        IconButton(
                                                            onClick = {
                                                                medicineToEdit = featuredMedicine
                                                                showHistory = false
                                                                showAddMedicine = true
                                                            },
                                                            modifier = Modifier.size(32.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = androidx.compose.material.icons.Icons.Default.Edit,
                                                                contentDescription = "Edit medicine",
                                                                tint = Color.White,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }

                                                        IconButton(
                                                            onClick = {
                                                                medicineToDelete = featuredMedicine
                                                            },
                                                            modifier = Modifier.size(32.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = androidx.compose.material.icons.Icons.Default.Delete,
                                                                contentDescription = "Delete medicine",
                                                                tint = Color.White,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }










                                                    Spacer(Modifier.height(12.dp))

                                                    Text(
                                                        text = "💊  ${featuredMedicine.name}",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )

                                                    Spacer(Modifier.height(6.dp))

                                                    Text(
                                                        text = "Dosage: ${featuredMedicine.dosage}",
                                                        color = Color.White
                                                    )

                                                    Spacer(Modifier.height(8.dp))

                                                    Text(
                                                        text = "Reminder: ${featuredMedicine.reminderTime}",
                                                        color = Color(0xFFDCEDEE)
                                                    )

                                                    Spacer(Modifier.height(12.dp))

                                                    if (isFeaturedTaken) {
                                                        Text(
                                                            text = "✓ Medicine taken today",
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    } else {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(
                                                                8.dp
                                                            ),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Button(
                                                                onClick = {
                                                                    coroutineScope.launch {
                                                                        dailyDoseDao.markTaken(
                                                                            DailyDoseEntity(
                                                                                medicineId = featuredMedicine.id,
                                                                                date = todayKey
                                                                            )
                                                                        )
                                                                    }
                                                                },
                                                                modifier = Modifier.weight(1f),
                                                                colors = ButtonDefaults.buttonColors(
                                                                    containerColor = Color.White,
                                                                    contentColor = Color(0xFF155E68)
                                                                )
                                                            ) {
                                                                Text("Mark as taken")
                                                            }

                                                            OutlinedButton(
                                                                onClick = {
                                                                    MedicineAlarm.scheduleSnooze(
                                                                        context = applicationContext,
                                                                        medicineId = featuredMedicine.id,
                                                                        medicineName = featuredMedicine.name,
                                                                        dosage = featuredMedicine.dosage
                                                                    )
                                                                },
                                                                modifier = Modifier.weight(1f),
                                                                colors = ButtonDefaults.outlinedButtonColors(
                                                                    contentColor = Color.White
                                                                )
                                                            ) {
                                                                Text("Snooze 10 min")
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = mist
                                                ),
                                                shape = RoundedCornerShape(22.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(20.dp)
                                                ) {
                                                    Text(
                                                        text = if (medicines.isEmpty()) {
                                                            "No medicines scheduled yet"
                                                        } else {
                                                            "All medicines taken today! ✓"
                                                        },
                                                        fontWeight = FontWeight.Bold,
                                                        color = teal
                                                    )

                                                    Text(
                                                        text = if (medicines.isEmpty()) {
                                                            "Tap Add medicine to create your first reminder."
                                                        } else {
                                                            "Great job! You have completed today's medicines."
                                                        },
                                                        color = Color(0xFF536164)
                                                    )
                                                }
                                            }
                                        }





                                        Spacer(Modifier.height(20.dp))

                                        Text(
                                            text = "Rest of today",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF536164)
                                        )

                                        Spacer(Modifier.height(10.dp))


                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            otherMedicines.forEach { medicine ->
                                                val isTaken = medicine.id in takenMedicineIds
                                                var menuExpanded by remember(medicine.id) {
                                                    mutableStateOf(false)
                                                }

                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .wrapContentHeight(),
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = Color.White
                                                    ),
                                                    elevation = CardDefaults.cardElevation(
                                                        defaultElevation = 1.dp
                                                    )
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(
                                                                horizontal = 12.dp,
                                                                vertical = 14.dp
                                                            ),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(40.dp)
                                                                .background(
                                                                    color = Color(0xFFDCEDEE),
                                                                    shape = RoundedCornerShape(10.dp)
                                                                ),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = if (isTaken) "✓" else "💊",
                                                                color = Color(0xFF155E68)
                                                            )
                                                        }

                                                        Spacer(Modifier.width(9.dp))

                                                        Column(
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Text(
                                                                text = medicine.name,
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = Color(0xFF1C3032),
                                                                maxLines = 1
                                                            )
                                                            Text(
                                                                text = medicine.dosage
                                                                    .split(" • ")
                                                                    .map { it.trim() }
                                                                    .distinct()
                                                                    .joinToString(" • "),
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = Color(0xFF687477),
                                                                maxLines = 2
                                                            )
                                                        }

                                                        Spacer(Modifier.width(6.dp))

                                                        Column(
                                                            horizontalAlignment = Alignment.End
                                                        ) {
                                                            Text(
                                                                text = medicine.reminderTime,
                                                                style = MaterialTheme.typography.labelLarge,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = Color(0xFF1C3032)
                                                            )
                                                            Text(
                                                                text = if (isTaken) "Taken" else "Upcoming",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = Color(0xFF155E68)
                                                            )
                                                        }

                                                        Box {
                                                            IconButton(
                                                                onClick = { menuExpanded = true },
                                                                modifier = Modifier.size(50.dp)
                                                            ) {
                                                                Text(
                                                                    text = "⋮",
                                                                    color = Color(0xFF1C3032),
                                                                    fontSize = 28.sp,

                                                                    )
                                                            }

                                                            DropdownMenu(
                                                                expanded = menuExpanded,
                                                                onDismissRequest = {
                                                                    menuExpanded = false
                                                                }
                                                            ) {
                                                                DropdownMenuItem(
                                                                    text = { Text("Edit") },
                                                                    onClick = {
                                                                        menuExpanded = false
                                                                        medicineToEdit = medicine
                                                                        showHistory = false
                                                                        showAddMedicine = true
                                                                    }
                                                                )
                                                                DropdownMenuItem(
                                                                    text = { Text("Delete") },
                                                                    onClick = {
                                                                        menuExpanded = false
                                                                        medicineToDelete = medicine
                                                                    }
                                                                )
                                                                if (!isTaken) {
                                                                    DropdownMenuItem(
                                                                        text = { Text("Mark as taken") },
                                                                        onClick = {
                                                                            menuExpanded = false
                                                                            coroutineScope.launch {
                                                                                dailyDoseDao.markTaken(
                                                                                    DailyDoseEntity(
                                                                                        medicineId = medicine.id,
                                                                                        date = todayKey
                                                                                    )
                                                                                )
                                                                            }
                                                                        }
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                    }
                                }


                            }
                        }


                        // Bottom navigation
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(68.dp)
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Today tab
                                TextButton(
                                    onClick = {
                                        showAddMedicine = false
                                        showHistory = false
                                        medicineToEdit = null
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "⌂",
                                            color = if (!showAddMedicine && !showHistory)
                                                Color(0xFF246B75) else Color(0xFF687477),
                                            style = MaterialTheme.typography.headlineSmall
                                        )
                                        Text(
                                            text = "Today",
                                            color = if (!showAddMedicine && !showHistory)
                                                Color(0xFF246B75) else Color(0xFF687477),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }

                                // Add medicine tab
                                TextButton(
                                    onClick = {
                                        medicineToEdit = null
                                        showHistory = false
                                        showAddMedicine = true
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "⊕",
                                            color = if (showAddMedicine)
                                                Color(0xFF246B75) else Color(0xFF687477),
                                            style = MaterialTheme.typography.headlineSmall
                                        )
                                        Text(
                                            text = "Add medicine",
                                            color = if (showAddMedicine)
                                                Color(0xFF246B75) else Color(0xFF687477),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }

                                // History tab
                                TextButton(
                                    onClick = {
                                        showAddMedicine = false
                                        medicineToEdit = null
                                        showHistory = true
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "▥",
                                            color = if (showHistory)
                                                Color(0xFF246B75) else Color(0xFF687477),
                                            style = MaterialTheme.typography.headlineSmall
                                        )
                                        Text(
                                            text = "History",
                                            color = if (showHistory)
                                                Color(0xFF246B75) else Color(0xFF687477),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }

                    }
                }
            }
        }
    }
}

@Composable
fun AlarmToneSettings() {
    val context = LocalContext.current

    var selectedToneId by remember {
        mutableStateOf(
            AlarmToneManager.getSelectedTone(context).id
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Alarm Tone",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Choose a sound for your medicine reminders.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        AlarmToneManager.tones.forEach { tone ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedToneId = tone.id
                        AlarmToneManager.saveSelectedTone(
                            context,
                            tone.id
                        )
                    }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedToneId == tone.id,
                    onClick = {
                        selectedToneId = tone.id
                        AlarmToneManager.saveSelectedTone(
                            context,
                            tone.id
                        )
                    }
                )

                Text(
                    text = tone.name,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = {
                        AlarmToneManager.preview(context, tone)
                    }
                ) {
                    Text("Preview")
                }
            }
        }
    }
}



