package com.smartschool.lostandfound.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.smartschool.lostandfound.R
import com.smartschool.lostandfound.adapter.MyReportsAdapter
import com.smartschool.lostandfound.model.Report
import com.smartschool.lostandfound.model.LostItem
import com.smartschool.lostandfound.model.FoundItem
import com.google.firebase.auth.FirebaseAuth
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import android.widget.Toast
import android.widget.ArrayAdapter
import android.widget.Spinner
class MyReportsActivity : AppCompatActivity() {

    private lateinit var recyclerReports: RecyclerView
    private lateinit var adapter: MyReportsAdapter

    private val reportList = ArrayList<Report>()

    private lateinit var db: FirebaseFirestore

    private lateinit var auth: FirebaseAuth
    private lateinit var spinnerSort: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_my_reports)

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

        db = FirebaseFirestore.getInstance()

        auth = FirebaseAuth.getInstance()

        recyclerReports = findViewById(R.id.recyclerReports)

        spinnerSort = findViewById(R.id.spinnerSort)

        val sortOptions = arrayOf(
            "Newest First",
            "Oldest First"
        )
//adapter for spinner showing sort options to option
        val sortAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            sortOptions
        )

        sortAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerSort.adapter = sortAdapter

        spinnerSort.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    sortReports()
                }

                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {}
            }

        recyclerReports.layoutManager = LinearLayoutManager(this)

        adapter = MyReportsAdapter(

            reportList,

            { report ->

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
            },


            { report ->
                deleteReport(report)
            }
        )

        recyclerReports.adapter = adapter
        loadLostItems()
    }
    private fun loadLostItems() {
        reportList.clear()

        db.collection("lost_items")
            .whereEqualTo("userId", auth.currentUser!!.uid)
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
                    report.latitude = lostItem.latitude
                    report.longitude = lostItem.longitude
                    report.timestamp = lostItem.timestamp

                    reportList.add(report)
                }

                adapter.notifyDataSetChanged()

                loadFoundItems()
            }
    }
    private fun loadFoundItems() {

        db.collection("found_items")
            .whereEqualTo("userId", auth.currentUser!!.uid)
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
                    report.latitude = foundItem.latitude
                    report.longitude = foundItem.longitude
                    report.timestamp = foundItem.timestamp

                    reportList.add(report)
                }

                sortReports()
            }
    }

    private fun sortReports() {

        if (spinnerSort.selectedItemPosition == 0) {

            // Newest first
            reportList.sortByDescending { it.timestamp }

        } else {

            // Oldest first
            reportList.sortBy { it.timestamp }
        }

        adapter.notifyDataSetChanged()
    }

    private fun deleteReport(report: Report) {

        AlertDialog.Builder(this)
            .setTitle("Delete Report")
            .setMessage("Are you sure you want to delete this report?")
            .setPositiveButton("Delete") { _, _ ->

                db.collection(report.collectionName)
                    .document(report.documentId)
                    .delete()
                    .addOnSuccessListener {

                        Toast.makeText(
                            this,
                            "Report deleted",
                            Toast.LENGTH_SHORT
                        ).show()

                        reportList.remove(report)
                        adapter.notifyDataSetChanged()

                    }
                    .addOnFailureListener {

                        Toast.makeText(
                            this,
                            "Failed to delete report",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }

            .setNegativeButton("Cancel", null)
            .show()
    }
}

