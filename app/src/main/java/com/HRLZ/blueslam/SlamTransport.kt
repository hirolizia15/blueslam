package com.HRLZ.blueslam // Sesuaikan dengan package kamu

import android.bluetooth.BluetoothSocket
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import javax.obex.ObexTransport // Memanggil library AOSP yang baru kamu copas

// Kelas ini bertugas menerjemahkan perintah OBEX agar mengalir lewat Bluetooth
class BluetoothObexTransport(private val socket: BluetoothSocket) : ObexTransport {

    override fun create() {}
    override fun listen() {}
    override fun close() = socket.close()
    override fun connect() = socket.connect()
    override fun disconnect() = socket.close()

    override fun openInputStream(): InputStream = socket.inputStream
    override fun openOutputStream(): OutputStream = socket.outputStream
    override fun openDataInputStream(): DataInputStream = DataInputStream(socket.inputStream)
    override fun openDataOutputStream(): DataOutputStream = DataOutputStream(socket.outputStream)
}