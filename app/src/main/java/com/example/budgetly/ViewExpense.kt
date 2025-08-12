package com.example.budgetly

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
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
import com.example.budgetly.adapters.ExpenseAdapter
import com.example.budgetly.adapters.IncomeAdapter
import com.example.budgetly.models.ExpenseItem
import com.example.budgetly.models.IncomeItem

class ViewExpense : AppCompatActivity() {
    //Income Adapter
    private lateinit var ExpenseAdapter: ExpenseAdapter
    private val ExpenseList = mutableListOf<ExpenseItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        window.statusBarColor = ContextCompat.getColor(this, R.color.AppBlue)

        setContentView(R.layout.activity_view_expense)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ViewExpense)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //recycler view - read
        val spinner: Spinner = findViewById(R.id.spinnerCategoryVI)
        val recyclerView: RecyclerView = findViewById(R.id.ExpenseRecyclerView)
        val searchButton: Button = findViewById(R.id.SearchBtnVE)

        recyclerView.layoutManager = LinearLayoutManager(this)


        //Buttons onclick for each record using position
        ExpenseAdapter = ExpenseAdapter(
            ExpenseList,
            onEditClick = { item, position ->
                handleEditClick(item, position)  //
            },
            onDeleteClick = { item, position ->
                val selectedCategory = spinner.selectedItem.toString()
                deleteItemFromPrefs(item, position, selectedCategory.lowercase())
                loadFilteredData(selectedCategory)
            }
        )

        recyclerView.adapter = ExpenseAdapter

        calculateTotalExpenseAllCategories()

        searchButton.setOnClickListener {
            val selectedCategory = spinner.selectedItem.toString()
            Log.d("SelCategory", selectedCategory);
            loadFilteredData(selectedCategory.lowercase())
            calculateTotalAmount(selectedCategory)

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

        val BackBtnVE: ImageButton = findViewById(R.id.BackBtnVE);
        BackBtnVE.setOnClickListener{
            val intent = Intent(this, HomePage::class.java);
            startActivity(intent);
        }
    }
    //Function to retrieve data and send to adapter
    private fun loadFilteredData(category: String) {

        val sharedPref = getSharedPreferences("Expense", Context.MODE_PRIVATE)
        val ExpenseList = mutableListOf<ExpenseItem>()

        // Get count of items for the selected category
        val count = sharedPref.getInt("${category}_count", 0)

        Log.d("Cout", "$count")

        for (i in 0..count) {//(i in 0 until count)
            val title = sharedPref.getString("${category}_${i}_Title", "") ?: ""
            val amount = sharedPref.getString("${category}_${i}_Amount", "") ?: ""
            val date = sharedPref.getString("${category}_${i}_Date", "") ?: ""

            Log.d("Cout2", "$title")

            // Add to list if not empty (optional check)
            if (title.isNotEmpty() || amount.isNotEmpty() || date.isNotEmpty()) {
                val item = ExpenseItem(date, title, amount, category)
                ExpenseList.add(item)
                Log.d("ExpenseItem", "$item")
            }

        }

        Log.d("Expenselist", "$ExpenseList")

        // Update RecyclerView adapter
        ExpenseAdapter.updateList(ExpenseList)
    }

    //update function
    private fun handleEditClick(item: ExpenseItem, index: Int) {
        Log.d("UpdateItem", "$item")
        val intent = Intent(this, updateExpense::class.java)
        intent.putExtra("Title", item.title)
        intent.putExtra("Amount", item.amount)
        intent.putExtra("Date", item.date)
        intent.putExtra("Category", item.category)
        intent.putExtra("Index", index)
        startActivity(intent)
    }

    //Delete function
    private fun deleteItemFromPrefs(item: ExpenseItem, index: Int, category:String) {
        val sharedPref = getSharedPreferences("Expense", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        Log.d("DelItem", "$index")
        val expenseCategory = item.category.lowercase()

        if (category == expenseCategory && index >= 0) {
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

            Toast.makeText(this, "Expense deleted", Toast.LENGTH_SHORT).show()

        }
        else{
            Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
        }
    }

    private fun calculateTotalAmount(category: String) {
        val sharedPref = getSharedPreferences("Expense", Context.MODE_PRIVATE)
        val count = sharedPref.getInt("${category.lowercase()}_count", 0)
        var totalAmount = 0

        for (i in 0 until count) {
            val amountStr = sharedPref.getString("${category.lowercase()}_${i}_Amount", "0") ?: "0"
            val amount = amountStr.toIntOrNull() ?: 0
            totalAmount += amount
        }

        val totalAmountTextView = findViewById<TextView>(R.id.TotalExpenseVE)
        totalAmountTextView.text = "Rs: $totalAmount"
    }

    private fun calculateTotalExpenseAllCategories() {
        val sharedPref = getSharedPreferences("Expense", Context.MODE_PRIVATE)
        val allKeys = sharedPref.all
        var totalExpense = 0

        for ((key, value) in allKeys) {
            if (key.endsWith("_Amount")) {
                val amount = (value as? String)?.toIntOrNull() ?: 0
                totalExpense += amount
            }
        }

        val totalExpenseTextView = findViewById<TextView>(R.id.TotalExpVI)
        totalExpenseTextView.text = "Rs: $totalExpense"
    }
}