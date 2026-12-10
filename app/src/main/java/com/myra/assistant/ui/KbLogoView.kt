package com.myra.assistant.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/** Splash emblem: glowing spinning rings around a glossy keyboard glyph whose keys light up in a typing wave. */
class KbLogoView(ctx: Context) : View(ctx) {

    private val d = resources.displayMetrics.density
    private var f = 0f
    private val clock = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 3600L; repeatCount = ValueAnimator.INFINITE; interpolator = LinearInterpolator()
        addUpdateListener { f = it.animatedFraction; invalidate() }
    }

    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
    private val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x66000000 }
    private val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFF2FA.toInt() }
    private val key = Paint(Paint.ANTI_ALIAS_FLAG)
    private val oval = RectF()
    private val r = RectF()

    init {
        glow.shader = RadialGradient(0f, 0f, 1f, intArrayOf(0xCCFF4FA8.toInt(), 0x00FF4FA8), null, Shader.TileMode.CLAMP)
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); clock.start() }
    override fun onDetachedFromWindow() { clock.cancel(); super.onDetachedFromWindow() }

    override fun onDraw(c: Canvas) {
        val cx = width / 2f; val cy = height / 2f
        val s = minOf(width, height) / 2f

        // pulsing glow
        val pulse = 0.75f + 0.25f * sin(2.0 * PI * f).toFloat()
        c.save(); c.translate(cx, cy); c.scale(s * 1.05f, s * 1.05f)
        glow.alpha = (200 * pulse).toInt(); c.drawCircle(0f, 0f, 1f, glow); c.restore()

        // outer ring (clockwise) + inner ring (counter clockwise)
        ring.strokeWidth = 3.5f * d; ring.color = 0xFFFF5CB4.toInt()
        oval.set(cx - s * 0.86f, cy - s * 0.86f, cx + s * 0.86f, cy + s * 0.86f)
        c.save(); c.rotate(f * 360f, cx, cy)
        c.drawArc(oval, 0f, 110f, false, ring); c.drawArc(oval, 150f, 70f, false, ring); c.drawArc(oval, 250f, 40f, false, ring)
        c.restore()
        ring.strokeWidth = 2f * d; ring.color = 0xFFFFC4E4.toInt()
        oval.set(cx - s * 0.70f, cy - s * 0.70f, cx + s * 0.70f, cy + s * 0.70f)
        c.save(); c.rotate(-f * 720f, cx, cy)
        c.drawArc(oval, 20f, 90f, false, ring); c.drawArc(oval, 200f, 90f, false, ring)
        c.restore()
        // orbiting dot
        val ang = f * 2.0 * PI
        c.drawCircle(cx + cos(ang).toFloat() * s * 0.86f, cy + sin(ang).toFloat() * s * 0.86f, 4.5f * d, dot)

        // keyboard glyph (3D: black shadow, white body, glowing keys)
        val kw = s * 0.82f; val kh = s * 0.52f
        r.set(cx - kw / 2f, cy - kh / 2f + 6f * d, cx + kw / 2f, cy + kh / 2f + 6f * d)
        c.drawRoundRect(r, 10f * d, 10f * d, shadow)
        r.set(cx - kw / 2f, cy - kh / 2f, cx + kw / 2f, cy + kh / 2f)
        c.drawRoundRect(r, 10f * d, 10f * d, body)
        val pad = kw * 0.07f
        val cols = 6; val gap = 3f * d
        val kwid = (kw - pad * 2 - gap * (cols - 1)) / cols
        val kht = kh * 0.17f
        var idx = 0
        for (row in 0..1) {
            for (col in 0 until cols) {
                val l = r.left + pad + col * (kwid + gap)
                val t = r.top + pad + row * (kht + gap + 2f * d)
                val a = 0.35f + 0.65f * max(0f, sin(2.0 * PI * (f - idx * 0.06)).toFloat())
                key.color = 0xFFE0268A.toInt(); key.alpha = (255 * a).toInt()
                oval.set(l, t, l + kwid, t + kht)
                c.drawRoundRect(oval, 3f * d, 3f * d, key); idx++
            }
        }
        key.color = 0xFFE0268A.toInt(); key.alpha = 255
        val sl = r.left + pad + kwid; val st = r.top + pad + 2 * (kht + gap + 2f * d)
        oval.set(sl, st, r.right - pad - kwid, st + kht)
        c.drawRoundRect(oval, 3f * d, 3f * d, key)
    }
}
