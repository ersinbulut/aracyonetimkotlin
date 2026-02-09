package com.example.aracyonetim

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.example.aracyonetim.model.Car
import java.io.File
import java.io.FileOutputStream

class CarDetailActivity : AppCompatActivity() {

    private lateinit var car: Car

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_car_detail)

        // Get car ID from intent
        val carId = intent.getIntExtra("CAR_ID", -1)
        if (carId == -1) {
            finish()
            return
        }

        // Load car data
        val db = com.example.aracyonetim.db.CarDatabaseHelper(this)
        car = db.getCars().find { it.id == carId } ?: run {
            finish()
            return
        }

        // Set title
        supportActionBar?.title = car.plate

        // Bind data to views
        findViewById<ImageView>(R.id.imgCarDetail).setImageResource(car.imageRes)
        findViewById<TextView>(R.id.txtDetailPlate).text = car.plate
        findViewById<TextView>(R.id.txtDetailBrand).text = car.brand
        findViewById<TextView>(R.id.txtDetailKm).text = "${car.km} km"
        findViewById<TextView>(R.id.txtDetailTrafficInsurance).text = "Trafik Sigortası: ${car.trafficInsuranceDate}"
        findViewById<TextView>(R.id.txtDetailInsurance).text = "Kasko Bitiş: ${car.insuranceDate}"
        findViewById<TextView>(R.id.txtDetailMtv).text = "MTV: ${car.mtvDate}"
        findViewById<TextView>(R.id.txtDetailMtvPayment).text = "MTV Ödeme: ${car.mtvPayment}"
        findViewById<TextView>(R.id.txtDetailInspection).text = "Muayene: ${car.trafficInspectionDate}"
        findViewById<TextView>(R.id.txtDetailKasko).text = "Kasko: ${car.kaskoDate}"
        findViewById<TextView>(R.id.txtDetailTire).text = "Lastik: ${car.tireType}"
        findViewById<TextView>(R.id.txtDetailNotes).text = car.notes

        // PDF Share buttons
        findViewById<Button>(R.id.btnShareRuhsat).setOnClickListener {
            sharePDF(car.ruhsatPdf, "Ruhsat - ${car.plate}")
        }
        findViewById<Button>(R.id.btnShareMuayene).setOnClickListener {
            sharePDF(car.muayenePdf, "Muayene - ${car.plate}")
        }
        findViewById<Button>(R.id.btnShareSigorta).setOnClickListener {
            sharePDF(car.sigortaPdf, "Sigorta - ${car.plate}")
        }
        findViewById<Button>(R.id.btnShareKasko).setOnClickListener {
            sharePDF(car.kaskoPdf, "Kasko - ${car.plate}")
        }
    }

    private fun sharePDF(assetPath: String, title: String) {
        if (assetPath.isEmpty()) {
            Toast.makeText(this, "PDF dosyası bulunamadı", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // Copy PDF from assets to cache
            val inputStream = assets.open(assetPath)
            val outputFile = File(cacheDir, assetPath.substringAfterLast("/"))
            val outputStream = FileOutputStream(outputFile)

            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()

            // Share the file
            val uri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                outputFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "PDF Paylaş"))
        } catch (e: Exception) {
            Toast.makeText(this, "PDF paylaşılamadı: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
