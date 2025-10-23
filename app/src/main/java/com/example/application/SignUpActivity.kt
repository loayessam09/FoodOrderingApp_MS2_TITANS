package com.example.application.buyer

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        auth = FirebaseAuth.getInstance()

        // ✅ Match your layout IDs exactly
        val nameField = findViewById<EditText>(R.id.etName)
        val phoneField = findViewById<EditText>(R.id.etPhone)
        val emailField = findViewById<EditText>(R.id.etEmail)
        val passwordField = findViewById<EditText>(R.id.etPassword)
        val btnSignUp = findViewById<MaterialButton>(R.id.btnRegister)
        val tvGoToLogin = findViewById<android.widget.TextView>(R.id.tvGoToLogin)
        val progressBar = findViewById<android.widget.ProgressBar>(R.id.progressBar)

        btnSignUp.setOnClickListener {
            val name = nameField.text.toString().trim()
            val phone = phoneField.text.toString().trim()
            val email = emailField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            progressBar.visibility = android.view.View.VISIBLE
            btnSignUp.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    val database = FirebaseDatabase.getInstance().getReference("Users")

                    val user = mapOf(
                        "name" to name,
                        "phone" to phone,
                        "email" to email,
                        "role" to "Seller"
                    )

                    if (userId != null) {
                        database.child(userId).setValue(user)
                    }

                    Toast.makeText(this, "Sign up successful!", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Sign up failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }

                progressBar.visibility = android.view.View.GONE
                btnSignUp.isEnabled = true
            }
        }

        // ✅ Go back to login if user already has an account
        tvGoToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
