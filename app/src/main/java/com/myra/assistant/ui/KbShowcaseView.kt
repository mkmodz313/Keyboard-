package com.myra.assistant.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

/**
 * Stylish animated picture box: black 3D shadow + extrusion, spinning neon frame, slow zoom of the
 * picture, glass shimmer and twinkling corner stars. The picture comes from SecureArt (hidden in code).
 */
class KbShowcaseView(ctx: Context) : View(ctx) {

    private val d = resources.displayMetrics.density
    private val rad = 20f * d
    private val depth = 6f * d
    private val frameW = 3.2f * d
    private val pad = 10f * d
    private var art: Bitmap? = null
    private var f = 0f

    fun setArt(b: Bitmap?) { art = b; invalidate() }

    private val clock = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 8000L; repeatCount = ValueAnimator.INFINITE; interpolator = LinearInterpolator()
        addUpdateListener { f = it.animatedFraction; invalidate() }
    }

    private val shadowP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x000000 }
    private val sideP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6E0A42.toInt() }
    private val boxP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF14000E.toInt() }
    private val framP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = frameW }
    private val glowP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = frameW * 2.6f }
    private val imgP = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val shineP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val vigP = Paint()
    private val glowP2 = Paint(Paint.ANTI_ALIAS_FLAG)
    private val spotP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val starP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }

    private val body = RectF()
    private val inner = RectF()
    private val clip = Path()
    private val star = Path()
    private val m = Matrix()
    private var sweep: SweepGradient? = null

    override fun onAttachedToWindow() { super.onAttachedToWindow(); clock.start() }
    override fun onDetachedFromWindow() { clock.cancel(); super.onDetachedFromWindow() }

    override fun onSizeChanged(w0: Int, h0: Int, ow: Int, oh: Int) {
        val w = w0 - 2 * pad
        val bh = h0 - 2 * pad - depth - 6f * d
        glowP2.shader = RadialGradient(
            w0 / 2f, h0 / 2f, w0 * 0.72f,
            intArrayOf(0xFFFF4FA8.toInt(), 0x00FF4FA8), null, Shader.TileMode.CLAMP
        )
        sweep = SweepGradient(
            w / 2f, bh / 2f,
            intArrayOf(0xFFFF4FA8.toInt(), 0xFFFFFFFF.toInt(), 0xFF2A0018.toInt(), 0xFFFF4FA8.toInt(),
                0xFFFFB4DC.toInt(), 0xFF2A0018.toInt(), 0xFFFF4FA8.toInt()),
            null
        )
        vigP.shader = LinearGradient(0f, bh * 0.55f, 0f, bh, 0x00000000, 0xAA000000.toInt(), Shader.TileMode.CLAMP)
    }

    private fun drawStar(c: Canvas, x: Float, y: Float, r: Float, a: Float) {
        star.reset()
        star.moveTo(x, y - r); star.quadTo(x, y, x + r, y); star.quadTo(x, y, x, y + r)
        star.quadTo(x, y, x - r, y); star.quadTo(x, y, x, y - r); star.close()
        starP.alpha = (255 * a).toInt().coerceIn(0, 255)
        c.drawPath(star, starP)
    }

    override fun onDraw(c: Canvas) {
        val w0 = width.toFloat(); val h0 = height.toFloat()
        // pulsing pink studio glow behind the box
        glowP2.alpha = (70 + 40 * sin(2.0 * PI * f * 2f)).toInt().coerceIn(0, 255)
        c.drawRect(0f, 0f, w0, h0, glowP2)
        c.save()
        c.translate(pad, pad)
        val w = w0 - 2 * pad
        val top = 0f
        val bh = h0 - 2 * pad - depth - 6f * d
        body.set(0f, 0f, w, bh)

        // black soft shadow + 3D extrusion
        for (i in 0 until 5) {
            shadowP.alpha = (36 - i * 6).coerceAtLeast(6)
            val g = i * 2.2f * d
            inner.set(6f * d - g, top + depth + 6f * d, w - 6f * d + g, top + depth + bh + 8f * d + g)
            c.drawRoundRect(inner, rad + g, rad + g, shadowP)
        }
        inner.set(0f, top + depth, w, top + depth + bh)
        c.drawRoundRect(inner, rad, rad, sideP)

        c.save()
        c.translate(0f, top)
        c.drawRoundRect(body, rad, rad, boxP)

        // picture (center-crop) with slow zoom
        val bmp = art
        inner.set(frameW, frameW, w - frameW, bh - frameW)
        clip.reset(); clip.addRoundRect(inner, rad - frameW, rad - frameW, Path.Direction.CW)
        c.save(); c.clipPath(clip)
        if (bmp != null) {
            val s = max(inner.width() / bmp.width, inner.height() / bmp.height)
            val z = 1.06f + 0.05f * sin(2.0 * PI * f).toFloat()
            m.reset()
            m.postScale(s * z, s * z)
            val extraH = bmp.height * s * z - inner.height()
            m.postTranslate(
                inner.left + (inner.width() - bmp.width * s * z) / 2f + 5f * d * sin(2.0 * PI * f).toFloat(),
                inner.top - extraH * (0.06f + 0.05f * (0.5f + 0.5f * sin(2.0 * PI * f).toFloat()))
            )
            c.drawBitmap(bmp, m, imgP)
        }
        // bottom shade + diagonal glass shimmer
        c.drawRect(inner, vigP)
        val sx = (w + 160f * d) * ((f * 2f) % 1f) - 80f * d
        shineP.shader = LinearGradient(sx - 50f * d, 0f, sx + 50f * d, bh * 0.7f,
            intArrayOf(0x00FFFFFF, 0x55FFFFFF, 0x00FFFFFF), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        c.drawRect(inner, shineP)
        // soft studio spotlight moving across the picture
        val sp = w * (0.2f + 0.6f * (0.5f + 0.5f * sin(2.0 * PI * f).toFloat()))
        spotP.shader = RadialGradient(sp, bh * 0.15f, w * 0.7f,
            intArrayOf(0x44FFE6F4, 0x00FFE6F4), null, Shader.TileMode.CLAMP)
        c.drawRect(inner, spotP)
        c.restore()

        // spinning neon frame with glow
        val sg = sweep
        if (sg != null) {
            m.reset(); m.setRotate(f * 360f, w / 2f, bh / 2f); sg.setLocalMatrix(m)
            framP.shader = sg; glowP.shader = sg
            glowP.alpha = 70
            inner.set(frameW / 2f, frameW / 2f, w - frameW / 2f, bh - frameW / 2f)
            c.drawRoundRect(inner, rad, rad, glowP)
            c.drawRoundRect(inner, rad, rad, framP)
        }

        // twinkling stars on the corners
        val t1 = 0.5f + 0.5f * sin(2.0 * PI * (f * 3f)).toFloat()
        val t2 = 0.5f + 0.5f * sin(2.0 * PI * (f * 3f) + 2.1).toFloat()
        drawStar(c, 14f * d, 14f * d, (6f + 6f * t1) * d, 0.35f + 0.65f * t1)
        drawStar(c, w - 14f * d, bh - 14f * d, (6f + 6f * t2) * d, 0.35f + 0.65f * t2)
        drawStar(c, w - 22f * d, 12f * d, 4f * d, 0.3f + 0.7f * t2)
        c.restore()
        c.restore()
    }
}
