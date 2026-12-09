package com.example.lab_app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

private val ReportInk = Color(0xFF211F22)
private val ReportMuted = Color(0xFF8A8287)
private val ReportCoral = Color(0xFFD9563B)
private val ReportCard = Color(0xFF211F22)
private val ReportCardText = Color(0xFFFFF8F5)
private val ReportTrack = Color(0xFF494247)
private val ReportColors = listOf(ReportCoral, Color(0xFF68505E), Color(0xFFF2AE70), Color(0xFF9A7887))

@Composable
fun ReportsScreen(expenses: List<Expense>) {
    var period by remember { mutableStateOf("30 дней") }
    val now = System.currentTimeMillis()
    val days = when (period) { "7 дней" -> 7; "30 дней" -> 30; else -> Int.MAX_VALUE }
    val filtered = expenses.filter { days == Int.MAX_VALUE || it.createdAt >= now - days * 86_400_000L }
    val total = filtered.sumOf { it.amountKopecks }
    val formatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU")) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(Color(0xFFF7F2EF)).padding(20.dp)) {
        Text("Отчёты", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = ReportInk)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("7 дней", "30 дней", "Всё время").forEach { label ->
                FilterChip(selected = period == label, onClick = { period = label }, label = { Text(label) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ReportCoral, selectedLabelColor = Color.White))
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Всего: ${formatter.format(total / 100)} ₽ · ${filtered.size} покупок", fontWeight = FontWeight.SemiBold, color = ReportInk)
        Spacer(Modifier.height(16.dp))
        Text("Расходы по категориям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ReportInk)
        val categories = listOf("Еда", "Транспорт", "Дом", "Другое").map { name -> name to filtered.filter { it.category == name }.sumOf { it.amountKopecks } }
        categories.forEachIndexed { index, (name, amount) ->
            val share = if (total == 0L) 0f else amount.toFloat() / total
            Surface(
                color = ReportCard,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(name, color = ReportCardText)
                        Text("${formatter.format(amount / 100)} ₽ · ${(share * 100).toInt()}%", color = Color(0xFFFFC5B6))
                    }
                    Spacer(Modifier.height(7.dp))
                    Box(Modifier.fillMaxWidth().height(9.dp).background(ReportTrack, RoundedCornerShape(8.dp))) {
                        Box(Modifier.fillMaxWidth(share).fillMaxHeight().background(ReportColors[index], RoundedCornerShape(8.dp)))
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Крупнейшие покупки", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ReportInk)
        val largest = filtered.sortedByDescending { it.amountKopecks }.take(3)
        if (largest.isEmpty()) Text("За выбранный период покупок нет", color = ReportMuted, modifier = Modifier.padding(top = 8.dp))
        largest.forEach { expense ->
            Surface(color = ReportCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(top = 7.dp)) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${expense.title} · ${expense.category}", color = ReportCardText)
                    Text("${formatter.format(expense.amountKopecks / 100)} ₽", color = ReportCoral, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Динамика за последние 7 дней", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ReportInk)
        val daily = (6 downTo 0).map { offset ->
            val start = now - (offset + 1) * 86_400_000L
            val end = now - offset * 86_400_000L
            filtered.filter { it.createdAt in start until end }.sumOf { it.amountKopecks }
        }
        val maxDaily = (daily.maxOrNull() ?: 0L).coerceAtLeast(1L).toFloat()
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().height(100.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
            daily.forEach { amount ->
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Bottom) {
                    Box(Modifier.fillMaxWidth().fillMaxHeight((amount.toFloat() / maxDaily).coerceAtLeast(0.04f)).background(ReportColors[0], RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("7 дней назад", color = ReportMuted, style = MaterialTheme.typography.labelSmall)
            Text("Сегодня", color = ReportMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}
