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

    fun angka16(teks: String): List<String> {
        val angka = teks.filter { it.isDigit() }
        return Regex("\\d{16}").findAll(angka)
            .map { it.value }.toList()
    }

    val barisTeks = teks.lines()

    var nomorKK = ""
    for (i in barisTeks.indices) {
        val label = barisTeks[i].uppercase()
        if (
            label.contains("KARTU KELUARGA") ||
            label.contains("NOMOR KK") ||
            label.contains("NO. KK") ||
            label.contains("NO KK")
        ) {
            for (j in i..minOf(i + 3, barisTeks.lastIndex)) {
                val ditemukan = angka16(barisTeks[j]).firstOrNull()
                if (ditemukan != null) {
                    nomorKK = ditemukan
                    break
                }
            }
        }
        if (nomorKK.isNotBlank()) break
    }

    val kelompok = mutableListOf<MutableList<BarisOCR>>()

    for (item in barisOCR.sortedBy { (it.atas + it.bawah) / 2 }) {
        val tengah = (item.atas + item.bawah) / 2
        val tinggi = (item.bawah - item.atas).coerceAtLeast(1)
        val terakhir = kelompok.lastOrNull()

        if (terakhir == null) {
            kelompok.add(mutableListOf(item))
        } else {
            val tengahKelompok =
                terakhir.map { (it.atas + it.bawah) / 2 }.average().toInt()
            val tinggiKelompok = terakhir.maxOf {
                (it.bawah - it.atas).coerceAtLeast(1)
            }

            val toleransi = maxOf(
                10,
                (maxOf(tinggi, tinggiKelompok) * 0.75).toInt()
            )

            if (kotlin.math.abs(tengah - tengahKelompok) <= toleransi) {
                terakhir.add(item)
            } else {
                kelompok.add(mutableListOf(item))
            }
        }
    }

    val anggota = mutableListOf<AnggotaKeluarga>()
    val nikTerpakai = mutableSetOf<String>()
    val semuaNIK = mutableListOf<String>()

    val kataDiabaikan = setOf(
        "NAMA", "LENGKAP", "NIK", "NO", "NOMOR",
        "KARTU", "KELUARGA", "KEPALA", "STATUS",
        "HUBUNGAN", "DALAM", "PERKAWINAN",
        "LAKI-LAKI", "PEREMPUAN"
    )

    for (kelompokBaris in kelompok) {
        val urut = kelompokBaris.sortedBy { it.kiri }

        var nik = ""
        var posisiNik = -1

        // Cari NIK, termasuk angka yang terpecah menjadi beberapa elemen.
        for (awal in urut.indices) {
            var gabunganAngka = ""
            var kananSebelumnya = urut[awal].kanan
            val tinggi = (urut[awal].bawah - urut[awal].atas)
                .coerceAtLeast(1)

            for (i in awal until minOf(awal + 4, urut.size)) {
                val item = urut[i]

                if (i > awal) {
                    val jarak = item.kiri - kananSebelumnya
                    val batasJarak = maxOf(12, (tinggi * 1.5).toInt())
                    if (jarak > batasJarak) break
                }

                val digit = item.teks.filter { it.isDigit() }
                if (digit.isBlank()) break

                gabunganAngka += digit

                if (gabunganAngka.length == 16) {
                    nik = gabunganAngka
                    posisiNik = urut[awal].kiri
                    break
                }

                if (gabunganAngka.length > 16) break
                kananSebelumnya = item.kanan
            }

            if (nik.isNotBlank()) break
        }

        if (nik.isBlank()) continue

        semuaNIK.add(nik)

        if (nik == nomorKK || nik in nikTerpakai) continue

        val kataNama = urut
            .filter { it.kanan <= posisiNik + 5 }
            .filter { item ->
                item.teks.any { it.isLetter() } &&
                    item.teks.uppercase().trim() !in kataDiabaikan
            }
            .sortedBy { it.kiri }
            .map {
                it.teks.replace(Regex("[^\\p{L} .'-]"), "").trim()
            }
            .filter { it.isNotBlank() }
            .takeLast(4)

        val nama = kataNama.joinToString(" ").trim()
        if (nama.isBlank()) continue

        val gabungan = urut.joinToString(" ") { it.teks }.uppercase()

        val hubungan = when {
            gabungan.contains("KEPALA KELUARGA") -> "KEPALA KELUARGA"
            gabungan.contains("ISTRI") -> "ISTRI"
            gabungan.contains("SUAMI") -> "SUAMI"
            gabungan.contains("ANAK") -> "ANAK"
            gabungan.contains("MENANTU") -> "MENANTU"
            gabungan.contains("CUCU") -> "CUCU"
            gabungan.contains("ORANG TUA") -> "ORANG TUA"
            gabungan.contains("MERTUA") -> "MERTUA"
            else -> ""
        }

        val jenisKelamin = when {
            gabungan.contains("PEREMPUAN") -> "Perempuan"
            gabungan.contains("LAKI-LAKI") -> "Laki-laki"
            else -> ""
        }

        anggota.add(
            AnggotaKeluarga(
                nama = nama,
                nik = nik,
                jenisKelamin = jenisKelamin,
                hubunganKeluarga = hubungan
            )
        )

        nikTerpakai.add(nik)
    }

    val kandidat = (
        barisTeks.flatMap { angka16(it) } + semuaNIK
    ).distinct().filter { it != nomorKK }

    return HasilBacaanKK(
        nomorKK = nomorKK,
        kandidatNIK = kandidat,
        teksLengkap = teks,
        anggotaKeluarga = anggota
    )
}
