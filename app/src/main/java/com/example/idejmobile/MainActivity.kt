package com.example.idejmobile

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.idejmobile.ui.login.LoginActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ir directamente al Login (pantalla inicial)
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
