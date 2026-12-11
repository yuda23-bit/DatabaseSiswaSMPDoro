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

        val semuaData = db.semuaSiswa()

    val totalSiswa = semuaData.size

    val jumlahLaki = semuaData.count {
        it.jenisKelamin.equals("L", true) ||
        it.jenisKelamin.equals("Laki-laki", true)
    }

    val jumlahPerempuan = semuaData.count {
        it.jenisKelamin.equals("P", true) ||
        it.jenisKelamin.equals("Perempuan", true)
    }

    val kelasVII = semuaData.count {
        it.kelas.equals("VII", true)
    }

    val kelasVIII = semuaData.count {
        it.kelas.equals("VIII", true)
    }

    val kelasIX = semuaData.count {
        it.kelas.equals("IX", true)
    }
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
                    "Dashboard Statistik",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))
                Text("Ringkasan Data Siswa SMP Muhammadiyah Plus Doro")

                Spacer(Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(14.dp)) {
                                Text("TOTAL SISWA")
                                Text(
                                    "$totalSiswa",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Card(modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(14.dp)) {
                                Text("LAKI-LAKI")
                                Text(
                                    "$jumlahLaki",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(14.dp)) {
                                Text("PEREMPUAN")
                                Text(
                                    "$jumlahPerempuan",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Card(modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(14.dp)) {
                                Text("KELAS VII")
                                Text(
                                    "$kelasVII",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(14.dp)) {
                                Text("KELAS VIII")
                                Text(
                                    "$kelasVIII",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Card(modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(14.dp)) {
                                Text("KELAS IX")
                                Text(
                                    "$kelasIX",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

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
                        Card(modifier = Modifier.fillMaxWidth()) {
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
fun InputSiswa(
    nilai: String,
    label: String,
    saatBerubah: (String) -> Unit
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = saatBerubah,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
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

    var nik by remember(siswa) { mutableStateOf(siswa?.nik ?: "") }
    var noKK by remember(siswa) { mutableStateOf(siswa?.noKK ?: "") }
    var agama by remember(siswa) { mutableStateOf(siswa?.agama ?: "") }
    var kewarganegaraan by remember(siswa) { mutableStateOf(siswa?.kewarganegaraan ?: "Indonesia") }
    var anakKe by remember(siswa) { mutableStateOf(siswa?.anakKe ?: "") }
    var jumlahSaudara by remember(siswa) { mutableStateOf(siswa?.jumlahSaudara ?: "") }

    var jalan by remember(siswa) { mutableStateOf(siswa?.jalan ?: "") }
    var rtRw by remember(siswa) { mutableStateOf(siswa?.rtRw ?: "") }
    var desa by remember(siswa) { mutableStateOf(siswa?.desa ?: "") }
    var kecamatan by remember(siswa) { mutableStateOf(siswa?.kecamatan ?: "") }
    var kodePos by remember(siswa) { mutableStateOf(siswa?.kodePos ?: "") }

    var asalSekolah by remember(siswa) { mutableStateOf(siswa?.asalSekolah ?: "") }
    var tahunMasuk by remember(siswa) { mutableStateOf(siswa?.tahunMasuk ?: "") }
    var noHp by remember(siswa) { mutableStateOf(siswa?.noHp ?: "") }
    var namaWali by remember(siswa) { mutableStateOf(siswa?.namaWali ?: "") }
    var teksKK by remember { mutableStateOf("") }
    var barisKK by remember { mutableStateOf(emptyList<BarisOCR>()) }
    val hasilKK = remember(teksKK, barisKK) { olahTeksKK(teksKK, barisKK) }
    var anggotaTerpilih by remember { mutableStateOf<AnggotaKeluarga?>(null) }

    AlertDialog(
        onDismissRequest = onTutup,
        title = {
            Text(if (siswa == null) "Tambah Siswa" else "Edit Siswa")
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TombolPindaiKK(
                    onTeksTerbaca = { teks, baris -> teksKK = teks; barisKK = baris }
                )

                if (teksKK.isNotBlank()) {
                    Text("HASIL PEMBACAAN KK", fontWeight = FontWeight.Bold)
Text("Pilih anggota keluarga:")

hasilKK.anggotaKeluarga.forEach { anggota ->
    TextButton(
        onClick = {
            anggotaTerpilih = anggota
            nama = anggota.nama
            nik = anggota.nik
            if (anggota.jenisKelamin.isNotBlank()) {
                jk = anggota.jenisKelamin
            }
        }
    ) {
        Text("${anggota.nama} - ${anggota.hubunganKeluarga}")
    }
}

anggotaTerpilih?.let { anggota ->
    Text("Anggota terpilih: ${anggota.nama}")
}
if (hasilKK.nomorKK.isNotBlank()) {
                        Text("Nomor KK: ${hasilKK.nomorKK}")
                        TextButton(onClick = { noKK = hasilKK.nomorKK }) {
                            Text("Gunakan Nomor KK")
                        }
                    } else {
                        Text("Nomor KK belum dikenali otomatis.")
                    }

                    Text("Kandidat NIK ditemukan: ${hasilKK.kandidatNIK.size}")

                    hasilKK.kandidatNIK.forEach { kandidat ->
                        TextButton(onClick = { nik = kandidat }) {
                            Text("Gunakan NIK: $kandidat")
                        }
                    }

                    Text("Teks lengkap hasil OCR:")
                    Text(teksKK)
                    HorizontalDivider()
                }

                Text("A. IDENTITAS SISWA", fontWeight = FontWeight.Bold)

                InputSiswa(nis, "NIS", { nis = it })
                InputSiswa(nisn, "NISN", { nisn = it })
                InputSiswa(nama, "Nama Lengkap *", { nama = it })
                InputSiswa(nik, "NIK", { nik = it })
                InputSiswa(noKK, "Nomor Kartu Keluarga", { noKK = it })
                InputSiswa(kelas, "Kelas (VII/VIII/IX)", { kelas = it })
                InputSiswa(jk, "Jenis Kelamin", { jk = it })
                InputSiswa(tempat, "Tempat Lahir", { tempat = it })
                InputSiswa(tanggal, "Tanggal Lahir", { tanggal = it })
                InputSiswa(agama, "Agama", { agama = it })
                InputSiswa(kewarganegaraan, "Kewarganegaraan", { kewarganegaraan = it })
                InputSiswa(anakKe, "Anak ke-", { anakKe = it })
                InputSiswa(jumlahSaudara, "Jumlah Saudara", { jumlahSaudara = it })

                HorizontalDivider()
                Text("B. ALAMAT", fontWeight = FontWeight.Bold)

                InputSiswa(alamat, "Alamat Lengkap", { alamat = it })
                InputSiswa(jalan, "Jalan / Dukuh", { jalan = it })
                InputSiswa(rtRw, "RT / RW", { rtRw = it })
                InputSiswa(desa, "Desa / Kelurahan", { desa = it })
                InputSiswa(kecamatan, "Kecamatan", { kecamatan = it })
                InputSiswa(kodePos, "Kode Pos", { kodePos = it })

                HorizontalDivider()
                Text("C. DATA KELUARGA", fontWeight = FontWeight.Bold)

                InputSiswa(ayah, "Nama Ayah", { ayah = it })
                InputSiswa(ibu, "Nama Ibu", { ibu = it })
                InputSiswa(namaWali, "Nama Wali", { namaWali = it })
                InputSiswa(noHp, "Nomor HP", { noHp = it })

                HorizontalDivider()
                Text("D. DATA PENDIDIKAN", fontWeight = FontWeight.Bold)

                InputSiswa(asalSekolah, "Asal Sekolah", { asalSekolah = it })
                InputSiswa(tahunMasuk, "Tahun Masuk", { tahunMasuk = it })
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
                            namaIbu = ibu.trim(),
                            nik = nik.trim(),
                            noKK = noKK.trim(),
                            agama = agama.trim(),
                            kewarganegaraan = kewarganegaraan.trim(),
                            anakKe = anakKe.trim(),
                            jumlahSaudara = jumlahSaudara.trim(),
                            jalan = jalan.trim(),
                            rtRw = rtRw.trim(),
                            desa = desa.trim(),
                            kecamatan = kecamatan.trim(),
                            kodePos = kodePos.trim(),
                            asalSekolah = asalSekolah.trim(),
                            tahunMasuk = tahunMasuk.trim(),
                            noHp = noHp.trim(),
                            namaWali = namaWali.trim()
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
