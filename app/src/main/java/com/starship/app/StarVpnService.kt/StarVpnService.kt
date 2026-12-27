package com.starship.app

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import kotlin.concurrent.thread

class StarVpnService : VpnService() {

    private var tun: ParcelFileDescriptor? = null
    @Volatile private var running = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") {
            stopVpn()
            return START_NOT_STICKY
        }
        startVpn()
        return START_STICKY
    }

    private fun startVpn() {
        if (running) return
        tun = Builder()
            .setSession("Starship VPN")
            .addAddress("10.8.0.2", 32)
            .addRoute("0.0.0.0", 0)
            .addDnsServer("1.1.1.1")
            .setMtu(1500)
            .establish()
        running = true

        thread {
            val input = FileInputStream(tun?.fileDescriptor)
            val buffer = ByteArray(32767)
            while (running) {
                try {
                    val length = input.read(buffer)
                    if (length <= 0) Thread.sleep(10)
                } catch (e: Exception) {
                    break
                }
            }
        }
    }

    private fun stopVpn() {
        running = false
        try { tun?.close() } catch (e: Exception) {}
        tun = null
        stopSelf()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }
}
