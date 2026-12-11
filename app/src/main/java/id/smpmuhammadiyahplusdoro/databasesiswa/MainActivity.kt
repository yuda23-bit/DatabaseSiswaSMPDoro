package id.smpmuhammadiyahplusdoro.databasesiswa

import android.os.Bundle
import androidx.compose.ui.layout.ContentScale
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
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
    val prefs = remember {
        context.getSharedPreferences("identitas_sekolah", android.content.Context.MODE_PRIVATE)
    }
    var namaSekolah by remember {
        mutableStateOf(prefs.getString("nama", "SMP MUHAMMADIYAH PLUS DORO") ?: "SMP MUHAMMADIYAH PLUS DORO")
    }
    var motoSekolah by remember {
        mutableStateOf(prefs.getString("moto", "") ?: "")
    }
    var alamatSekolah by remember {
        mutableStateOf(prefs.getString("alamat", "") ?: "")
    }
    var logoSekolahPath by remember {
        mutableStateOf(prefs.getString("logo_path", "") ?: "")
    }

    val pilihLogoSekolah = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val folderLogo = File(context.filesDir, "identitas_sekolah")
                if (!folderLogo.exists() && !folderLogo.mkdirs()) {
                    error("Folder logo tidak dapat dibuat")
                }
                val fileLogo = File(folderLogo, "logo_sekolah.png")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    fileLogo.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Gambar tidak dapat dibaca")
                logoSekolahPath = fileLogo.absolutePath
                prefs.edit().putString("logo_path", logoSekolahPath).apply()
            }.onFailure {
                android.widget.Toast.makeText(
                    context,
                    "Gagal menyimpan logo: ${it.message}",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun simpanIdentitasSekolah() {
        prefs.edit()
            .putString("nama", namaSekolah)
            .putString("moto", motoSekolah)
            .putString("alamat", alamatSekolah)
            .putString("logo_path", logoSekolahPath)
            .apply()
        android.widget.Toast.makeText(
            context,
            "Identitas sekolah berhasil disimpan",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    var halaman by remember { mutableStateOf("Dashboard") }
    var daftar by remember { mutableStateOf(db.semuaSiswa()) }
    var pencarian by remember { mutableStateOf("") }
    var tampilForm by remember { mutableStateOf(false) }
    var siswaEdit by remember { mutableStateOf<Siswa?>(null) }
    var siswaDetail by remember { mutableStateOf<Siswa?>(null) }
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
                namaSekolah,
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
                Button(
                    onClick = { halaman = "Pengaturan" },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Pengaturan")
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
            } else if (halaman == "Data Siswa") {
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
                                val fotoDaftar = remember(siswa.fotoPath) {
                                    if (siswa.fotoPath.isNotBlank()) {
                                        runCatching {
                                            BitmapFactory.decodeFile(siswa.fotoPath)
                                        }.getOrNull()
                                    } else null
                                }

                                Row(
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (fotoDaftar != null) {
                                        Image(
                                            bitmap = fotoDaftar.asImageBitmap(),
                                            contentDescription = "Foto ${siswa.nama}",
                                            modifier = Modifier.size(72.dp),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    Column {
                                        Text(siswa.nama, fontWeight = FontWeight.Bold)
                                        Text("NIS: ${siswa.nis}")
                                        Text("NISN: ${siswa.nisn}")
                                        Text("Kelas: ${siswa.kelas}")
                                    }
                                }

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
                                        onClick = { siswaDetail = siswa }
                                    ) {
                                        Text("Detail")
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
            } else {
                Text(
                    "Pengaturan Identitas Sekolah",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = namaSekolah,
                    onValueChange = { namaSekolah = it },
                    label = { Text("Nama Sekolah") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = motoSekolah,
                    onValueChange = { motoSekolah = it },
                    label = { Text("Moto / Slogan Sekolah") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = alamatSekolah,
                    onValueChange = { alamatSekolah = it },
                    label = { Text("Alamat Sekolah") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = { pilihLogoSekolah.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pilih Logo Sekolah dari Galeri")
                }

                Text(
                    if (logoSekolahPath.isNotBlank()) {
                        "Logo sekolah sudah dipilih."
                    } else {
                        "Belum ada logo sekolah yang dipilih."
                    }
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { simpanIdentitasSekolah() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simpan Pengaturan")
                }
            }
        }
    }

    siswaDetail?.let { target ->
        DetailSiswaDialog(
            siswa = target,
            onTutup = { siswaDetail = null }
        )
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
fun DetailSiswaDialog(
    siswa: Siswa,
    onTutup: () -> Unit
) {
    val context = LocalContext.current
    val foto = remember(siswa.fotoPath) {
        if (siswa.fotoPath.isNotBlank()) {
            runCatching {
                BitmapFactory.decodeFile(siswa.fotoPath)
            }.getOrNull()
        } else null
    }

    AlertDialog(
        onDismissRequest = onTutup,
        title = {
            Text("BIODATA SISWA")
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (foto != null) {
                    Image(
                        bitmap = foto.asImageBitmap(),
                        contentDescription = "Foto ${siswa.nama}",
                        modifier = Modifier
                            .size(140.dp)
                            .align(androidx.compose.ui.Alignment.CenterHorizontally),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text("Belum ada foto siswa")
                }

                Text("A. IDENTITAS SISWA", fontWeight = FontWeight.Bold)
                Text("Nama: ${siswa.nama}")
                Text("NIS: ${siswa.nis}")
                Text("NISN: ${siswa.nisn}")
                Text("Kelas: ${siswa.kelas}")
                Text("Jenis Kelamin: ${siswa.jenisKelamin}")
                Text("Tempat Lahir: ${siswa.tempatLahir}")
                Text("Tanggal Lahir: ${siswa.tanggalLahir}")
                Text("Agama: ${siswa.agama}")
                Text("Kewarganegaraan: ${siswa.kewarganegaraan}")
                Text("NIK: ${siswa.nik}")
                Text("Nomor KK: ${siswa.noKK}")
                Text("Anak Ke: ${siswa.anakKe}")
                Text("Jumlah Saudara: ${siswa.jumlahSaudara}")

                HorizontalDivider()
                Text("B. ALAMAT", fontWeight = FontWeight.Bold)
                Text("Alamat: ${siswa.alamat}")
                Text("Jalan: ${siswa.jalan}")
                Text("RT/RW: ${siswa.rtRw}")
                Text("Desa: ${siswa.desa}")
                Text("Kecamatan: ${siswa.kecamatan}")
                Text("Kode Pos: ${siswa.kodePos}")

                HorizontalDivider()
                Text("C. DATA ORANG TUA / WALI", fontWeight = FontWeight.Bold)
                Text("Nama Ayah: ${siswa.namaAyah}")
                Text("Nama Ibu: ${siswa.namaIbu}")
                Text("Nama Wali: ${siswa.namaWali}")
                Text("Nomor HP: ${siswa.noHp}")

                HorizontalDivider()
                Text("D. DATA PENDIDIKAN", fontWeight = FontWeight.Bold)
                Text("Asal Sekolah: ${siswa.asalSekolah}")
                Text("Tahun Masuk: ${siswa.tahunMasuk}")
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = {
                    runCatching {
                        eksporDanBagikanPdf(context, siswa)
                    }.onFailure {
                        android.widget.Toast.makeText(
                            context,
                            "Gagal membuat PDF: ${it.message}",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
                }) {
                    Text("Ekspor PDF")
                }
                TextButton(onClick = onTutup) {
                    Text("Tutup")
                }
            }
        }
    )
}


fun eksporDanBagikanPdf(
    context: android.content.Context,
    siswa: Siswa
) {
    val prefsIdentitas = context.getSharedPreferences(
        "identitas_sekolah",
        android.content.Context.MODE_PRIVATE
    )
    val namaSekolahPdf = prefsIdentitas.getString(
        "nama", "SMP MUHAMMADIYAH PLUS DORO"
    ) ?: "SMP MUHAMMADIYAH PLUS DORO"
    val motoSekolahPdf = prefsIdentitas.getString("moto", "") ?: ""
    val alamatSekolahPdf = prefsIdentitas.getString("alamat", "") ?: ""
    val logoPathPdf = prefsIdentitas.getString("logo_path", "") ?: ""
    val logoBitmapPdf = if (logoPathPdf.isNotBlank()) {
        runCatching {
            android.graphics.BitmapFactory.decodeFile(logoPathPdf)
        }.getOrNull()
    } else null

    val folder = java.io.File(context.filesDir, "pdf_exports")
    if (!folder.exists() && !folder.mkdirs()) {
        error("Folder PDF tidak dapat dibuat")
    }

    val namaAman = siswa.nama.replace(Regex("[^A-Za-z0-9_-]"), "_")
    val file = java.io.File(folder, "Biodata_${namaAman}_${siswa.nis}.pdf")
    val document = android.graphics.pdf.PdfDocument()

    val pageWidth = 595
    val pageHeight = 842
    val navy = android.graphics.Color.rgb(24, 43, 75)
    val gold = android.graphics.Color.rgb(190, 151, 72)
    val abu = android.graphics.Color.rgb(90, 98, 110)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)

    var pageNumber = 1
    var page = document.startPage(
        android.graphics.pdf.PdfDocument.PageInfo.Builder(
            pageWidth, pageHeight, pageNumber
        ).create()
    )
    var canvas = page.canvas
    var y = 205f
    val batasBawah = 780f

    fun teks(
        isi: String,
        x: Float,
        posisiY: Float,
        ukuran: Float,
        warna: Int,
        tebal: Boolean = false
    ) {
        paint.color = warna
        paint.textSize = ukuran
        paint.typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.DEFAULT,
            if (tebal) android.graphics.Typeface.BOLD
            else android.graphics.Typeface.NORMAL
        )
        paint.style = android.graphics.Paint.Style.FILL
        canvas.drawText(isi, x, posisiY, paint)
    }

    fun garis(x1: Float, y1: Float, x2: Float, y2: Float, warna: Int, tebal: Float) {
        paint.color = warna
        paint.strokeWidth = tebal
        paint.style = android.graphics.Paint.Style.STROKE
        canvas.drawLine(x1, y1, x2, y2, paint)
        paint.style = android.graphics.Paint.Style.FILL
    }

    fun header(halamanPertama: Boolean) {
        canvas.drawColor(android.graphics.Color.WHITE)
        paint.color = navy
        paint.style = android.graphics.Paint.Style.FILL
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 9f, paint)

        if (logoBitmapPdf != null) {
            val tujuanLogo = android.graphics.RectF(50f, 17f, 88f, 55f)
            canvas.drawBitmap(logoBitmapPdf, null, tujuanLogo, paint)
        }

        paint.color = navy
        paint.textSize = 12f
        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
        var namaTampil = namaSekolahPdf
        while (namaTampil.isNotEmpty() && paint.measureText(namaTampil) > 330f) {
            namaTampil = namaTampil.dropLast(1)
        }
        teks(namaTampil, 100f, 31f, 12f, navy, true)

        if (motoSekolahPdf.isNotBlank()) {
            teks(motoSekolahPdf.take(85), 100f, 44f, 7f, abu)
        }
        if (alamatSekolahPdf.isNotBlank()) {
            teks(alamatSekolahPdf.take(85), 100f, 56f, 7f, abu)
        }

        teks("BIODATA PESERTA DIDIK", 50f, 78f, 8f, abu)
        garis(50f, 86f, 545f, 86f, gold, 2f)

        if (halamanPertama) {
            teks("BIODATA SISWA", 50f, 103f, 21f, navy, true)
            teks("DATA IDENTITAS DAN RIWAYAT PENDIDIKAN", 50f, 121f, 8f, abu)

            val bitmap = if (siswa.fotoPath.isNotBlank()) {
                runCatching {
                    android.graphics.BitmapFactory.decodeFile(siswa.fotoPath)
                }.getOrNull()
            } else null

            if (bitmap != null) {
                val tujuan = android.graphics.RectF(440f, 78f, 535f, 195f)
                canvas.drawBitmap(bitmap, null, tujuan, paint)
                paint.color = gold
                paint.style = android.graphics.Paint.Style.STROKE
                paint.strokeWidth = 1.5f
                canvas.drawRect(tujuan, paint)
                paint.style = android.graphics.Paint.Style.FILL
                bitmap.recycle()
            }
        } else {
            teks("BIODATA SISWA - LANJUTAN", 50f, 91f, 12f, navy, true)
        }
    }

    fun footer() {
        garis(50f, 808f, 545f, 808f, gold, 1f)
        teks(namaSekolahPdf.take(65), 50f, 824f, 7f, abu)
        teks("Halaman $pageNumber", 490f, 824f, 7f, abu)
    }

    fun tutupHalaman() {
        footer()
        document.finishPage(page)
    }

    fun halamanBaru() {
        tutupHalaman()
        pageNumber++
        page = document.startPage(
            android.graphics.pdf.PdfDocument.PageInfo.Builder(
                pageWidth, pageHeight, pageNumber
            ).create()
        )
        canvas = page.canvas
        header(false)
        y = 112f
    }

    fun pastikanRuang(tinggi: Float) {
        if (y + tinggi > batasBawah) halamanBaru()
    }

    fun bagian(judul: String) {
        pastikanRuang(32f)
        y += 5f
        paint.color = navy
        paint.style = android.graphics.Paint.Style.FILL
        canvas.drawRoundRect(
            android.graphics.RectF(50f, y - 14f, 545f, y + 8f),
            4f, 4f, paint
        )
        teks(judul, 59f, y + 1f, 9f, android.graphics.Color.WHITE, true)
        y += 19f
    }

    fun data(label: String, nilai: Any?) {
        val isi = nilai?.toString().orEmpty().ifBlank { "-" }
        paint.textSize = 9f
        paint.typeface = android.graphics.Typeface.DEFAULT
        val lebar = 330f
        val baris = mutableListOf<String>()
        var sisa = isi

        while (sisa.isNotEmpty()) {
            val jumlah = paint.breakText(sisa, true, lebar, null).coerceAtLeast(1)
            var potong = jumlah
            if (jumlah < sisa.length) {
                val spasi = sisa.lastIndexOf(' ', jumlah - 1)
                if (spasi > 0) potong = spasi
            }
            baris.add(sisa.substring(0, potong).trim())
            sisa = sisa.substring(potong).trim()
        }

        if (baris.isEmpty()) baris.add("-")

        for (i in baris.indices) {
            pastikanRuang(16f)
            if (i == 0) {
                teks(label, 57f, y, 8.5f, abu, true)
            } else {
                teks("(lanjutan)", 57f, y, 7f, abu)
            }
            teks(":", 193f, y, 8.5f, abu)
            teks(baris[i], 205f, y, 9f, android.graphics.Color.BLACK)
            y += 14f
        }
    }

    try {
        header(true)

        bagian("A. IDENTITAS SISWA")
        data("Nama", siswa.nama)
        data("NIS", siswa.nis)
        data("NISN", siswa.nisn)
        data("Kelas", siswa.kelas)
        data("Jenis Kelamin", siswa.jenisKelamin)
        data("Tempat Lahir", siswa.tempatLahir)
        data("Tanggal Lahir", siswa.tanggalLahir)
        data("Agama", siswa.agama)
        data("Kewarganegaraan", siswa.kewarganegaraan)
        data("NIK", siswa.nik)
        data("Nomor KK", siswa.noKK)
        data("Anak Ke", siswa.anakKe)
        data("Jumlah Saudara", siswa.jumlahSaudara)

        bagian("B. ALAMAT")
        data("Alamat", siswa.alamat)
        data("Jalan", siswa.jalan)
        data("RT/RW", siswa.rtRw)
        data("Desa", siswa.desa)
        data("Kecamatan", siswa.kecamatan)
        data("Kode Pos", siswa.kodePos)

        bagian("C. DATA ORANG TUA / WALI")
        data("Nama Ayah", siswa.namaAyah)
        data("Nama Ibu", siswa.namaIbu)
        data("Nama Wali", siswa.namaWali)
        data("Nomor HP", siswa.noHp)

        bagian("D. DATA PENDIDIKAN")
        data("Asal Sekolah", siswa.asalSekolah)
        data("Tahun Masuk", siswa.tahunMasuk)

        pastikanRuang(120f)
        y += 18f
        teks("Doro, ................................", 350f, y, 8f, abu)
        y += 18f
        teks("Mengetahui,", 350f, y, 8f, abu)
        y += 14f
        teks("Kepala Sekolah", 350f, y, 8f, abu)
        y += 55f
        garis(350f, y, 535f, y, navy, 0.8f)
        y += 14f
        teks("(................................)", 350f, y, 8f, abu)

        tutupHalaman()
        java.io.FileOutputStream(file).use {
            document.writeTo(it)
        }
    } finally {
        document.close()
        logoBitmapPdf?.recycle()
    }

    val uri = androidx.core.content.FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(android.content.Intent.EXTRA_STREAM, uri)
        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(
        android.content.Intent.createChooser(intent, "Bagikan biodata siswa")
    )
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
fun PilihanSiswa(
    nilai: String,
    label: String,
    pilihan: List<String>,
    saatBerubah: (String) -> Unit
) {
    var terbuka by remember { mutableStateOf(false) }

    Column {
        Box {
            OutlinedTextField(
                value = nilai,
                onValueChange = {},
                label = { Text(label) },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { terbuka = true }
            )
            DropdownMenu(
                expanded = terbuka,
                onDismissRequest = { terbuka = false }
            ) {
                pilihan.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            saatBerubah(item)
                            terbuka = false
                        }
                    )
                }
            }
        }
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

    val context = LocalContext.current
    var fotoPath by remember(siswa) { mutableStateOf(siswa?.fotoPath ?: "") }

    val galeriLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            runCatching {
                val folder = File(context.filesDir, "foto_siswa")
                folder.mkdirs()
                val file = File(folder, "foto_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(it)?.use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Foto tidak dapat dibaca")
                fotoPath = file.absolutePath
            }
        }
    }

    val kameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            runCatching {
                val folder = File(context.filesDir, "foto_siswa")
                folder.mkdirs()
                val file = File(folder, "foto_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { output ->
                    it.compress(Bitmap.CompressFormat.JPEG, 90, output)
                }
                fotoPath = file.absolutePath
            }
        }
    }

    val fotoBitmap = remember(fotoPath) {
        if (fotoPath.isNotBlank()) {
            runCatching { BitmapFactory.decodeFile(fotoPath) }.getOrNull()
        } else null
    }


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

                Text("FOTO SISWA", fontWeight = FontWeight.Bold)
                if (fotoBitmap != null) {
                    Image(
                        bitmap = fotoBitmap.asImageBitmap(),
                        contentDescription = "Foto siswa",
                        modifier = Modifier.size(120.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text("Belum ada foto siswa")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { galeriLauncher.launch("image/*") }) {
                        Text("Pilih dari Galeri")
                    }
                    TextButton(onClick = { kameraLauncher.launch(null) }) {
                        Text("Ambil Foto")
                    }
                }
                if (fotoPath.isNotBlank()) {
                    TextButton(onClick = { fotoPath = "" }) {
                        Text("Hapus Foto")
                    }
                }

                Text("A. IDENTITAS SISWA", fontWeight = FontWeight.Bold)

                InputSiswa(nis, "NIS", { nis = it })
                InputSiswa(nisn, "NISN", { nisn = it })
                InputSiswa(nama, "Nama Lengkap *", { nama = it })
                InputSiswa(nik, "NIK", { nik = it })
                InputSiswa(noKK, "Nomor Kartu Keluarga", { noKK = it })
                PilihanSiswa(kelas, "Kelas", listOf("VII", "VIII", "IX")) { kelas = it }
                PilihanSiswa(jk, "Jenis Kelamin", listOf("Laki-laki", "Perempuan")) { jk = it }
                InputSiswa(tempat, "Tempat Lahir", { tempat = it })
                InputSiswa(tanggal, "Tanggal Lahir", { tanggal = it })
                PilihanSiswa(agama, "Agama", listOf("Islam", "Kristen", "Katolik", "Hindu", "Buddha", "Konghucu", "Lainnya")) { agama = it }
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
                            namaWali = namaWali.trim(),
                            fotoPath = fotoPath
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
