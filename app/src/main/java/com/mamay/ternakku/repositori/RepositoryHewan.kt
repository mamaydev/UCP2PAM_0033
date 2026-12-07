package com.mamay.ternakku.repositori

import com.mamay.ternakku.apiservice.ServiceApiHewan
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.core.safeCall
import com.mamay.ternakku.modeldata.FormHewan
import com.mamay.ternakku.modeldata.Hewan
import com.mamay.ternakku.modeldata.keHewan
import com.mamay.ternakku.modeldata.toBodyHewan

interface RepositoryHewan {
    suspend fun getSemua(): Hasil<List<Hewan>>
    suspend fun getSatu(id: Int): Hasil<Hewan>
    suspend fun tambah(form: FormHewan): Hasil<Hewan>
    suspend fun ubah(id: Int, form: FormHewan): Hasil<Hewan>
    suspend fun hapus(id: Int): Hasil<Unit>
}

class JaringanRepositoryHewan(
    private val serviceApiHewan: ServiceApiHewan
) : RepositoryHewan {

    override suspend fun getSemua(): Hasil<List<Hewan>> {
        return when (val hasil = safeCall { serviceApiHewan.getSemuaHewan() }) {
            is Hasil.Sukses -> Hasil.Sukses(hasil.data.data.map { it.keHewan() })
            is Hasil.Gagal -> hasil
        }
    }

    override suspend fun getSatu(id: Int): Hasil<Hewan> {
        return when (val hasil = safeCall { serviceApiHewan.getSatuHewan(id) }) {
            is Hasil.Sukses -> hasil.data.data?.let { Hasil.Sukses(it.keHewan()) }
                ?: Hasil.Gagal(JenisGalat.TIDAK_DIKENAL)
            is Hasil.Gagal -> hasil
        }
    }

    override suspend fun tambah(form: FormHewan): Hasil<Hewan> {
        return when (val hasil = safeCall { serviceApiHewan.tambahHewan(form.toBodyHewan()) }) {
            is Hasil.Sukses -> hasil.data.data?.let { Hasil.Sukses(it.keHewan()) }
                ?: Hasil.Gagal(JenisGalat.TIDAK_DIKENAL)
            is Hasil.Gagal -> hasil
        }
    }

    override suspend fun ubah(id: Int, form: FormHewan): Hasil<Hewan> {
        return when (val hasil = safeCall { serviceApiHewan.ubahHewan(id, form.toBodyHewan()) }) {
            is Hasil.Sukses -> hasil.data.data?.let { Hasil.Sukses(it.keHewan()) }
                ?: Hasil.Gagal(JenisGalat.TIDAK_DIKENAL)
            is Hasil.Gagal -> hasil
        }
    }

    override suspend fun hapus(id: Int): Hasil<Unit> {
        return when (val hasil = safeCall { serviceApiHewan.hapusHewan(id) }) {
            is Hasil.Sukses ->
                if (hasil.data.success) Hasil.Sukses(Unit)
                else Hasil.Gagal(JenisGalat.TIDAK_DIKENAL, hasil.data.message)
            is Hasil.Gagal -> hasil
        }
    }
}
