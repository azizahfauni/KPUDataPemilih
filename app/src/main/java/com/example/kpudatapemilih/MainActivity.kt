package com.example.kpudatapemilih

import android.content.Intent
import android.os.Bundle
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val listMenu = findViewById<ListView>(R.id.listMenu)

        val icons = arrayOf("ℹ️", "📝", "📋", "🚪")

        val menus = arrayOf(
            "Informasi",
            "Form Entri",
            "Lihat Data",
            "Keluar"
        )

        listMenu.adapter = MenuAdapter(this, icons, menus)

        listMenu.setOnItemClickListener { _, _, position, _ ->
            when (position) {
                0 -> startActivity(Intent(this, InfoActivity::class.java))
                1 -> startActivity(Intent(this, FormActivity::class.java))
                2 -> startActivity(Intent(this, DataActivity::class.java))
                3 -> finish()
            }
        }
    }
}