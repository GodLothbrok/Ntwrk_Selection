package com.networktype.opener

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    // Palet AMOLED: latar hitam murni, permukaan abu sangat gelap
    private val cBlack = Color.parseColor("#000000")
    private val cSurface = Color.parseColor("#121212")
    private val cPressed = Color.parseColor("#2A2A2A")
    private val cBorder = Color.parseColor("#2C2C2C")
    private val cText = Color.parseColor("#E6E6E6")
    private val cDim = Color.parseColor("#9A9A9A")
    private val cAccent = Color.parseColor("#4FC3F7")
    private val cAccentPressed = Color.parseColor("#81D4FA")
    private val cOk = Color.parseColor("#81C784")
    private val cErr = Color.parseColor("#E57373")

    private lateinit var log: TextView
    private val logBuf = SpannableStringBuilder()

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

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun roundRect(fill: Int, stroke: Int) = GradientDrawable().apply {
        cornerRadius = dp(12).toFloat()
        setColor(fill)
        setStroke(dp(1), stroke)
    }

    private fun styledButton(label: String, primary: Boolean, onClick: () -> Unit): Button {
        val fill = if (primary) cAccent else cSurface
        val pressed = if (primary) cAccentPressed else cPressed
        val stroke = if (primary) cAccent else cBorder
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 15f
            setTextColor(if (primary) cBlack else cText)
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            stateListAnimator = null
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_pressed), roundRect(pressed, stroke))
                addState(intArrayOf(), roundRect(fill, stroke))
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
            setOnClickListener { onClick() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pad = dp(16)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cBlack)
            setPadding(pad, pad * 2, pad, pad)
        }

        root.addView(TextView(this).apply {
            text = "Network Type Opener"
            textSize = 24f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(cText)
        })
        root.addView(TextView(this).apply {
            text = "Membuka menu tersembunyi untuk \"Set Preferred Network Type\". " +
                "Aplikasi ini hanya membuka layarnya; pengubahan dilakukan manual di layar tersebut."
            textSize = 14f
            setTextColor(cDim)
            setPadding(0, dp(8), 0, dp(12))
        })

        root.addView(styledButton("Coba otomatis (urut 1 → 5)", true) { tryAll() })
        methods.forEach { m ->
            root.addView(styledButton(m.label, false) { launch(m) })
        }

        log = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            textSize = 13f
            setTextColor(cDim)
            setPadding(0, pad, 0, 0)
        }
        root.addView(log)

        setContentView(ScrollView(this).apply {
            setBackgroundColor(cBlack)
            addView(root)
        })
    }

    private fun appendLog(msg: String, color: Int) {
        val start = logBuf.length
        logBuf.append(msg).append('\n')
        logBuf.setSpan(
            ForegroundColorSpan(color), start, logBuf.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        log.text = logBuf
    }

    private fun launch(m: Method): Boolean {
        return try {
            startActivity(m.build().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            appendLog("OK    : ${m.label}", cOk)
            true
        } catch (e: Exception) {
            appendLog("GAGAL : ${m.label} (${e.javaClass.simpleName})", cErr)
            false
        }
    }

    private fun tryAll() {
        for (m in methods) {
            if (launch(m)) return
        }
        appendLog("Semua metode gagal pada perangkat ini.", cErr)
    }
}
