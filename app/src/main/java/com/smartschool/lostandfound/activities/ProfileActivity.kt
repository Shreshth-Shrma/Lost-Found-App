package com.smartschool.lostandfound.activities

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.smartschool.lostandfound.R

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var tvEmail: TextView
    private lateinit var tvLostCount: TextView
    private lateinit var tvFoundCount: TextView
    private lateinit var btnLogout: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        tvEmail = findViewById(R.id.tvEmail)
        tvLostCount = findViewById(R.id.tvLostCount)
        tvFoundCount = findViewById(R.id.tvFoundCount)
        btnLogout = findViewById(R.id.btnLogout)

        val currentUser = auth.currentUser

        if (currentUser != null) {

            tvEmail.text = currentUser.email

            loadLostReports(currentUser.uid)
            loadFoundReports(currentUser.uid)
        }

        btnLogout.setOnClickListener {

            auth.signOut()

            val intent = Intent(this, LoginActivity::class.java)

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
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

    private fun loadLostReports(userId: String) {

        db.collection("lost_items")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener {

                tvLostCount.text = it.size().toString()

            }
    }

    private fun loadFoundReports(userId: String) {

        db.collection("found_items")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener {

                tvFoundCount.text = it.size().toString()

            }
    }
}