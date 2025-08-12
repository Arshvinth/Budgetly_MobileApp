package com.example.budgetly

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = ContextCompat.getColor(this, R.color.AppBlue)
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.Login)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val signUpNavBtn: TextView = findViewById(R.id.textSignupL);
        signUpNavBtn.setOnClickListener{
            val intent = Intent(this, SignUp::class.java);
            startActivity(intent);
        }

        val LoginBtn: Button = findViewById(R.id.LoginBtnL);
        LoginBtn.setOnClickListener{
            val intent = Intent(this, HomePage::class.java);
            startActivity(intent);
        }
    }
}