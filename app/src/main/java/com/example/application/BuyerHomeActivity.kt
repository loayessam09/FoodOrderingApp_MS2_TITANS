package com.example.application.buyer

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.application.buyer.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class BuyerHomeActivity : AppCompatActivity() {

    private lateinit var ivProfile: ImageView
    private lateinit var fabLogout: FloatingActionButton
    private lateinit var rvProducts: RecyclerView
    private lateinit var tvWelcomeUser: android.widget.TextView

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_buyer_home)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("Users")

        // Bind layout elements
        ivProfile = findViewById(R.id.ivProfile)
        fabLogout = findViewById(R.id.fabLogout)
        rvProducts = findViewById(R.id.rvProducts)
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser)

        // Load buyer info
        loadBuyerInfo()

        // Profile click → open ProfileActivity
        ivProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // Logout click → sign out and go to LoginActivity
        fabLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadBuyerInfo() {
        val uid = auth.currentUser?.uid ?: return
        database.child(uid).get().addOnSuccessListener { snapshot ->
            val name = snapshot.child("name").value?.toString() ?: "Buyer"
            tvWelcomeUser.text = "Welcome, $name!"
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to load user info", Toast.LENGTH_SHORT).show()
        }
    }
}
