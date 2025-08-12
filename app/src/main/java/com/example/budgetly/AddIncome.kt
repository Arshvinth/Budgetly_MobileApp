package com.example.budgetly

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddIncome : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        window.statusBarColor = ContextCompat.getColor(this, R.color.AppBlue)

        setContentView(R.layout.activity_add_income)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.AddIncome)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //EditTexts
        val edtTitleAI: EditText = findViewById(R.id.edtTitleAI);
        val spinnerAI: Spinner = findViewById(R.id.spinnerAI);
        val edtAmountAI: EditText = findViewById(R.id.edtAmountAI);
        val edtDateAI: EditText = findViewById(R.id.edtDateAI);

        //Buttons
        val AddIncomeBtnAI: Button = findViewById(R.id.AddIncomeBtnAI);

        //SharedPref File
        val sharedPref = getSharedPreferences("Income", Context.MODE_PRIVATE);
        var edit = sharedPref.edit();

        edtDateAI.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val selectedDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                    edtDateAI.setText(selectedDate)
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

        AddIncomeBtnAI.setOnClickListener {
            val category = spinnerAI.selectedItem.toString()
            val title = edtTitleAI.text.toString().trim()
            val amount = edtAmountAI.text.toString().trim()
            val date = edtDateAI.text.toString().trim()

            // Check if fields are empty
            if (title.isEmpty() || amount.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validate amount is a valid number
            val newAmount = amount.toIntOrNull()
            if (newAmount == null || newAmount <= 0) {
                Toast.makeText(this, "Enter a valid amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Check if amount is numeric
            val amountValue = amount.toIntOrNull()
            if (amountValue == null) {
                Toast.makeText(this, "Amount must be a valid number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Date validation - format: dd/MM/yyyy
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            sdf.isLenient = false
            try {
                val inputDate = sdf.parse(date)
                val today = Calendar.getInstance()
                val oneMonthAgo = Calendar.getInstance()
                oneMonthAgo.add(Calendar.MONTH, -1)

                if (inputDate.before(oneMonthAgo.time) || inputDate.after(today.time)) {
                    Toast.makeText(this, "Date must be within the last 1 month", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Invalid date format. Use dd/MM/yyyy", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save to SharedPreferences
            val countKey = "${category}_count"
            val count = sharedPref.getInt(countKey, 0)

            edit.putString("${category}_${count}_Title", title)
            edit.putString("${category}_${count}_Amount", amount)
            edit.putString("${category}_${count}_Date", date)
            edit.putString("${category}_${count}_Category", category)
            edit.putInt(countKey, count + 1)
            edit.apply()

            Toast.makeText(this, "Income added under $category", Toast.LENGTH_SHORT).show()
            // Navigate to HomePage after showing the Toast
            val intent = Intent(this, HomePage::class.java)
            startActivity(intent)
        }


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

        val backBtnAI: ImageButton = findViewById(R.id.backBtnAI)
        backBtnAI.setOnClickListener {
            val intent = Intent(this, HomePage::class.java)
            startActivity(intent)
        }

    }
}