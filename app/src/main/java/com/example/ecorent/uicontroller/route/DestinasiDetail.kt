package com.example.ecorent.uicontroller.route

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_alat"
    override val title = "Detail Alat"
    const val itemIdArg = "itemId"
    val routeWithArgs = "$route/{$itemIdArg}"
}
