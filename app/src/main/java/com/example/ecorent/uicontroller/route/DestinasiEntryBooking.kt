package com.example.ecorent.uicontroller.route

object DestinasiEntryBooking : DestinasiNavigasi {
    override val route = "ajukan_sewa"
    override val title = "Ajukan Sewa"
    const val itemIdArg = "itemId"
    val routeWithArgs = "$route/{$itemIdArg}"
}
