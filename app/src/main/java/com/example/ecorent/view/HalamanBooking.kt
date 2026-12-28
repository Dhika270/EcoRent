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
fun HalamanBooking(
    isAdmin: Boolean,
    onDetail: (Int) -> Unit,
    viewModel: BookingViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.muat() }
    KerangkaLayar(DestinasiBooking.title, viewModel) { modifier ->
        Column(modifier) {
            KolomCari(viewModel.kata, viewModel::cari, "Cari penyewa, alat, atau status")
            PilihanChip(listOf("menunggu", "aktif", "selesai", "dibatalkan"), viewModel.filter, { it }) {
                viewModel.pilihStatus(it)
            }
            IsiStatus(viewModel.status, viewModel::muat) { daftar ->
                if (daftar.isEmpty()) Text("Belum ada pesanan", Modifier.padding(Dimen.sedang))
                LazyColumn(Modifier.fillMaxSize()) {
                    items(daftar, key = { it.id }) { b ->
                        ListItem(
                            headlineContent = { Text(b.nama_alat.orEmpty()) },
                            supportingContent = {
                                Column {
                                    if (isAdmin) Text("Penyewa: ${b.nama_penyewa.orEmpty()}")
                                    Text("${b.tgl_sewa} s.d. ${b.tgl_kembali} - ${rupiah(b.total_biaya)}")
                                }
                            },
                            trailingContent = { Text(b.status_booking) },
                            modifier = Modifier.clickable { onDetail(b.id) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
