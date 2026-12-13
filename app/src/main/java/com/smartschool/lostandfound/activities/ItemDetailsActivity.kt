package com.smartschool.lostandfound.activities

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.smartschool.lostandfound.R
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import android.view.View


class ItemDetailsActivity : AppCompatActivity() {

    private lateinit var imgItem: ImageView

    private lateinit var tvItemName: TextView
    private lateinit var tvType: TextView
    private lateinit var tvCategory: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvDescription: TextView
    private lateinit var tvReporter: TextView

    private lateinit var btnContact: MaterialButton

    private lateinit var db: FirebaseFirestore
    private lateinit var storage: FirebaseStorage

    private lateinit var btnViewTaggedLocation: MaterialButton

    private var latitude = 0.0
    private var longitude = 0.0
    private var googleMap: GoogleMap? = null



    private var reporterEmail = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_item_details)
        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.mapPreview) as SupportMapFragment

        mapFragment.getMapAsync { map ->
            googleMap = map
            showTaggedLocationOnMap()
        }

        db = FirebaseFirestore.getInstance()
        storage = FirebaseStorage.getInstance()

        imgItem = findViewById(R.id.imgItem)

        tvItemName = findViewById(R.id.tvItemName)
        tvType = findViewById(R.id.tvType)
        tvCategory = findViewById(R.id.tvCategory)
        tvLocation = findViewById(R.id.tvLocation)
        tvDate = findViewById(R.id.tvDate)
        tvDescription = findViewById(R.id.tvDescription)
        tvReporter = findViewById(R.id.tvReporter)

        btnContact = findViewById(R.id.btnContact)

        btnViewTaggedLocation = findViewById(R.id.btnViewTaggedLocation)




        // Get report information
        val itemName = intent.getStringExtra("itemName")
        val category = intent.getStringExtra("category")
        val location = intent.getStringExtra("location")
        val date = intent.getStringExtra("date")
        val description = intent.getStringExtra("description")
        val type = intent.getStringExtra("type")
        val userId = intent.getStringExtra("userId")

        // Get image URL

        val imageUrl = intent.getStringExtra("imageUrl")
        val documentId = intent.getStringExtra("documentId")
        val collectionName = intent.getStringExtra("collectionName")
        latitude = intent.getDoubleExtra("latitude", 0.0)
        longitude = intent.getDoubleExtra("longitude", 0.0)

        // Display report information
        tvItemName.text = itemName
        tvCategory.text = category
        tvLocation.text = location
        tvDate.text = date
        tvDescription.text = description
        tvType.text = type



        // Load image from Firebase Storage
        // Load report image
        if (!imageUrl.isNullOrBlank()) {

            loadImageFromStorage(imageUrl)

        } else if (
            !documentId.isNullOrBlank() &&
            !collectionName.isNullOrBlank()
        ) {

            // Image URL was not passed through the Intent.
            // Get it directly from Firestore.
            db.collection(collectionName)
                .document(documentId)
                .get()
                .addOnSuccessListener { document ->

                    val firestoreImageUrl =
                        document.getString("imageUrl")

                    if (!firestoreImageUrl.isNullOrBlank()) {

                        loadImageFromStorage(firestoreImageUrl)

                    } else {

                        imgItem.setImageResource(
                            android.R.drawable.ic_menu_gallery
                        )

                        Toast.makeText(
                            this,
                            "This report has no image",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .addOnFailureListener { error ->

                    Toast.makeText(
                        this,
                        "Could not load report: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

        } else {

            imgItem.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        // Load reporter information
        if (!userId.isNullOrEmpty()) {

            db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->

                    if (document.exists()) {

                        val name = document.getString("name") ?: "Unknown"
                        reporterEmail = document.getString("email") ?: ""

                        tvReporter.text = "$name\n$reporterEmail"

                    } else {

                        tvReporter.text = "Reporter not found"
                    }
                }
                .addOnFailureListener {

                    tvReporter.text = "Unable to load reporter"
                }
        }

        // Lost / Found color
        if (type.equals("Lost", ignoreCase = true)) {

            tvType.setTextColor(
                getColor(android.R.color.holo_red_dark)
            )

        } else {

            tvType.setTextColor(
                getColor(android.R.color.holo_green_dark)
            )
        }
        btnViewTaggedLocation.setOnClickListener {

            if (latitude == 0.0 && longitude == 0.0) {
                Toast.makeText(
                    this,
                    "Tagged location is not available",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val mapUri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude"
            )

            val intent = Intent(Intent.ACTION_VIEW, mapUri)

            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Could not open Maps: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // Contact reporter
        btnContact.setOnClickListener {

            if (reporterEmail.isEmpty()) {

                Toast.makeText(
                    this,
                    "Reporter email not available",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val emailIntent = Intent(Intent.ACTION_SENDTO)

            emailIntent.data = Uri.parse("mailto:$reporterEmail")

            emailIntent.putExtra(
                Intent.EXTRA_SUBJECT,
                "Regarding your Lost & Found report"
            )

            emailIntent.putExtra(
                Intent.EXTRA_TEXT,
                "Hi,\n\nI am contacting you regarding your Lost & Found report for \"${tvItemName.text}\"."
            )

            startActivity(emailIntent)
        }

        // Handle system bars
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }
    }


    private fun showTaggedLocationOnMap() {

        if (latitude == 0.0 && longitude == 0.0) {
            return
        }

        val location = LatLng(latitude, longitude)

        googleMap?.clear()

        googleMap?.addMarker(
            MarkerOptions()
                .position(location)
                .title("Tagged Location")
        )

        googleMap?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(location, 16f)
        )

        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.mapPreview)
                    as SupportMapFragment

        mapFragment.view?.visibility = View.VISIBLE
    }
    private fun getOsmCategory(location: String): String {

        return when {
            location.contains("library", ignoreCase = true) ->
                "amenity=library"

            location.contains("cafe", ignoreCase = true) ||
                    location.contains("cafeteria", ignoreCase = true) ->
                "amenity=cafe"

            location.contains("mensa", ignoreCase = true) ->
                "amenity=restaurant"

            location.contains("restaurant", ignoreCase = true) ->
                "amenity=restaurant"

            location.contains("parking", ignoreCase = true) ->
                "amenity=parking"

            location.contains("gym", ignoreCase = true) ||
                    location.contains("sport", ignoreCase = true) ->
                "leisure=sports_centre"

            else ->
                ""
        }
    }
    private fun loadImageFromStorage(imageUrl: String) {

        val imageReference = storage.getReferenceFromUrl(imageUrl)

        imageReference.getBytes(5 * 1024 * 1024)
            .addOnSuccessListener { bytes ->

                val bitmap = BitmapFactory.decodeByteArray(
                    bytes,
                    0,
                    bytes.size
                )

                if (bitmap != null) {

                    imgItem.setImageBitmap(bitmap)

                } else {

                    Toast.makeText(
                        this,
                        "Image could not be decoded",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnFailureListener { error ->

                Toast.makeText(
                    this,
                    "IMAGE ERROR: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}

