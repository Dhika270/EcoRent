package com.example.ecorent.uicontroller.route

object DestinasiFormUlasan : DestinasiNavigasi {
    override val route = "form_ulasan"
    override val title = "Ulasan & Kondisi Alat"
    const val bookingIdArg = "bookingId"
    const val ulasanIdArg = "ulasanId"
    val routeWithArgs = "$route/{$bookingIdArg}/{$ulasanIdArg}"
}
