package com.example.ternakcatat.view.route

import com.example.ternakcatat.uicontroller.DestinasiNavigasi

object DestinasiDetailTernak : DestinasiNavigasi {
    override val route = "detail_ternak"
    override val titleRes = "Detail Ternak"
    const val ternakIdArg = "itemId"
    val routeWithArgs = "$route/{$ternakIdArg}"
}
