package com.mitzqii.decalque

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView
    private val accent = 0xFF00F0FF.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(40), dp(20), dp(20))
        }

        root.addView(TextView(this).apply {
            text = "DECALQUE"
            textSize = 30f
            typeface = Typeface.MONOSPACE
            setTextColor(accent)
        })
        root.addView(TextView(this).apply {
            text = "Ctrl+C da tela inteira. Uma impressão por vez, guardada só aqui dentro, até você decalcar a próxima."
            setTextColor(0xFFAAAAAA.toInt())
            setPadding(0, dp(6), 0, dp(20))
        })

        status = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(20))
        }
        root.addView(status)

        root.addView(button("1 · Permitir notificação") {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            }
        })
        root.addView(button("2 · Ligar o serviço na Acessibilidade") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(button("Ver última impressão") {
            startActivity(Intent(this, ViewerActivity::class.java))
        })

        root.addView(TextView(this).apply {
            setTextColor(0xFF888888.toInt())
            textSize = 13f
            setPadding(0, dp(24), 0, 0)
            text = """
                • Se a Acessibilidade mostrar "configuração restrita": Configurações › Apps › Decalque › ⋮ › Permitir configurações restritas. Depois tenta de novo.
                • Copiar: COPIAR TELA na notificação, ou o botão de acessibilidade (o bonequinho) se você ativar o atalho.
                • Apps de banco, senha e afins saem pretos ou falham. Não é bug, é o app se protegendo.
            """.trimIndent()
        })

        setContentView(ScrollView(this).apply {
            setBackgroundColor(0xFF0B0B0F.toInt())
            addView(root)
        })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        refresh()
    }

    private fun refresh() {
        val svc = CaptureService.instance != null
        val notif = Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (svc && notif) Notifier.show(this)

        status.text = buildString {
            appendLine("notificação  ${if (notif) "[ OK ]" else "[ -- ]"}")
            appendLine("serviço      ${if (svc) "[ ON ]" else "[ OFF ]"}")
            append("última       ${Store.label(this@MainActivity)}")
        }
    }

    private fun button(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { onClick() }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
