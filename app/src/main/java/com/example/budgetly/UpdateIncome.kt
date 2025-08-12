package com.example.budgetly

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class UpdateIncome : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = ContextCompat.getColor(this, R.color.AppBlue)
        setContentView(R.layout.activity_update_income)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.UpdateIncome)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val title = intent.getStringExtra("Title") ?: ""
        val amount = intent.getStringExtra("Amount") ?: ""
        val date = intent.getStringExtra("Date") ?: ""
        val category = intent.getStringExtra("Category") ?: ""
        val index = intent.getIntExtra("Index", -1)

        val edtTitle = findViewById<EditText>(R.id.edtTitleUI)
        val edtAmount = findViewById<EditText>(R.id.edtAmountUI)
        val edtDate = findViewById<EditText>(R.id.edtDateUI)
        val btnUpdate = findViewById<Button>(R.id.UpdateBtnUI)
        val position = intent.getIntExtra("Position", -1)

        // Set the data to input fields
        findViewById<EditText>(R.id.edtTitleUI).setText(title)
        findViewById<EditText>(R.id.edtAmountUI).setText(amount)
        findViewById<EditText>(R.id.edtDateUI).setText(date)

        val spinner = findViewById<Spinner>(R.id.spinnerCategoryUI)
        val categories = resources.getStringArray(R.array.category_array)
        val categoryIndex = categories.indexOf(category)
        if (categoryIndex >= 0) spinner.setSelection(categoryIndex)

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

        val BackBtnUI: ImageButton = findViewById(R.id.BackBtnUI);
        BackBtnUI.setOnClickListener{
            val intent = Intent(this, HomePage::class.java);
            startActivity(intent);
        }

        // Handle update button
        btnUpdate.setOnClickListener {
            if (index >= 0) {
                val sharedPref = getSharedPreferences("Income", MODE_PRIVATE)
                val editor = sharedPref.edit()

                editor.putString("${category}_${index}_Title", edtTitle.text.toString())
                editor.putString("${category}_${index}_Amount", edtAmount.text.toString())
                editor.putString("${category}_${index}_Date", edtDate.text.toString())
                editor.putString("${category}_${index}_Category", spinner.selectedItem.toString())

                editor.apply()

                Toast.makeText(this, "Record updated", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Invalid item index", Toast.LENGTH_SHORT).show()
            }
        }
    }
}