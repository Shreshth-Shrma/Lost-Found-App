package com.smartschool.lostandfound.activities

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.smartschool.lostandfound.R
import java.util.Calendar
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.smartschool.lostandfound.model.LostItem
import android.util.Log
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference;
import com.google.firebase.auth.FirebaseAuth
import android.Manifest
import android.content.pm.PackageManager
import android.os.Environment
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions


class ReportLostActivity : AppCompatActivity() {

    private lateinit var etDateLost: TextInputEditText
    private lateinit var etItemName: TextInputEditText
    private lateinit var actCategory: MaterialAutoCompleteTextView
    private lateinit var etLocation: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var btnSubmitLost: MaterialButton
    private lateinit var btnTagLocation: MaterialButton
    private lateinit var imgPreview: ImageView
    private lateinit var btnUploadImage: MaterialButton
    private lateinit var tilDateLost: TextInputLayout

    private lateinit var db: FirebaseFirestore

    private lateinit var auth: FirebaseAuth

    private lateinit var storage: FirebaseStorage

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null
    private var googleMap: GoogleMap? = null

    private var selectedImageUri: Uri? = null


private lateinit var cameraImageUri: Uri

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->

            if (success) {

                selectedImageUri = cameraImageUri

                imgPreview.setImageURI(cameraImageUri)
                imgPreview.visibility = View.VISIBLE

                btnUploadImage.text = "Change Photo"
                btnUploadImage.icon =
                    getDrawable(android.R.drawable.ic_menu_edit)

                Toast.makeText(
                    this,
                    "Photo captured successfully",
                    Toast.LENGTH_SHORT
                ).show()

            } else {
                Toast.makeText(
                    this,
                    "Photo capture cancelled",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private val cameraPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                openCamera()
            } else {
                Toast.makeText(
                    this,
                    "Camera permission is required",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                getCurrentLocation()
            } else {
                Toast.makeText(
                    this,
                    "Location permission is required for geo-tagging",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_report_lost)

        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.mapPreview) as SupportMapFragment

        mapFragment.getMapAsync { map ->
            googleMap = map

            // Show a tagged location if one already exists
            if (currentLatitude != null && currentLongitude != null) {
                showLocationOnMap()
            }
        }

        db = FirebaseFirestore.getInstance()
        storage = FirebaseStorage.getInstance()

        auth = FirebaseAuth.getInstance()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Initialize Views
        etItemName = findViewById(R.id.etItemName)
        actCategory = findViewById(R.id.actCategory)
        etLocation = findViewById(R.id.etLocation)
        etDateLost = findViewById(R.id.etDateLost)
        etDescription = findViewById(R.id.etDescription)
        imgPreview = findViewById(R.id.imgPreview)
        btnUploadImage = findViewById(R.id.btnUploadImage)
        btnSubmitLost = findViewById(R.id.btnSubmitLost)
        btnTagLocation = findViewById(R.id.btnTagLocation)
        tilDateLost = findViewById(R.id.tilDateLost)

        // Upload Image Button
        btnUploadImage.setOnClickListener {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                openCamera()
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
        btnTagLocation.setOnClickListener {
            getCurrentLocation()
        }
        btnSubmitLost.setOnClickListener {
            validateForm()
        }

        // Window Insets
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

        // Category Dropdown
        val categories = listOf(
            "Bag / Backpack",
            "Laptop",
            "Mobile Phone",
            "Watch",
            "Keys",
            "Books / Notes",
            "ID Card",
            "Wallet",
            "Earphones / Headphones",
            "Glasses",
            "Clothing",
            "Umbrella",
            "Water Bottle",
            "Charger / Electronics",
            "Other"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            categories
        )

        actCategory.setAdapter(adapter)

        actCategory.setOnClickListener {
            actCategory.showDropDown()
        }

        // Date Picker
        etDateLost.setOnClickListener {
            showDatePicker()
        }

        etDateLost.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                showDatePicker()
            }
        }
    }
    private fun showLocationOnMap() {
        val lat = currentLatitude ?: return
        val lng = currentLongitude ?: return

        val location = LatLng(lat, lng)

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
    private fun openCamera() {

        val imageFile = File.createTempFile(
            "lost_item_",
            ".jpg",
            cacheDir
        )

        cameraImageUri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            imageFile
        )

        cameraLauncher.launch(cameraImageUri)
    }

    private fun showDatePicker() {

        val calendar = Calendar.getInstance()

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->

                val date = String.format(
                    "%02d/%02d/%04d",
                    selectedDay,
                    selectedMonth + 1,
                    selectedYear
                )

                etDateLost.setText(date)
                tilDateLost.error = null

            },
            year,
            month,
            day
        )

        // Prevent future dates
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()

        datePickerDialog.show()
    }

    private fun getCurrentLocation() {

        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->

                if (location != null) {

                    currentLatitude = location.latitude
                    currentLongitude = location.longitude
                    showLocationOnMap()
                    btnTagLocation.text = "✓ Location Tagged"
                    Toast.makeText(
                        this,
                        "Location tagged successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Could not get current location. Please try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Unable to get location",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun validateForm() {

        when {

            etItemName.text.toString().trim().isEmpty() -> {
                etItemName.error = "Enter item name"
                etItemName.requestFocus()
            }

            actCategory.text.toString().trim().isEmpty() -> {
                actCategory.error = "Select category"
                actCategory.requestFocus()
            }

            etLocation.text.toString().trim().isEmpty() -> {
                etLocation.error = "Enter location"
                etLocation.requestFocus()
            }

            etDateLost.text.toString().trim().isEmpty() -> {
                tilDateLost.error = "Select date"
            }

            etDescription.text.toString().trim().isEmpty() -> {
                etDescription.error = "Enter description"
                etDescription.requestFocus()
            }

            selectedImageUri == null -> {
                Toast.makeText(
                    this,
                    "Please upload a photo",
                    Toast.LENGTH_SHORT
                ).show()
            }

            else -> {

                val currentUser = auth.currentUser
                Log.d("AUTH_TEST", "UID = ${currentUser?.uid}")

                if (currentUser == null) {
                    Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
                    return
                }

                 val lostItem = LostItem(
                    etItemName.text.toString().trim(),
                    actCategory.text.toString().trim(),
                    etLocation.text.toString().trim(),
                    etDateLost.text.toString().trim(),
                    etDescription.text.toString().trim(),
                     currentUser.uid,
                     System.currentTimeMillis()
                )
                if (currentLatitude != null && currentLongitude != null) {
                    lostItem.latitude = currentLatitude!!
                    lostItem.longitude = currentLongitude!!
                }

                val imageUri = selectedImageUri

                if (imageUri == null) {
                    Toast.makeText(this, "Please upload a photo", Toast.LENGTH_SHORT).show()
                    return
                }

                val imageRef = storage.reference
                    .child("report_images")
                    .child(currentUser.uid)
                    .child("${System.currentTimeMillis()}.jpg")

                imageRef.putFile(imageUri)
                    .addOnSuccessListener {

                        imageRef.downloadUrl
                            .addOnSuccessListener { downloadUri ->

                                // Save the Firebase Storage URL in the LostItem
                                lostItem.imageUrl = downloadUri.toString()

                                // Now save the report in Firestore
                                db.collection("lost_items")
                                    .add(lostItem)
                                    .addOnSuccessListener {

                                        Toast.makeText(
                                            this,
                                            "Lost Item Report Submitted Successfully!",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        setResult(RESULT_OK)
                                        finish()
                                    }
                                    .addOnFailureListener { error ->

                                        Log.e("FIRESTORE", "Error", error)

                                        Toast.makeText(
                                            this,
                                            "Failed to save report: ${error.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            }
                            .addOnFailureListener { error ->

                                Log.e("STORAGE_URL", "Error", error)

                                Toast.makeText(
                                    this,
                                    "Failed to get image URL",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    }
                    .addOnFailureListener { error ->

                        Log.e("STORAGE_UPLOAD", "Error", error)

                        Toast.makeText(
                            this,
                            "Failed to upload image: ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

            }


            }
        }


    private fun clearForm() {

        etItemName.text?.clear()
        actCategory.setText("", false)
        etLocation.text?.clear()
        etDateLost.text?.clear()
        etDescription.text?.clear()

        selectedImageUri = null

        imgPreview.setImageDrawable(null)
        imgPreview.visibility = View.GONE

        btnUploadImage.text = "Upload Photo"
        btnUploadImage.setIconResource(android.R.drawable.ic_menu_camera)
    }
}