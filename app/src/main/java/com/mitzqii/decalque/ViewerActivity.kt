package com.mitzqii.decalque

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider

/** A tela "congelada": mostra a última impressão até você decalcar outra. */
class ViewerActivity : Activity() {

    private lateinit var zoom: ZoomView
    private lateinit var bar: LinearLayout
    private lateinit var info: TextView
    private lateinit var empty: TextView
    private var loadedTs = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }

        zoom = ZoomView(this).apply { onTap = { toggleBar() } }
        root.addView(zoom, FrameLayout.LayoutParams(-1, -1))

        empty = TextView(this).apply {
            text = "Nada decalcado ainda.\nAperta COPIAR TELA na notificação."
            setTextColor(0xFF888888.toInt())
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
        }
        root.addView(empty, FrameLayout.LayoutParams(-1, -1))

        bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(0xCC0B0B0F.toInt())
            setPadding(dp(12), dp(28), dp(4), dp(4))
        }
        info = TextView(this).apply {
            setTextColor(0xFF00F0FF.toInt())
            typeface = Typeface.MONOSPACE
            textSize = 12f
        }
        bar.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
        bar.addView(barButton("Ctrl+C") { copyToClipboard() })
        bar.addView(barButton("Enviar") { share() })
        bar.addView(barButton("✕") { finish() })
        root.addView(bar, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))

        setContentView(root)

        window.insetsController?.let {
            it.hide(WindowInsets.Type.systemBars())
            it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        val ts = Store.timestamp(this)
        if (ts == loadedTs) return
        loadedTs = ts
        val f = Store.file(this)
        val bmp = if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
        zoom.setBitmap(bmp)
        empty.visibility = if (bmp == null) View.VISIBLE else View.GONE
        info.text = if (bmp == null) "—" else "${Store.label(this)}  ·  ${bmp.width}×${bmp.height}"
    }

    private fun toggleBar() {
        bar.visibility = if (bar.visibility == View.VISIBLE) View.GONE else View.VISIBLE
    }

    private fun uri() = FileProvider.getUriForFile(this, "com.mitzqii.decalque.files", Store.file(this))

    private fun copyToClipboard() {
        if (!Store.has(this)) return
        val cm = getSystemService(ClipboardManager::class.java)
        cm.setPrimaryClip(ClipData.newUri(contentResolver, "Decalque", uri()))
        Toast.makeText(this, "Na área de transferência.", Toast.LENGTH_SHORT).show()
    }

    private fun share() {
        if (!Store.has(this)) return
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri())
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(send, "Enviar impressão"))
    }

    private fun barButton(label: String, onClick: () -> Unit) =
        Button(this, null, android.R.attr.borderlessButtonStyle).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            typeface = Typeface.MONOSPACE
            minWidth = 0
            minimumWidth = 0
            setPadding(dp(10), 0, dp(10), 0)
            setOnClickListener { onClick() }
        }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
