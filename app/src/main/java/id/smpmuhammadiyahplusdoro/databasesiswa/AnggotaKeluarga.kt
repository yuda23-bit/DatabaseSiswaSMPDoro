package id.smpmuhammadiyahplusdoro.databasesiswa

data class AnggotaKeluarga(
    val nama: String = "",
    val nik: String = "",
    val jenisKelamin: String = "",
    val tempatLahir: String = "",
    val tanggalLahir: String = "",
    val hubunganKeluarga: String = ""
)

data class BarisOCR(
    val teks: String,
    val kiri: Int,
    val atas: Int,
    val kanan: Int,
    val bawah: Int
)
