package com.thesystem.fitness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.graphics.BitmapFactory
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Night = Color(0xFF080A12)
private val Panel = Color(0xFF121625)
private val Panel2 = Color(0xFF191F32)
private val Purple = Color(0xFF9B7BFF)
private val Cyan = Color(0xFF64DDF2)
private val Muted = Color(0xFF929BB3)
private val White = Color(0xFFF4F5FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 10, 18)
        window.navigationBarColor = android.graphics.Color.rgb(8, 10, 18)
        setContent { TheSystemApp() }
    }
}

@Composable
fun TheSystemApp() {
    val context = LocalContext.current
    val store = remember { LocalStore(context) }
    var tab by remember { mutableStateOf("SYSTEM") }
    var selectedWorkout by remember { mutableStateOf<Workout?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    var sessionDone by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(setOf<String>()) }
    var showAssessment by remember { mutableStateOf(false) }

    fun redraw() { refresh++ }
    BackHandler(enabled = selectedWorkout != null || showAssessment) {
        if (showAssessment) showAssessment = false else selectedWorkout = null
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Purple, secondary = Cyan, background = Night, surface = Panel,
        onPrimary = White, onBackground = White, onSurface = White
    )) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            Column(Modifier.fillMaxSize()) {
                if (selectedWorkout != null) {
                    WorkoutDetailScreen(
                        store = store,
                        workout = selectedWorkout!!,
                        checked = checked,
                        onToggle = { id -> checked = if (id in checked) checked - id else checked + id },
                        onBack = { selectedWorkout = null; checked = emptySet() },
                        onFinish = {
                            val w = selectedWorkout!!
                            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            store.recordSession(w, checked, w.exercises.size, date)
                            selectedWorkout = null; checked = emptySet(); redraw(); sessionDone = true
                        }
                    )
                } else if (showAssessment) {
                    AssessmentScreen(store, onBack = { showAssessment = false; redraw() })
                } else {
                    Box(Modifier.weight(1f)) {
                        when (tab) {
                            "SYSTEM" -> DashboardScreen(store, refresh, onTrain = { tab = "TRAIN" }, onAssessment = { showAssessment = true })
                            "TRAIN" -> TrainScreen(refresh, onSelect = { selectedWorkout = it; checked = emptySet() })
                            "PROGRESS" -> ProgressScreen(store, refresh)
                            else -> ProfileScreen(store, refresh, onSave = { redraw() }, onAssessment = { showAssessment = true })
                        }
                    }
                    NavigationBar(containerColor = Color(0xFF0D1120), contentColor = White) {
                        listOf("SYSTEM" to Icons.Default.Home, "TRAIN" to Icons.Default.FitnessCenter, "PROGRESS" to Icons.Default.Insights, "PROFILE" to Icons.Default.Person).forEach { (name, icon) ->
                            NavigationBarItem(selected = tab == name, onClick = { tab = name }, icon = { Icon(icon, null) }, label = { Text(name, fontSize = 9.sp, letterSpacing = 1.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple, indicatorColor = Color(0xFF292044), unselectedIconColor = Muted, unselectedTextColor = Muted))
                        }
                    }
                }
            }
            if (sessionDone) {
                AlertDialog(onDismissRequest = { sessionDone = false }, containerColor = Panel,
                    title = { Text("QUEST COMPLETE", color = Cyan, fontWeight = FontWeight.Black) },
                    text = { Text("Training recorded locally. XP awarded and your hunter profile updated.", color = White) },
                    confirmButton = { TextButton(onClick = { sessionDone = false }) { Text("CONTINUE", color = Purple) } })
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String? = null) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text("THE SYSTEM", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text(title, color = White, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        if (subtitle != null) Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun PanelCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(Panel).border(1.dp, Color(0xFF252D45), RoundedCornerShape(18.dp)).padding(16.dp), content = content)
}

@Composable
private fun DashboardScreen(store: LocalStore, refresh: Int, onTrain: () -> Unit, onAssessment: () -> Unit) {
    val xp = store.xp; val level = WorkoutEngine.levelForXp(xp); val rank = WorkoutEngine.rankForLevel(level)
    LazyColumn(contentPadding = PaddingValues(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Header("PLAYER STATUS", "Your offline hunter profile") }
        item {
            Column(Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFF201A3D), Color(0xFF101A2D), Color(0xFF0C1320)))).border(1.dp, Color(0xFF51417E), RoundedCornerShape(22.dp)).padding(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("${store.displayName.uppercase()}  /  HUNTER", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                        Text("LEVEL $level", color = White, fontSize = 31.sp, fontWeight = FontWeight.Black)
                    }
                    Box(Modifier.size(62.dp).clip(CircleShape).background(Color(0xFF302451)).border(1.dp, Purple, CircleShape), contentAlignment = Alignment.Center) { Text(rank, color = Purple, fontSize = 28.sp, fontWeight = FontWeight.Black) }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("EXPERIENCE", color = Muted, fontSize = 10.sp); Text("${WorkoutEngine.xpIntoLevel(xp)} / 100 XP", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                LinearProgressIndicator(progress = { WorkoutEngine.xpIntoLevel(xp) / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = Purple, trackColor = Color(0xFF30364C))
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatMini("TOTAL XP", xp.toString(), Modifier.weight(1f))
                    StatMini("SESSIONS", store.completedSessions.toString(), Modifier.weight(1f))
                    StatMini("RANK", rank, Modifier.weight(1f))
                }
            }
        }
        item {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PanelCard(Modifier.weight(1f)) { Text("TODAY'S DIRECTIVE", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(6.dp)); Text("Build the foundation", color = White, fontWeight = FontWeight.Bold); Text("Complete your next scheduled training session.", color = Muted, fontSize = 11.sp); Spacer(Modifier.height(10.dp)); Button(onClick = onTrain, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple), contentPadding = PaddingValues(8.dp)) { Text("VIEW QUEST", fontSize = 10.sp, fontWeight = FontWeight.Bold) } }
            }
        }
        item {
            PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.AutoAwesome, null, tint = Purple); Spacer(Modifier.width(8.dp)); Text("PLAYER PROFILE", color = White, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(8.dp)); Text("Aesthetic muscle · strength · endurance", color = Muted, fontSize = 12.sp)
                Text("Home calisthenics · 3 days/week · Beginner", color = Muted, fontSize = 12.sp)
                Text("Last session: ${store.lastWorkout}", color = Cyan, fontSize = 11.sp)
                Text("Baseline: ${store.baseline}", color = Muted, fontSize = 10.sp)
                TextButton(onClick = onAssessment) { Text("COMPLETE BASELINE ASSESSMENT", color = Purple, fontSize = 10.sp) }
            }
        }
        item {
            PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Text("SYSTEM NOTICE", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp)); Text("Your progress is stored on this device. No account, server or network connection is used.", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFF101626)).padding(10.dp)) { Text(label, color = Muted, fontSize = 9.sp); Text(value, color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun TrainScreen(refresh: Int, onSelect: (Workout) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Header("DAILY QUESTS", "Three-session beginner calisthenics protocol") }
        item { Text("Train on non-consecutive days. Start with two working sets per exercise for the first two weeks.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 20.dp)) }
        items(WorkoutEngine.workouts) { workout ->
            PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text("WORKOUT ${workout.id}", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp); Text(workout.name, color = White, fontSize = 20.sp, fontWeight = FontWeight.Black); Text(workout.emphasis, color = Muted, fontSize = 11.sp) }
                    Icon(Icons.Default.ChevronRight, null, tint = Purple, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.height(10.dp)); Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { Tag("${workout.exercises.size} EXERCISES"); Tag("40–55 MIN"); Tag("BEGINNER") }
                Spacer(Modifier.height(12.dp)); Button(onClick = { onSelect(workout) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34265B))) { Text("OPEN QUEST", letterSpacing = 1.sp, fontWeight = FontWeight.Bold) }
            }
        }
        item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) { Text("PROGRESSION RULE", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 10.sp); Text("Keep 2–4 reps in reserve during the first two weeks. Increase reps before choosing a harder variation. Progress after reaching the top of the rep range with clean form in two sessions.", color = Muted, fontSize = 12.sp) } }
    }
}

@Composable
private fun Tag(text: String) { Box(Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF25213B)).padding(horizontal = 8.dp, vertical = 5.dp)) { Text(text, color = Color(0xFFC8B9FF), fontSize = 9.sp, fontWeight = FontWeight.Bold) } }

@Composable
private fun WorkoutDetailScreen(store: LocalStore, workout: Workout, checked: Set<String>, onToggle: (String) -> Unit, onBack: () -> Unit, onFinish: () -> Unit) {
    val done = checked.size
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }; Column { Text("QUEST ${workout.id}", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text(workout.name, color = White, fontSize = 22.sp, fontWeight = FontWeight.Black) } }
        }
        item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("QUEST PROGRESS", color = Muted, fontSize = 10.sp); Text("$done / ${workout.exercises.size}", color = Cyan, fontWeight = FontWeight.Bold) }; LinearProgressIndicator(progress = { done.toFloat() / workout.exercises.size }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(7.dp).clip(CircleShape), color = Purple, trackColor = Panel2); Spacer(Modifier.height(10.dp)); Text("WARM-UP · 6–8 MIN", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp); workout.warmup.forEach { BulletLine(it) } } }
        items(workout.exercises) { ex ->
            PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) { Text(ex.focus.uppercase(), color = Purple, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp); Text(ex.name, color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
                    Checkbox(checked = ex.id in checked, onCheckedChange = { onToggle(ex.id) }, colors = CheckboxDefaults.colors(checkedColor = Purple, uncheckedColor = Muted))
                }
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Tag("${ex.sets} SETS"); Tag(ex.target.uppercase()); Tag("${ex.restSeconds}S REST") }
                Spacer(Modifier.height(10.dp)); Text("HOW TO", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text(ex.instructions, color = White, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(9.dp)); Text("IF TOO DIFFICULT", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold); Text(ex.easier, color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(6.dp)); Text("PROGRESSION", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold); Text(ex.next, color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(6.dp));
                val successes = store.successfulCompletions(ex.id)
                Text(if (successes >= 2) "SYSTEM ADAPTATION: You have logged this movement successfully $successes times. Consider testing the next variation only if all prescribed reps were clean and you had at least 2 reps in reserve." else "SYSTEM ADAPTATION: Log this movement cleanly in ${2 - successes} more session(s) before considering the next variation.", color = Cyan, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
        item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) { Text("COOL-DOWN", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp); workout.cooldown.forEach { BulletLine(it) } } }
        item { Button(onClick = onFinish, enabled = done > 0, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple, disabledContainerColor = Color(0xFF34364A)), shape = RoundedCornerShape(14.dp)) { Text("COMPLETE QUEST · EARN XP", fontWeight = FontWeight.Black, letterSpacing = 1.sp) } }
        item { Text("Check an exercise only after completing every prescribed set in its rep range with clean form. Keep about 2–4 reps in reserve initially. Only checked exercises count toward rewards and progression history.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 20.dp)) }
    }
}

@Composable
private fun BulletLine(text: String) { Row(Modifier.padding(top = 5.dp), verticalAlignment = Alignment.Top) { Text("›", color = Purple, fontWeight = FontWeight.Bold); Spacer(Modifier.width(7.dp)); Text(text, color = Muted, fontSize = 11.sp) } }

@Composable
private fun ProgressScreen(store: LocalStore, refresh: Int) {
    val h = store.history
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Header("HUNTER RECORD", "Your training history and achievements") }
        item { Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) { PanelCard(Modifier.weight(1f)) { Text("TOTAL XP", color = Muted, fontSize = 10.sp); Text(store.xp.toString(), color = White, fontSize = 25.sp, fontWeight = FontWeight.Black) }; PanelCard(Modifier.weight(1f)) { Text("SESSIONS", color = Muted, fontSize = 10.sp); Text(store.completedSessions.toString(), color = White, fontSize = 25.sp, fontWeight = FontWeight.Black) } } }
        item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) { Text("RANK PROGRESSION", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp); val level = WorkoutEngine.levelForXp(store.xp); Text("${WorkoutEngine.rankForLevel(level)}-RANK HUNTER · LEVEL $level", color = White, fontSize = 18.sp, fontWeight = FontWeight.Black); Text("E: 1 · D: 7 · C: 15 · B: 25 · A: 35 · S: 50", color = Muted, fontSize = 10.sp) } }
        item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) { Text("ACHIEVEMENTS", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp); store.unlocked.sorted().forEach { Row(Modifier.padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.MilitaryTech, null, tint = Purple); Spacer(Modifier.width(8.dp)); Text(it, color = White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp) } } } }
        item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Text("BODY MEASUREMENT LOG", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            val measurements = store.measurementHistory
            if (measurements.length() == 0) Text("No measurement snapshots yet. Add your measurements in Profile.", color = Muted, fontSize = 11.sp)
            else (0 until measurements.length()).toList().reversed().take(5).forEach { index ->
                val m = measurements.optJSONObject(index)
                if (m != null) Text("${m.optString("date")}  ·  Weight ${m.optString("weightKg").ifBlank { "—" }} kg  ·  Waist ${m.optString("waistCm").ifBlank { "—" }} cm", color = White, fontSize = 10.sp, modifier = Modifier.padding(top = 7.dp))
            }
        } }
        item { Text("SESSION HISTORY", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, modifier = Modifier.padding(horizontal = 20.dp)) }
        if (h.length() == 0) item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) { Text("No completed sessions yet. Your first quest starts the record.", color = Muted, fontSize = 12.sp) } }
        else items((0 until h.length()).toList().reversed()) { i -> val item = h.optJSONObject(i); if (item != null) PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("${item.optString("workout")} · ${item.optString("name")}", color = White, fontWeight = FontWeight.Bold); Text("+${item.optInt("xp")} XP", color = Cyan, fontWeight = FontWeight.Bold) }; Text("${item.optString("date")}  ·  ${item.optInt("done")}/${item.optInt("total")} exercises", color = Muted, fontSize = 11.sp) } } }
    }
}

@Composable
private fun ProfileScreen(store: LocalStore, refresh: Int, onSave: () -> Unit, onAssessment: () -> Unit) {
    var name by remember(refresh) { mutableStateOf(store.displayName) }
    var height by remember(refresh) { mutableStateOf(store.heightCm) }
    var weight by remember(refresh) { mutableStateOf(store.weightKg) }
    var age by remember(refresh) { mutableStateOf(store.age) }
    var waist by remember(refresh) { mutableStateOf(store.waistCm) }
    var chest by remember(refresh) { mutableStateOf(store.chestCm) }
    var arm by remember(refresh) { mutableStateOf(store.armCm) }
    var thigh by remember(refresh) { mutableStateOf(store.thighCm) }
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) try { val file = File(context.filesDir, "progress_${System.currentTimeMillis()}.jpg"); context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } }; store.photoPath = file.absolutePath; store.photoPaths = store.photoPaths + file.absolutePath; onSave() } catch (_: Exception) { }
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> if (uri != null) try { context.contentResolver.openOutputStream(uri)?.use { it.write(store.exportJson().toByteArray()) } } catch (_: Exception) { } }
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Header("HUNTER PROFILE", "Personal data stays on this device") }
        item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Text("PLAYER IDENTITY", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Field("Hunter name", name, { name = it })
            Spacer(Modifier.height(10.dp)); Button(onClick = { photoPicker.launch("image/*") }, colors = ButtonDefaults.buttonColors(containerColor = Panel2)) { Icon(Icons.Default.AddAPhoto, null); Spacer(Modifier.width(8.dp)); Text(if (store.photoPath.isBlank()) "ADD PROGRESS PHOTO" else "UPDATE PROGRESS PHOTO") }
            if (store.photoPath.isNotBlank()) {
                Text("${store.photoPaths.size.coerceAtLeast(1)} progress photo(s) stored privately in app storage.", color = Muted, fontSize = 10.sp)
                val photoBitmap = remember(store.photoPath) { BitmapFactory.decodeFile(store.photoPath)?.asImageBitmap() }
                if (photoBitmap != null) Image(bitmap = photoBitmap, contentDescription = "Latest progress photo", modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
            }
        } }
        item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Text("BODY MEASUREMENTS", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("Record measurements under similar conditions each time. Blank fields are fine.", color = Muted, fontSize = 10.sp)
            Field("Height (cm)", height, { height = it }, true)
            Field("Weight (kg)", weight, { weight = it }, true)
            Field("Age (years)", age, { age = it }, true)
            Field("Waist (cm)", waist, { waist = it }, true)
            Field("Chest (cm)", chest, { chest = it }, true)
            Field("Upper arm (cm)", arm, { arm = it }, true)
            Field("Thigh (cm)", thigh, { thigh = it }, true)
            Button(onClick = { store.displayName = name.ifBlank { "HUNTER" }; store.heightCm = height; store.weightKg = weight; store.age = age; store.waistCm = waist; store.chestCm = chest; store.armCm = arm; store.thighCm = thigh; store.addMeasurementSnapshot(); onSave() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("SAVE PROFILE LOCALLY") }
        } }
        item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Text("DATA & PRIVACY", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("No internet permission is requested. Profile, measurements, progress photos and workout history remain in this app's private storage.", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp)); OutlinedButton(onClick = { exportLauncher.launch("the_system_backup.json") }, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, Purple)) { Icon(Icons.Default.FileUpload, null); Spacer(Modifier.width(8.dp)); Text("EXPORT BACKUP JSON", color = White) }
            Text("Photos are not included in the JSON backup. Copy them separately if you need a complete photo archive.", color = Muted, fontSize = 9.sp)
            TextButton(onClick = onAssessment) { Text("OPEN BASELINE ASSESSMENT", color = Purple) }
        } }
    }
}

@Composable
private fun Field(label: String, value: String, onValue: (String) -> Unit, numeric: Boolean = false) {
    OutlinedTextField(value = value, onValueChange = onValue, label = { Text(label, color = Muted) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, unfocusedBorderColor = Color(0xFF39415B), focusedTextColor = White, unfocusedTextColor = White, cursorColor = Purple))
}

@Composable
private fun AssessmentScreen(store: LocalStore, onBack: () -> Unit) {
    var push by remember { mutableStateOf("Not tested") }
    var squat by remember { mutableStateOf("Not tested") }
    var hang by remember { mutableStateOf("Not tested") }
    var plank by remember { mutableStateOf("Not tested") }
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }; Column { Text("INITIALIZATION", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text("BASELINE ASSESSMENT", color = White, fontSize = 22.sp, fontWeight = FontWeight.Black) } } }
        item { PanelCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) { Text("Perform only comfortable, submaximal tests. Stop for pain, dizziness or unusual symptoms. You can leave everything untested.", color = Muted, fontSize = 12.sp); AssessmentChoice("Incline push-ups", push, { push = it }); AssessmentChoice("Bodyweight squats", squat, { squat = it }); AssessmentChoice("Dead hang", hang, { hang = it }); AssessmentChoice("Forearm plank", plank, { plank = it }); Button(onClick = { store.baseline = "Push-ups: $push; Squats: $squat; Hang: $hang; Plank: $plank"; onBack() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("SAVE BASELINE") } } }
    }
}

@Composable
private fun AssessmentChoice(label: String, selected: String, onSelect: (String) -> Unit) {
    val options = listOf("Not tested", "0–3 / Under 5 sec", "4–6 / 5–10 sec", "7–10 / 11–20 sec", "11–15 / 21–30 sec", "More than 15 / More than 30 sec")
    Column(Modifier.padding(top = 12.dp)) { Text(label, color = White, fontWeight = FontWeight.Bold, fontSize = 12.sp); options.forEach { option -> Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(selected == option, onClick = { onSelect(option) }, colors = RadioButtonDefaults.colors(selectedColor = Purple, unselectedColor = Muted)); Text(option, color = Muted, fontSize = 11.sp) } } }
}
