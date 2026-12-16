package com.stitch.bank.tracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stitch.bank.tracker.data.CategoryEntity
import com.stitch.bank.tracker.data.TransactionEntity
import com.stitch.bank.tracker.ui.components.EmptyState
import com.stitch.bank.tracker.ui.components.TransactionItem
import com.stitch.bank.tracker.util.CurrencyFormatter
import java.util.Calendar

@Composable
fun HomeScreen(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    currencyCode: String,
    onShowAllClick: () -> Unit
) {
    val totalBalance = transactions.sumOf { if (it.isIncome) it.amount else -it.amount }
    val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
    val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
    val recentTransactions = transactions.take(5)
    val now = Calendar.getInstance()
    val monthTransactions = transactions.filter { tx ->
        Calendar.getInstance().apply { timeInMillis = tx.date }.let {
            it.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                it.get(Calendar.MONTH) == now.get(Calendar.MONTH)
        }
    }
    val monthIncome = monthTransactions.filter { it.isIncome }.sumOf { it.amount }
    val monthExpense = monthTransactions.filter { !it.isIncome }.sumOf { it.amount }
    val categoryById = categories.associateBy { it.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item { DashboardGreeting(transactions.size) }
        item { BalanceHeroCard(totalBalance, currencyCode) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OverviewMetric(
                    title = "إجمالي الدخل",
                    amount = totalIncome,
                    currencyCode = currencyCode,
                    icon = Icons.Default.ArrowDownward,
                    accent = Color(0xFF16845B),
                    modifier = Modifier.weight(1f)
                )
                OverviewMetric(
                    title = "إجمالي المصروفات",
                    amount = totalExpense,
                    currencyCode = currencyCode,
                    icon = Icons.Default.ArrowUpward,
                    accent = Color(0xFFD45B54),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item { MonthlyFlowCard(monthIncome, monthExpense, currencyCode) }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("آخر الحركات", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Text("أحدث المعاملات المسجلة", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onShowAllClick) { Text("عرض السجل") }
            }
        }
        if (recentTransactions.isEmpty()) {
            item { EmptyState(message = "لا توجد معاملات بعد. استخدم زر المزامنة لاستيراد الحركات البنكية.") }
        } else {
            items(recentTransactions) { transaction ->
                TransactionItem(
                    transaction = transaction,
                    category = transaction.categoryId?.let { categoryById[it] },
                    currencyCode = currencyCode
                )
            }
        }
    }
}

@Composable
private fun DashboardGreeting(transactionCount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("مرحباً بك", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("ملخصك المالي", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
            Text("$transactionCount معاملة مسجلة", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp))
        }
    }
}

@Composable
private fun BalanceHeroCard(balance: Double, currencyCode: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF102E50), Color(0xFF176B70)),
                        start = Offset(0f, 0f),
                        end = Offset(950f, 850f)
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("المصرف الذكي", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                        Text("صافي الحركة المالية", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Payments, contentDescription = null, tint = Color.White)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("إجمالي الرصيد التراكمي", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                    Text(
                        CurrencyFormatter.format(balance, currencyCode),
                        color = Color.White,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("محسوب من مجموع المعاملات المسجلة", color = Color.White.copy(alpha = 0.62f), fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun OverviewMetric(
    title: String,
    amount: Double,
    currencyCode: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            Text(
                CurrencyFormatter.format(amount, currencyCode),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MonthlyFlowCard(income: Double, expense: Double, currencyCode: String) {
    val net = income - expense
    val total = income + expense
    val incomeRatio = if (total > 0) (income / total).toFloat().coerceIn(0f, 1f) else 0.5f
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ملخص الشهر الحالي", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("مقارنة الدخل بالمصروفات", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
                Icon(Icons.Default.AutoGraph, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                FlowValue("الدخل", income, currencyCode, Color(0xFF16845B))
                FlowValue("المصروفات", expense, currencyCode, Color(0xFFD45B54))
            }
            Row(
                Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(Modifier.fillMaxHeight().weight(incomeRatio.coerceAtLeast(0.01f)).background(Color(0xFF16845B)))
                Box(Modifier.fillMaxHeight().weight((1f - incomeRatio).coerceAtLeast(0.01f)).background(Color(0xFFD45B54)))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("صافي التدفق", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Text(
                    CurrencyFormatter.format(net, currencyCode, signed = true),
                    color = if (net >= 0) Color(0xFF16845B) else Color(0xFFD45B54),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun FlowValue(label: String, amount: Double, currencyCode: String, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        Text(CurrencyFormatter.format(amount, currencyCode), color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
