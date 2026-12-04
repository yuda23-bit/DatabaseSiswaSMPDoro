package id.smpmuhammadiyahplusdoro.databasesiswa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DatabaseSiswaApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatabaseSiswaApp() {
    val context = LocalContext.current
    val db = remember { DatabaseHelper(context) }

    var halaman by remember { mutableStateOf("Dashboard") }
    var daftar by remember { mutableStateOf(db.semuaSiswa()) }
    var pencarian by remember { mutableStateOf("") }
    var tampilForm by remember { mutableStateOf(false) }
    var siswaEdit by remember { mutableStateOf<Siswa?>(null) }
    var siswaHapus by remember { mutableStateOf<Siswa?>(null) }

    fun muatData() {
        daftar = if (pencarian.isBlank()) {
            db.semuaSiswa()
        } else {
            db.cariSiswa(pencarian)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Database Siswa SMP Doro") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                "SMP MUHAMMADIYAH PLUS DORO",
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { halaman = "Dashboard" },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Dashboard")
                }

                Button(
                    onClick = {
                        halaman = "Data Siswa"
                        muatData()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Data Siswa")
                }
            }

            Spacer(Modifier.height(16.dp))

            if (halaman == "Dashboard") {
                Text(
                    "Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Text("Jumlah siswa tersimpan: ${db.semuaSiswa().size}")

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        halaman = "Data Siswa"
                        muatData()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Buka Data Siswa")
                }
            } else {
                Text(
                    "Data Siswa",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = pencarian,
                    onValueChange = {
                        pencarian = it
                        muatData()
                    },
                    label = { Text("Cari nama, NIS, atau NISN") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        siswaEdit = null
                        tampilForm = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Tambah Siswa")
                }

                Spacer(Modifier.height(12.dp))

                Text("Jumlah hasil: ${daftar.size}")

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftar, key = { it.id }) { siswa ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(
                                    siswa.nama,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("NIS: ${siswa.nis}")
                                Text("NISN: ${siswa.nisn}")
                                Text("Kelas: ${siswa.kelas}")

                                Row(
                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    TextButton(
                                        onClick = {
                                            siswaEdit = siswa
                                            tampilForm = true
                                        }
                                    ) {
                                        Text("Edit")
                                    }

                                    TextButton(
                                        onClick = { siswaHapus = siswa }
                                    ) {
                                        Text("Hapus")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (tampilForm) {
        FormSiswaDialog(
            siswa = siswaEdit,
            onTutup = { tampilForm = false },
            onSimpan = { siswa ->
                if (siswa.id == 0) {
                    db.tambahSiswa(siswa)
                } else {
                    db.ubahSiswa(siswa)
                }
                tampilForm = false
                muatData()
            }
        )
    }

    siswaHapus?.let { target ->
        AlertDialog(
            onDismissRequest = { siswaHapus = null },
            title = { Text("Hapus Data Siswa?") },
            text = { Text("Data ${target.nama} akan dihapus.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        db.hapusSiswa(target.id)
                        siswaHapus = null
                        muatData()
                    }
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { siswaHapus = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun FormSiswaDialog(
    siswa: Siswa?,
    onTutup: () -> Unit,
    onSimpan: (Siswa) -> Unit
) {
    var nis by remember(siswa) { mutableStateOf(siswa?.nis ?: "") }
    var nisn by remember(siswa) { mutableStateOf(siswa?.nisn ?: "") }
    var nama by remember(siswa) { mutableStateOf(siswa?.nama ?: "") }
    var kelas by remember(siswa) { mutableStateOf(siswa?.kelas ?: "VII") }
    var jk by remember(siswa) { mutableStateOf(siswa?.jenisKelamin ?: "") }
    var tempat by remember(siswa) { mutableStateOf(siswa?.tempatLahir ?: "") }
    var tanggal by remember(siswa) { mutableStateOf(siswa?.tanggalLahir ?: "") }
    var alamat by remember(siswa) { mutableStateOf(siswa?.alamat ?: "") }
    var ayah by remember(siswa) { mutableStateOf(siswa?.namaAyah ?: "") }
    var ibu by remember(siswa) { mutableStateOf(siswa?.namaIbu ?: "") }

    AlertDialog(
        onDismissRequest = onTutup,
        title = {
            Text(if (siswa == null) "Tambah Siswa" else "Edit Siswa")
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    nis, { nis = it },
                    label = { Text("NIS") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    nisn, { nisn = it },
                    label = { Text("NISN") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    nama, { nama = it },
                    label = { Text("Nama Lengkap *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    kelas, { kelas = it },
                    label = { Text("Kelas (VII/VIII/IX)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    jk, { jk = it },
                    label = { Text("Jenis Kelamin") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    tempat, { tempat = it },
                    label = { Text("Tempat Lahir") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    tanggal, { tanggal = it },
                    label = { Text("Tanggal Lahir") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    alamat, { alamat = it },
                    label = { Text("Alamat") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    ayah, { ayah = it },
                    label = { Text("Nama Ayah") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    ibu, { ibu = it },
                    label = { Text("Nama Ibu") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = nama.isNotBlank(),
                onClick = {
                    onSimpan(
                        Siswa(
                            id = siswa?.id ?: 0,
                            nis = nis.trim(),
                            nisn = nisn.trim(),
                            nama = nama.trim(),
                            kelas = kelas.trim(),
                            jenisKelamin = jk.trim(),
                            tempatLahir = tempat.trim(),
                            tanggalLahir = tanggal.trim(),
                            alamat = alamat.trim(),
                            namaAyah = ayah.trim(),
                            namaIbu = ibu.trim()
                        )
                    )
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onTutup) {
                Text("Batal")
            }
        }
    )
}
