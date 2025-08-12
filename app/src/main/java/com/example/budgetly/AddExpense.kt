package com.example.budgetly

import android.app.DatePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddExpense : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = ContextCompat.getColor(this, R.color.AppBlue)
        setContentView(R.layout.activity_add_expense)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.AddIncome)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //EditTexts
        val estTitleE: EditText = findViewById(R.id.estTitleE)
        val spinnerE: Spinner = findViewById(R.id.spinnerE)
        val edtAmountE: EditText = findViewById(R.id.edtAmountE)
        val edtDateE: EditText = findViewById(R.id.edtDateE)

        edtDateE.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val selectedDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                    edtDateE.setText(selectedDate)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            val maxDate = calendar.timeInMillis
            calendar.add(Calendar.MONTH, -1)
            val minDate = calendar.timeInMillis
            datePicker.datePicker.maxDate = maxDate
            datePicker.datePicker.minDate = minDate
            datePicker.show()
        }

        //Buttons
        val AddExpenseBtn: Button = findViewById(R.id.AddExpenseBtn)

        //SharedPref File
        val sharedPref = getSharedPreferences("Expense", Context.MODE_PRIVATE)
        var edit = sharedPref.edit()

        AddExpenseBtn.setOnClickListener {
            val category = spinnerE.selectedItem.toString().lowercase()
            val title = estTitleE.text.toString()
            val amountStr = edtAmountE.text.toString()
            val date = edtDateE.text.toString()

                // Validate that all fields are filled
                if (title.isEmpty() || amountStr.isEmpty() || date.isEmpty()) {
                    Toast.makeText(this, "All fields must be filled", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Validate amount is a valid number
                val newAmount = amountStr.toIntOrNull()
                if (newAmount == null || newAmount <= 0) {
                    Toast.makeText(this, "Enter a valid amount", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Validate that the date is within the last month
                val currentDate = Calendar.getInstance().time
                val inputDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(date)
                if (inputDate == null || inputDate.after(currentDate)) {
                    Toast.makeText(this, "Enter a valid date within the last month", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Get current total spent in this category
                val countKey = "${category}_count"
                val existingCount = sharedPref.getInt(countKey, 0)
                var totalSpent = 0

                for (i in 0 until existingCount) {
                    val existingAmount = sharedPref.getString("${category}_${i}_Amount", "0")?.toIntOrNull() ?: 0
                    totalSpent += existingAmount
                }

            // Get budget for this category
            val budgetPref = getSharedPreferences("budget_data", Context.MODE_PRIVATE)
            val budgetLimit = budgetPref.getInt(category, 0)

            if (totalSpent + newAmount > budgetLimit) {
                Toast.makeText(this, "Budget exceeded for $category!", Toast.LENGTH_LONG).show()
                showBudgetExceededNotification(category);
                return@setOnClickListener
            }

            // Save expense if within budget
            with(sharedPref.edit()) {
                putString("${category}_${existingCount}_Title", title)
                putString("${category}_${existingCount}_Amount", newAmount.toString())
                putString("${category}_${existingCount}_Date", date)
                putInt(countKey, existingCount + 1)
                apply()
            }

            Toast.makeText(this, "Expense added under $category", Toast.LENGTH_SHORT).show()
            // Navigate to HomePage after showing the Toast
            val intent = Intent(this, HomePage::class.java)
            startActivity(intent)
        }

        val BudgetTab: ImageButton = findViewById(R.id.BudgetTab)
        BudgetTab.setOnClickListener {
            val intent = Intent(this, Budget::class.java)
            startActivity(intent)
        }

        val SavingsTab: ImageButton = findViewById(R.id.SavingsTab)
        SavingsTab.setOnClickListener {
            val intent = Intent(this, Savings::class.java)
            startActivity(intent)
        }

        val HomeTab: ImageButton = findViewById(R.id.HomeTab)
        HomeTab.setOnClickListener {
            val intent = Intent(this, HomePage::class.java)
            startActivity(intent)
        }

        val BackBtnAE: ImageButton = findViewById(R.id.BackBtnAE)
        BackBtnAE.setOnClickListener {
            val intent = Intent(this, HomePage::class.java)
            startActivity(intent)
        }
    }

    //Notification if budget exceeded
    private fun showBudgetExceededNotification(category: String) {
        val channelId = "budget_alert_channel"
        val channelName = "Budget Alerts"

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // For Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert) // or your custom bell icon
            .setContentTitle("Budget Limit Exceeded!")
            .setContentText("Expense budget exceeded for $category!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify(category.hashCode(), builder.build())
    }
}