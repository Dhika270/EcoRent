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
fun HalamanEntryBooking(
    navigateBack: () -> Unit,
    onSukses: () -> Unit,
    viewModel: EntryBookingViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.muat() }
    KerangkaLayar(DestinasiEntryBooking.title, viewModel, navigateUp = navigateBack) { modifier ->
        IsiStatus(viewModel.status, viewModel::muat, modifier) { alat ->
            Column(
                modifier.verticalScroll(rememberScrollState()).padding(Dimen.sedang),
                verticalArrangement = Arrangement.spacedBy(Dimen.sedang)
            ) {
                Text(alat.nama_alat, style = MaterialTheme.typography.headlineSmall)
                TombolTanggal("tanggal sewa", viewModel.tglSewa) { viewModel.tglSewa = it }
                TombolTanggal("tanggal kembali", viewModel.tglKembali) { viewModel.tglKembali = it }
                if (viewModel.tglSewa.isNotBlank() && viewModel.tglKembali.isNotBlank() && !viewModel.tanggalValid) {
                    Text(
                        "Tanggal kembali tidak boleh sebelum tanggal sewa",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                BarisDetail("Durasi", "${viewModel.jumlahHari} hari")
                BarisDetail("Total biaya", rupiah(viewModel.jumlahHari * alat.tarif_sewa_per_hari))
                Button(
                    onClick = { viewModel.ajukan(onSukses) },
                    enabled = viewModel.tanggalValid && !viewModel.sedangProses,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Ajukan Sewa") }
            }
        }
    }
}
