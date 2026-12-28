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
fun HalamanAnggota(
    navigateBack: () -> Unit,
    viewModel: AnggotaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.muat() }
    var dilihat by remember { mutableStateOf<User?>(null) }
    var dihapus by remember { mutableStateOf<User?>(null) }

    KerangkaLayar(DestinasiAnggota.title, viewModel, navigateUp = navigateBack) { modifier ->
        Column(modifier) {
            KolomCari(viewModel.kata, viewModel::cari, "Cari nama atau nomor identitas")
            IsiStatus(viewModel.status, viewModel::muat) { daftar ->
                LazyColumn(Modifier.fillMaxSize()) {
                    items(daftar, key = { it.id }) { user ->
                        ListItem(
                            headlineContent = { Text(user.nama) },
                            supportingContent = { Text("${user.no_identitas} - ${user.role}") },
                            trailingContent = {
                                IconButton(onClick = { dihapus = user }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus akun")
                                }
                            },
                            modifier = Modifier.clickable { dilihat = user }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
    dilihat?.let { user ->
        AlertDialog(
            onDismissRequest = { dilihat = null },
            title = { Text(user.nama) },
            text = {
                Column {
                    Text(user.email)
                    Text("No. identitas: ${user.no_identitas}")
                    val path = user.local_id_photo_path
                    if (path != null && viewModel.adaFoto(path)) Gambar(File(path), "Foto identitas")
                    else Text("Foto identitas tidak ada di perangkat ini")
                }
            },
            confirmButton = { TextButton(onClick = { dilihat = null }) { Text("Tutup") } }
        )
    }
    dihapus?.let { user ->
        DialogKonfirmasi("Hapus akun ${user.nama}?", onYa = {
            viewModel.hapus(user)
            dihapus = null
        }, onBatal = { dihapus = null })
    }
}
