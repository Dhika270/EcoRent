package com.example.ecorent.repositori

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/** Baca, tulis, dan hapus berkas foto di context.filesDir (REQ-15 s.d. REQ-18) */
class PenyimpananLokal(private val context: Context) {
    private val folder: File
        get() = File(context.filesDir, "berkas").apply { mkdirs() }

    suspend fun simpan(uri: Uri, awalan: String): String = withContext(Dispatchers.IO) {
        val tujuan = File(folder, "${awalan}_${System.currentTimeMillis()}.jpg")
        val masuk = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Berkas tidak bisa dibuka")
        masuk.use { input -> tujuan.outputStream().use { input.copyTo(it) } }
        tujuan.absolutePath
    }

    fun ada(path: String?): Boolean = !path.isNullOrBlank() && File(path).exists()

    fun hapus(path: String?) {
        if (!path.isNullOrBlank()) File(path).delete()
    }

    /** Isi gambar dan tipe MIME, untuk diunggah ke server */
    suspend fun bacaGambar(uri: Uri): Pair<ByteArray, String> = withContext(Dispatchers.IO) {
        val tipe = context.contentResolver.getType(uri) ?: "image/jpeg"
        val isi = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IOException("Berkas tidak bisa dibuka")
        isi to tipe
    }
}
