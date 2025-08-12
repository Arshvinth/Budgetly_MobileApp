package com.example.budgetly

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgetly.adapters.BudgetAdapter
import com.example.budgetly.adapters.ExpenseAdapter
import com.example.budgetly.models.BudgetItem
import com.example.budgetly.models.ExpenseItem

class Budget : AppCompatActivity() {
    //Income Adapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BudgetAdapter
    private lateinit var balanceText: TextView
    private lateinit var currentItem: BudgetItem

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = ContextCompat.getColor(this, R.color.AppBlue)
        setContentView(R.layout.activity_budget)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.Budget)) { v, insets ->
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
        insets
        }

        recyclerView = findViewById(R.id.BudgetRecyclerView)
        balanceText = findViewById(R.id.BudgetAmtB)
        recyclerView.layoutManager = LinearLayoutManager(this)

        currentItem = loadBudgetItem()
        adapter = BudgetAdapter(currentItem) { updatedItem ->
            saveBudgetItem(updatedItem)
            displayBalance(updatedItem)
        }

        recyclerView.adapter = adapter
        displayBalance(currentItem)

        val BudgetTabSel: ImageButton = findViewById(R.id.BudgetTabSel);
        BudgetTabSel.setOnClickListener{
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

        val BackBtnB: ImageButton = findViewById(R.id.BackBtnB)
        BackBtnB.setOnClickListener {
            val intent = Intent(this, HomePage::class.java)
            startActivity(intent)
        }
    }

    private fun loadBudgetItem(): BudgetItem {
        val prefs = getSharedPreferences("budget_data", Context.MODE_PRIVATE)
        return BudgetItem(
            prefs.getInt("salary", 10000),
            prefs.getInt("business", 5000),
            prefs.getInt("otherIncome", 2000),
            prefs.getInt("food", 3000),
            prefs.getInt("transport", 1500),
            prefs.getInt("bills", 2500),
            prefs.getInt("entertainment", 1000),
            prefs.getInt("otherExpense", 500)
        )
    }

    private fun saveBudgetItem(item: BudgetItem) {
        val prefs = getSharedPreferences("budget_data", Context.MODE_PRIVATE).edit()
        prefs.putInt("salary", item.salary)
        prefs.putInt("business", item.business)
        prefs.putInt("otherIncome", item.otherIncome)
        prefs.putInt("food", item.food)
        prefs.putInt("transport", item.transport)
        prefs.putInt("bills", item.bills)
        prefs.putInt("entertainment", item.entertainment)
        prefs.putInt("otherExpense", item.otherExpense)
        prefs.apply()
    }

    private fun displayBalance(item: BudgetItem) {
        balanceText.text = "Rs: ${item.getBalance()}"
    }

}

