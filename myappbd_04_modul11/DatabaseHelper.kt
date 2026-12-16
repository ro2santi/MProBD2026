package com.gawangtanubi.myappbd_04

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LogProduksi(
    val id: Int,
    val namaProduk: String,
    val jumlahHasil: Int,
    val bahanTerpakai: String,
    val tanggal: String
)

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "umkm_produksi.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_BAHAN = "tabel_bahan_baku"
        const val COL_ID = "id"
        const val COL_NAMA = "nama_bahan"
        const val COL_STOK = "stok"
        const val COL_SATUAN = "satuan"

        const val TABLE_LOG = "tabel_log_produksi"
        const val COL_LOG_ID = "id"
        const val COL_LOG_PRODUK = "nama_produk"
        const val COL_LOG_JUMLAH = "jumlah_hasil"
        const val COL_LOG_BAHAN = "bahan_terpakai"
        const val COL_LOG_TANGGAL = "tanggal"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_BAHAN (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAMA TEXT NOT NULL,
                $COL_STOK INTEGER NOT NULL DEFAULT 0,
                $COL_SATUAN TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_LOG (
                $COL_LOG_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_LOG_PRODUK TEXT NOT NULL,
                $COL_LOG_JUMLAH INTEGER NOT NULL,
                $COL_LOG_BAHAN TEXT NOT NULL,
                $COL_LOG_TANGGAL TEXT NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BAHAN")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LOG")
        onCreate(db)
    }

    fun tambahBahan(nama: String, stok: Int, satuan: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAMA, nama)
            put(COL_STOK, stok)
            put(COL_SATUAN, satuan)
        }
        val res = db.insert(TABLE_BAHAN, null, values)
        db.close()
        return res != -1L
    }

    fun ambilSemuaBahan(): List<BahanBaku> {
        val list = mutableListOf<BahanBaku>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_BAHAN ORDER BY $COL_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    BahanBaku(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        namaBahan = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA)),
                        stok = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STOK)),
                        satuan = cursor.getString(cursor.getColumnIndexOrThrow(COL_SATUAN))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun updateStokBahan(id: Int, stokBaru: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply { put(COL_STOK, stokBaru) }
        val res = db.update(TABLE_BAHAN, values, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return res > 0
    }

    fun catatLogProduksi(namaProduk: String, jumlahHasil: Int, bahanTerpakai: String) {
        val db = writableDatabase
        val waktu = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val values = ContentValues().apply {
            put(COL_LOG_PRODUK, namaProduk)
            put(COL_LOG_JUMLAH, jumlahHasil)
            put(COL_LOG_BAHAN, bahanTerpakai)
            put(COL_LOG_TANGGAL, waktu)
        }
        db.insert(TABLE_LOG, null, values)
        db.close()
    }

    fun ambilRiwayatProduksi(): List<String> {
        val logs = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_LOG ORDER BY $COL_LOG_ID DESC LIMIT 10", null)
        if (cursor.moveToFirst()) {
            do {
                val prod = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOG_PRODUK))
                val jml = cursor.getInt(cursor.getColumnIndexOrThrow(COL_LOG_JUMLAH))
                val bhn = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOG_BAHAN))
                val tgl = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOG_TANGGAL))
                logs.add("[$tgl] +$jml $prod (Pakai: $bhn)")
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return logs
    }
}