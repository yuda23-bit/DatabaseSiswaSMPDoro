package id.smpmuhammadiyahplusdoro.databasesiswa

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Siswa(
    val id: Int = 0,
    val nis: String,
    val nisn: String,
    val nama: String,
    val kelas: String,
    val jenisKelamin: String,
    val tempatLahir: String,
    val tanggalLahir: String,
    val alamat: String,
    val namaAyah: String,
    val namaIbu: String
)

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "database_siswa.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE siswa (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nis TEXT,
                nisn TEXT,
                nama TEXT NOT NULL,
                kelas TEXT,
                jenis_kelamin TEXT,
                tempat_lahir TEXT,
                tanggal_lahir TEXT,
                alamat TEXT,
                nama_ayah TEXT,
                nama_ibu TEXT
            )
        """)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
    }

    fun tambahSiswa(siswa: Siswa): Long {
        val values = ContentValues().apply {
            put("nis", siswa.nis)
            put("nisn", siswa.nisn)
            put("nama", siswa.nama)
            put("kelas", siswa.kelas)
            put("jenis_kelamin", siswa.jenisKelamin)
            put("tempat_lahir", siswa.tempatLahir)
            put("tanggal_lahir", siswa.tanggalLahir)
            put("alamat", siswa.alamat)
            put("nama_ayah", siswa.namaAyah)
            put("nama_ibu", siswa.namaIbu)
        }

        return writableDatabase.insert("siswa", null, values)
    }

    fun semuaSiswa(): List<Siswa> {
        val daftar = mutableListOf<Siswa>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM siswa ORDER BY nama ASC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                daftar.add(
                    Siswa(
                        id = it.getInt(0),
                        nis = it.getString(1) ?: "",
                        nisn = it.getString(2) ?: "",
                        nama = it.getString(3) ?: "",
                        kelas = it.getString(4) ?: "",
                        jenisKelamin = it.getString(5) ?: "",
                        tempatLahir = it.getString(6) ?: "",
                        tanggalLahir = it.getString(7) ?: "",
                        alamat = it.getString(8) ?: "",
                        namaAyah = it.getString(9) ?: "",
                        namaIbu = it.getString(10) ?: ""
                    )
                )
            }
        }

        return daftar
    }

    fun cariSiswa(kataKunci: String): List<Siswa> {
        val daftar = mutableListOf<Siswa>()
        val cursor = readableDatabase.rawQuery(
            """
            SELECT * FROM siswa
            WHERE nama LIKE ? OR nis LIKE ? OR nisn LIKE ?
            ORDER BY nama ASC
            """,
            arrayOf("%$kataKunci%", "%$kataKunci%", "%$kataKunci%")
        )

        cursor.use {
            while (it.moveToNext()) {
                daftar.add(
                    Siswa(
                        id = it.getInt(0),
                        nis = it.getString(1) ?: "",
                        nisn = it.getString(2) ?: "",
                        nama = it.getString(3) ?: "",
                        kelas = it.getString(4) ?: "",
                        jenisKelamin = it.getString(5) ?: "",
                        tempatLahir = it.getString(6) ?: "",
                        tanggalLahir = it.getString(7) ?: "",
                        alamat = it.getString(8) ?: "",
                        namaAyah = it.getString(9) ?: "",
                        namaIbu = it.getString(10) ?: ""
                    )
                )
            }
        }

        return daftar
    }

    fun ubahSiswa(siswa: Siswa): Int {
        val values = ContentValues().apply {
            put("nis", siswa.nis)
            put("nisn", siswa.nisn)
            put("nama", siswa.nama)
            put("kelas", siswa.kelas)
            put("jenis_kelamin", siswa.jenisKelamin)
            put("tempat_lahir", siswa.tempatLahir)
            put("tanggal_lahir", siswa.tanggalLahir)
            put("alamat", siswa.alamat)
            put("nama_ayah", siswa.namaAyah)
            put("nama_ibu", siswa.namaIbu)
        }

        return writableDatabase.update(
            "siswa", values, "id = ?",
            arrayOf(siswa.id.toString())
        )
    }

    fun hapusSiswa(id: Int): Int {
        return writableDatabase.delete(
            "siswa", "id = ?", arrayOf(id.toString())
        )
    }
}
