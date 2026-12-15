package com.mitzqii.decalque

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action != Notifier.ACTION_COPY) return
        val svc = CaptureService.instance
        if (svc == null) {
            Toast.makeText(ctx, "Liga o serviço do Decalque na Acessibilidade.", Toast.LENGTH_LONG).show()
            return
        }
        svc.capture(fromShade = true)
    }
}
