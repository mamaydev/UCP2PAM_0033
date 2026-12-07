package com.mamay.ternakku.modeldata

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MapperTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun decodeDataHewanMengabaikanFieldTambahan() {
        val body = """
            {
              "id": 3,
              "nama": "Kambing Anubis",
              "jenis": "Kambing",
              "tanggal_lahir": "2023-05-20",
              "harga": 45000000,
              "status": "tersedia",
              "createdAt": "2026-04-30T16:52:05.000Z",
              "updatedAt": "2026-04-30T16:52:05.000Z"
            }
        """.trimIndent()

        val data = json.decodeFromString<DataHewan>(body)
        assertEquals(3, data.id)
        assertEquals("Kambing Anubis", data.nama)
        assertEquals("2023-05-20", data.tanggalLahir)
        assertEquals(45000000, data.harga)
    }

    @Test
    fun decodeTanggalNull() {
        val data = json.decodeFromString<DataHewan>(
            """{"id":1,"nama":"Sapi","jenis":"Sapi","tanggal_lahir":null,"harga":1,"status":"tersedia"}"""
        )
        assertNull(data.keHewan().tanggalLahir)
    }

    @Test
    fun decodeResponsDaftar() {
        val body = """
            {"success":true,"message":"ok","data":[
              {"id":1,"nama":"Sapi","jenis":"Sapi","tanggal_lahir":"2023-05-20","harga":1000,"status":"tersedia"}
            ]}
        """.trimIndent()
        val respons = json.decodeFromString<ResponsDaftarHewan>(body)
        assertTrue(respons.success)
        assertEquals(1, respons.data.size)
        assertEquals(1, respons.data.first().keHewan().id)
    }

    @Test
    fun statusHewanDipetakan() {
        assertEquals(StatusHewan.TERSEDIA, StatusHewan.dariApi("tersedia"))
        assertEquals(StatusHewan.TERJUAL, StatusHewan.dariApi("TERJUAL"))
        assertEquals(StatusHewan.TIDAK_DIKENAL, StatusHewan.dariApi("hilang"))
    }

    @Test
    fun formKeBodyHewan() {
        val form = FormHewan(
            nama = "  Domba Garut ",
            jenis = " Domba ",
            tanggalLahir = "2026-12-08",
            hargaTeks = "3500000",
            status = StatusHewan.TERJUAL
        )
        val body = form.toBodyHewan()
        assertEquals("Domba Garut", body.nama)
        assertEquals("Domba", body.jenis)
        assertEquals("2026-12-08", body.tanggalLahir)
        assertEquals(3500000, body.harga)
        assertEquals("terjual", body.status)
    }

    @Test
    fun hewanKeFormMengisiHargaDanStatus() {
        val hewan = Hewan(
            id = 7,
            nama = "Ayam Kampung",
            jenis = "Ayam",
            tanggalLahir = null,
            harga = 150000,
            status = StatusHewan.TERJUAL
        )
        val form = hewan.keForm()
        assertEquals("150000", form.hargaTeks)
        assertEquals(StatusHewan.TERJUAL, form.status)
        assertNull(form.tanggalLahir)
    }

    @Test
    fun statusTidakDikenalMenjadiDefaultSaatForm() {
        val hewan = Hewan(1, "X", "Y", null, 1, StatusHewan.TIDAK_DIKENAL)
        assertEquals(StatusHewan.TERSEDIA, hewan.keForm().status)
    }
}
