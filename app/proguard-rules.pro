# Aturan R8 untuk Majelis Display (build release minify + shrink resources).
# Library (media3, coil, Room, Compose) membawa aturan konsumennya sendiri;
# di bawah ini aturan untuk kode aplikasi + kotlinx.serialization + zxing.

# --- kotlinx.serialization (protokol remote, backup JSON, objek slide) ---
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

-keep,includedescriptorclasses class com.tanwir.majelisdisplay.**$$serializer { *; }
-keepclassmembers class com.tanwir.majelisdisplay.** {
    *** Companion;
}
-keepclasseswithmembers class com.tanwir.majelisdisplay.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# --- zxing (pembaca/penulis QR pairing) ---
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

# --- enum aman dari R8 ---
-keepclassmembers enum com.tanwir.majelisdisplay.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
