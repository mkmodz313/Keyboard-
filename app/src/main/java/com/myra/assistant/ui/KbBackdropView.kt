package com.myra.assistant.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import android.view.animation.LinearInterpolator
import com.myra.assistant.R
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

/**
 * Animated 3D pink backdrop: pre-rendered 3D scene image (slow zoom + drift),
 * glossy floating 3D orbs with black contact shadows, rising pink sparkles
 * and a pulsing pink glow. All motion loops seamlessly (60 s master clock).
 */
class KbBackdropView(ctx: Context, bgRes: Int = R.drawable.kb_home_bg) : View(ctx) {

    private class Orb(val nx: Float, val ny: Float, val nr: Float, val k: Int, val ph: Float)

    private val orbs = listOf(
        Orb(0.12f, 0.17f, 0.040f, 7, 0.0f),
        Orb(0.88f, 0.12f, 0.055f, 6, 1.7f),
        Orb(0.80f, 0.34f, 0.030f, 9, 3.1f),
        Orb(0.07f, 0.40f, 0.060f, 5, 2.2f),
        Orb(0.93f, 0.50f, 0.045f, 8, 4.4f),
        Orb(0.30f, 0.07f, 0.026f, 10, 5.0f)
    )

    private val bg: Bitmap? = try { BitmapFactory.decodeResource(resources, bgRes) } catch (e: Throwable) { null }
    private val bgMatrix = Matrix()
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    private val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val specPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val scrimTop = Paint()
    private val scrimBottom = Paint()

    private var t = 0f
    private val clock = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 60_000L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { t = it.animatedFraction * 60f; invalidate() }
    }

    init {
        // unit-radius shaders; the canvas is scaled to the real size when drawing
        orbPaint.shader = RadialGradient(
            -0.32f, -0.38f, 1.45f,
            intArrayOf(0xFFFFE6F4.toInt(), 0xFFFF5CB4.toInt(), 0xFFB0126A.toInt(), 0xFF150010.toInt()),
            floatArrayOf(0f, 0.22f, 0.68f, 1f), Shader.TileMode.CLAMP
        )
        shadowPaint.shader = RadialGradient(
            0f, 0f, 1f,
            intArrayOf(0xDD000000.toInt(), 0x00000000), null, Shader.TileMode.CLAMP
        )
        glowPaint.shader = RadialGradient(
            0f, 0f, 1f,
            intArrayOf(0xFFFF4FA8.toInt(), 0x00FF4FA8), null, Shader.TileMode.CLAMP
        )
        sparkPaint.shader = RadialGradient(
            0f, 0f, 1f,
            intArrayOf(0xFFFFFFFF.toInt(), 0xCCFF7CC0.toInt(), 0x00FF4FA8), floatArrayOf(0f, 0.35f, 1f), Shader.TileMode.CLAMP
        )
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        bg?.let {
            val s = max(w.toFloat() / it.width, h.toFloat() / it.height)
            bgMatrix.reset()
            bgMatrix.postScale(s, s)
            bgMatrix.postTranslate((w - it.width * s) / 2f, (h - it.height * s) / 2f)
        }
        scrimTop.shader = LinearGradient(0f, 0f, 0f, h * 0.30f, 0xAA000000.toInt(), 0x00000000, Shader.TileMode.CLAMP)
        scrimBottom.shader = LinearGradient(0f, h * 0.50f, 0f, h.toFloat(), 0x00000000, 0xDD000000.toInt(), Shader.TileMode.CLAMP)
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); clock.start() }
    override fun onDetachedFromWindow() { clock.cancel(); super.onDetachedFromWindow() }

    private fun wave(k: Int, ph: Float = 0f): Float = sin((2.0 * PI * k * t / 60.0) + ph).toFloat()
    private fun frac(v: Float): Float = v - kotlin.math.floor(v)

    override fun onDraw(c: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0f) return

        // 1) 3D scene image with slow zoom + drift
        if (bg != null) {
            val z = 1.07f + 0.035f * wave(3)
            c.save()
            c.scale(z, z, w / 2f + 14f * wave(2), h / 2f + 10f * wave(4, 1f))
            c.drawBitmap(bg, bgMatrix, bgPaint)
            c.restore()
        } else {
            c.drawColor(0xFF050005.toInt())
        }

        // 2) pulsing pink glow behind the scene
        val pulse = 0.55f + 0.25f * wave(6)
        c.save()
        c.translate(w * 0.5f, h * 0.36f)
        c.scale(w * 0.85f, w * 0.85f)
        glowPaint.alpha = (pulse * 90f).toInt()
        c.drawCircle(0f, 0f, 1f, glowPaint)
        c.restore()

        // 3) floating glossy orbs with black contact shadows
        for (o in orbs) {
            val r = o.nr * w * 0.6f
            val bob = wave(o.k, o.ph)
            val cx = o.nx * w + r * 0.25f * wave(o.k - 3, o.ph + 1f)
            val cy = o.ny * h + r * 0.55f * bob
            // shadow on the (virtual) floor, shrinks when the orb rises
            val lift = (bob + 1f) / 2f
            val sw = r * (1.25f - 0.35f * lift)
            c.save()
            c.translate(cx, o.ny * h + r * 3.4f)
            c.scale(sw, sw * 0.22f)
            shadowPaint.alpha = (255 * (0.85f - 0.4f * lift)).toInt()
            c.drawCircle(0f, 0f, 1f, shadowPaint)
            c.restore()
            // orb body
            c.save()
            c.translate(cx, cy)
            c.scale(r, r)
            c.drawCircle(0f, 0f, 1f, orbPaint)
            specPaint.alpha = 210
            c.drawCircle(-0.38f, -0.44f, 0.13f, specPaint)
            c.restore()
        }

        // 4) rising sparkles
        for (i in 0 until 36) {
            val a = frac(sin(i * 12.9898f) * 43758.547f)
            val b = frac(sin(i * 78.233f) * 12345.678f)
            val k = 3 + (i % 6)
            val p = frac(b + k * t / 60f)
            val x = a * w + 12f * wave(k + 2, i.toFloat())
            val y = h * (1.05f - 1.1f * p)
            val tw = 0.5f + 0.5f * wave(8 + i % 5, i * 0.7f)
            val rad = (2.5f + (i % 4) * 1.6f) * resources.displayMetrics.density
            c.save()
            c.translate(x, y)
            c.scale(rad, rad)
            sparkPaint.alpha = (255 * (0.25f + 0.75f * tw) * (1f - kotlin.math.abs(p - 0.5f) * 1.2f).coerceIn(0f, 1f)).toInt()
            c.drawCircle(0f, 0f, 1f, sparkPaint)
            c.restore()
        }

        // 5) legibility scrims
        c.drawRect(0f, 0f, w, h * 0.30f, scrimTop)
        c.drawRect(0f, h * 0.50f, w, h, scrimBottom)
    }
}
