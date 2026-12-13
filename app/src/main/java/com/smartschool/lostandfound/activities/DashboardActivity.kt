package com.smartschool.lostandfound.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.smartschool.lostandfound.R
import android.widget.TextView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.github.mikephil.charting.data.Entry
import android.graphics.Color
import androidx.activity.result.contract.ActivityResultContracts
import android.app.Activity
import com.smartschool.lostandfound.ReportStatsView
import com.google.android.material.progressindicator.LinearProgressIndicator
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import android.widget.ImageButton
import android.widget.Toast
import com.google.firebase.firestore.ListenerRegistration

class DashboardActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var tvLostCount: TextView
    private lateinit var tvFoundCount: TextView


    private lateinit var reportStatsView: ReportStatsView

    private var lostReportsListener: ListenerRegistration? = null
    private var foundReportsListener: ListenerRegistration? = null

    private var overallLostCount = 0
    private var overallFoundCount = 0

    private lateinit var lostProgress: LinearProgressIndicator
    private lateinit var foundProgress: LinearProgressIndicator
    private lateinit var tvLostPercent: TextView
    private lateinit var tvFoundPercent: TextView

    private val lostLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == Activity.RESULT_OK) {



                loadStatistics()

            }
        }

    private val foundLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == Activity.RESULT_OK) {



                loadStatistics()

            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val drawerLayout = findViewById<DrawerLayout>(R.id.drawerLayout)
        val navigationView = findViewById<NavigationView>(R.id.navigationView)
        val btnMenu = findViewById<ImageButton>(R.id.btnMenu)

        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        tvLostCount = findViewById(R.id.tvLostCount)
        tvFoundCount = findViewById(R.id.tvFoundCount)
        lostProgress = findViewById(R.id.lostProgress)
        foundProgress = findViewById(R.id.foundProgress)

        tvLostPercent = findViewById(R.id.tvLostPercent)
        tvFoundPercent = findViewById(R.id.tvFoundPercent)
        reportStatsView = findViewById(R.id.reportStatsView)


        val cardLost = findViewById<MaterialCardView>(R.id.cardLost)
        cardLost.setOnClickListener {
            lostLauncher.launch(
                Intent(this, ReportLostActivity::class.java)
            )
        }

        val cardFound = findViewById<MaterialCardView>(R.id.cardFound)
        cardFound.setOnClickListener {
            foundLauncher.launch(
                Intent(this, ReportFoundActivity::class.java)
            )
        }
        navigationView.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_dashboard -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.nav_search -> {
                    startActivity(
                        Intent(this, SearchActivity::class.java)
                    )
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.nav_reports -> {
                    startActivity(
                        Intent(this, MyReportsActivity::class.java)
                    )
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.nav_profile -> {
                    startActivity(
                        Intent(this, ProfileActivity::class.java)
                    )
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.nav_logout -> {

                    FirebaseAuth.getInstance().signOut()

                    val intent = Intent(this, LoginActivity::class.java)

                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)

                    true
                }

                else -> false
            }
        }
//
        loadStatistics()

    }
    override fun onResume() {
        super.onResume()

        loadStatistics()

    }

    override fun onStart() {
        super.onStart()

        startOverallStatisticsListeners()
    }

    override fun onStop() {
        super.onStop()

        lostReportsListener?.remove()
        foundReportsListener?.remove()

        lostReportsListener = null
        foundReportsListener = null
    }

    private fun startOverallStatisticsListeners() {

        lostReportsListener =
            db.collection("lost_items")
                .addSnapshotListener { snapshot, error ->

                    if (error != null || snapshot == null) {
                        return@addSnapshotListener
                    }

                    overallLostCount = snapshot.size()

                    reportStatsView.setReportCounts(
                        overallLostCount,
                        overallFoundCount
                    )
                }

        foundReportsListener =
            db.collection("found_items")
                .addSnapshotListener { snapshot, error ->

                    if (error != null || snapshot == null) {
                        return@addSnapshotListener
                    }

                    overallFoundCount = snapshot.size()

                    reportStatsView.setReportCounts(
                        overallLostCount,
                        overallFoundCount
                    )
                }
    }

    private fun loadStatistics() {

        val userId = auth.currentUser?.uid ?: return

        db.collection("lost_items")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { lostDocs ->

                val lostCount = lostDocs.size()

                db.collection("found_items")
                    .whereEqualTo("userId", userId)
                    .get()
                    .addOnSuccessListener { foundDocs ->

                        val foundCount = foundDocs.size()

                        tvLostCount.text = "Lost Reports : $lostCount"
                        tvFoundCount.text = "Found Reports : $foundCount"

                        val total = lostCount + foundCount

                        if (total > 0) {
                            val lostPercentage = (lostCount * 100) / total
                            val foundPercentage = (foundCount * 100) / total

                            lostProgress.setProgressCompat(lostPercentage, true)
                            foundProgress.setProgressCompat(foundPercentage, true)

                            tvLostPercent.text = "$lostCount reports • $lostPercentage%"
                            tvFoundPercent.text = "$foundCount reports • $foundPercentage%"
                        } else {
                            lostProgress.setProgressCompat(0, false)
                            foundProgress.setProgressCompat(0, false)

                            tvLostPercent.text = "0 reports"
                            tvFoundPercent.text = "0 reports"
                        }
                    }
            }
    }



}