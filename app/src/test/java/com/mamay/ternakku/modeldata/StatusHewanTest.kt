package com.mamay.ternakku.modeldata

import org.junit.Assert.assertEquals
import org.junit.Test

class StatusHewanTest {

    @Test
    fun memetakanDuaNilaiApi() {
        assertEquals(StatusHewan.TERSEDIA, StatusHewan.dariApi("tersedia"))
        assertEquals(StatusHewan.TERJUAL, StatusHewan.dariApi("terjual"))
    }

    @Test
    fun tidakSensitifHurufBesarKecil() {
        assertEquals(StatusHewan.TERJUAL, StatusHewan.dariApi("TERJUAL"))
        assertEquals(StatusHewan.TERSEDIA, StatusHewan.dariApi("Tersedia"))
    }

    @Test
    fun nilaiTidakDikenalMenjadiFallback() {
        assertEquals(StatusHewan.TIDAK_DIKENAL, StatusHewan.dariApi(""))
        assertEquals(StatusHewan.TIDAK_DIKENAL, StatusHewan.dariApi("dijual"))
    }
}
