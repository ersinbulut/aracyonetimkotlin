package com.example.aracyonetim

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aracyonetim.adapter.AlertAdapter
import com.example.aracyonetim.db.CarDatabaseHelper
import com.example.aracyonetim.model.Alert
import java.text.SimpleDateFormat
import java.util.*

class AlertsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var dbHelper: CarDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alerts)

        dbHelper = CarDatabaseHelper(this)
        recyclerView = findViewById(R.id.recyclerAlerts)
        emptyState = findViewById(R.id.emptyState)
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)
        
        loadAlerts()
        
        // Bottom navigation
        findViewById<LinearLayout>(R.id.navCars).setOnClickListener {
            finish() // Go back to MainActivity
        }
        
        findViewById<LinearLayout>(R.id.navAlerts).setOnClickListener {
            // Already on this page
        }
    }
    
    private fun loadAlerts() {
        val alerts = mutableListOf<Alert>()
        val cars = dbHelper.getCars()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDate = Date()
        val warningDays = 30L * 24 * 60 * 60 * 1000 // 30 days
        
        for (car in cars) {
            // Check each date type
            checkDate(car.id, car.plate, "Trafik Sigortası", car.trafficInsuranceDate, 
                     currentDate, dateFormat, warningDays, alerts)
            checkDate(car.id, car.plate, "Kasko", car.kaskoDate, 
                     currentDate, dateFormat, warningDays, alerts)
            checkDate(car.id, car.plate, "Muayene", car.trafficInspectionDate, 
                     currentDate, dateFormat, warningDays, alerts)
            checkDate(car.id, car.plate, "MTV", car.mtvDate, 
                     currentDate, dateFormat, warningDays, alerts)
            checkDate(car.id, car.plate, "Kasko Bitiş", car.insuranceDate, 
                     currentDate, dateFormat, warningDays, alerts)
        }
        
        // Sort by days left (most urgent first)
        alerts.sortBy { it.daysLeft }
        
        if (alerts.isEmpty()) {
            recyclerView.visibility = View.GONE
            emptyState.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            emptyState.visibility = View.GONE
            recyclerView.adapter = AlertAdapter(alerts)
        }
    }
    
    private fun checkDate(
        carId: Int,
        plate: String,
        type: String,
        dateString: String,
        currentDate: Date,
        dateFormat: SimpleDateFormat,
        warningDays: Long,
        alerts: MutableList<Alert>
    ) {
        if (dateString.isNotEmpty()) {
            try {
                val date = dateFormat.parse(dateString)
                if (date != null) {
                    val daysLeft = ((date.time - currentDate.time) / (24 * 60 * 60 * 1000)).toInt()
                    if (daysLeft >= 0 && daysLeft <= 30) {
                        alerts.add(Alert(carId, plate, type, dateString, daysLeft))
                    }
                }
            } catch (e: Exception) {
                // Invalid date format, skip
            }
        }
    }
}
