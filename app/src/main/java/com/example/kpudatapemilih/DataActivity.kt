package com.example.kpudatapemilih

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class DataActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var tvTotalData: TextView
    private lateinit var containerData: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data)

        db = DatabaseHelper(this)

        containerData = findViewById(R.id.containerData)
        tvTotalData = findViewById(R.id.tvTotalData)


        tampilkanData()
    }

    private fun tampilkanData() {

        containerData.removeAllViews()

        val list = db.getAllPemilih()
        tvTotalData.text = "Total: ${list.size}"

        if (list.isEmpty()) {

            val kosong = TextView(this)

            kosong.text = "Belum ada data pemilih."
            kosong.textSize = 16f
            kosong.gravity = Gravity.CENTER
            kosong.setTextColor(Color.GRAY)
            kosong.setPadding(0, 40, 0, 0)

            containerData.addView(kosong)

            return
        }

        for (p in list) {

            val card = LinearLayout(this)

            card.orientation = LinearLayout.VERTICAL
            card.setPadding(24, 24, 24, 24)
            card.setBackgroundColor(Color.WHITE)
            card.elevation = 8f

            val paramsCard = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            paramsCard.setMargins(0, 0, 0, 18)

            card.layoutParams = paramsCard

            val tvNama = TextView(this)

            tvNama.text = p.nama
            tvNama.textSize = 21f
            tvNama.setTypeface(null, Typeface.BOLD)
            tvNama.setTextColor(Color.BLACK)
            tvNama.setPadding(0, 0, 0, 12)

            card.addView(tvNama)

            card.addView(buatBaris("NIK", p.nik))
            card.addView(buatBaris("No.HP", p.noHp))
            card.addView(buatBaris("JK", p.jenisKelamin))
            card.addView(buatBaris("Tanggal", p.tanggal))
            card.addView(buatBaris("Alamat", p.alamat))

            val img = ImageView(this)

            val imgParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                430
            )

            imgParams.setMargins(0, 16, 0, 6)

            img.layoutParams = imgParams

            img.scaleType = ImageView.ScaleType.CENTER_CROP

            img.setBackgroundColor(Color.rgb(230, 230, 230))

            try {

                if (p.gambar.startsWith("content://")) {

                    img.setImageURI(Uri.parse(p.gambar))

                } else {

                    val file = File(p.gambar)

                    if (file.exists()) {

                        img.setImageBitmap(
                            BitmapFactory.decodeFile(file.absolutePath)
                        )

                    } else {

                        img.setImageResource(
                            android.R.drawable.ic_menu_report_image
                        )
                    }
                }

            } catch (e: Exception) {

                img.setImageResource(
                    android.R.drawable.ic_menu_report_image
                )
            }

            card.addView(img)

            val info = TextView(this)

            info.text = "Klik untuk edit • Tekan lama untuk hapus"
            info.textSize = 12f
            info.gravity = Gravity.CENTER
            info.setTextColor(Color.GRAY)
            info.setPadding(0, 10, 0, 0)

            card.addView(info)

            card.setOnClickListener {

                val intent = Intent(
                    this,
                    FormActivity::class.java
                )

                intent.putExtra("data", p)

                startActivity(intent)
            }

            card.setOnLongClickListener {

                AlertDialog.Builder(this)
                    .setTitle("Hapus Data?")
                    .setMessage("Yakin ingin menghapus data ${p.nama}?")

                    .setPositiveButton("Hapus") { _, _ ->

                        val sukses = db.hapusPemilih(p.id)

                        if (sukses) {

                            Toast.makeText(
                                this,
                                "Data berhasil dihapus",
                                Toast.LENGTH_SHORT
                            ).show()

                            tampilkanData()

                        } else {

                            Toast.makeText(
                                this,
                                "Data gagal dihapus",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    .setNegativeButton("Batal", null)
                    .show()

                true
            }

            containerData.addView(card)
        }
    }

    private fun buatBaris(
        label: String,
        isi: String
    ): LinearLayout {

        val row = LinearLayout(this)

        row.orientation = LinearLayout.HORIZONTAL

        row.setPadding(0, 3, 0, 3)

        val tvLabel = TextView(this)

        tvLabel.text = label
        tvLabel.textSize = 15f
        tvLabel.setTextColor(Color.rgb(50, 50, 50))
        tvLabel.setTypeface(null, Typeface.BOLD)

        tvLabel.layoutParams = LinearLayout.LayoutParams(
            190,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        val tvTitik = TextView(this)

        tvTitik.text = ": "
        tvTitik.textSize = 15f
        tvTitik.setTextColor(Color.rgb(50, 50, 50))

        val tvIsi = TextView(this)

        tvIsi.text = isi
        tvIsi.textSize = 15f
        tvIsi.setTextColor(Color.rgb(50, 50, 50))

        tvIsi.layoutParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f
        )

        row.addView(tvLabel)
        row.addView(tvTitik)
        row.addView(tvIsi)

        return row
    }

    override fun onResume() {
        super.onResume()

        if (::containerData.isInitialized) {
            tampilkanData()
        }
    }
}