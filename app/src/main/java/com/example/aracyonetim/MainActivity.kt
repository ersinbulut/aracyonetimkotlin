package com.example.aracyonetim

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aracyonetim.adapter.CarAdapter
import com.example.aracyonetim.db.CarDatabaseHelper
import com.example.aracyonetim.model.Car
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var dbHelper: CarDatabaseHelper
    private lateinit var searchBar: EditText
    private lateinit var btnPrevious: Button
    private lateinit var btnNext: Button
    private lateinit var txtPageInfo: TextView
    
    private var allCars: List<Car> = emptyList()
    private var filteredCars: List<Car> = emptyList()
    private var currentPage = 0
    private val itemsPerPage = 3
    
    companion object {
        private const val NOTIFICATION_PERMISSION_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = CarDatabaseHelper(this)
        
        // Load sample data if database is empty
        if (dbHelper.getCars().isEmpty()) {
            dbHelper.insertSampleData()
        }
        
        recyclerView = findViewById(R.id.recyclerCars)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)
        
        searchBar = findViewById(R.id.searchBar)
        btnPrevious = findViewById(R.id.btnPrevious)
        btnNext = findViewById(R.id.btnNext)
        txtPageInfo = findViewById(R.id.txtPageInfo)
        
        loadCars()
        
        // Setup search functionality
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterCars(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        
        // Pagination buttons
        btnPrevious.setOnClickListener {
            if (currentPage > 0) {
                currentPage--
                updatePageDisplay()
            }
        }
        
        btnNext.setOnClickListener {
            val totalPages = getTotalPages()
            if (currentPage < totalPages - 1) {
                currentPage++
                updatePageDisplay()
            }
        }

        // FAB for adding new car
        findViewById<FloatingActionButton>(R.id.fabAddCar).setOnClickListener {
            startActivity(Intent(this, AddCarActivity::class.java))
        }
        
        // Bottom navigation
        findViewById<LinearLayout>(R.id.navCars).setOnClickListener {
            // Already on this page
        }
        
        findViewById<LinearLayout>(R.id.navAlerts).setOnClickListener {
            startActivity(Intent(this, AlertsActivity::class.java))
        }
        
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_CODE
                )
            } else {
                checkAndSendNotifications()
            }
        } else {
            checkAndSendNotifications()
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                checkAndSendNotifications()
            }
        }
    }
    
    private fun checkAndSendNotifications() {
        val notificationHelper = NotificationHelper(this)
        notificationHelper.checkAndSendNotifications()
    }

    override fun onResume() {
        super.onResume()
        loadCars()
    }
    
    private fun loadCars() {
        try {
            allCars = dbHelper.getCars()
            filteredCars = allCars.toList() // Create a copy
            currentPage = 0
            updatePageDisplay()
        } catch (e: Exception) {
            e.printStackTrace()
            allCars = emptyList()
            filteredCars = emptyList()
            currentPage = 0
            updatePageDisplay()
        }
    }
    
    private fun filterCars(query: String) {
        try {
            filteredCars = if (query.isEmpty()) {
                allCars.toList() // Create a copy
            } else {
                allCars.filter {
                    it.plate.contains(query, ignoreCase = true) ||
                    it.brand.contains(query, ignoreCase = true)
                }.toList() // Create a copy
            }
            currentPage = 0
            updatePageDisplay()
        } catch (e: Exception) {
            e.printStackTrace()
            filteredCars = emptyList()
            updatePageDisplay()
        }
    }
    
    private fun getTotalPages(): Int {
        return if (filteredCars.isEmpty()) 1 else (filteredCars.size + itemsPerPage - 1) / itemsPerPage
    }
    
    private fun updatePageDisplay() {
        try {
            val totalPages = getTotalPages()
            
            // Validate current page
            if (currentPage >= totalPages && totalPages > 0) {
                currentPage = totalPages - 1
            }
            if (currentPage < 0) {
                currentPage = 0
            }
            
            val startIndex = currentPage * itemsPerPage
            val endIndex = minOf(startIndex + itemsPerPage, filteredCars.size)
            
            // Create page items safely by creating a new list
            val pageItems = if (filteredCars.isNotEmpty() && 
                               startIndex >= 0 && 
                               startIndex < filteredCars.size && 
                               endIndex > startIndex && 
                               endIndex <= filteredCars.size) {
                ArrayList(filteredCars.subList(startIndex, endIndex))
            } else {
                emptyList()
            }
            
            recyclerView.adapter = CarAdapter(pageItems)
            
            // Update page info
            txtPageInfo.text = "Sayfa ${currentPage + 1} / $totalPages"
            
            // Enable/disable buttons
            btnPrevious.isEnabled = currentPage > 0
            btnNext.isEnabled = currentPage < totalPages - 1
            
            // Visual feedback for disabled buttons
            btnPrevious.alpha = if (currentPage > 0) 1.0f else 0.5f
            btnNext.alpha = if (currentPage < totalPages - 1) 1.0f else 0.5f
            
            // Scroll to top when page changes
            if (pageItems.isNotEmpty()) {
                recyclerView.scrollToPosition(0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            recyclerView.adapter = CarAdapter(emptyList())
            txtPageInfo.text = "Sayfa 1 / 1"
            btnPrevious.isEnabled = false
            btnNext.isEnabled = false
        }
    }
}
