package com.example.idejmobile.ui.notifications

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.idejmobile.databinding.ActivityNotificationsBinding

class NotificationsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Notificaciones"

        binding.tvInfo.text =
            "Aquí implementaremos las notificaciones (ej. al crear alumno o al iniciar sesión)."
    }
}
