package com.example.kpudatapemilih

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "kpu.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        val query = """
            CREATE TABLE pemilih (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nik TEXT UNIQUE,
                nama TEXT,
                no_hp TEXT,
                jenis_kelamin TEXT,
                tanggal TEXT,
                alamat TEXT,
                gambar TEXT
            )
        """.trimIndent()

        db.execSQL(query)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS pemilih")
        onCreate(db)
    }

    fun insertPemilih(pemilih: Pemilih): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("nik", pemilih.nik)
            put("nama", pemilih.nama)
            put("no_hp", pemilih.noHp)
            put("jenis_kelamin", pemilih.jenisKelamin)
            put("tanggal", pemilih.tanggal)
            put("alamat", pemilih.alamat)
            put("gambar", pemilih.gambar)
        }

        val result = db.insert(
            "pemilih",
            null,
            values
        )

        db.close()

        return result != -1L
    }

    fun getAllPemilih(): ArrayList<Pemilih> {

        val list = ArrayList<Pemilih>()

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM pemilih ORDER BY id DESC",
            null
        )

        if (cursor.moveToFirst()) {

            do {

                val pemilih = Pemilih(
                    id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                    ),

                    nik = cursor.getString(
                        cursor.getColumnIndexOrThrow("nik")
                    ),

                    nama = cursor.getString(
                        cursor.getColumnIndexOrThrow("nama")
                    ),

                    noHp = cursor.getString(
                        cursor.getColumnIndexOrThrow("no_hp")
                    ),

                    jenisKelamin = cursor.getString(
                        cursor.getColumnIndexOrThrow("jenis_kelamin")
                    ),

                    tanggal = cursor.getString(
                        cursor.getColumnIndexOrThrow("tanggal")
                    ),

                    alamat = cursor.getString(
                        cursor.getColumnIndexOrThrow("alamat")
                    ),

                    gambar = cursor.getString(
                        cursor.getColumnIndexOrThrow("gambar")
                    )
                )

                list.add(pemilih)

            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return list
    }

    fun cekNikSudahAda(nik: String): Boolean {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM pemilih WHERE nik = ?",
            arrayOf(nik)
        )

        val ada = cursor.count > 0

        cursor.close()
        db.close()

        return ada
    }

    fun hapusPemilih(id: Int): Boolean {

        val db = writableDatabase

        val result = db.delete(
            "pemilih",
            "id = ?",
            arrayOf(id.toString())
        )

        db.close()

        return result > 0
    }

    fun updatePemilih(pemilih: Pemilih): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("nama", pemilih.nama)
            put("no_hp", pemilih.noHp)
            put("jenis_kelamin", pemilih.jenisKelamin)
            put("tanggal", pemilih.tanggal)
            put("alamat", pemilih.alamat)
            put("gambar", pemilih.gambar)
        }

        val result = db.update(
            "pemilih",
            values,
            "id = ?",
            arrayOf(pemilih.id.toString())
        )

        db.close()

        return result > 0
    }
}