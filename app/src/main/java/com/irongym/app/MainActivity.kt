package com.irongym.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Bg = Color(0xFF090A0D)
private val CardBg = Color(0xFF17191F)
private val Red = Color(0xFFFF252D)
private val White = Color(0xFFF7F7F8)
private val Muted = Color(0xFF9B9DA5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IronGymApp() }
    }
}

private enum class Page(val label: String) {
    HOME("Início"), WORKOUT("Treino"), FOOD("Nutrição"), PROGRESS("Evolução"), PROFILE("Perfil")
}

@Composable
fun IronGymApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Red, background = Bg, surface = CardBg, onBackground = White, onSurface = White)) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF111216)) {
                    listOf(Page.HOME to Icons.Default.Home, Page.WORKOUT to Icons.Default.FitnessCenter,
                        Page.FOOD to Icons.Default.Restaurant, Page.PROGRESS to Icons.Default.ShowChart,
                        Page.PROFILE to Icons.Default.Person).forEach { (p, icon) ->
                        NavigationBarItem(selected = page == p, onClick = { page = p },
                            icon = { Icon(icon, null) }, label = { Text(p.label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Red, selectedTextColor = Red,
                                indicatorColor = Color(0xFF35171B), unselectedIconColor = Muted, unselectedTextColor = Muted))
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (page) {
                    Page.HOME -> HomePage({ page = Page.WORKOUT }, { page = Page.FOOD })
                    Page.WORKOUT -> WorkoutPage()
                    Page.FOOD -> FoodPage()
                    Page.PROGRESS -> ProgressPage()
                    Page.PROFILE -> ProfilePage()
                }
            }
        }
    }
}

@Composable private fun PageContent(content: @Composable ColumnScope.() -> Unit) {
    LazyColumn(Modifier.fillMaxSize().background(Bg), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) { item { Column(verticalArrangement = Arrangement.spacedBy(13.dp), content = content) } }
}
@Composable private fun Heading(kicker: String, title: String) {
    Column { Text(kicker.uppercase(), color = Red, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text(title, color = White, fontSize = 27.sp, fontWeight = FontWeight.Black) }
}
@Composable private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardBg)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp), content = content)
    }
}
@Composable private fun Avatar(size: Int) {
    Image(painterResource(R.drawable.profile_user), "Foto de perfil", contentScale = ContentScale.Crop,
        modifier = Modifier.size(size.dp).clip(CircleShape))
}
@Composable private fun Action(text: String, onClick: () -> Unit) {
    Button(onClick, Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(
        containerColor = Red, contentColor = Color(0xFF17191F)),
        shape = RoundedCornerShape(12.dp)) { Text(text, color = Color(0xFF17191F), fontWeight = FontWeight.ExtraBold) }
}
@Composable private fun HomePage(onWorkout: () -> Unit, onFood: () -> Unit) {
    PageContent {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("IRON GYM", color = White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("SEU CENTRO DE TREINAMENTO", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
            }
            Avatar(52)
        }
        Text("Bora evoluir hoje? 💪", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Panel {
            Text("TREINO DE HOJE", color = Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("Peito + Tríceps", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("6 exercícios • 21 séries", color = Muted, fontSize = 14.sp)
            Action("INICIAR TREINO  ▶", onWorkout)
        }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalFireDepartment, null, tint = Red, modifier = Modifier.size(25.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("META DIÁRIA", color = Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Acompanhe suas calorias na área de Nutrição.", color = Muted, fontSize = 12.sp)
                }
            }
        }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WaterDrop, null, tint = Red, modifier = Modifier.size(25.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("HIDRATAÇÃO", color = Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Registre sua ingestão de água.", color = Muted, fontSize = 12.sp)
                }
                TextButton(onClick = onFood) { Text("REGISTRAR", color = Red, fontWeight = FontWeight.Bold) }
            }
        }
        Panel {
            Text("ATALHOS", color = Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Row(Modifier.fillMaxWidth().clickable(onClick = onWorkout).padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FitnessCenter, null, tint = Red)
                Spacer(Modifier.width(12.dp))
                Text("Meus treinos", color = White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, null, tint = Muted)
            }
            HorizontalDivider(color = Color.DarkGray)
            Row(Modifier.fillMaxWidth().clickable(onClick = onFood).padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Restaurant, null, tint = Red)
                Spacer(Modifier.width(12.dp))
                Text("Diário nutricional", color = White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, null, tint = Muted)
            }
        }
    }
}
private data class GymExercise(val name: String, val sets: String, val reps: String)
private data class GymWorkout(val name: String, val exercises: List<GymExercise>)

private fun defaultWorkouts() = listOf(GymWorkout("Peito + Tríceps", listOf(
    GymExercise("Supino reto", "4", "8–12"), GymExercise("Supino inclinado", "4", "8–12"),
    GymExercise("Crucifixo na polia", "3", "12–15"), GymExercise("Tríceps corda", "4", "10–12"),
    GymExercise("Tríceps francês", "3", "10–12"), GymExercise("Paralelas", "3", "12–15")
)))

private fun loadWorkouts(context: android.content.Context): List<GymWorkout> {
    val raw = context.getSharedPreferences("iron_gym_data", 0).getString("workouts", null) ?: return defaultWorkouts()
    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i); val exs = obj.getJSONArray("exercises")
            GymWorkout(obj.getString("name"), (0 until exs.length()).map { j ->
                val ex = exs.getJSONObject(j); GymExercise(ex.getString("name"), ex.getString("sets"), ex.getString("reps"))
            })
        }.ifEmpty { defaultWorkouts() }
    } catch (_: Exception) { defaultWorkouts() }
}

private fun saveWorkouts(context: android.content.Context, workouts: List<GymWorkout>) {
    val arr = JSONArray()
    workouts.forEach { w ->
        val exs = JSONArray()
        w.exercises.forEach { ex -> exs.put(JSONObject().put("name", ex.name).put("sets", ex.sets).put("reps", ex.reps)) }
        arr.put(JSONObject().put("name", w.name).put("exercises", exs))
    }
    context.getSharedPreferences("iron_gym_data", 0).edit().putString("workouts", arr.toString()).apply()
}

@Composable private fun WorkoutPage() {
    val context = LocalContext.current
    var workouts by remember { mutableStateOf(loadWorkouts(context)) }
    var selected by remember { mutableIntStateOf(0) }
    var completed by remember { mutableStateOf(setOf<String>()) }
    var rest by remember { mutableIntStateOf(90) }
    var showWorkout by remember { mutableStateOf(false) }
    var showExercise by remember { mutableStateOf(false) }
    var workoutName by remember { mutableStateOf("") }
    var exerciseName by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("10–12") }
    LaunchedEffect(workouts) { saveWorkouts(context, workouts) }
    if (selected !in workouts.indices) selected = 0
    val current = workouts.getOrNull(selected)
    PageContent {
        Heading("Planejamento e registro", "Meus treinos")
        Text("SUAS DIVISÕES", color = Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        workouts.forEachIndexed { i, w ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected == i, { selected = i; completed = emptySet() }, label = { Text(w.name) })
            }
        }
        Action("＋ CRIAR NOVO TREINO") { workoutName = ""; showWorkout = true }
        if (current != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(current.name, color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(current.exercises.size.toString() + " exercícios", color = Muted)
                }
                TextButton(onClick = { workouts = workouts.filterIndexed { i, _ -> i != selected }; selected = 0; completed = emptySet() }) { Text("EXCLUIR TREINO", color = Red) }
            }
            Panel {
                Text("PROGRESSO", color = Red, fontWeight = FontWeight.Bold)
                Text(completed.size.toString() + " de " + current.exercises.size + " concluídos", color = White, fontSize = 18.sp)
                LinearProgressIndicator(progress = { if (current.exercises.isEmpty()) 0f else completed.size.toFloat() / current.exercises.size }, modifier = Modifier.fillMaxWidth(), color = Red)
            }
            Action("＋ ADICIONAR EXERCÍCIO") { exerciseName = ""; sets = "3"; reps = "10–12"; showExercise = true }
            current.exercises.forEachIndexed { i, ex ->
                val key = selected.toString() + ":" + i.toString()
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(key in completed, { checked -> completed = if (checked) completed + key else completed - key }, colors = CheckboxDefaults.colors(checkedColor = Red))
                        Column(Modifier.weight(1f)) {
                            Text(ex.name, color = White, fontWeight = FontWeight.Bold)
                            Text(ex.sets + " séries • " + ex.reps + " reps", color = Muted, fontSize = 12.sp)
                        }
                        IconButton(onClick = {
                            workouts = workouts.toMutableList().also { it[selected] = current.copy(exercises = current.exercises.filterIndexed { index, _ -> index != i }) }
                            completed = emptySet()
                        }) { Icon(Icons.Default.DeleteOutline, "Excluir exercício", tint = Red) }
                    }
                }
            }
            Panel {
                Text("DESCANSO ENTRE SÉRIES", color = Red, fontWeight = FontWeight.Bold)
                Text(rest.toString() + " segundos", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { rest = (rest - 15).coerceAtLeast(0) }) { Text("-15s") }
                    Button(onClick = { rest += 15 }, colors = ButtonDefaults.buttonColors(containerColor = Red, contentColor = White)) { Text("+15s") }
                    OutlinedButton(onClick = { rest = 90 }) { Text("Reset") }
                }
            }
        }
    }
    if (showWorkout) AlertDialog(
        onDismissRequest = { showWorkout = false }, title = { Text("Criar treino", color = White) },
        text = { OutlinedTextField(workoutName, { workoutName = it }, label = { Text("Nome: Treino A, Costas, Pernas...") }) },
        confirmButton = { TextButton(onClick = { if (workoutName.isNotBlank()) { workouts = workouts + GymWorkout(workoutName.trim(), emptyList()); selected = workouts.lastIndex; completed = emptySet(); showWorkout = false } }) { Text("CRIAR", color = Red) } },
        dismissButton = { TextButton(onClick = { showWorkout = false }) { Text("CANCELAR") } }, containerColor = CardBg
    )
    if (showExercise) AlertDialog(
        onDismissRequest = { showExercise = false }, title = { Text("Adicionar exercício", color = White) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(exerciseName, { exerciseName = it }, label = { Text("Nome do exercício") })
            OutlinedTextField(sets, { sets = it.filter(Char::isDigit) }, label = { Text("Séries") })
            OutlinedTextField(reps, { reps = it }, label = { Text("Repetições (ex.: 8–12)") })
        } },
        confirmButton = { TextButton(onClick = {
            if (current != null && exerciseName.isNotBlank() && (sets.toIntOrNull() ?: 0) > 0 && reps.isNotBlank()) {
                workouts = workouts.toMutableList().also { it[selected] = current.copy(exercises = current.exercises + GymExercise(exerciseName.trim(), sets, reps.trim())) }
                showExercise = false
            }
        }) { Text("ADICIONAR", color = Red) } },
        dismissButton = { TextButton(onClick = { showExercise = false }) { Text("CANCELAR") } }, containerColor = CardBg
    )
}
@Composable private fun FoodPage() {
    var water by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var kcal by remember { mutableStateOf("") }
    var total by remember { mutableIntStateOf(0) }
    var meals by remember { mutableStateOf(listOf<String>()) }
    PageContent {
        Heading("Alimentação e hidratação", "Nutrição")
        Panel { Text("CALORIAS REGISTRADAS", color = Red, fontWeight = FontWeight.Bold); Text("$total kcal", color = White, fontSize = 30.sp, fontWeight = FontWeight.Black)
            Text("Some as refeições que você registrar.", color = Muted, fontSize = 11.sp) }
        Panel { Text("HIDRATAÇÃO", color = Red, fontWeight = FontWeight.Bold); Text("$water ml", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { water = (water - 250).coerceAtLeast(0) }) { Text("-250 ml") }
                Button(onClick = { water += 250 }, colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("+250 ml") }
            } }
        Panel { Text("ADICIONAR REFEIÇÃO", color = Red, fontWeight = FontWeight.Bold)
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Alimento / refeição") })
            OutlinedTextField(kcal, { kcal = it }, Modifier.fillMaxWidth(), label = { Text("Calorias (kcal)") })
            Action("ADICIONAR REFEIÇÃO") {
                val v = kcal.toIntOrNull()
                if (name.isNotBlank() && v != null && v >= 0) { total += v; meals = meals + "$name • $v kcal"; name = ""; kcal = "" }
            } }
        Panel { Text("REFEIÇÕES REGISTRADAS", color = Red, fontWeight = FontWeight.Bold)
            if (meals.isEmpty()) Text("Nenhuma refeição registrada ainda.", color = Muted)
            meals.forEach { Text("• $it", color = White, fontSize = 12.sp) } }
        Text("Use os valores nutricionais dos alimentos e porções que você realmente consumiu. Isto não é uma prescrição nutricional.", color = Muted, fontSize = 10.sp)
    }
}
@Composable private fun ProgressPage() {
    var weight by remember { mutableStateOf("") }
    var entries by remember { mutableStateOf(listOf<String>()) }
    PageContent {
        Heading("Acompanhe seus resultados", "Evolução")
        Panel { Text("PESO CORPORAL", color = Red, fontWeight = FontWeight.Bold)
            OutlinedTextField(weight, { weight = it }, label = { Text("Peso atual (kg)") }, modifier = Modifier.fillMaxWidth())
            Action("SALVAR REGISTRO") {
                val v = weight.replace(",", ".").toFloatOrNull()
                if (v != null && v in 20f..400f) { entries = listOf("$v kg — registro salvo") + entries; weight = "" }
            } }
        Panel { Text("HISTÓRICO", color = Red, fontWeight = FontWeight.Bold)
            if (entries.isEmpty()) Text("Seus registros aparecerão aqui.", color = Muted)
            entries.forEach { Text(it, color = White, fontSize = 13.sp) } }
    }
}
@Composable private fun ProfilePage() {
    var name by remember { mutableStateOf("Luiz") }
    var goal by remember { mutableStateOf("Hipertrofia") }
    PageContent {
        Heading("Sua conta", "Perfil")
        Panel { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Avatar(112) }
            Text(name, color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text("IRON GYM MEMBER", color = Red, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally)) }
        Panel { Text("DADOS DO PERFIL", color = Red, fontWeight = FontWeight.Bold)
            OutlinedTextField(name, { name = it }, label = { Text("Nome") }, modifier = Modifier.fillMaxWidth())
            Text("Objetivo", color = Muted, fontSize = 12.sp)
            listOf("Hipertrofia", "Força", "Condicionamento", "Saúde geral").forEach {
                Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(goal == it, { goal = it }, colors = RadioButtonDefaults.colors(selectedColor = Red)); Text(it, color = White) }
            }
        }
        Panel { Text("SOBRE", color = Red, fontWeight = FontWeight.Bold)
            Text("IRON GYM • Seu treino, sua evolução.", color = White)
            Text("Versão inicial. Os registros ainda são temporários e podem ser perdidos ao fechar o app.", color = Muted, fontSize = 11.sp)
        }
    }
}
