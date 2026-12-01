package com.HRLZ.blueslam

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import javax.obex.ClientSession
import javax.obex.HeaderSet
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private var bluetoothAdapter: BluetoothAdapter? = null

    // UBAH: Kita tidak lagi menyimpan Uri, melainkan File fisik yang sudah diamankan
    private var fileSiapKirim: File? = null
    private var mimeTypeAsli: String = "image/jpeg"

    // Variabel penampung untuk algoritma pencarian target terdekat
    private var targetDevice: BluetoothDevice? = null
    private var maxRssi: Short = Short.MIN_VALUE

    // Receiver ibarat "event listener" yang terus menangkap data selama radar menyala
    private val receiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            if (BluetoothDevice.ACTION_FOUND == action) {
                val device: BluetoothDevice? = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                val rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE)

                if (device != null) {
                    if (rssi > maxRssi) {
                        maxRssi = rssi
                        targetDevice = device
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val aksi = intent.action
        val tipeData = intent.type

        if (Intent.ACTION_SEND == aksi && tipeData != null) {
            val uriDariGaleri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)

            if (uriDariGaleri != null) {
                // Simpan tipe datanya agar target tahu ini foto/video/dll
                mimeTypeAsli = contentResolver.getType(uriDariGaleri) ?: tipeData

                // AMANKAN FILE: Salin ke memori internal sebelum izin Galeri dicabut Android!
                fileSiapKirim = salinKeCache(uriDariGaleri)

                if (fileSiapKirim != null) {
                    Toast.makeText(this, "Blueslam: Mencari target terdekat...", Toast.LENGTH_SHORT).show()
                    mulaiRadarSlam()
                } else {
                    Toast.makeText(this, "Error: Gagal menyalin file", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } else {
                finish()
            }
        } else {
            Toast.makeText(this, "Pilih file dari Galeri, lalu Share via Blueslam", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    // FUNGSI BARU: Pencuri File ke Cache
    private fun salinKeCache(uriMentah: Uri): File? {
        return try {
            val fileSementara = File(cacheDir, "blueslam_temp_transfer.jpg")
            val inputStream = contentResolver.openInputStream(uriMentah)
            val outputStream = FileOutputStream(fileSementara)

            inputStream?.copyTo(outputStream)

            inputStream?.close()
            outputStream.close()
            fileSementara // Kembalikan objek file yang sudah ada di area aman
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    @SuppressLint("MissingPermission")
    private fun mulaiRadarSlam() {
        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager.adapter

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Error: Hardware Bluetooth tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 1. MEMAKSA BLUETOOTH NYALA (Bypass UI)
        if (!bluetoothAdapter!!.isEnabled) {
            bluetoothAdapter!!.enable()
        }

        // 2. MENYALAKAN RADAR
        val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
        registerReceiver(receiver, filter)
        bluetoothAdapter!!.startDiscovery()

        // 3. PENGATUR WAKTU (TIMER)
        Handler(Looper.getMainLooper()).postDelayed({
            bluetoothAdapter!!.cancelDiscovery()
            unregisterReceiver(receiver)
            eksekusiTarget()
        }, 4000)
    }

    @SuppressLint("MissingPermission")
    private fun eksekusiTarget() {
        // Cek targetDevice dan memastikan file di cache tidak hilang
        if (targetDevice != null && fileSiapKirim != null) {
            val deviceName = targetDevice!!.name ?: targetDevice!!.address
            Toast.makeText(this, "Target Terkunci: $deviceName\nMengirim file...", Toast.LENGTH_LONG).show()

            // WAJIB: Proses berat di background thread
            thread {
                try {
                    // 1. Ketuk Pintunya (Buka Jalur OPP)
                    val oppUuid = UUID.fromString("00001105-0000-1000-8000-00805f9b34fb")
                    val socket = targetDevice!!.createRfcommSocketToServiceRecord(oppUuid)
                    socket.connect()

                    // 2. Pasang Mesin OBEX
                    val transport = BluetoothObexTransport(socket) // Pastikan file kelas ini sudah ada
                    val clientSession = ClientSession(transport)
                    clientSession.connect(null)

                    // 3. Siapkan Informasi File (Header)
                    val headerSet = HeaderSet()
                    headerSet.setHeader(HeaderSet.NAME, "Blueslam_Transfer.jpg")
                    headerSet.setHeader(HeaderSet.TYPE, mimeTypeAsli)
                    // Berikan informasi ukuran file yang akurat dari cache kita
                    headerSet.setHeader(HeaderSet.LENGTH, fileSiapKirim!!.length())

                    // 4. Buka Keran dan Lempar Filenya
                    val putOperation = clientSession.put(headerSet)
                    val outputStream = putOperation.openOutputStream()

                    // SEDOT FILE DARI GUDANG CACHE KITA, BUKAN DARI GALERI!
                    val inputStream = FileInputStream(fileSiapKirim!!)

                    inputStream.copyTo(outputStream)

                    // 5. Tutup Semua Jalur dengan Rapih
                    outputStream.close()
                    inputStream.close()
                    putOperation.close()
                    clientSession.disconnect(null)
                    socket.close()

                    // Hapus jejak file di cache agar memori HP tidak penuh
                    fileSiapKirim?.delete()

                    // File sukses terkirim, tutup aplikasi dari dalam UI Thread
                    runOnUiThread {
                        Toast.makeText(this@MainActivity, "Slam Berhasil!", Toast.LENGTH_SHORT).show()
                        finish()
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    runOnUiThread {
                        Toast.makeText(this@MainActivity, "Gagal: ${e.message}", Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
            }
        } else {
            Toast.makeText(this, "Gagal: Tidak ada perangkat di sekitar", Toast.LENGTH_LONG).show()
            finish()
        }

        // BUG FIX: Perintah finish() yang tadinya ada di sini sudah dihapus
        // karena kalau ditaruh di sini, aplikasi langsung mati sebelum thread Bluetooth sempat mengirim data.
    }
}