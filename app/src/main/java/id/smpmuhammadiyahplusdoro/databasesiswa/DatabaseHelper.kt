package id.smpmuhammadiyahplusdoro.databasesiswa

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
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
    val namaIbu: String,
    val nik: String = "",
    val noKK: String = "",
    val agama: String = "",
    val kewarganegaraan: String = "Indonesia",
    val anakKe: String = "",
    val jumlahSaudara: String = "",
    val jalan: String = "",
    val rtRw: String = "",
    val desa: String = "",
    val kecamatan: String = "",
    val kodePos: String = "",
    val asalSekolah: String = "",
    val tahunMasuk: String = "",
    val noHp: String = "",
    val namaWali: String = "",
    val fotoPath: String = ""
)

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "database_siswa.db", null, 3) {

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
                nama_ibu TEXT,
                nik TEXT DEFAULT '',
                no_kk TEXT DEFAULT '',
                agama TEXT DEFAULT '',
                kewarganegaraan TEXT DEFAULT 'Indonesia',
                anak_ke TEXT DEFAULT '',
                jumlah_saudara TEXT DEFAULT '',
                jalan TEXT DEFAULT '',
                rt_rw TEXT DEFAULT '',
                desa TEXT DEFAULT '',
                kecamatan TEXT DEFAULT '',
                kode_pos TEXT DEFAULT '',
                asal_sekolah TEXT DEFAULT '',
                tahun_masuk TEXT DEFAULT '',
                no_hp TEXT DEFAULT '',
                nama_wali TEXT DEFAULT '',
                foto_path TEXT DEFAULT ''
            )
        """)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            val kolomBaru = arrayOf(
                "nik TEXT DEFAULT ''",
                "no_kk TEXT DEFAULT ''",
                "agama TEXT DEFAULT ''",
                "kewarganegaraan TEXT DEFAULT 'Indonesia'",
                "anak_ke TEXT DEFAULT ''",
                "jumlah_saudara TEXT DEFAULT ''",
                "jalan TEXT DEFAULT ''",
                "rt_rw TEXT DEFAULT ''",
                "desa TEXT DEFAULT ''",
                "kecamatan TEXT DEFAULT ''",
                "kode_pos TEXT DEFAULT ''",
                "asal_sekolah TEXT DEFAULT ''",
                "tahun_masuk TEXT DEFAULT ''",
                "no_hp TEXT DEFAULT ''",
                "nama_wali TEXT DEFAULT ''"
            )

            kolomBaru.forEach { kolom ->
                db.execSQL("ALTER TABLE siswa ADD COLUMN $kolom")
            }
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE siswa ADD COLUMN foto_path TEXT DEFAULT ''")
        }
    }

    private fun nilaiSiswa(siswa: Siswa) =
        ContentValues().apply {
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
            put("nik", siswa.nik)
            put("no_kk", siswa.noKK)
            put("agama", siswa.agama)
            put("kewarganegaraan", siswa.kewarganegaraan)
            put("anak_ke", siswa.anakKe)
            put("jumlah_saudara", siswa.jumlahSaudara)
            put("jalan", siswa.jalan)
            put("rt_rw", siswa.rtRw)
            put("desa", siswa.desa)
            put("kecamatan", siswa.kecamatan)
            put("kode_pos", siswa.kodePos)
            put("asal_sekolah", siswa.asalSekolah)
            put("tahun_masuk", siswa.tahunMasuk)
            put("no_hp", siswa.noHp)
            put("nama_wali", siswa.namaWali)
            put("foto_path", siswa.fotoPath)
        }

    private fun Cursor.bacaSiswa(): Siswa {
        return Siswa(
            id = getInt(getColumnIndexOrThrow("id")),
            nis = getString(getColumnIndexOrThrow("nis")) ?: "",
            nisn = getString(getColumnIndexOrThrow("nisn")) ?: "",
            nama = getString(getColumnIndexOrThrow("nama")) ?: "",
            kelas = getString(getColumnIndexOrThrow("kelas")) ?: "",
            jenisKelamin = getString(getColumnIndexOrThrow("jenis_kelamin")) ?: "",
            tempatLahir = getString(getColumnIndexOrThrow("tempat_lahir")) ?: "",
            tanggalLahir = getString(getColumnIndexOrThrow("tanggal_lahir")) ?: "",
            alamat = getString(getColumnIndexOrThrow("alamat")) ?: "",
            namaAyah = getString(getColumnIndexOrThrow("nama_ayah")) ?: "",
            namaIbu = getString(getColumnIndexOrThrow("nama_ibu")) ?: "",
            nik = getString(getColumnIndexOrThrow("nik")) ?: "",
            noKK = getString(getColumnIndexOrThrow("no_kk")) ?: "",
            agama = getString(getColumnIndexOrThrow("agama")) ?: "",
            kewarganegaraan = getString(getColumnIndexOrThrow("kewarganegaraan")) ?: "",
            anakKe = getString(getColumnIndexOrThrow("anak_ke")) ?: "",
            jumlahSaudara = getString(getColumnIndexOrThrow("jumlah_saudara")) ?: "",
            jalan = getString(getColumnIndexOrThrow("jalan")) ?: "",
            rtRw = getString(getColumnIndexOrThrow("rt_rw")) ?: "",
            desa = getString(getColumnIndexOrThrow("desa")) ?: "",
            kecamatan = getString(getColumnIndexOrThrow("kecamatan")) ?: "",
            kodePos = getString(getColumnIndexOrThrow("kode_pos")) ?: "",
            asalSekolah = getString(getColumnIndexOrThrow("asal_sekolah")) ?: "",
            tahunMasuk = getString(getColumnIndexOrThrow("tahun_masuk")) ?: "",
            noHp = getString(getColumnIndexOrThrow("no_hp")) ?: "",
            namaWali = getString(getColumnIndexOrThrow("nama_wali")) ?: "",
            fotoPath = getString(getColumnIndexOrThrow("foto_path")) ?: ""
        )
    }

    fun tambahSiswa(siswa: Siswa): Long {
        return writableDatabase.insert(
            "siswa", null, nilaiSiswa(siswa)
        )
    }

    fun semuaSiswa(): List<Siswa> {
        val daftar = mutableListOf<Siswa>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM siswa ORDER BY nama ASC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                daftar.add(it.bacaSiswa())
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
                daftar.add(it.bacaSiswa())
            }
        }
        return daftar
    }

    fun ubahSiswa(siswa: Siswa): Int {
        return writableDatabase.update(
            "siswa",
            nilaiSiswa(siswa),
            "id = ?",
            arrayOf(siswa.id.toString())
        )
    }

    fun hapusSiswa(id: Int): Int {
        return writableDatabase.delete(
            "siswa",
            "id = ?",
            arrayOf(id.toString())
        )
    }
}
