@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ecorent.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.ecorent.modeldata.*
import com.example.ecorent.repositori.SERVER_URL
import com.example.ecorent.uicontroller.route.*
import com.example.ecorent.ui.theme.Dimen
import com.example.ecorent.viewmodel.*
import com.example.ecorent.viewmodel.provider.PenyediaViewModel
import java.io.File
import java.time.Instant
import java.time.ZoneOffset

@Composable
fun HalamanDetailBooking(
    isAdmin: Boolean,
    userId: Int,
    onUlas: (Int) -> Unit,
    navigateBack: () -> Unit,
    viewModel: DetailBookingViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.muat() }
    var konfirmasi by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    KerangkaLayar(DestinasiDetailBooking.title, viewModel, navigateUp = navigateBack) { modifier ->
        IsiStatus(viewModel.status, viewModel::muat, modifier) { b ->
            Column(
                modifier.verticalScroll(rememberScrollState()).padding(Dimen.sedang),
                verticalArrangement = Arrangement.spacedBy(Dimen.kecil)
            ) {
                BarisDetail("Alat", b.nama_alat.orEmpty())
                BarisDetail("Penyewa", b.nama_penyewa.orEmpty())
                BarisDetail("Tanggal sewa", b.tgl_sewa)
                BarisDetail("Tanggal kembali", b.tgl_kembali)
                BarisDetail("Total biaya", rupiah(b.total_biaya))
                BarisDetail("Status", b.status_booking)

                // penyewa boleh mengubah tanggal sebelum disetujui (REQ-12)
                if (b.status_booking == "menunggu" && b.user_id == userId) {
                    var sewa by remember(b.tgl_sewa) { mutableStateOf(b.tgl_sewa) }
                    var kembaliPada by remember(b.tgl_kembali) { mutableStateOf(b.tgl_kembali) }
                    TombolTanggal("tanggal sewa", sewa) { sewa = it }
                    TombolTanggal("tanggal kembali", kembaliPada) { kembaliPada = it }
                    Button(
                        onClick = { viewModel.ubahTanggal(sewa, kembaliPada) },
                        enabled = kembaliPada >= sewa && !viewModel.sedangProses,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Simpan Perubahan Tanggal") }
                }

                if (isAdmin && b.status_booking == "menunggu") {
                    Button(onClick = { viewModel.ubahStatus("aktif") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Setujui")
                    }
                }
                if (isAdmin && b.status_booking == "aktif") {
                    Button(onClick = { viewModel.ubahStatus("selesai") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Tandai Dikembalikan")
                    }
                }

                // bukti serah terima disimpan di perangkat ini (REQ-15)
                HorizontalDivider()
                Text("Foto serah terima", style = MaterialTheme.typography.titleMedium)
                val path = b.local_handover_photo_path
                if (!path.isNullOrBlank()) {
                    if (File(path).exists()) Gambar(File(path), "Foto serah terima")
                    else Text("Foto tersimpan di perangkat lain")
                    TextButton(onClick = {
                        konfirmasi = "Hapus foto serah terima?" to { viewModel.hapusFoto(path) }
                    }) { Text("Hapus Foto") }
                }
                TombolPilihFoto("Simpan Foto Serah Terima") { viewModel.simpanFoto(it, path) }

                if (b.status_booking == "selesai" && !b.sudah_diulas) {
                    Button(onClick = { onUlas(b.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Beri Ulasan & Cek Kondisi")
                    }
                }
                if (b.status_booking == "menunggu") {
                    OutlinedButton(
                        onClick = {
                            konfirmasi = "Batalkan pesanan ini?" to { viewModel.ubahStatus("dibatalkan") }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Batalkan") }
                }
                if (b.status_booking == "menunggu" || b.status_booking == "dibatalkan") {
                    TextButton(
                        onClick = {
                            konfirmasi = "Hapus pesanan ini?" to { viewModel.hapus(path, navigateBack) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Hapus Pesanan") }
                }
            }
        }
    }
    konfirmasi?.let { (teks, aksi) ->
        DialogKonfirmasi(teks, onYa = { konfirmasi = null; aksi() }, onBatal = { konfirmasi = null })
    }
}
