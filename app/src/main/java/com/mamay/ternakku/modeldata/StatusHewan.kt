package com.mamay.ternakku.modeldata

enum class StatusHewan(val nilaiApi: String) {
    TERSEDIA("tersedia"),
    TERJUAL("terjual"),
    TIDAK_DIKENAL("");

    companion object {
        fun dariApi(nilai: String): StatusHewan =
            entries.firstOrNull { it.nilaiApi.equals(nilai.trim(), ignoreCase = true) }
                ?: TIDAK_DIKENAL
    }
}
