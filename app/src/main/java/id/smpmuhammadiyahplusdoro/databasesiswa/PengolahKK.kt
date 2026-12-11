package id.smpmuhammadiyahplusdoro.databasesiswa

data class HasilBacaanKK(
    val nomorKK: String,
    val kandidatNIK: List<String>,
    val teksLengkap: String,
    val anggotaKeluarga: List<AnggotaKeluarga> = emptyList()
)

fun olahTeksKK(
    teks: String,
    barisOCR: List<BarisOCR> = emptyList()
): HasilBacaanKK {

    val baris = teks.lines()

    fun ambilAngka16(teksBaris: String): String {
        val angka = teksBaris.replace(Regex("\\D"), "")
        return if (angka.length == 16) angka else ""
    }

    val kandidat = baris.mapNotNull {
        ambilAngka16(it).takeIf { angka -> angka.isNotBlank() }
    }.distinct()

    val indeksLabelKK = baris.indexOfFirst {
        val normal = it.uppercase()
        normal.contains("KARTU KELUARGA") ||
            (normal.contains("KK") &&
                (normal.contains("NO") || normal.contains("NOMOR")))
    }

    val nomorKK = if (indeksLabelKK >= 0) {
        baris.drop(indeksLabelKK)
            .take(3)
            .map { ambilAngka16(it) }
            .firstOrNull { it.isNotBlank() } ?: ""
    } else {
        ""
    }

    val anggota = mutableListOf<AnggotaKeluarga>()

    val barisUrut = barisOCR.sortedBy { it.atas }
    val kelompok = mutableListOf<MutableList<BarisOCR>>()

    for (item in barisUrut) {
        val tengah = (item.atas + item.bawah) / 2
        val kelompokTerakhir = kelompok.lastOrNull()

        if (kelompokTerakhir == null) {
            kelompok.add(mutableListOf(item))
        } else {
            val terakhir = kelompokTerakhir.last()
            val tengahTerakhir =
                (terakhir.atas + terakhir.bawah) / 2

            val toleransi = maxOf(
                18,
                item.bawah - item.atas,
                terakhir.bawah - terakhir.atas
            )

            if (kotlin.math.abs(tengah - tengahTerakhir) <= toleransi) {
                kelompokTerakhir.add(item)
            } else {
                kelompok.add(mutableListOf(item))
            }
        }
    }

    for (barisAnggota in kelompok) {
        val gabungan = barisAnggota
            .sortedBy { it.kiri }
            .joinToString(" ") { it.teks }

        val nik = ambilAngka16(gabungan)

        if (nik.isBlank() || nik == nomorKK) continue

        val hubungan = when {
            gabungan.contains("KEPALA KELUARGA", true) ->
                "KEPALA KELUARGA"
            gabungan.contains("ISTRI", true) ->
                "ISTRI"
            gabungan.contains("ANAK", true) ->
                "ANAK"
            else -> ""
        }

        val jenisKelamin = when {
            gabungan.contains("PEREMPUAN", true) -> "Perempuan"
            gabungan.contains("LAKI-LAKI", true) -> "Laki-laki"
            else -> ""
        }

        val nama = barisAnggota
            .sortedBy { it.kiri }
            .map { it.teks.replace(Regex("\\d"), "").trim() }
            .filter {
                it.any { huruf -> huruf.isLetter() } &&
                    !it.contains("KEPALA KELUARGA", true) &&
                    !it.equals("ISTRI", true) &&
                    !it.equals("ANAK", true) &&
                    !it.equals("LAKI-LAKI", true) &&
                    !it.equals("PEREMPUAN", true)
            }
            .maxByOrNull { it.length }
            ?.trim() ?: ""

        if (nama.isNotBlank()) {
            anggota.add(
                AnggotaKeluarga(
                    nama = nama,
                    nik = nik,
                    jenisKelamin = jenisKelamin,
                    hubunganKeluarga = hubungan
                )
            )
        }
    }

    return HasilBacaanKK(
        nomorKK = nomorKK,
        kandidatNIK = kandidat.filter { it != nomorKK },
        teksLengkap = teks,
        anggotaKeluarga = anggota
    )
}
