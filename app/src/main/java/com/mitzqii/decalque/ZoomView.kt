package com.mitzqii.decalque

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.min

/** Visualizador com pinça pra zoom, arrastar e toque duplo (1x ↔ 3x). */
class ZoomView(ctx: Context) : View(ctx) {

    private var bmp: Bitmap? = null
    private val m = Matrix()
    private var scale = 1f // relativo ao "caber na tela"
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)

    var onTap: (() -> Unit)? = null

    fun setBitmap(b: Bitmap?) {
        bmp = b
        reset()
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        reset()
    }

    private fun reset() {
        val b = bmp ?: return
        if (width == 0 || height == 0) return
        val base = min(width / b.width.toFloat(), height / b.height.toFloat())
        m.reset()
        m.postScale(base, base)
        m.postTranslate((width - b.width * base) / 2f, (height - b.height * base) / 2f)
        scale = 1f
    }

    private val scaleDet = ScaleGestureDetector(ctx, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(d: ScaleGestureDetector): Boolean {
            val target = (scale * d.scaleFactor).coerceIn(1f, 10f)
            val f = target / scale
            scale = target
            m.postScale(f, f, d.focusX, d.focusY)
            clamp()
            invalidate()
            return true
        }
    })

    private val gest = GestureDetector(ctx, object : GestureDetector.SimpleOnGestureListener() {
        override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dx: Float, dy: Float): Boolean {
            m.postTranslate(-dx, -dy)
            clamp()
            invalidate()
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            if (scale > 1.01f) {
                reset()
            } else {
                scale = 3f
                m.postScale(3f, 3f, e.x, e.y)
                clamp()
            }
            invalidate()
            return true
        }

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            onTap?.invoke()
            return true
        }
    })

    override fun onTouchEvent(e: MotionEvent): Boolean {
        scaleDet.onTouchEvent(e)
        if (!scaleDet.isInProgress) gest.onTouchEvent(e)
        return true
    }

    /** Não deixa a imagem fugir da tela. */
    private fun clamp() {
        val b = bmp ?: return
        val r = RectF(0f, 0f, b.width.toFloat(), b.height.toFloat())
        m.mapRect(r)
        var dx = 0f
        var dy = 0f
        if (r.width() <= width) dx = (width - r.width()) / 2f - r.left
        else if (r.left > 0) dx = -r.left
        else if (r.right < width) dx = width - r.right

        if (r.height() <= height) dy = (height - r.height()) / 2f - r.top
        else if (r.top > 0) dy = -r.top
        else if (r.bottom < height) dy = height - r.bottom
        m.postTranslate(dx, dy)
    }

    override fun onDraw(c: Canvas) {
        bmp?.let { c.drawBitmap(it, m, paint) }
    }
}
