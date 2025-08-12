package com.example.budgetly

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Savings : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        window.statusBarColor = ContextCompat.getColor(this, R.color.AppBlue)

        setContentView(R.layout.activity_savings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.Savings)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        calculateTotalIncomeAllCategories();
        calculateTotalExpenseAllCategories();

        val BudhetTabS: ImageButton = findViewById(R.id.BudhetTabS);
        BudhetTabS.setOnClickListener{
            val intent = Intent(this, Budget::class.java);
            startActivity(intent);
        }

        val SavingsTabSel: ImageButton = findViewById(R.id.SavingsTabSel);
        SavingsTabSel.setOnClickListener{
            val intent = Intent(this, Savings::class.java);
            startActivity(intent);
        }

        val HomeTab: ImageButton = findViewById(R.id.HomeTab);
        HomeTab.setOnClickListener{
            val intent = Intent(this, HomePage::class.java);
            startActivity(intent);
        }

        val BackBtnS: ImageButton = findViewById(R.id.BackBtnS)
        BackBtnS.setOnClickListener {
            val intent = Intent(this, HomePage::class.java)
            startActivity(intent)
        }
    }

    private var totalIncome = 0
    private var totalExpense = 0

    // Function to calculate total income
    private fun calculateTotalIncomeAllCategories() {
        val sharedPref = getSharedPreferences("Income", Context.MODE_PRIVATE)
        val allKeys = sharedPref.all
        totalIncome = 0

        for ((key, value) in allKeys) {
            if (key.endsWith("_Amount")) {
                val amount = (value as? String)?.toIntOrNull() ?: 0
                totalIncome += amount
            }
        }
        val IncomeView = findViewById<TextView>(R.id.IncomeTxtS)
        IncomeView.text = "Rs: $totalIncome"
        // Call the function to calculate balance after income is calculated
        calculateBalance()
    }

    // Function to calculate total expense
    private fun calculateTotalExpenseAllCategories() {
        val sharedPref = getSharedPreferences("Expense", Context.MODE_PRIVATE)
        val allKeys = sharedPref.all
        totalExpense = 0

        for ((key, value) in allKeys) {
            if (key.endsWith("_Amount")) {
                val amount = (value as? String)?.toIntOrNull() ?: 0
                totalExpense += amount
            }
        }
        val ExpenseView = findViewById<TextView>(R.id.TotalExpS)
        ExpenseView.text = "Rs: $totalExpense"
        // Call the function to calculate balance after expense is calculated
        calculateBalance()
    }

    // Function to calculate and display balance
    private fun calculateBalance() {
        val balance = totalIncome - totalExpense
        val balanceTextView = findViewById<TextView>(R.id.SavingsS) // Replace with your actual TextView ID
        balanceTextView.text = "Rs: $balance"

        val greetTxt = findViewById<TextView>(R.id.totalSavedS) // Replace with your actual TextView ID
        greetTxt.text = "Rs: $balance"
    }

}