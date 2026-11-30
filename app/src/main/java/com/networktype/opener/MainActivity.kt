package com.networktype.opener

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var log: TextView

    private data class Method(val label: String, val build: () -> Intent)

    private val methods = listOf(
        Method("1. Menu Pengujian / RadioInfo (utama)") {
            Intent().setComponent(
                ComponentName("com.android.phone", "com.android.phone.settings.RadioInfo")
            )
        },
        Method("2. Dialer: *#*#4636#*#*") {
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode("*#*#4636#*#*")))
        },
        Method("3. Pengaturan Jaringan Seluler (resmi)") {
            Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS)
        },
        Method("4. Pengaturan Data Roaming / Seluler") {
            Intent(Settings.ACTION_DATA_ROAMING_SETTINGS)
        },
        Method("5. Pengaturan Nirkabel & Jaringan") {
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }

        root.addView(TextView(this).apply {
            text = "Network Type Opener"
            textSize = 22f
            gravity = Gravity.START
        })
        root.addView(TextView(this).apply {
            text = "Membuka menu tersembunyi untuk \"Set Preferred Network Type\". " +
                "Aplikasi ini hanya membuka layarnya; pengubahan dilakukan manual di layar tersebut."
            setPadding(0, pad / 2, 0, pad)
        })

        root.addView(Button(this).apply {
            text = "Coba otomatis (urut 1 → 5)"
            setOnClickListener { tryAll() }
        })
        methods.forEach { m ->
            root.addView(Button(this).apply {
                text = m.label
                setOnClickListener { launch(m) }
            })
        }

        log = TextView(this).apply { setPadding(0, pad, 0, 0) }
        root.addView(log)

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun launch(m: Method): Boolean {
        return try {
            startActivity(m.build().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            log.append("OK  : ${m.label}\n")
            true
        } catch (e: Exception) {
            log.append("GAGAL: ${m.label} (${e.javaClass.simpleName})\n")
            false
        }
    }

    private fun tryAll() {
        for (m in methods) {
            if (launch(m)) return
        }
        log.append("Semua metode gagal pada perangkat ini.\n")
    }
}
