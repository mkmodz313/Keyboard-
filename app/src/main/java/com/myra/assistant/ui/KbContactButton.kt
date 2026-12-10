package com.myra.assistant.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.sin

/** 3D contact bar: glossy green chat-bubble icon + the WhatsApp number. Tap opens the chat. */
class KbContactButton(ctx: Context, private val label: String, private val number: String) : View(ctx) {

    private val d = resources.displayMetrics.density
    private val depth = 4f * d
    private val rad = 16f * d
    private var press = 0f
    private var f = 0f

    private val clock = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 2400L; repeatCount = ValueAnimator.INFINITE; interpolator = LinearInterpolator()
        addUpdateListener { f = it.animatedFraction; invalidate() }
    }

    private val shadowP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x000000 }
    private val sideP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF050005.toInt() }
    private val bodyP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rimP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 1.4f * d; color = 0xCCFF7CC0.toInt()
    }
    private val glossP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val orbP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
    private val greenDot = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f * d; color = 0xFF25D366.toInt() }
    private val labelP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF7CFFB2.toInt(); textSize = 8f * d; typeface = Typeface.DEFAULT_BOLD; letterSpacing = 0.18f
    }
    private val numP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt(); textSize = 16f * d; typeface = Typeface.DEFAULT_BOLD; letterSpacing = 0.06f
        setShadowLayer(6f * d, 0f, 0f, 0xAAFF4FA8.toInt())
    }
    private val arrowP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 2.4f * d; color = 0xFFFF9CD0.toInt(); strokeCap = Paint.Cap.ROUND
    }
    private val rect = RectF()
    private val path = Path()

    init { isClickable = true }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); clock.start() }
    override fun onDetachedFromWindow() { clock.cancel(); super.onDetachedFromWindow() }

    override fun onMeasure(w: Int, h: Int) {
        setMeasuredDimension(MeasureSpec.getSize(w), (60f * d).toInt())
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val bh = h - depth - 8f * d
        bodyP.shader = LinearGradient(0f, 0f, 0f, bh, 0xFF3A0A28.toInt(), 0xFF120010.toInt(), Shader.TileMode.CLAMP)
        glossP.shader = LinearGradient(0f, 0f, 0f, bh * 0.5f, 0x44FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { AppFeedback.tap(this); anim(1f); parent?.requestDisallowInterceptTouchEvent(true) }
            MotionEvent.ACTION_UP -> {
                anim(0f)
                if (e.x in 0f..width.toFloat() && e.y in 0f..height.toFloat()) performClick()
            }
            MotionEvent.ACTION_CANCEL -> anim(0f)
        }
        return true
    }

    override fun performClick(): Boolean { super.performClick(); return true }

    private fun anim(to: Float) {
        ValueAnimator.ofFloat(press, to).apply {
            duration = 110L; interpolator = DecelerateInterpolator()
            addUpdateListener { press = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val top = 3f * d
        val bh = h - depth - 8f * d
        val dy = depth * press

        for (i in 0 until 4) {
            shadowP.alpha = (34 - i * 6).coerceAtLeast(6)
            val g = i * 1.6f * d
            rect.set(6f * d - g, top + depth + 5f * d - dy * 0.5f, w - 6f * d + g, top + depth + bh + 6f * d + g - dy * 0.5f)
            c.drawRoundRect(rect, rad + g, rad + g, shadowP)
        }
        rect.set(0f, top + depth, w, top + depth + bh)
        c.drawRoundRect(rect, rad, rad, sideP)

        c.save()
        c.translate(0f, top + dy)
        rect.set(0f, 0f, w, bh)
        c.drawRoundRect(rect, rad, rad, bodyP)
        rect.set(3f * d, 2f * d, w - 3f * d, bh * 0.5f)
        c.drawRoundRect(rect, rad - 2f * d, rad - 2f * d, glossP)
        rect.set(0f, 0f, w, bh)
        c.drawRoundRect(rect, rad, rad, rimP)

        // ---- 3D green chat icon ----
        val R = 18f * d
        val cx = 14f * d + R
        val cy = bh / 2f
        // pulsing ring
        ringP.alpha = (160 * (1f - f)).toInt()
        c.drawCircle(cx, cy, R * (1.05f + 0.35f * f), ringP)
        // black shadow under the icon
        shadowP.alpha = 110
        rect.set(cx - R * 0.9f, cy + R * 0.95f, cx + R * 0.9f, cy + R * 1.3f)
        c.drawOval(rect, shadowP)
        // glossy orb
        orbP.shader = RadialGradient(cx - R * 0.35f, cy - R * 0.4f, R * 1.5f,
            intArrayOf(0xFFB6FFCB.toInt(), 0xFF25D366.toInt(), 0xFF0B6B30.toInt()), floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, R, orbP)
        glossP.alpha = 255
        rect.set(cx - R * 0.7f, cy - R * 0.95f, cx + R * 0.7f, cy - R * 0.1f)
        orbP.shader = null; orbP.color = 0x44FFFFFF
        c.drawOval(rect, orbP)
        // speech bubble
        path.reset()
        path.addCircle(cx, cy - R * 0.05f, R * 0.55f, Path.Direction.CW)
        path.moveTo(cx - R * 0.46f, cy + R * 0.28f)
        path.lineTo(cx - R * 0.68f, cy + R * 0.66f)
        path.lineTo(cx - R * 0.08f, cy + R * 0.48f)
        path.close()
        c.drawPath(path, white)
        // three typing dots (wave)
        for (i in 0 until 3) {
            val a = 0.35f + 0.65f * (0.5f + 0.5f * sin(2.0 * PI * (f - i * 0.18)).toFloat())
            greenDot.color = 0xFF16A34A.toInt(); greenDot.alpha = (255 * a).toInt()
            c.drawCircle(cx + (i - 1) * R * 0.26f, cy - R * 0.05f, R * 0.085f, greenDot)
        }

        // ---- texts ----
        val tx = cx + R + 14f * d
        c.drawText(label, tx, cy - 6f * d, labelP)
        c.drawText(number, tx, cy + 14f * d, numP)

        // arrow
        val ax = w - 22f * d
        path.reset()
        path.moveTo(ax - 4f * d, cy - 7f * d); path.lineTo(ax + 3f * d, cy); path.lineTo(ax - 4f * d, cy + 7f * d)
        c.drawPath(path, arrowP)
        c.restore()
    }
}
