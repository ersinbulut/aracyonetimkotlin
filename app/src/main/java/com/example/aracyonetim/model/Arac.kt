package com.example.aracyonetim.model

data class Car(
    val id: Int,
    val plate: String,
    val brand: String,
    val km: Int,
    val trafficInsuranceDate: String,  // Trafik Sigortası
    val insuranceDate: String,         // Kasko Bitiş
    val mtvDate: String,               // MTV Ödenme
    val mtvPayment: String,            // MTV Ödeme Durumu
    val trafficInspectionDate: String, // Trafik Muayene
    val kaskoDate: String,             // Kasko
    val tireType: String,              // Lastik Tipi
    val notes: String,                 // Notlar
    val imagePath: String = "",       // Resim yolu (drawable/resimler/xxx.png)
    val ruhsatPdf: String = "",       // Ruhsat PDF
    val muayenePdf: String = "",      // Muayene PDF
    val sigortaPdf: String = "",      // Sigorta PDF
    val kaskoPdf: String = ""         // Kasko PDF
) {
    val imageRes: Int
        get() = when {
            imagePath.contains("expert", ignoreCase = true) -> com.example.aracyonetim.R.drawable.expert
            imagePath.contains("express", ignoreCase = true) -> com.example.aracyonetim.R.drawable.express
            imagePath.contains("proacity", ignoreCase = true) -> com.example.aracyonetim.R.drawable.proacity
            imagePath.contains("taliant", ignoreCase = true) -> com.example.aracyonetim.R.drawable.taliant
            imagePath.contains("duster", ignoreCase = true) -> com.example.aracyonetim.R.drawable.duster
            else -> com.example.aracyonetim.R.drawable.car
        }
}