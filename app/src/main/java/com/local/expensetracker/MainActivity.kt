package com.local.expensetracker

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

private val BgDark = Color(0xFF0F1117)
private val CardDark = Color(0xFF1A1D27)
private val CardBorder = Color(0xFF282C3A)
private val TextPrimary = Color(0xFFF3F4F6)
private val TextMuted = Color(0xFF9CA3AF)

private val FunColor = Color(0xFFF59E0B)
private val NeedColor = Color(0xFF10B981)
private val TravelColor = Color(0xFF38BDF8)
private val AccentIndigo = Color(0xFF6366F1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = AccentIndigo,
                    background = BgDark,
                    surface = CardDark,
                    onBackground = TextPrimary,
                    onSurface = TextPrimary
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgDark
                ) {
                    ExpenseTrackerScreen()
                }
            }
        }
    }
}

private fun formatInr(amount: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

private fun categoryColor(category: ExpenseCategory): Color = when (category) {
    ExpenseCategory.FUN -> FunColor
    ExpenseCategory.NEED -> NeedColor
    ExpenseCategory.TRAVEL -> TravelColor
}

private fun categoryIcon(category: ExpenseCategory): ImageVector = when (category) {
    ExpenseCategory.FUN -> Icons.Rounded.SportsEsports
    ExpenseCategory.NEED -> Icons.Rounded.ShoppingBag
    ExpenseCategory.TRAVEL -> Icons.Rounded.DirectionsCar
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseTrackerScreen() {
    val context = LocalContext.current
    var expenses by remember { mutableStateOf(ExpenseStorage.load(context)) }
    var selectedFilter by remember { mutableStateOf<ExpenseCategory?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }

    val funTotal = remember(expenses) {
        expenses.filter { it.category == ExpenseCategory.FUN }.sumOf { it.amount }
    }
    val needTotal = remember(expenses) {
        expenses.filter { it.category == ExpenseCategory.NEED }.sumOf { it.amount }
    }
    val travelTotal = remember(expenses) {
        expenses.filter { it.category == ExpenseCategory.TRAVEL }.sumOf { it.amount }
    }
    val grandTotal = funTotal + needTotal + travelTotal

    val filteredExpenses = remember(expenses, selectedFilter) {
        val list = if (selectedFilter == null) {
            expenses
        } else {
            expenses.filter { it.category == selectedFilter }
        }
        list.asReversed()
    }

    Scaffold(
        containerColor = BgDark,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = AccentIndigo,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                icon = { Icon(Icons.Rounded.Add, contentDescription = "Add") },
                text = { Text("Add Expense", fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Kharcha",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Offline • Saved only on your phone",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
                Surface(
                    color = CardDark,
                    shape = CircleShape,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Local Only",
                            tint = NeedColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Grand Total Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF312E81), Color(0xFF4F46E5))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Total Spending",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatInr(grandTotal),
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${expenses.size} ${if (expenses.size == 1) "record" else "records"} saved locally",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category Totals Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryStatCard(
                    modifier = Modifier.weight(1f),
                    category = ExpenseCategory.FUN,
                    total = funTotal,
                    selected = selectedFilter == ExpenseCategory.FUN,
                    onClick = {
                        selectedFilter = if (selectedFilter == ExpenseCategory.FUN) null else ExpenseCategory.FUN
                    }
                )
                CategoryStatCard(
                    modifier = Modifier.weight(1f),
                    category = ExpenseCategory.NEED,
                    total = needTotal,
                    selected = selectedFilter == ExpenseCategory.NEED,
                    onClick = {
                        selectedFilter = if (selectedFilter == ExpenseCategory.NEED) null else ExpenseCategory.NEED
                    }
                )
                CategoryStatCard(
                    modifier = Modifier.weight(1f),
                    category = ExpenseCategory.TRAVEL,
                    total = travelTotal,
                    selected = selectedFilter == ExpenseCategory.TRAVEL,
                    onClick = {
                        selectedFilter = if (selectedFilter == ExpenseCategory.TRAVEL) null else ExpenseCategory.TRAVEL
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Filter Row + History Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedFilter == null) "Recent History" else "${selectedFilter!!.label} History",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                if (selectedFilter != null) {
                    Text(
                        text = "Show All",
                        fontSize = 13.sp,
                        color = AccentIndigo,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { selectedFilter = null }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Expense List
            if (filteredExpenses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = TextMuted.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No expenses yet",
                            color = TextMuted,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Tap + Add Expense to record one",
                            color = TextMuted.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(filteredExpenses, key = { it.id }) { item ->
                        ExpenseRowCard(
                            item = item,
                            onDelete = {
                                val updated = expenses.filterNot { it.id == item.id }
                                expenses = updated
                                ExpenseStorage.save(context, updated)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddExpenseSheet(
            onDismiss = { showAddSheet = false },
            onSave = { amount, category, date, note ->
                val newItem = ExpenseItem(
                    amount = amount,
                    category = category,
                    date = date,
                    note = note
                )
                val updated = expenses + newItem
                expenses = updated
                ExpenseStorage.save(context, updated)
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun CategoryStatCard(
    modifier: Modifier = Modifier,
    category: ExpenseCategory,
    total: Long,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = categoryColor(category)
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.18f) else CardDark,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (selected) accent else CardBorder
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = category.label,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = category.label,
                fontSize = 12.sp,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formatInr(total),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ExpenseRowCard(
    item: ExpenseItem,
    onDelete: () -> Unit
) {
    val accent = categoryColor(item.category)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardDark,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(item.category),
                    contentDescription = item.category.label,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (item.note.isNotBlank()) item.note else item.category.label,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.category.label} • ${item.date}",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Text(
                text = formatInr(item.amount),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExpenseSheet(
    onDismiss: () -> Unit,
    onSave: (amount: Long, category: ExpenseCategory, date: String, note: String) -> Unit
) {
    val context = LocalContext.current
    val today = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.NEED) }
    var dateText by remember { mutableStateOf(today) }
    var noteText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val openDatePicker = {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                dateText = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardDark
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Add Expense",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it.filter { ch -> ch.isDigit() }
                    errorText = null
                },
                label = { Text("Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Category",
                fontSize = 13.sp,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExpenseCategory.entries.forEach { cat ->
                    val accent = categoryColor(cat)
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label) },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(cat),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = accent,
                            selectedLeadingIconColor = accent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = dateText,
                onValueChange = { dateText = it },
                label = { Text("Date (YYYY-MM-DD)") },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = openDatePicker) {
                        Icon(Icons.Rounded.CalendarToday, contentDescription = "Pick Date")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            if (errorText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorText!!,
                    color = Color(0xFFF87171),
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    val amount = amountText.toLongOrNull()
                    if (amount == null || amount <= 0L) {
                        errorText = "Please enter a valid amount."
                    } else {
                        onSave(amount, selectedCategory, dateText.ifBlank { today }, noteText.trim())
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo)
            ) {
                Text("Save Expense", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
