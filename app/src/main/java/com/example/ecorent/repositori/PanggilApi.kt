package com.example.ecorent.repositori

import com.example.ecorent.modeldata.ApiResponse
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException

/** Galat dengan pesan yang siap ditampilkan ke pengguna */
class GagalApi(pesan: String) : Exception(pesan)

private fun pesanServer(e: HttpException): String = try {
    val isi = e.response()?.errorBody()?.string().orEmpty()
    Json.parseToJsonElement(isi).jsonObject.getValue("message").jsonPrimitive.content
} catch (x: Exception) {
    "Permintaan gagal (${e.code()})"
}

/** Menangani galat jaringan agar aplikasi tidak force close (SRS 5.4) */
suspend fun <T> panggil(blok: suspend () -> ApiResponse<T>): ApiResponse<T> = try {
    blok()
} catch (e: HttpException) {
    throw GagalApi(pesanServer(e))
} catch (e: IOException) {
    throw GagalApi("Tidak bisa terhubung ke server")
} catch (e: SerializationException) {
    throw GagalApi("Data dari server tidak sesuai")
}

fun <T> ApiResponse<T>.wajib(): T = data ?: throw GagalApi("Data kosong")
