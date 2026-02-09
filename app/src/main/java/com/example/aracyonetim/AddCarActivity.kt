package com.example.aracyonetim

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aracyonetim.db.CarDatabaseHelper

class AddCarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_car)

        val editPlate = findViewById<EditText>(R.id.editPlate)
        val editBrand = findViewById<EditText>(R.id.editBrand)
        val editKm = findViewById<EditText>(R.id.editKm)
        val btnSave = findViewById<Button>(R.id.btnSave)

        btnSave.setOnClickListener {
            val plate = editPlate.text.toString()
            val brand = editBrand.text.toString()
            val kmText = editKm.text.toString()

            if (plate.isEmpty() || brand.isEmpty() || kmText.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val km = kmText.toIntOrNull()
            if (km == null) {
                Toast.makeText(this, "Geçerli bir km değeri girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val db = CarDatabaseHelper(this)
            db.addCar(plate, brand, km)
            Toast.makeText(this, "Araç başarıyla eklendi", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
