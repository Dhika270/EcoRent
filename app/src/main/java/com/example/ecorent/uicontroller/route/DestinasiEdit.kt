package com.example.ecorent.uicontroller.route

object DestinasiEdit : DestinasiNavigasi {
    override val route = "item_edit"
    override val title = "Ubah Alat"
    const val itemIdArg = "itemId"
    val routeWithArgs = "$route/{$itemIdArg}"
}
