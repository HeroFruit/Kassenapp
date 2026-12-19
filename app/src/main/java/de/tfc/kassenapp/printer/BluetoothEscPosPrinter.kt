package de.tfc.kassenapp.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration.Companion.milliseconds

/**
 * Kapselt Bluetooth-SPP-Verbindung, Reconnect-Logik und ESC/POS-Versand.
 */
class BluetoothEscPosPrinter(context: Context) {

    private val appContext = context.applicationContext
    private val socketMutex = Mutex()
    @Volatile
    private var activeSocket: BluetoothSocket? = null
    @Volatile
    private var pendingSocket: BluetoothSocket? = null
    @Volatile
    private var activeAddress: String? = null

    private val bluetoothAdapter: BluetoothAdapter?
        get() {
            val manager = appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            return manager?.adapter
        }

    fun isBluetoothSupported(): Boolean = bluetoothAdapter != null

    fun isBluetoothEnabled(): Boolean {
        return try {
            bluetoothAdapter?.isEnabled == true
        } catch (_: SecurityException) {
            false
        }
    }

    fun hasConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasScanPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    fun getPairedPrinters(): List<PrinterDevice> {
        if (!hasConnectPermission()) return emptyList()
        val adapter = bluetoothAdapter ?: return emptyList()
        return try {
            adapter.bondedDevices
                ?.map { device ->
                    PrinterDevice(
                        name = device.name?.takeIf { it.isNotBlank() } ?: "Unbekanntes Gerät",
                        address = device.address
                    )
                }
                ?.sortedWith(compareBy({ it.name.lowercase() }, { it.address }))
                ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    fun startDiscovery(): Boolean {
        if (!hasScanPermission() || !isBluetoothEnabled()) return false
        val adapter = bluetoothAdapter ?: return false
        return try {
            if (adapter.isDiscovering) {
                adapter.cancelDiscovery()
            }
            adapter.startDiscovery()
        } catch (_: SecurityException) {
            false
        }
    }

    @SuppressLint("MissingPermission")
    fun cancelDiscovery() {
        if (!hasScanPermission()) return
        try {
            bluetoothAdapter?.takeIf { it.isDiscovering }?.cancelDiscovery()
        } catch (_: SecurityException) {
            // Ignorieren
        }
    }

    suspend fun printReceipt(
        address: String,
        bytes: ByteArray,
        timeoutMillis: Long = PRINT_TIMEOUT_MS
    ): PrintResult = withContext(Dispatchers.IO) {
        if (!isBluetoothSupported()) {
            return@withContext PrintResult.Error("Dieses Gerät unterstützt kein Bluetooth.")
        }
        if (!hasConnectPermission()) {
            return@withContext PrintResult.Error("Bluetooth-Berechtigung fehlt. Bitte im Menü erlauben.")
        }
        if (!isBluetoothEnabled()) {
            return@withContext PrintResult.Error("Bluetooth ist ausgeschaltet.")
        }

        val timedOut = AtomicBoolean(false)
        val finished = AtomicBoolean(false)

        try {
            coroutineScope {
                val watchdog = launch {
                    delay(timeoutMillis.milliseconds)
                    if (!finished.get()) {
                        timedOut.set(true)
                        closeActiveSocketLocked()
                    }
                }
                try {
                    socketMutex.withLock {
                        var lastError: Throwable? = null
                        // Bis zu 2 Versuche (bestehende Verbindung + einmaliger Reconnect)
                        repeat(2) { attempt ->
                            if (timedOut.get()) {
                                return@withLock PrintResult.Error("Zeitüberschreitung beim Drucken. Drucker erreichbar?")
                            }
                            try {
                                val socket = getOrCreateSocket(address, forceReconnect = attempt > 0)
                                socket.outputStream.write(bytes)
                                socket.outputStream.flush()
                                return@withLock PrintResult.Success
                            } catch (e: IOException) {
                                lastError = e
                                closeActiveSocketLocked()
                            } catch (e: SecurityException) {
                                return@withLock PrintResult.Error(
                                    "Bluetooth-Berechtigung verweigert.",
                                    e
                                )
                            }
                        }
                        if (timedOut.get()) {
                            PrintResult.Error("Zeitüberschreitung beim Drucken. Drucker erreichbar?", lastError)
                        } else {
                            PrintResult.Error(
                                "Bondrucker nicht erreichbar. Bitte prüfen, ob er eingeschaltet und gekoppelt ist.",
                                lastError
                            )
                        }
                    }
                } finally {
                    finished.set(true)
                    watchdog.cancel()
                }
            }
        } catch (e: Exception) {
            closeActiveSocketLocked()
            val msg = if (timedOut.get()) {
                "Zeitüberschreitung beim Drucken. Drucker erreichbar?"
            } else {
                "Druckfehler: ${e.localizedMessage ?: "Verbindung fehlgeschlagen"}"
            }
            PrintResult.Error(msg, e)
        }
    }

    @SuppressLint("MissingPermission")
    private fun getOrCreateSocket(address: String, forceReconnect: Boolean): BluetoothSocket {
        val current = activeSocket
        if (!forceReconnect && current != null && current.isConnected && activeAddress == address) {
            return current
        }

        closeActiveSocketLocked()

        val adapter = bluetoothAdapter
            ?: throw IOException("Kein Bluetooth-Adapter verfügbar.")

        try {
            if (hasScanPermission() && adapter.isDiscovering) {
                adapter.cancelDiscovery()
            }
        } catch (_: SecurityException) {
            // Discovery abbrechen ist optional
        }

        val device = adapter.getRemoteDevice(address)
        val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
        pendingSocket = socket
        try {
            socket.connect()
            activeSocket = socket
            activeAddress = address
            return socket
        } finally {
            pendingSocket = null
        }
    }

    private fun closeActiveSocketLocked() {
        try {
            pendingSocket?.close()
        } catch (_: IOException) {
            // Ignorieren beim Aufräumen
        } finally {
            pendingSocket = null
        }
        try {
            activeSocket?.close()
        } catch (_: IOException) {
            // Ignorieren beim Aufräumen
        } finally {
            activeSocket = null
            activeAddress = null
        }
    }

    fun disconnect() {
        closeActiveSocketLocked()
    }

    companion object {
        val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
        const val PRINT_TIMEOUT_MS = 8000L

        fun requiredConnectPermissions(): Array<String> {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                arrayOf(Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                emptyArray()
            }
        }

        fun requiredScanPermissions(): Array<String> {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT
                )
            } else {
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }
}
