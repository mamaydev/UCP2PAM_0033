package com.mamay.ternakku.uicontroller.route

import com.mamay.ternakku.R

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit_hewan"
    override val titleRes = R.string.judul_ubah_hewan

    const val argIdHewan = "idHewan"
    val routeWithArgs = "$route/{$argIdHewan}"
}
