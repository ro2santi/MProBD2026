package com.gawangtanubi.myappbd_04

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "umkm_produksi.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_BAHAN = "tabel_bahan_baku"
        const val COL_ID = "id"
        const val COL_NAMA = "nama_bahan"
        const val COL_STOK = "stok"
        const val COL_SATUAN = "satuan"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_BAHAN (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAMA TEXT NOT NULL,
                $COL_STOK INTEGER NOT NULL DEFAULT 0,
                $COL_SATUAN TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BAHAN")
        onCreate(db)
    }

    // 1. TAMBAH BAHAN BAKU
    fun tambahBahan(nama: String, stok: Int, satuan: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_NAMA, nama)
            put(COL_STOK, stok)
            put(COL_SATUAN, satuan)
        }
        val result = db.insert(TABLE_BAHAN, null, values)
        db.close()
        return result != -1L
    }

    // 2. AMBIL SEMUA BAHAN BAKU
    fun ambilSemuaBahan(): List<BahanBaku> {
        val list = mutableListOf<BahanBaku>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_BAHAN ORDER BY $COL_ID DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
                val nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA))
                val stok = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STOK))
                val satuan = cursor.getString(cursor.getColumnIndexOrThrow(COL_SATUAN))
                list.add(BahanBaku(id, nama, stok, satuan))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    // 3. UPDATE STOK (Misal dipakai saat produksi berjalan)
    fun updateStokBahan(id: Int, stokBaru: Int): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_STOK, stokBaru)
        }
        val result = db.update(TABLE_BAHAN, values, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return result > 0
    }
}