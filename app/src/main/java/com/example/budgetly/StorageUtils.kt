package com.example.budgetly
import android.content.Context
import android.widget.Toast
import java.io.IOException

fun backupTransactionsToFile(context: Context, filename: String, data: String) {
    try {
        context.openFileOutput(filename, Context.MODE_PRIVATE).use {
            it.write(data.toByteArray())
        }
        Toast.makeText(context, "Backup successful!", Toast.LENGTH_SHORT).show()
    } catch (e: IOException) {
        e.printStackTrace()
        Toast.makeText(context, "Backup failed!", Toast.LENGTH_SHORT).show()
    }
}

fun getAllExpenseTransactions(context: Context): String {
    val sharedPref = context.getSharedPreferences("Expense", Context.MODE_PRIVATE)
    val allKeys = sharedPref.all
    val grouped = mutableMapOf<String, MutableList<String>>()

    allKeys.forEach { (key, value) ->
        val parts = key.split("_")
        if (parts.size >= 2) {
            val category = parts[0]
            grouped.putIfAbsent(category, mutableListOf())
            grouped[category]?.add("$key: $value")
        }
    }

    val builder = StringBuilder()
    grouped.forEach { (category, records) ->
        builder.append("$category:\n")
        records.forEach { builder.append("  $it\n") }
    }

    return builder.toString()
}

fun readBackupFile(context: Context, filename: String): String {
    return try {
        context.openFileInput(filename).bufferedReader().use { it.readText() }
    } catch (e: IOException) {
        e.printStackTrace()
        "Failed to read file."
    }
}