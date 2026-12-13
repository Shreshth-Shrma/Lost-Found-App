package com.smartschool.lostandfound.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore
import com.smartschool.lostandfound.R
import com.smartschool.lostandfound.adapter.ReportAdapter
import com.smartschool.lostandfound.model.FoundItem
import com.smartschool.lostandfound.model.LostItem
import com.smartschool.lostandfound.model.Report
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt
import android.widget.Toast
class SearchActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var recyclerSearch: RecyclerView
    private lateinit var etSearch: TextInputEditText
    private lateinit var adapter: ReportAdapter

    private lateinit var db: FirebaseFirestore

    private val reportList = ArrayList<Report>()
    private val filteredList = ArrayList<Report>()

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private var lastShakeTime = 0L
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search)
        sensorManager =
            getSystemService(SENSOR_SERVICE) as SensorManager

        accelerometer =
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val horizontalPadding = (24 * resources.displayMetrics.density).toInt()

            v.setPadding(
                horizontalPadding,
                systemBars.top + horizontalPadding,
                horizontalPadding,
                systemBars.bottom + horizontalPadding
            )
            insets
        }

        db = FirebaseFirestore.getInstance()

        recyclerSearch = findViewById(R.id.recyclerSearch)
        etSearch = findViewById(R.id.etSearch)

        recyclerSearch.layoutManager = LinearLayoutManager(this)

        adapter = ReportAdapter(filteredList) { report ->

            val intent = Intent(this, ItemDetailsActivity::class.java)

            intent.putExtra("itemName", report.itemName)
            intent.putExtra("category", report.category)
            intent.putExtra("location", report.location)
            intent.putExtra("date", report.date)
            intent.putExtra("description", report.description)
            intent.putExtra("type", report.type)
            intent.putExtra("userId", report.userId)
            intent.putExtra("imageUrl", report.imageUrl)
            intent.putExtra("documentId", report.documentId)
            intent.putExtra("collectionName", report.collectionName)
            intent.putExtra("latitude", report.latitude)
            intent.putExtra("longitude", report.longitude)
            startActivity(intent)
        }
        recyclerSearch.adapter = adapter

        loadLostItems()

        etSearch.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                filterReports(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}

        })
    }

    private fun loadLostItems() {

        db.collection("lost_items")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->

                for (document in documents) {

                    val lostItem = document.toObject(LostItem::class.java)

                    val report = Report(
                        lostItem.itemName,
                        lostItem.category,
                        lostItem.location,
                        lostItem.dateLost,
                        lostItem.description,
                        "Lost",
                        lostItem.userId
                    )

                    report.documentId = document.id
                    report.collectionName = "lost_items"
                    report.imageUrl = lostItem.imageUrl
                    report.timestamp = lostItem.timestamp
                    report.latitude = lostItem.latitude
                    report.longitude = lostItem.longitude

                    reportList.add(report)
                }

                loadFoundItems()
            }
    }

    override fun onResume() {
        super.onResume()

        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }
    override fun onPause() {
        super.onPause()

        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {

        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) {
            return
        }

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val movement = kotlin.math.abs(x - lastX) +
                kotlin.math.abs(y - lastY) +
                kotlin.math.abs(z - lastZ)

        lastX = x
        lastY = y
        lastZ = z

        val currentTime = System.currentTimeMillis()

        if (
            movement > 5 &&
            currentTime - lastShakeTime > 1000
        ) {

            lastShakeTime = currentTime

            refreshReports()

            Toast.makeText(
                this,
                "Movement detected — reports refreshed",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    private fun refreshReports() {

        reportList.clear()
        filteredList.clear()

        adapter.notifyDataSetChanged()

        loadLostItems()
    }
    private fun loadFoundItems() {

        db.collection("found_items")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->

                for (document in documents) {

                    val foundItem = document.toObject(FoundItem::class.java)

                    val report = Report(
                        foundItem.itemName,
                        foundItem.category,
                        foundItem.location,
                        foundItem.dateFound,
                        foundItem.description,
                        "Found",
                        foundItem.userId
                    )
                    report.documentId = document.id
                    report.collectionName = "found_items"
                    report.imageUrl = foundItem.imageUrl
                    report.timestamp = foundItem.timestamp
                    report.latitude = foundItem.latitude
                    report.longitude = foundItem.longitude
                    reportList.add(report)
                }
                reportList.sortByDescending { it.timestamp }
                filteredList.clear()
                filteredList.addAll(reportList)
                adapter.notifyDataSetChanged()
            }
    }

    private fun filterReports(query: String) {

        filteredList.clear()

        if (query.isEmpty()) {

            filteredList.addAll(reportList)

        } else {

            for (report in reportList) {

                if (report.itemName.contains(query, ignoreCase = true)) {

                    filteredList.add(report)

                }
            }
        }

        adapter.notifyDataSetChanged()
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
        // Not required for this feature
    }
}