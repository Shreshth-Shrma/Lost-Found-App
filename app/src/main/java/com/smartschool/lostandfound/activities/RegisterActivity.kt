package com.smartschool.lostandfound.activities

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.smartschool.lostandfound.R
import com.google.firebase.firestore.FirebaseFirestore
import com.smartschool.lostandfound.model.User


class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText

    private lateinit var btnRegister: MaterialButton
    private lateinit var tvLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        db = FirebaseFirestore.getInstance()

        // Initialize Views
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)

        btnRegister = findViewById(R.id.btnRegister)
        tvLogin = findViewById(R.id.tvLogin)

        // Register Button
        btnRegister.setOnClickListener {
            registerUser()
        }

        // Login Text
        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }
    }

    private fun registerUser() {

        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        when {

            name.isEmpty() -> {
                etName.error = "Enter your name"
                etName.requestFocus()
            }

            email.isEmpty() -> {
                etEmail.error = "Enter email"
                etEmail.requestFocus()
            }

            !isValidEmail(email) -> {
                etEmail.error = "Enter a valid email address"
                etEmail.requestFocus()
            }

            password.isEmpty() -> {
                etPassword.error = "Enter password"
                etPassword.requestFocus()
            }

            password.length < 8 -> {
                etPassword.error = "Password must be at least 8 characters"
                etPassword.requestFocus()
            }

            !password.any { it.isUpperCase() } -> {
                etPassword.error = "Password must contain an uppercase letter"
                etPassword.requestFocus()
            }

            !password.any { it.isLowerCase() } -> {
                etPassword.error = "Password must contain a lowercase letter"
                etPassword.requestFocus()
            }

            !password.any { it.isDigit() } -> {
                etPassword.error = "Password must contain a number"
                etPassword.requestFocus()
            }

            confirmPassword.isEmpty() -> {
                etConfirmPassword.error = "Confirm password"
                etConfirmPassword.requestFocus()
            }

            password != confirmPassword -> {
                etConfirmPassword.error = "Passwords do not match"
                etConfirmPassword.requestFocus()
            }

            else -> {

                auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener {

                        val uid = auth.currentUser!!.uid

                        val user = User(
                            name,
                            email
                        )

                        db.collection("users")
                            .document(uid)
                            .set(user)
                            .addOnSuccessListener {

                                // Sign out so the user must login manually
                                auth.signOut()

                                clearForm()

                                Toast.makeText(
                                    this,
                                    "Account created successfully. Please login.",
                                    Toast.LENGTH_LONG
                                ).show()

                                startActivity(Intent(this, LoginActivity::class.java))
                                finish()
                            }
                            .addOnFailureListener {

                                Toast.makeText(
                                    this,
                                    "Failed to save user details",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    }
                    .addOnFailureListener {

                        Toast.makeText(
                            this,
                            it.message,
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
        }
    }


        private fun isValidEmail(email: String): Boolean {
            val parts = email.split("@")

            if (parts.size != 2) return false

            val localPart = parts[0]
            val domain = parts[1]

            if (localPart.isEmpty() || domain.isEmpty()) return false

            // Local part should not start/end with a dot or contain consecutive dots
            if (localPart.startsWith(".") || localPart.endsWith(".")) return false
            if (localPart.contains("..")) return false

            // Only normal email characters
            if (!localPart.matches(Regex("[A-Za-z0-9._%+-]+"))) return false

            val domainParts = domain.split(".")

            // Domain must contain at least one dot
            if (domainParts.size < 2) return false

            // No empty domain sections
            if (domainParts.any { it.isEmpty() }) return false

            // Every domain section must start with a letter
            if (domainParts.any { !it[0].isLetter() }) return false

            // Last part (.com, .de, .org, etc.) must contain only letters
            if (!domainParts.last().matches(Regex("[A-Za-z]{2,}"))) return false

            return true
        }
    private fun clearForm() {

        etName.text?.clear()
        etEmail.text?.clear()
        etPassword.text?.clear()
        etConfirmPassword.text?.clear()
    }
}