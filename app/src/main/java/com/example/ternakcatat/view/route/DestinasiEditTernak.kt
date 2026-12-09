package com.example.ternakcatat.view.route

import com.example.ternakcatat.uicontroller.DestinasiNavigasi

object DestinasiEditTernak : DestinasiNavigasi {
    override val route = "edit_ternak"
    override val titleRes = "Edit Ternak"
    const val ternakIdArg = "itemId"
    val routeWithArgs = "$route/{$ternakIdArg}"
}
