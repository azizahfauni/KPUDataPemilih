package com.example.kpudatapemilih

import java.io.Serializable

data class Pemilih(
    val id: Int = 0,
    val nik: String,
    val nama: String,
    val noHp: String,
    val jenisKelamin: String,
    val tanggal: String,
    val alamat: String,
    val gambar: String
) : Serializable