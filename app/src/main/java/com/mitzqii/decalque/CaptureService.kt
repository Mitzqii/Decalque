package com.mitzqii.decalque

import android.accessibilityservice.AccessibilityButtonController
import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

/**
 * O "dedo" que decalca a tela.
 *
 * Usa AccessibilityService.takeScreenshot(): lê o framebuffer direto, sem
 * MediaProjection (sem ícone de transmissão, sem pop-up "começar a gravar?"),
 * sem a animação/som de print do sistema e sem salvar nada na galeria.
 * Os pixels vão pra um arquivo privado do app que só o Decalque enxerga.
 */
class CaptureService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: CaptureService? = null
            private set
    }

    private val main = Handler(Looper.getMainLooper())
    private var busy = false
    private var buttonCallback: AccessibilityButtonController.AccessibilityButtonCallback? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Notifier.createChannel(this)
        Notifier.show(this)

        // Bônus: botão de acessibilidade (o bonequinho na barra / gesto).
        // Captura direto, sem precisar abrir a cortina de notificações.
        val cb = object : AccessibilityButtonController.AccessibilityButtonCallback() {
            override fun onClicked(controller: AccessibilityButtonController) {
                capture(fromShade = false)
            }
        }
        accessibilityButtonController.registerAccessibilityButtonCallback(cb)
        buttonCallback = cb
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        cleanup()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        cleanup()
        super.onDestroy()
    }

    private fun cleanup() {
        buttonCallback?.let { accessibilityButtonController.unregisterAccessibilityButtonCallback(it) }
        buttonCallback = null
        instance = null
        Notifier.cancel(this)
    }

    /**
     * @param fromShade true quando veio do botão da notificação: aí a cortina
     * está aberta por cima de tudo e precisa ser recolhida antes, senão você
     * decalca... a própria cortina. Genial, mas inútil.
     */
    fun capture(fromShade: Boolean) {
        if (busy) return
        busy = true
        val delay = if (fromShade) {
            closeShade()
            650L // tempo da animação da cortina subir
        } else {
            150L
        }
        main.postDelayed({ grab() }, delay)
    }

    private fun closeShade() {
        if (Build.VERSION.SDK_INT >= 31) {
            performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
        } else {
            @Suppress("DEPRECATION")
            sendBroadcast(Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS))
        }
    }

    private fun grab() {
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(result: ScreenshotResult) {
                val buffer = result.hardwareBuffer
                val hw = Bitmap.wrapHardwareBuffer(buffer, result.colorSpace)
                // bitmap de hardware não comprime; copia pra RAM normal
                val bmp = hw?.copy(Bitmap.Config.ARGB_8888, false)
                hw?.recycle()
                buffer.close()

                if (bmp == null) {
                    fail("Não deu pra ler os pixels.")
                    return
                }
                Thread {
                    val ok = Store.save(this@CaptureService, bmp)
                    main.post {
                        busy = false
                        if (ok) {
                            Notifier.show(this@CaptureService)
                            Toast.makeText(this@CaptureService, "Decalcado.", Toast.LENGTH_SHORT).show()
                        } else {
                            fail("Falhou ao guardar a impressão.")
                        }
                    }
                }.start()
            }

            override fun onFailure(errorCode: Int) {
                val msg = when (errorCode) {
                    ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT -> "Calma. Uma cópia por vez."
                    ERROR_TAKE_SCREENSHOT_SECURE_WINDOW -> "Esse app bloqueia cópia de tela."
                    else -> "Falhou (código $errorCode)."
                }
                fail(msg)
            }
        })
    }

    private fun fail(msg: String) {
        busy = false
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
