package com.example.lab_app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

private val Ink = Color(0xFF211F22)
private val Muted = Color(0xFF8A8287)
private val Coral = Color(0xFFD9563B)
private val CoralLight = Color(0xFFFFB199)
private val Canvas = Color(0xFFF7F2EF)
private val Card = Color(0xFFFFFCFA)
private val CategoryColors = listOf(Coral, Color(0xFF68505E), Color(0xFFF2AE70), Color(0xFF9A7887))

data class Expense(val id: String, val title: String, val amountKopecks: Long, val category: String, val createdAt: Long = System.currentTimeMillis())

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = getSharedPreferences("pocket_log", Context.MODE_PRIVATE)
        val expenses = mutableStateListOf<Expense>().apply {
            try {
                val json = JSONArray(store.getString("items", "[]"))
                for (i in 0 until json.length()) {
                    val item = json.getJSONObject(i)
                    add(Expense(item.getString("id"), item.getString("title"), item.getLong("amount"), item.getString("category"), item.optLong("createdAt", 0L)))
                }
            } catch (_: Exception) { clear() }
        }
        fun persist() {
            val json = JSONArray()
            expenses.forEach { json.put(JSONObject().put("id", it.id).put("title", it.title).put("amount", it.amountKopecks).put("category", it.category).put("createdAt", it.createdAt)) }
            store.edit().putString("items", json.toString()).apply()
        }
        setContent {
            val scheme = lightColorScheme(primary = Coral, onPrimary = Color.White, secondary = Ink, background = Canvas, surface = Card, onSurface = Ink)
            MaterialTheme(colorScheme = scheme) {
                var splashVisible by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) { delay(2200); splashVisible = false }
                AnimatedContent(targetState = splashVisible, label = "launch-transition") { showSplash ->
                    if (showSplash) SplashScreen() else ExpenseScreen(expenses, ::persist)
                }
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "splash-gradient")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "gradient-phase"
    )
    val scale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "icon-pulse"
    )
    Box(
        Modifier.fillMaxSize().background(Color(0xFF211F22)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(310.dp)
                .alpha(0.62f + phase * 0.25f)
                .background(
                    Brush.sweepGradient(
                        listOf(Coral, Color(0xFFFFD1B7), Color(0xFF5C4149), CoralLight, Coral)
                    ),
                    CircleShape
                )
        )
        Image(
            painter = painterResource(R.drawable.splash_icon),
            contentDescription = "Иллюстрация приложения",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(218.dp)
                .scale(scale)
                .clip(RoundedCornerShape(34.dp))
        )
    }
}

@Composable
private fun ExpenseScreen(expenses: MutableList<Expense>, persist: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Еда") }
    var error by remember { mutableStateOf<String?>(null) }
    var showReports by remember { mutableStateOf(false) }
    var earlier by remember { mutableStateOf(false) }
    var day by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Expense?>(null) }
    if (selected != null) {
        AlertDialog(onDismissRequest = { selected = null }, title = { Text(selected!!.title) }, text = { Text("${selected!!.category} · ${selected!!.amountKopecks / 100} ₽\nДата: " + java.text.SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(java.util.Date(selected!!.createdAt))) }, confirmButton = { TextButton(onClick = { expenses.remove(selected); persist(); selected = null }) { Text("Удалить", color = Coral) } }, dismissButton = { TextButton(onClick = { selected = null }) { Text("Закрыть") } })
    }
    if (showReports) {
        Column(Modifier.fillMaxSize().background(Canvas).statusBarsPadding().padding(horizontal = 22.dp).padding(top = 20.dp)) {
            Button(
                onClick = { showReports = false },
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
            ) { Text("←  Журнал", fontWeight = FontWeight.Bold) }
            ReportsScreen(expenses)
        }
        return
    }
    val total = expenses.sumOf { it.amountKopecks }
    val formatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU")) }
    Scaffold(containerColor = Canvas) { insets ->
        Column(Modifier.fillMaxSize().padding(insets).padding(horizontal = 22.dp)) {
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("КАРМАННЫЙ ЖУРНАЛ", style = MaterialTheme.typography.labelMedium, color = Coral, fontWeight = FontWeight.Bold)
                Button(onClick = { showReports = true }, shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)) { Text("▥  Отчёты", fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(8.dp))
            Text("Расходы под\nконтролем.", style = MaterialTheme.typography.headlineLarge, color = Ink, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))
            Surface(shape = RoundedCornerShape(24.dp), color = Ink, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp)) {
                    Text("ВСЕГО ПОТРАЧЕНО", color = Color(0xFFFFC5B6), style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("${formatter.format(total / 100)}${if (total % 100 == 0L) "" else ",${(total % 100).toString().padStart(2, '0')}"} ₽", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Записей: ${expenses.size} · данные остаются на устройстве", color = Color(0xFFE7DDE0), style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Новая запись", style = MaterialTheme.typography.titleLarge, color = Ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = title, onValueChange = { title = it; error = null }, label = { Text("На что потратили?") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = amountText, onValueChange = { amountText = it.filter { c -> c.isDigit() || c == ',' || c == '.' }; error = null }, label = { Text("Сумма в рублях") }, suffix = { Text("₽") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { listOf("Еда", "Транспорт", "Дом", "Другое").forEach { option -> FilterChip(selected = category == option, onClick = { category = option }, label = { Text(option) }) } }
            Row { FilterChip(selected = !earlier, onClick = { earlier = false }, label = { Text("Сегодня") }); FilterChip(selected = earlier, onClick = { earlier = true }, label = { Text("Ранее") }) }
            if (earlier) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("ДД" to day, "ММ" to month, "ГГГГ" to year).forEachIndexed { index, pair ->
                    OutlinedTextField(pair.second, { value -> val digits = value.filter(Char::isDigit); when(index) { 0 -> day = digits.take(2); 1 -> month = digits.take(2); else -> year = digits.take(4) } }, label = { Text(pair.first) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(onClick = {
                when (val result = validateExpense(title, amountText)) {
                    is ExpenseInputResult.Rejected -> error = when (result.reason) {
                        Reason.EMPTY_TITLE -> "Добавьте название покупки"
                        Reason.INVALID_AMOUNT -> "Введите сумму от 0,01 до 1 000 000 ₽"
                    }
                    is ExpenseInputResult.Accepted -> {
                        val stamp = if (earlier) runCatching {
                            val d = day.toInt()
                            val m = month.toInt()
                            val y = year.toInt()
                            require(m in 1..12 && d in 1..31 && y in 1900..2100)
                            val cal = java.util.Calendar.getInstance()
                            cal.isLenient = false
                            cal.set(y, m - 1, d, 12, 0, 0)
                            val chosen = cal.timeInMillis
                            require(chosen <= System.currentTimeMillis())
                            chosen
                        }.getOrElse { error = "Введите существующую дату в формате ДД ММ ГГГГ"; return@Button } else System.currentTimeMillis()
                        expenses.add(0, Expense(UUID.randomUUID().toString(), result.title, result.amountKopecks, category, stamp))
                        persist()
                        title = ""
                        amountText = ""
                        error = null
                    }
                }
            }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Color.White)) { Text("Сохранить расход") }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Последние расходы", style = MaterialTheme.typography.titleLarge, color = Ink, fontWeight = FontWeight.SemiBold)
                if (expenses.isNotEmpty()) TextButton(onClick = { expenses.clear(); persist() }) { Text("Очистить", color = Coral) }
            }
            if (expenses.isEmpty()) Text("Здесь появятся покупки. Записи хранятся только на этом устройстве.", color = Muted, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
            else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(expenses, key = { it.id }) { expense ->
                    Surface(onClick = { selected = expense }, shape = RoundedCornerShape(16.dp), color = Card, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text(expense.title, color = Ink, fontWeight = FontWeight.Medium); Text(expense.category, color = Muted, style = MaterialTheme.typography.bodySmall) }
                            Text("${formatter.format(expense.amountKopecks / 100)}${if (expense.amountKopecks % 100 == 0L) "" else ",${(expense.amountKopecks % 100).toString().padStart(2, '0')}"} ₽", color = Coral, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
