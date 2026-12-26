import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.tanwir.majelisdisplay"
    compileSdk = 36

    // Kunci relay laporan (opsional). Dibaca dari Gradle property atau environment
    // CI (GitHub Actions secrets LAPORAN_APP_ID / LAPORAN_APP_KEY). Bila kosong,
    // kredensial diisi manual di aplikasi (Pengaturan → Relay laporan bug).
    fun reportSecret(name: String): String =
        (project.findProperty(name) as String?)?.takeIf { it.isNotBlank() }
            ?: System.getenv(name)?.takeIf { it.isNotBlank() }
            ?: ""

    // Karakter kutip/backslash dibuang agar nilai aman ditulis sebagai literal Java.
    val reportAppId = reportSecret("LAPORAN_APP_ID").replace("\\", "").replace("\"", "")
    val reportAppKey = reportSecret("LAPORAN_APP_KEY").replace("\\", "").replace("\"", "")

    defaultConfig {
        applicationId = "com.tanwir.majelisdisplay"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        // Ditulis sebagai BuildConfig; hanya dipakai bila pengguna belum mengisi kredensial.
        buildConfigField("String", "REPORT_APP_ID", "\"$reportAppId\"")
        buildConfigField("String", "REPORT_APP_KEY", "\"$reportAppKey\"")
    }

    // Tanda tangan rilis (Tahap 8): buat berkas keystore.properties di akar repo
    // (jangan ikut Git) berisi storeFile/storePassword/keyAlias/keyPassword,
    // maka APK release otomatis ditandatangani.
    val keystorePropsFile = rootProject.file("keystore.properties")
    if (keystorePropsFile.exists()) {
        val keystoreProps = Properties().apply {
            keystorePropsFile.inputStream().use { load(it) }
        }
        signingConfigs {
            create("release") {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (keystorePropsFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    lint {
        abortOnError = false
    }
}

// Built-in Kotlin (AGP 9): jvmTarget otomatis mengikuti compileOptions.targetCompatibility.
// Bila butuh opsi lain, gunakan blok `kotlin { compilerOptions { ... } }` di sini.

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.foundation)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.coil.compose)
    implementation(libs.kotlinx.serialization.json)

    // QR pairing & pemindai (Wi-Fi lokal).
    implementation(libs.zxing.core)
    implementation(libs.zxing.embedded)

    // Jendela kamera penceramah di atas slide (picture-in-picture).
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    // Pemutar video & audio (materi presentasi).
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)

    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
}
