package com.mamay.ternakku.uicontroller.route

import com.mamay.ternakku.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_hewan"
    override val titleRes = R.string.judul_detail_hewan

    const val argIdHewan = "idHewan"
    val routeWithArgs = "$route/{$argIdHewan}"
}
