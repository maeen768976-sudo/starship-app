package com.starship.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.VpnService
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView
    private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0B1026"))
            setPadding(60, 60, 60, 60)
        }

        val title = TextView(this).apply {
            text = "🛰️ Starship VPN"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "غير متصل"
            textSize = 18f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 40, 0, 60)
        }

        val button = Button(this).apply {
            text = "اتصال"
            textSize = 20f
            setOnClickListener {
                if (running) {
                    startService(Intent(this@MainActivity, StarVpnService::class.java).setAction("STOP"))
                    running = false
                    text = "اتصال"
                    status.text = "غير متصل"
                } else {
                    val intent = VpnService.prepare(this@MainActivity)
                    if (intent != null) {
                        startActivityForResult(intent, 1)
                    } else {
                        startVpn()
                    }
                }
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(button)
        setContentView(layout)
    }

    private fun startVpn() {
        startService(Intent(this, StarVpnService::class.java).setAction("START"))
        running = true
        status.text = "متصل ✅"
        findViewById<Button>(android.R.id.content)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) startVpn()
    }
}
