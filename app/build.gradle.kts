plugins {
    id("com.android.application")
    kotlin("android")
}


android {
    namespace = "com.example.aracyonetim"
    compileSdk = 33   // ✅ STABİL

    defaultConfig {
        applicationId = "com.example.aracyonetim"
        minSdk = 21    // ✅ Android 5.0
        targetSdk = 33 // ✅ Güvenli
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {

    // Core (J2 için optimize edilmiş versiyon)
    implementation("androidx.core:core-ktx:1.9.0")

    // AppCompat (J2 için olmazsa olmaz)
    implementation("androidx.appcompat:appcompat:1.6.1")

    // RecyclerView (Hafif versiyon)
    implementation("androidx.recyclerview:recyclerview:1.2.1")

    // CardView
    implementation("androidx.cardview:cardview:1.0.0")

    // Material Design (J2 UYUMLU - Daha hafif)
    implementation("com.google.android.material:material:1.8.0")

    // Test
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
