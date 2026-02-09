package com.example.aracyonetim.model

data class Alert(
    val carId: Int,
    val plate: String,
    val alertType: String,  // "Trafik Sigortası", "Kasko", "Muayene", "MTV"
    val date: String,
    val daysLeft: Int
)
