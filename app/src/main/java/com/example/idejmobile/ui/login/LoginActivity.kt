package com.example.idejmobile.ui.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.example.idejmobile.data.api.ApiClient
import com.example.idejmobile.data.api.UserApiService
import com.example.idejmobile.databinding.ActivityLoginBinding
import com.example.idejmobile.ui.home.HomeActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executor

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var apiService: UserApiService

    // Para biométrico
    private lateinit var executor: Executor
    private var biometricEnabled: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        apiService = ApiClient.retrofit.create(UserApiService::class.java)
        executor = ContextCompat.getMainExecutor(this)

        // Cargar preferencias (email + bandera biométrica)
        cargarPreferencias()

        // Botón login normal
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString()?.trim() ?: ""
            hacerLoginConCredenciales(email, password, guardarParaBiometrico = true)
        }

        // Botón "Iniciar con huella"
        binding.btnBiometricLogin.setOnClickListener {
            if (biometricEnabled && isBiometricAvailable()) {
                mostrarBiometricPrompt()
            } else {
                Toast.makeText(this, "Huella no disponible o no configurada", Toast.LENGTH_SHORT).show()
            }
        }

        // Mostrar u ocultar el botón de huella según disponibilidad
        if (biometricEnabled && isBiometricAvailable()) {
            binding.btnBiometricLogin.visibility = View.VISIBLE
        } else {
            binding.btnBiometricLogin.visibility = View.GONE
        }
    }

    // ==========================
    //   LOGIN CON API
    // ==========================

    private fun hacerLoginConCredenciales(
        email: String,
        password: String,
        guardarParaBiometrico: Boolean
    ) {
        if (email.isEmpty()) {
            binding.tilEmail.error = "Ingresa tu correo"
            return
        } else binding.tilEmail.error = null

        if (password.isEmpty()) {
            binding.tilPassword.error = "Ingresa tu contraseña"
            return
        } else binding.tilPassword.error = null

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.login(
                    mapOf(
                        "email" to email,
                        "password" to password
                    )
                )

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val body = response.body()

                        if (body != null && body.success) {
                            Toast.makeText(
                                this@LoginActivity,
                                "Bienvenido ${body.user?.nombre ?: ""}",
                                Toast.LENGTH_LONG
                            ).show()

                            // 🔐 Guardar credenciales para login con huella (si se indicó)
                            if (guardarParaBiometrico) {
                                guardarCredencialesParaBiometrico(email, password)
                            }

                            // Ir a HomeActivity
                            val intent = Intent(this@LoginActivity, HomeActivity::class.java)
                            startActivity(intent)
                            finish()

                        } else {
                            Toast.makeText(
                                this@LoginActivity,
                                body?.message ?: "Error al iniciar sesión",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "Error ${response.code()}: ${response.message()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Error de conexión: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // ==========================
    //   SHARED PREFERENCES
    // ==========================

    // Guarda email + password + bandera biométrica
    private fun guardarCredencialesParaBiometrico(email: String, password: String) {
        val prefs = getSharedPreferences("idej_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("email", email)
            .putString("password", password)
            .putBoolean("biometric_enabled", true)
            .apply()

        biometricEnabled = true
        if (isBiometricAvailable()) {
            binding.btnBiometricLogin.visibility = View.VISIBLE
        }
    }

    // Carga solo email y bandera biométrica (para no rellenar password)
    private fun cargarPreferencias() {
        val prefs = getSharedPreferences("idej_prefs", Context.MODE_PRIVATE)
        val email = prefs.getString("email", "")
        biometricEnabled = prefs.getBoolean("biometric_enabled", false)

        binding.etEmail.setText(email ?: "")
    }

    // ==========================
    //   BIOMÉTRICO
    // ==========================

    private fun isBiometricAvailable(): Boolean {
        val biometricManager = BiometricManager.from(this)
        return when (biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG
                    or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )) {
            BiometricManager.BIOMETRIC_SUCCESS -> true
            else -> false
        }
    }

    private fun mostrarBiometricPrompt() {
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Iniciar sesión con huella")
            .setSubtitle("Autentícate para entrar a IDEJ-SCA")
            .setNegativeButtonText("Cancelar")
            .build()

        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)

                    // 🔓 Huella correcta → usamos las credenciales guardadas
                    val prefs = getSharedPreferences("idej_prefs", Context.MODE_PRIVATE)
                    val email = prefs.getString("email", null)
                    val password = prefs.getString("password", null)

                    if (email != null && password != null) {
                        // Llamamos al login de nuevo pero sin pedir nada al usuario
                        hacerLoginConCredenciales(
                            email = email,
                            password = password,
                            guardarParaBiometrico = false // ya están guardadas
                        )
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "No hay credenciales guardadas para huella",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Toast.makeText(
                        this@LoginActivity,
                        "Error biométrico: $errString",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(
                        this@LoginActivity,
                        "Huella no reconocida",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })

        biometricPrompt.authenticate(promptInfo)
    }
}
