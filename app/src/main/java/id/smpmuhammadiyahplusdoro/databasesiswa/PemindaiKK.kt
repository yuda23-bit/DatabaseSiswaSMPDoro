package id.smpmuhammadiyahplusdoro.databasesiswa

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

@Composable
fun TombolPindaiKK(
    onTeksTerbaca: (String, List<BarisOCR>) -> Unit
) {
    val context = LocalContext.current
    var proses by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }

    val pemilihFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            proses = true
            status = "Sedang membaca KK..."

            try {
                val gambar = InputImage.fromFilePath(context, uri)
                val recognizer = TextRecognition.getClient(
                    TextRecognizerOptions.DEFAULT_OPTIONS
                )

                recognizer.process(gambar)
                    .addOnSuccessListener { hasil ->
                        val baris = hasil.textBlocks.flatMap { blok ->
                            blok.lines.flatMap { barisTeks ->
                                barisTeks.elements.mapNotNull { elemen ->
                                    val kotak = elemen.boundingBox
                                    kotak?.let {
                                        BarisOCR(
                                            teks = elemen.text,
                                            kiri = it.left,
                                            atas = it.top,
                                            kanan = it.right,
                                            bawah = it.bottom
                                        )
                                    }
                                }
                            }
                        }

                        onTeksTerbaca(hasil.text, baris)

                        status = if (hasil.text.isBlank()) {
                            "Teks tidak ditemukan. Coba foto lebih jelas."
                        } else {
                            "Pembacaan selesai. Periksa hasilnya."
                        }

                        proses = false
                        recognizer.close()
                    }
                    .addOnFailureListener { error ->
                        status = "Gagal membaca: ${error.localizedMessage}"
                        proses = false
                        recognizer.close()
                    }
            } catch (error: Exception) {
                status = "Gagal membuka gambar: ${error.localizedMessage}"
                proses = false
            }
        }
    }

    Button(
        enabled = !proses,
        onClick = {
            pemilihFoto.launch("image/*")
        }
    ) {
        Text(if (proses) "Membaca KK..." else "Pindai KK dari Galeri")
    }

    if (status.isNotBlank()) {
        Text(status)
    }
}
