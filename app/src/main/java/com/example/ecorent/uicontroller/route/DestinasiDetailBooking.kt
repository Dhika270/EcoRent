package com.example.ecorent.uicontroller.route

object DestinasiDetailBooking : DestinasiNavigasi {
    override val route = "detail_booking"
    override val title = "Detail Pesanan"
    const val itemIdArg = "itemId"
    val routeWithArgs = "$route/{$itemIdArg}"
}
