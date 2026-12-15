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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
@Composable private fun WorkoutPage() {
    val exercises = listOf("Supino reto" to "4 séries • 8–12 reps", "Supino inclinado" to "4 séries • 8–12 reps",
        "Crucifixo na polia" to "3 séries • 12–15 reps", "Tríceps corda" to "4 séries • 10–12 reps",
        "Tríceps francês" to "3 séries • 10–12 reps", "Paralelas" to "3 séries • 12–15 reps")
    var done by remember { mutableStateOf(setOf<Int>()) }
    var rest by remember { mutableIntStateOf(60) }
    PageContent {
        Heading("Planejamento e registro", "Meus treinos")
        Panel { Text("PEITO + TRÍCEPS", color = Red, fontWeight = FontWeight.Bold); Text("${done.size} de ${exercises.size} concluídos", color = White, fontSize = 18.sp)
            LinearProgressIndicator(progress = { done.size / exercises.size.toFloat() }, modifier = Modifier.fillMaxWidth(), color = Red) }
        exercises.forEachIndexed { i, ex -> Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(i in done, { done = if (it) done + i else done - i }, colors = CheckboxDefaults.colors(checkedColor = Red))
                Column(Modifier.weight(1f)) { Text(ex.first, color = White, fontWeight = FontWeight.Bold); Text(ex.second, color = Muted, fontSize = 11.sp) }
                Icon(Icons.Default.FitnessCenter, null, tint = Red)
            }
        } }
        Panel { Text("DESCANSO ENTRE SÉRIES", color = Red, fontWeight = FontWeight.Bold)
            Text("$rest segundos", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { rest = (rest - 15).coerceAtLeast(0) }) { Text("-15s") }
                Button(onClick = { rest += 15 }, colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("+15s") }
                OutlinedButton(onClick = { rest = 60 }) { Text("Reset") }
            }
            Text("Ajuste o descanso conforme o exercício.", color = Muted, fontSize = 10.sp)
        }
    }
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
