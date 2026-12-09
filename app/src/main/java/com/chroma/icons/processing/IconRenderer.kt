package com.chroma.icons.processing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.Drawable

object IconRenderer {
    fun render(source: Drawable, background: Int, logoTint: Int?, size: Int = 192): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val inset = size * 0.04f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = background }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - inset, bgPaint)
        val logo = source.constantState?.newDrawable()?.mutate() ?: source.mutate()
        val pad = size * 0.22f
        logo.bounds = Rect(pad.toInt(), pad.toInt(), (size - pad).toInt(), (size - pad).toInt())
        if (logoTint != null) logo.colorFilter = PorterDuffColorFilter(logoTint, PorterDuff.Mode.SRC_IN)
        logo.draw(canvas)
        return out
    }
}
