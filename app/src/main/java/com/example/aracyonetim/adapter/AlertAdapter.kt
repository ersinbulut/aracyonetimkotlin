package com.example.aracyonetim.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aracyonetim.CarDetailActivity
import com.example.aracyonetim.R
import com.example.aracyonetim.model.Alert

class AlertAdapter(private val list: List<Alert>) :
    RecyclerView.Adapter<AlertAdapter.AlertViewHolder>() {

    class AlertViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val plate: TextView = view.findViewById(R.id.txtAlertPlate)
        val message: TextView = view.findViewById(R.id.txtAlertMessage)
        val date: TextView = view.findViewById(R.id.txtAlertDate)
        val daysLeft: TextView = view.findViewById(R.id.txtDaysLeft)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alert, parent, false)
        return AlertViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
        val alert = list[position]
        holder.plate.text = alert.plate
        holder.message.text = "${alert.alertType} tarihi yaklaşıyor"
        holder.date.text = alert.date
        holder.daysLeft.text = if (alert.daysLeft == 0) "Bugün" else "${alert.daysLeft} gün"
        
        // Click to open car detail
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, CarDetailActivity::class.java)
            intent.putExtra("CAR_ID", alert.carId)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = list.size
}
