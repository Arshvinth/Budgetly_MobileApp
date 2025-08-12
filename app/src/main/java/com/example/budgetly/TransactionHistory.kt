package com.example.budgetly

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgetly.adapters.TransactionAdapter
import com.example.budgetly.models.TransactionItem
import android.Manifest


class TransactionHistory : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        window.statusBarColor = ContextCompat.getColor(this, R.color.AppBlue)

        setContentView(R.layout.activity_transaction_history)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.TransactionHistory)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //Backup expenses - Internal Storage
        val backupButton: Button = findViewById(R.id.backupBtn)

        backupButton.setOnClickListener {
            val expenseData = getAllExpenseTransactions(this)
            backupTransactionsToFile(this, "expense_backup.txt", expenseData)
            createNotificationChannel();
            showBackupNotification();
        }

        recyclerView = findViewById(R.id.TransactionsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val transactions = loadAllTransactions()
        adapter = TransactionAdapter(transactions)
        recyclerView.adapter = adapter

        val BudgetTab: ImageButton = findViewById(R.id.BudgetTab);
        BudgetTab.setOnClickListener{
            val intent = Intent(this, Budget::class.java);
            startActivity(intent);
        }

        val SavingsTab: ImageButton = findViewById(R.id.SavingsTab);
        SavingsTab.setOnClickListener{
            val intent = Intent(this, Savings::class.java);
            startActivity(intent);
        }

        val HomeTab: ImageButton = findViewById(R.id.HomeTab);
        HomeTab.setOnClickListener{
            val intent = Intent(this, HomePage::class.java);
            startActivity(intent);
        }

        val BackBtnTH: ImageButton = findViewById(R.id.BackBtnTH)
        BackBtnTH.setOnClickListener {
            val intent = Intent(this, HomePage::class.java)
            startActivity(intent)
        }
    }
    private fun loadAllTransactions(): List<TransactionItem> {
        val allTransactions = mutableListOf<TransactionItem>()

        val incomePref = getSharedPreferences("Income", MODE_PRIVATE)
        val expensePref = getSharedPreferences("Expense", MODE_PRIVATE)

        // Load Income Records
        val incomeCategories = listOf("Salary", "Business", "Other")
        for (category in incomeCategories) {
            val count = incomePref.getInt("${category}_count", 0)
            for (i in 0 until count) {
                val title = incomePref.getString("${category}_${i}_Title", "") ?: ""
                val amount = incomePref.getString("${category}_${i}_Amount", "") ?: ""
                val date = incomePref.getString("${category}_${i}_Date", "") ?: ""
                allTransactions.add(TransactionItem(title, amount, date, category, "Income"))
            }
        }
        // Load Expense Records
        val expenseCategories = listOf("Food", "Transport", "Entertainment", "Bills", "Other")
        for (category in expenseCategories) {
            val count = expensePref.getInt("${category.lowercase()}_count", 0)
            for (i in 0 until count) {
                val title = expensePref.getString("${category.lowercase()}_${i}_Title", "") ?: ""
                val amount = expensePref.getString("${category.lowercase()}_${i}_Amount", "") ?: ""
                val date = expensePref.getString("${category.lowercase()}_${i}_Date", "") ?: ""
                allTransactions.add(TransactionItem(title, amount, date, category, "Expense"))
            }
        }

        return allTransactions
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "backup_channel",
                "Backup Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Shows notifications after successful backup"
            }

            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun showBackupNotification() {
        // Only show notification if permission is granted
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED) {

            val builder = NotificationCompat.Builder(this, "backup_channel")
                .setSmallIcon(android.R.drawable.stat_notify_sync) // Use your icon
                .setContentTitle("Backup Successful")
                .setContentText("Expenses backed up successfully.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)

            with(NotificationManagerCompat.from(this)) {
                notify(2001, builder.build())
            }

        } else {
            Toast.makeText(this, "Notification permission not granted", Toast.LENGTH_SHORT).show()
        }
    }
}