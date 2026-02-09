package com.example.aracyonetim.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.aracyonetim.model.Car
import com.example.aracyonetim.R

class CarDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "cars.db", null, 3) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE cars (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                plate TEXT,
                brand TEXT,
                km INTEGER,
                traffic_insurance_date TEXT,
                insurance_date TEXT,
                mtv_date TEXT,
                mtv_payment TEXT,
                traffic_inspection_date TEXT,
                kasko_date TEXT,
                tire_type TEXT,
                notes TEXT,
                image_path TEXT,
                ruhsat_pdf TEXT,
                muayene_pdf TEXT,
                sigorta_pdf TEXT,
                kasko_pdf TEXT
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE cars ADD COLUMN traffic_insurance_date TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN insurance_date TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN mtv_date TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN mtv_payment TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN traffic_inspection_date TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN kasko_date TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN tire_type TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN notes TEXT DEFAULT ''")
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE cars ADD COLUMN image_path TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN ruhsat_pdf TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN muayene_pdf TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN sigorta_pdf TEXT DEFAULT ''")
            db.execSQL("ALTER TABLE cars ADD COLUMN kasko_pdf TEXT DEFAULT ''")
        }
    }

    fun addCar(
        plate: String,
        brand: String,
        km: Int,
        trafficInsuranceDate: String = "",
        insuranceDate: String = "",
        mtvDate: String = "",
        mtvPayment: String = "",
        trafficInspectionDate: String = "",
        kaskoDate: String = "",
        tireType: String = "",
        notes: String = "",
        imagePath: String = "",
        ruhsatPdf: String = "",
        muayenePdf: String = "",
        sigortaPdf: String = "",
        kaskoPdf: String = ""
    ) {
        val db = writableDatabase
        val values = ContentValues()
        values.put("plate", plate)
        values.put("brand", brand)
        values.put("km", km)
        values.put("traffic_insurance_date", trafficInsuranceDate)
        values.put("insurance_date", insuranceDate)
        values.put("mtv_date", mtvDate)
        values.put("mtv_payment", mtvPayment)
        values.put("traffic_inspection_date", trafficInspectionDate)
        values.put("kasko_date", kaskoDate)
        values.put("tire_type", tireType)
        values.put("notes", notes)
        values.put("image_path", imagePath)
        values.put("ruhsat_pdf", ruhsatPdf)
        values.put("muayene_pdf", muayenePdf)
        values.put("sigorta_pdf", sigortaPdf)
        values.put("kasko_pdf", kaskoPdf)
        db.insert("cars", null, values)
    }

    fun getCars(): List<Car> {
        val list = mutableListOf<Car>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM cars ORDER BY id DESC", null)

        try {
            while (cursor.moveToNext()) {
                list.add(
                    Car(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getInt(3),
                        cursor.getString(4) ?: "",
                        cursor.getString(5) ?: "",
                        cursor.getString(6) ?: "",
                        cursor.getString(7) ?: "",
                        cursor.getString(8) ?: "",
                        cursor.getString(9) ?: "",
                        cursor.getString(10) ?: "",
                        cursor.getString(11) ?: "",
                        cursor.getString(12) ?: "",
                        cursor.getString(13) ?: "",
                        cursor.getString(14) ?: "",
                        cursor.getString(15) ?: "",
                        cursor.getString(16) ?: ""
                    )
                )
            }
        } finally {
            cursor.close()
        }
        return list
    }

    fun insertSampleData() {
        val db = writableDatabase
        try {
            // Only insert if table is truly empty (don't delete existing data)
            val cursor = db.rawQuery("SELECT COUNT(*) FROM cars", null)
            cursor.moveToFirst()
            val count = cursor.getInt(0)
            cursor.close()
            
            if (count > 0) {
                return // Already has data, don't insert samples
            }
            
            // Insert sample vehicles
            addCar("34MGL03", "RENAULT EXPRESS", 61000, 
                "2025-09-17", "2026-08-20", "2025-12-24", 
                "2025 Ocak ve Temmuz Ödendi", "2026-09-07", "2026-09-07",
                "185/65 R15T KIŞ",
                "1-) İlk bakım 20 bin km 27.03.2024 tarihinde rutin bakım yapıldı.\n" +
                "2-) Ön fren balata değişimi 30 bin km 27.07.2024 tarihinde\n" +
                "3-) İkinci bakım 40 bin km 22.11.2024 tarihinde rutin bakım yapıldı.",
                "express.png",
                "Araclar/ruhsatlar/34MGL03.pdf",
                "Araclar/muayne/03muayne.pdf",
                "Araclar/sigorta/03sigorta.pdf",
                "Araclar/kasko/03kasko.pdf")
            
            addCar("34MGL04", "RENAULT EXPRESS", 43320,
                "2026-02-05", "2026-08-20", "2025-08-18",
                "2025 Ocak ve Temmuz Ödendi", "2026-09-07", "2026-09-07",
                "185/65 R15T KIŞ",
                "1-) İlk bakım 20 bin km 13.06.2024 tarihinde rutin bakım yapıldı.\n" +
                "2-) 4 Kasım 2024 tarihinde Rot balans ayarı yapıldı.",
                "express.png",
                "Araclar/ruhsatlar/34MGL04.pdf",
                "Araclar/muayne/04muayne.pdf",
                "Araclar/sigorta/04sigorta.pdf",
                "Araclar/kasko/04kasko.pdf")
            
            addCar("34MGL12", "PEJOUT EXPERT", 22079,
                "2024-11-29", "2026-11-28", "2025-12-24",
                "2025 Ocak ve Temmuz Ödendi", "2026-03-13", "2026-03-13",
                "215/65 R16 KIŞ",
                "1-) 28.08.2024 te airbag açılması sebebi ile serviste tamir görüp 28.11.2024 tarihinde teslim alındı.",
                "expert.png",
                "Araclar/ruhsatlar/34MGL12.pdf",
                "Araclar/muayne/12muayne.pdf",
                "Araclar/sigorta/12sigorta.pdf",
                "Araclar/kasko/12kasko.pdf")
            
            addCar("34MGL18", "TOYOTA PROACİTY", 32900,
                "2025-09-10", "2026-04-30", "2025-09-10",
                "2025 Ocak ve Temmuz Ödendi", "2026-04-04", "2026-04-04",
                "205/60 R16 KIŞ",
                "1-) 14.01.2025 tarihinde yazılım güncellemesi için ücretsiz servis e götürüldü.",
                "proacity.png",
                "Araclar/ruhsatlar/34MGL18.pdf",
                "Araclar/muayne/18muayne.pdf",
                "Araclar/sigorta/18sigorta.pdf",
                "Araclar/kasko/18kasko.pdf")
            
            addCar("34MGL43", "RENAULT TALİANT", 20521,
                "2025-11-05", "2027-12-06", "2025-02-10",
                "2025 Ocak ve Temmuz Ödendi", "2026-02-13", "2026-02-13",
                "185/65/15 Kış",
                "1-) 14.03.2025 de aracın sol aynası orjinali ile değiştirildi",
                "taliant.png",
                "Araclar/ruhsatlar/34mgl43.pdf",
                "Araclar/muayne/43muayne.pdf",
                "Araclar/sigorta/43sigorta.pdf",
                "Araclar/kasko/43kasko.pdf")
            
            addCar("34MGL123", "RENAULT DUSTER", 500,
                "2025-02-28", "2028-02-28", "2025-04-07",
                "2025 Ocak ve Temmuz Ödendi", "2026-04-07", "2026-04-07",
                "215/65 R17 99H YAZ", "",
                "duster.png",
                "Araclar/ruhsatlar/34mgl123.pdf",
                "Araclar/muayne/123muayne.pdf",
                "Araclar/sigorta/123sigorta.pdf",
                "Araclar/kasko/123kasko.pdf")
        } finally {
            db.close()
        }
    }
}
