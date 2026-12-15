package com.mitzqii.decalque

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon

object Notifier {
    private const val CHANNEL = "decalque"
    private const val ID = 1
    const val ACTION_COPY = "com.mitzqii.decalque.COPY"

    private fun nm(ctx: Context) = ctx.getSystemService(NotificationManager::class.java)

    fun createChannel(ctx: Context) {
        val ch = NotificationChannel(CHANNEL, "Decalque", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Botão fixo de copiar a tela"
            setShowBadge(false)
        }
        nm(ctx).createNotificationChannel(ch)
    }

    fun show(ctx: Context) {
        createChannel(ctx)
        val copy = PendingIntent.getBroadcast(
            ctx, 1,
            Intent(ctx, ActionReceiver::class.java).setAction(ACTION_COPY),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val view = PendingIntent.getActivity(
            ctx, 2,
            Intent(ctx, ViewerActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val icon = Icon.createWithResource(ctx, R.drawable.ic_notif)

        val n = Notification.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("Decalque")
            .setContentText("Última impressão: ${Store.label(ctx)}")
            .setContentIntent(view)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(Notification.CATEGORY_SERVICE)
            .addAction(Notification.Action.Builder(icon, "COPIAR TELA", copy).build())
            .addAction(Notification.Action.Builder(icon, "VER", view).build())
            .build()

        try {
            nm(ctx).notify(ID, n)
        } catch (_: SecurityException) {
            // sem permissão de notificação; a MainActivity cuida de pedir
        }
    }

    fun cancel(ctx: Context) = nm(ctx).cancel(ID)
}
