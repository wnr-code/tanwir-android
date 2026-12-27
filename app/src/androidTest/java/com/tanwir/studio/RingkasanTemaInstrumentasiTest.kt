package com.tanwir.studio

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tanwir.studio.domain.RingkasanTema
import com.tanwir.studio.ui.theme.AppThemes
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Uji instrumentasi (Iterasi 74): daftar nama tema di `domain/RingkasanTema`
 * harus sama persis dengan preset yang benar-benar dipakai Theme Studio.
 *
 * Alasannya: `RingkasanTema` sengaja bebas Compose supaya bisa diuji di JVM,
 * sehingga daftar namanya terduplikasi. Tanpa uji ini, menambah tema baru di
 * `AppThemes` akan membuat pratinjau cadangan menampilkan id mentah
 * ("seminar-2") alih-alih nama yang enak dibaca.
 */
@RunWith(AndroidJUnit4::class)
class RingkasanTemaInstrumentasiTest {

    @Test
    fun semua_preset_tema_punya_nama_ringkas() {
        val idPreset = AppThemes.presets.map { it.id }.toSet()
        assertEquals(
            "daftar tema di RingkasanTema berbeda dengan AppThemes",
            idPreset,
            RingkasanTema.NAMA.keys.toSet()
        )
        AppThemes.presets.forEach { preset ->
            assertEquals(preset.name, RingkasanTema.nama(preset.id))
        }
    }
}
