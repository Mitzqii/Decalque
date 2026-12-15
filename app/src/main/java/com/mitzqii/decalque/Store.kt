package com.mitzqii.decalque

import android.content.Context
import android.graphics.Bitmap
import android.text.format.DateFormat
import java.io.File
import java.io.FileOutputStream

/** Uma gaveta, uma impressão. A nova sempre empurra a velha pro lixo. */
object Store {
    private const val PREFS = "decalque"
    private const val KEY_TS = "ts"

    fun file(ctx: Context) = File(ctx.filesDir, "ultima.png")

    fun has(ctx: Context) = file(ctx).exists()

    fun timestamp(ctx: Context): Long =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_TS, 0L)

    fun label(ctx: Context): String {
        val ts = timestamp(ctx)
        return if (ts == 0L || !has(ctx)) "nenhuma"
        else DateFormat.format("dd/MM 'às' HH:mm:ss", ts).toString()
    }

    /** Grava num temporário e troca de uma vez, pra nunca ficar meia imagem. */
    fun save(ctx: Context, bmp: Bitmap): Boolean {
        val tmp = File(ctx.filesDir, "ultima.tmp")
        return try {
            FileOutputStream(tmp).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            val ok = tmp.renameTo(file(ctx))
            if (ok) {
                ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putLong(KEY_TS, System.currentTimeMillis())
                    .apply()
            }
            ok
        } catch (e: Exception) {
            tmp.delete()
            false
        } finally {
            bmp.recycle()
        }
    }
}
