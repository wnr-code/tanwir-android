// Root build file — konfigurasi plugin untuk seluruh modul.
// AGP 9 memakai built-in Kotlin: plugin org.jetbrains.kotlin.android TIDAK dipakai lagi.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}
