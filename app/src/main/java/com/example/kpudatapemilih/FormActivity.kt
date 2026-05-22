package com.example.kpudatapemilih

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.Locale
import android.text.Editable
import android.text.TextWatcher

class FormActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var imgFoto: ImageView
    private lateinit var etAlamat: EditText

    private var gambarPath = "Belum ada foto"
    private var modeEdit = false
    private var idPemilih = -1

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    private val pilihGaleriLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                try {
                    val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
                    imgFoto.setImageBitmap(bitmap)
                    gambarPath = simpanBitmapKeInternal(bitmap)
                    Toast.makeText(this, "Foto dari galeri berhasil dipilih", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Gagal mengambil foto dari galeri", Toast.LENGTH_SHORT).show()
                }
            }
        }

    private val kameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
            if (bitmap != null) {
                imgFoto.setImageBitmap(bitmap)
                gambarPath = simpanBitmapKeInternal(bitmap)
                Toast.makeText(this, "Foto kamera berhasil diambil", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Foto batal diambil", Toast.LENGTH_SHORT).show()
            }
        }

    private val izinLokasiLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) ambilLokasi()
            else Toast.makeText(this, "Izin lokasi ditolak", Toast.LENGTH_SHORT).show()
        }

    private val izinKameraLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) kameraLauncher.launch(null)
            else Toast.makeText(this, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form)

        db = DatabaseHelper(this)

        val etNik = findViewById<EditText>(R.id.etNik)
        val tvJumlahNik = findViewById<TextView>(R.id.tvJumlahNik)
        val etNama = findViewById<EditText>(R.id.etNama)
        val etNoHp = findViewById<EditText>(R.id.etNoHp)
        val rgJenisKelamin = findViewById<RadioGroup>(R.id.rgJenisKelamin)
        val etTanggal = findViewById<EditText>(R.id.etTanggal)
        val btnLokasi = findViewById<Button>(R.id.btnLokasi)
        val btnFoto = findViewById<Button>(R.id.btnFoto)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)

        etAlamat = findViewById(R.id.etAlamat)
        imgFoto = findViewById(R.id.imgFoto)
        etNik.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {

                val jumlah = s.toString().length

                tvJumlahNik.text = "Digit NIK : $jumlah/16"

                if (jumlah == 16) {
                    tvJumlahNik.setTextColor(android.graphics.Color.GREEN)
                } else {
                    tvJumlahNik.setTextColor(android.graphics.Color.RED)
                }
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
        val dataEdit = intent.getSerializableExtra("data") as? Pemilih

        if (dataEdit != null) {
            modeEdit = true
            idPemilih = dataEdit.id

            etNik.setText(dataEdit.nik)
            etNama.setText(dataEdit.nama)
            etNoHp.setText(dataEdit.noHp)
            etTanggal.setText(dataEdit.tanggal)
            etAlamat.setText(dataEdit.alamat)
            gambarPath = dataEdit.gambar

            if (dataEdit.jenisKelamin == "Laki-Laki") {
                rgJenisKelamin.check(R.id.rbLaki)
            } else {
                rgJenisKelamin.check(R.id.rbPerempuan)
            }

            try {
                val file = File(dataEdit.gambar)
                if (file.exists()) {
                    imgFoto.setImageBitmap(BitmapFactory.decodeFile(file.absolutePath))
                }
            } catch (_: Exception) {
            }

            etNik.isEnabled = false
            btnSubmit.text = "UPDATE"
        }

        etTanggal.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    etTanggal.setText("$day-${month + 1}-$year")
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnLokasi.setOnClickListener {
            cekIzinLokasi()
        }

        btnFoto.setOnClickListener {
            tampilkanPilihanFoto()
        }

        btnSubmit.setOnClickListener {
            val nik = etNik.text.toString().trim()
            val nama = etNama.text.toString().trim()
            val noHp = etNoHp.text.toString().trim()
            val tanggal = etTanggal.text.toString().trim()
            val alamat = etAlamat.text.toString().trim()
            val selectedId = rgJenisKelamin.checkedRadioButtonId

            if (nik.length != 16) {
                Toast.makeText(this, "NIK harus 16 digit", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!modeEdit && db.cekNikSudahAda(nik)) {
                AlertDialog.Builder(this)
                    .setTitle("NIK Sudah Ada")
                    .setMessage("NIK ini sudah pernah diinputkan.")
                    .setPositiveButton("OK", null)
                    .show()
                return@setOnClickListener
            }

            if (nama.isEmpty() || noHp.isEmpty() || tanggal.isEmpty() || alamat.isEmpty() || selectedId == -1) {
                Toast.makeText(this, "Semua data wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (gambarPath == "Belum ada foto") {
                Toast.makeText(this, "Foto proses pendataan wajib dipilih", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val jenisKelamin = findViewById<RadioButton>(selectedId).text.toString()

            val pemilih = Pemilih(
                id = idPemilih,
                nik = nik,
                nama = nama,
                noHp = noHp,
                jenisKelamin = jenisKelamin,
                tanggal = tanggal,
                alamat = alamat,
                gambar = gambarPath
            )

            if (modeEdit) {
                if (db.updatePemilih(pemilih)) {
                    Toast.makeText(this, "Data berhasil diupdate", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Data gagal diupdate", Toast.LENGTH_SHORT).show()
                }
            } else {
                if (db.insertPemilih(pemilih)) {
                    Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Data gagal disimpan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun tampilkanPilihanFoto() {
        val pilihan = arrayOf("Ambil dari Kamera", "Pilih dari Galeri")

        AlertDialog.Builder(this)
            .setTitle("Pilih Foto")
            .setItems(pilihan) { _, which ->
                when (which) {
                    0 -> cekIzinKamera()
                    1 -> pilihGaleriLauncher.launch("image/*")
                }
            }
            .show()
    }

    private fun cekIzinKamera() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            kameraLauncher.launch(null)
        } else {
            izinKameraLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun cekIzinLokasi() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            ambilLokasi()
        } else {
            izinLokasiLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun ambilLokasi() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) return

        fusedLocationClient.lastLocation.addOnSuccessListener { lokasi ->
            if (lokasi != null) {
                val alamatLengkap = try {
                    val geocoder = Geocoder(this, Locale.getDefault())
                    val addresses = geocoder.getFromLocation(
                        lokasi.latitude,
                        lokasi.longitude,
                        1
                    )

                    if (!addresses.isNullOrEmpty()) {
                        addresses[0].getAddressLine(0)
                    } else {
                        "Lat: ${lokasi.latitude}, Long: ${lokasi.longitude}"
                    }
                } catch (e: Exception) {
                    "Lat: ${lokasi.latitude}, Long: ${lokasi.longitude}"
                }

                etAlamat.setText(alamatLengkap)
                Toast.makeText(this, "Lokasi berhasil diambil", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Aktifkan GPS lalu coba lagi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun simpanBitmapKeInternal(bitmap: Bitmap): String {
        val file = File(filesDir, "foto_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        }
        return file.absolutePath
    }
}