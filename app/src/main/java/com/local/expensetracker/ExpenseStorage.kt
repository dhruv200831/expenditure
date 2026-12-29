package com.local.expensetracker

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

enum class ExpenseCategory(val label: String) {
    FUN("Fun"),
    NEED("Need"),
    TRAVEL("Travel")
}

data class ExpenseItem(
    val id: String = UUID.randomUUID().toString(),
    val amount: Long,
    val category: ExpenseCategory,
    val date: String,
    val note: String = ""
)

/**
 * Stores all expenses in the app's private internal storage (expenses.json).
 * No server, no internet, stays strictly on the device.
 */
object ExpenseStorage {
    private const val FILE_NAME = "expenses.json"

    fun load(context: Context): List<ExpenseItem> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()
        return try {
            val raw = file.readText(Charsets.UTF_8)
            val arr = JSONArray(raw)
            val items = mutableListOf<ExpenseItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val catName = obj.optString("category", ExpenseCategory.NEED.name)
                val category = ExpenseCategory.entries.find { it.name == catName }
                    ?: ExpenseCategory.NEED
                items.add(
                    ExpenseItem(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        amount = obj.optLong("amount", 0L),
                        category = category,
                        date = obj.optString("date", ""),
                        note = obj.optString("note", "")
                    )
                )
            }
            items
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, items: List<ExpenseItem>) {
        val arr = JSONArray()
        for (item in items) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("amount", item.amount)
            obj.put("category", item.category.name)
            obj.put("date", item.date)
            obj.put("note", item.note)
            arr.put(obj)
        }
        val file = File(context.filesDir, FILE_NAME)
        file.writeText(arr.toString(), Charsets.UTF_8)
    }
}
