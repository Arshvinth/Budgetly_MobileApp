package com.example.budgetly

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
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
import com.example.budgetly.adapters.IncomeAdapter
import com.example.budgetly.models.IncomeItem

class ViewIncome : AppCompatActivity() {
    //Income Adapter
    private lateinit var incomeAdapter: IncomeAdapter
    private val incomeList = mutableListOf<IncomeItem>()

    //update function
    private fun handleEditClick(item: IncomeItem, index: Int) {
        Log.d("UpdateItem", "$item")
        val intent = Intent(this, UpdateIncome::class.java)
        intent.putExtra("Title", item.title)
        intent.putExtra("Amount", item.amount)
        intent.putExtra("Date", item.date)
        intent.putExtra("Category", item.category)
        intent.putExtra("Index", index)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = ContextCompat.getColor(this, R.color.AppBlue)

        setContentView(R.layout.activity_view_income)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ViewIncome)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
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

        val BackBtnVI: ImageButton = findViewById(R.id.BackBtnVI);
        BackBtnVI.setOnClickListener{
            val intent = Intent(this, HomePage::class.java);
            startActivity(intent);
        }

        //recycler view - read
        val spinner: Spinner = findViewById(R.id.spinnerCategoryVE)
        val recyclerView: RecyclerView = findViewById(R.id.incomeRecyclerView)
        val searchButton: Button = findViewById(R.id.SrchCategoryBtnVI)

        recyclerView.layoutManager = LinearLayoutManager(this)

        incomeAdapter = IncomeAdapter(
            incomeList,
            onEditClick = { item, position ->
                handleEditClick(item, position)  //
            },
            onDeleteClick = { item, position ->
                val selectedCategory = spinner.selectedItem.toString()
                deleteItemFromPrefs(item, position, selectedCategory)
                loadFilteredData(selectedCategory)
            }
        )

        //recycler View - read
        recyclerView.adapter = incomeAdapter
        recyclerView.adapter = incomeAdapter

        calculateTotalIncomeAllCategories()

        searchButton.setOnClickListener {
            val selectedCategory = spinner.selectedItem.toString()
            Log.d("SelCategory", selectedCategory);
            loadFilteredData(selectedCategory)
            loadFilteredData(selectedCategory)
            calculateTotalAmount(selectedCategory)
        }
    }

    //Function to retrieve data and send to adapter
    private fun loadFilteredData(category: String) {

        val sharedPref = getSharedPreferences("Income", Context.MODE_PRIVATE)
        val incomeList = mutableListOf<IncomeItem>()

        // Get count of items for the selected category
        val count = sharedPref.getInt("${category}_count", 0)

        for (i in 0 until count) {
            val title = sharedPref.getString("${category}_${i}_Title", "") ?: ""
            val amount = sharedPref.getString("${category}_${i}_Amount", "") ?: ""
            val date = sharedPref.getString("${category}_${i}_Date", "") ?: ""

            // Add to list if not empty (optional check)
            if (title.isNotEmpty() || amount.isNotEmpty() || date.isNotEmpty()) {
                val item = IncomeItem(date, title, amount, category)
                incomeList.add(item)
                Log.d("IncomeItem", "$item")
            }
        }

        // Update RecyclerView adapter
        incomeAdapter.updateList(incomeList)
    }

    private fun calculateTotalAmount(category: String) {
        val sharedPref = getSharedPreferences("Income", Context.MODE_PRIVATE)
        val count = sharedPref.getInt("${category}_count", 0)
        var totalAmount = 0

        for (i in 0 until count) {
            val amountStr = sharedPref.getString("${category}_${i}_Amount", "0") ?: "0"
            val amount = amountStr.toIntOrNull() ?: 0
            totalAmount += amount
        }

        val totalAmountTextView = findViewById<TextView>(R.id.TotalExpenseVE)
        totalAmountTextView.text = "Rs: $totalAmount"
    }

    private fun calculateTotalIncomeAllCategories() {
        val sharedPref = getSharedPreferences("Income", Context.MODE_PRIVATE)
        val allKeys = sharedPref.all
        var totalIncome = 0

        for ((key, value) in allKeys) {
            if (key.endsWith("_Amount")) {
                val amount = (value as? String)?.toIntOrNull() ?: 0
                totalIncome += amount
            }
        }

        val totalIncomeTextView = findViewById<TextView>(R.id.TotalExpVI)
        totalIncomeTextView.text = "Rs: $totalIncome"
    }

    private fun deleteItemFromPrefs(item: IncomeItem, index: Int, category:String) {
        val sharedPref = getSharedPreferences("Income", Context.MODE_PRIVATE)
        //val count = sharedPref.getInt("count", 0)
        val editor = sharedPref.edit()

        //val title = item.title
        //val amount = item.amount
        //val date = item.date
        val incomeCategory = item.category

        if (category == incomeCategory && index >= 0) {
            // Match found, remove this item
            editor.remove("${category}_${index}_Title")
            editor.remove("${category}_${index}_Amount")
            editor.remove("${category}_${index}_Date")
            editor.remove("${category}_${index}_Category")

            // Decrease category-specific count
            val countKey = "${category}_count"
            val currentCount = sharedPref.getInt(countKey, 0)
            if (currentCount > 0) {
                editor.putInt(countKey, currentCount - 1)
            }

            editor.apply()

            Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show()
        }
    }
}