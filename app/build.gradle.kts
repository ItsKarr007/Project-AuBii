plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "karimah.zakkiyah.projectaubii"

    compileSdk = 36   // lebih sederhana dan aman

    defaultConfig {
        applicationId = "karimah.zakkiyah.projectaubii"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        viewBinding = true
        // dataBinding = true   ← kamu bisa matikan dulu kalau tidak dipakai
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // CardView - ini yang kamu butuhkan untuk layout yang saya berikan
    implementation("androidx.cardview:cardview:1.0.0")

    // Optional: Material Components (sudah ada, tapi pastikan tetap)
    implementation("com.google.android.material:material:1.12.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}