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
fun HalamanProfil(
    isAdmin: Boolean,
    onAnggota: () -> Unit,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.muat() }
    var konfirmasi by remember { mutableStateOf(false) }

    KerangkaLayar(DestinasiProfil.title, viewModel) { modifier ->
        Column(
            modifier.verticalScroll(rememberScrollState()).padding(Dimen.sedang),
            verticalArrangement = Arrangement.spacedBy(Dimen.kecil)
        ) {
            IsiStatus(viewModel.status, viewModel::muat) { user ->
                Column(verticalArrangement = Arrangement.spacedBy(Dimen.kecil)) {
                    Text("${user.email} (${user.role})")
                    KolomIsian(viewModel.nama, { viewModel.nama = it }, "Nama")
                    KolomIsian(viewModel.noIdentitas, { viewModel.noIdentitas = it }, "Nomor identitas")
                    KolomIsian(viewModel.passwordLama, { viewModel.passwordLama = it }, "Password lama", sandi = true)
                    KolomIsian(
                        viewModel.passwordBaru, { viewModel.passwordBaru = it },
                        "Password baru (opsional)", sandi = true
                    )
                    Button(
                        onClick = { viewModel.simpan() },
                        enabled = viewModel.valid && !viewModel.sedangProses,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Simpan Profil") }

                    HorizontalDivider()
                    Text("Foto KTP/KTM", style = MaterialTheme.typography.titleMedium)
                    val path = viewModel.pathFoto
                    if (path != null && viewModel.adaFoto()) {
                        Gambar(File(path), "Foto identitas")
                        TextButton(onClick = { konfirmasi = true }) { Text("Hapus Foto") }
                    }
                    TombolPilihFoto("Pilih & Simpan Berkas") { viewModel.simpanFoto(it) }
                }
            }
            if (isAdmin) {
                OutlinedButton(onClick = onAnggota, modifier = Modifier.fillMaxWidth()) {
                    Text("Verifikasi Anggota")
                }
            }
            OutlinedButton(onClick = { viewModel.logout() }, modifier = Modifier.fillMaxWidth()) {
                Text("Keluar")
            }
        }
    }
    if (konfirmasi) {
        DialogKonfirmasi("Hapus foto identitas?", onYa = {
            konfirmasi = false
            viewModel.hapusFoto()
        }, onBatal = { konfirmasi = false })
    }
}
