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

/** Kerangka layar: top bar, tombol tambah, dan pesan galat (Snackbar) */
@Composable
fun KerangkaLayar(
    title: String,
    viewModel: DasarViewModel,
    navigateUp: (() -> Unit)? = null,
    onTambah: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    isi: @Composable (Modifier) -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    val pesan = viewModel.pesan
    LaunchedEffect(pesan) {
        if (pesan != null) {
            snackbar.showSnackbar(pesan)
            viewModel.pesan = null
        }
    }
    Scaffold(
        topBar = { EcoRentTopAppBar(title, navigateUp, actions) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (onTambah != null) {
                FloatingActionButton(onClick = onTambah) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah")
                }
            }
        }
    ) { innerPadding ->
        isi(Modifier.padding(innerPadding).fillMaxSize())
    }
}

@Composable
fun <T> IsiStatus(
    status: StatusUi<T>,
    onUlang: () -> Unit,
    modifier: Modifier = Modifier,
    isi: @Composable (T) -> Unit
) {
    when (status) {
        is StatusUi.Loading -> Box(modifier.fillMaxWidth().padding(Dimen.besar), Alignment.Center) {
            CircularProgressIndicator()
        }
        is StatusUi.Error -> Column(
            modifier.fillMaxWidth().padding(Dimen.besar),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(status.pesan)
            Button(onClick = onUlang) { Text("Coba Lagi") }
        }
        is StatusUi.Success -> isi(status.data)
    }
}

@Composable
fun KolomIsian(
    nilai: String,
    onUbah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    galat: String? = null,
    angka: Boolean = false,
    sandi: Boolean = false,
    satuBaris: Boolean = true
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        isError = galat != null,
        supportingText = galat?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(
            keyboardType = when {
                sandi -> KeyboardType.Password
                angka -> KeyboardType.Number
                else -> KeyboardType.Text
            }
        ),
        visualTransformation = if (sandi) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = satuBaris,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun KolomCari(nilai: String, onUbah: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimen.sedang)
    )
}

/** Deretan chip; nilai null berarti "Semua" jika semua = true */
@Composable
fun <T> PilihanChip(
    pilihan: List<T>,
    terpilih: T?,
    label: (T) -> String,
    semua: Boolean = true,
    onPilih: (T?) -> Unit
) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Dimen.sedang),
        horizontalArrangement = Arrangement.spacedBy(Dimen.kecil)
    ) {
        if (semua) {
            FilterChip(selected = terpilih == null, onClick = { onPilih(null) }, label = { Text("Semua") })
        }
        pilihan.forEach { item ->
            FilterChip(selected = terpilih == item, onClick = { onPilih(item) }, label = { Text(label(item)) })
        }
    }
}

@Composable
fun BarisDetail(label: String, nilai: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label)
        Spacer(Modifier.weight(1f))
        Text(nilai, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DialogKonfirmasi(teks: String, onYa: () -> Unit, onBatal: () -> Unit) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text("Perhatian") },
        text = { Text(teks) },
        confirmButton = { TextButton(onClick = onYa) { Text("Ya") } },
        dismissButton = { TextButton(onClick = onBatal) { Text("Tidak") } }
    )
}

@Composable
fun TombolTanggal(label: String, nilai: String, onPilih: (String) -> Unit) {
    var buka by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { buka = true }, modifier = Modifier.fillMaxWidth()) {
        Text(if (nilai.isBlank()) "Pilih $label" else "$label: $nilai")
    }
    if (buka) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { buka = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        onPilih(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    buka = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { buka = false }) { Text("Batal") } }
        ) {
            DatePicker(state = state)
        }
    }
}

/** Photo picker bawaan Android, tidak memerlukan izin penyimpanan */
@Composable
fun TombolPilihFoto(label: String, onPilih: (Uri) -> Unit) {
    val peluncur = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPilih(uri)
    }
    OutlinedButton(
        onClick = {
            peluncur.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        modifier = Modifier.fillMaxWidth()
    ) { Text(label) }
}

/** model bisa berupa URL, File lokal, atau Uri */
@Composable
fun Gambar(model: Any, keterangan: String, modifier: Modifier = Modifier) {
    AsyncImage(
        model = model,
        contentDescription = keterangan,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxWidth().height(180.dp)
    )
}

fun rupiah(nilai: Double): String = "Rp" + "%,d".format(nilai.toLong()).replace(',', '.')
