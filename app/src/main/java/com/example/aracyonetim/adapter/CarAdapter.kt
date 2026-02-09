package com.example.aracyonetim.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aracyonetim.CarDetailActivity
import com.example.aracyonetim.R
import com.example.aracyonetim.model.Car
import java.text.SimpleDateFormat
import java.util.*

class CarAdapter(private val list: List<Car>) :
    RecyclerView.Adapter<CarAdapter.CarViewHolder>() {

    class CarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val plate: TextView = view.findViewById(R.id.txtPlate)
        val brand: TextView = view.findViewById(R.id.txtBrand)
        val km: TextView = view.findViewById(R.id.txtKm)
        val image: ImageView = view.findViewById(R.id.imgCar)
        val warningIcon: ImageView = view.findViewById(R.id.imgWarning)
        val btnDetails: Button = view.findViewById(R.id.btnDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_car, parent, false)
        return CarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        val car = list[position]
        holder.plate.text = car.plate
        holder.brand.text = car.brand.uppercase()
        holder.km.text = String.format("%,d km", car.km).replace(',', '.')
        holder.image.setImageResource(car.imageRes)
        
        // Check if any date is approaching (within 30 days)
        val hasWarning = checkForWarnings(car)
        holder.warningIcon.visibility = if (hasWarning) View.VISIBLE else View.GONE
        
        // Click listener for details button
        holder.btnDetails.setOnClickListener {
            val intent = Intent(holder.itemView.context, CarDetailActivity::class.java)
            intent.putExtra("CAR_ID", car.id)
            holder.itemView.context.startActivity(intent)
        }
        
        // Also make entire card clickable
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, CarDetailActivity::class.java)
            intent.putExtra("CAR_ID", car.id)
            holder.itemView.context.startActivity(intent)
        }
    }

    private fun checkForWarnings(car: Car): Boolean {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDate = Date()
        val warningDays = 30L * 24 * 60 * 60 * 1000 // 30 days in milliseconds
        
        val dates = listOf(
            car.trafficInsuranceDate,
            car.insuranceDate,
            car.trafficInspectionDate,
            car.kaskoDate,
            car.mtvDate
        )
        
        return dates.any { dateString ->
            if (dateString.isNotEmpty()) {
                try {
                    val date = dateFormat.parse(dateString)
                    date != null && date.time - currentDate.time <= warningDays && date.time >= currentDate.time
                } catch (e: Exception) {
                    false
                }
            } else {
                false
            }
        }
    }

    override fun getItemCount() = list.size
}
