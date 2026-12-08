package com.mamay.ternakku.fakes

import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.modeldata.FormHewan
import com.mamay.ternakku.modeldata.Hewan
import com.mamay.ternakku.modeldata.StatusHewan
import com.mamay.ternakku.repositori.RepositoryAuth
import com.mamay.ternakku.repositori.RepositoryHewan
import com.mamay.ternakku.repositori.SesiLogin
import com.mamay.ternakku.repositori.SesiRepository

fun contohHewan(
    id: Int = 1,
    nama: String = "Sapi Limousin",
    jenis: String = "Sapi",
    tanggalLahir: String? = "2023-05-20",
    harga: Int = 25_000_000,
    status: StatusHewan = StatusHewan.TERSEDIA
): Hewan = Hewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir,
    harga = harga,
    status = status
)

class FakeRepositoryHewan : RepositoryHewan {
    var hasilSemua: Hasil<List<Hewan>> = Hasil.Sukses(emptyList())
    var hasilSatu: Hasil<Hewan> = Hasil.Gagal(JenisGalat.TIDAK_DITEMUKAN)
    var hasilTambah: Hasil<Hewan> = Hasil.Sukses(contohHewan())
    var hasilUbah: Hasil<Hewan> = Hasil.Sukses(contohHewan())
    var hasilHapus: Hasil<Unit> = Hasil.Sukses(Unit)

    var jumlahTambah = 0
    var jumlahUbah = 0
    var jumlahHapus = 0
    var formTambah: FormHewan? = null
    var idUbah: Int? = null
    var formUbah: FormHewan? = null
    var idHapus: Int? = null

    override suspend fun getSemua(): Hasil<List<Hewan>> = hasilSemua

    override suspend fun getSatu(id: Int): Hasil<Hewan> = hasilSatu

    override suspend fun tambah(form: FormHewan): Hasil<Hewan> {
        jumlahTambah++
        formTambah = form
        return hasilTambah
    }

    override suspend fun ubah(id: Int, form: FormHewan): Hasil<Hewan> {
        jumlahUbah++
        idUbah = id
        formUbah = form
        return hasilUbah
    }

    override suspend fun hapus(id: Int): Hasil<Unit> {
        jumlahHapus++
        idHapus = id
        return hasilHapus
    }
}

class FakeRepositoryAuth : RepositoryAuth {
    var hasil: Hasil<SesiLogin> = Hasil.Sukses(SesiLogin("token-uji", "pengguna"))
    var hasilDaftar: Hasil<Unit> = Hasil.Sukses(Unit)
    var dipanggil = 0
    var jumlahDaftar = 0
    var emailTerakhir: String? = null
    var passwordTerakhir: String? = null
    var usernameDaftar: String? = null
    var emailDaftar: String? = null
    var passwordDaftar: String? = null

    override suspend fun login(email: String, password: String): Hasil<SesiLogin> {
        dipanggil++
        emailTerakhir = email
        passwordTerakhir = password
        return hasil
    }

    override suspend fun daftar(username: String, email: String, password: String): Hasil<Unit> {
        jumlahDaftar++
        usernameDaftar = username
        emailDaftar = email
        passwordDaftar = password
        return hasilDaftar
    }
}

class FakeSesiRepository : SesiRepository {
    var token: String? = null
    var username: String? = null
    var jumlahSimpan = 0
    var jumlahHapus = 0

    override fun ambilToken(): String? = token

    override fun ambilUsername(): String? = username

    override fun simpanSesi(token: String, username: String) {
        jumlahSimpan++
        this.token = token
        this.username = username
    }

    override fun hapusSesi() {
        jumlahHapus++
        token = null
        username = null
    }
}
