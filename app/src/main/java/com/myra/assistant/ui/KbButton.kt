package com.myra.assistant.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator

/**
 * Glossy 3D pink pill button with a black drop shadow, press-in animation and a
 * moving shimmer. Shows a small status chip on the right.
 */
class KbButton(ctx: Context, private val title: String, private val step: String) : View(ctx) {

    private val d = resources.displayMetrics.density
    private val depth = 4f * d
    private val rad = 14f * d

    var statusText: String = ""
        set(v) { field = v; invalidate() }
    var statusOk: Boolean = false
        set(v) { field = v; invalidate() }

    private val shadowP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x000000 }
    private val sideP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF7A0A4A.toInt() }
    private val bodyP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glossP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rimP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 1.2f * d; color = 0xAAFFD6EC.toInt()
    }
    private val shimmerP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt(); textSize = 12.5f * d; typeface = Typeface.DEFAULT_BOLD
        letterSpacing = 0.12f; setShadowLayer(4f * d, 0f, 2f * d, 0xAA4A0030.toInt())
    }
    private val stepP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCCFFE6F4.toInt(); textSize = 7.5f * d; typeface = Typeface.DEFAULT_BOLD; letterSpacing = 0.2f
    }
    private val chipBg = Paint(Paint.ANTI_ALIAS_FLAG)
    private val chipTx = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 8f * d; typeface = Typeface.DEFAULT_BOLD; letterSpacing = 0.06f
    }

    private val rect = RectF()
    private val clip = Path()
    private var press = 0f      // 0..1
    private var shimmer = -1f   // -1..2

    private val shimmerAnim = ValueAnimator.ofFloat(-0.6f, 1.6f).apply {
        duration = 2600L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { shimmer = it.animatedValue as Float; invalidate() }
    }

    init { isClickable = true }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); shimmerAnim.start() }
    override fun onDetachedFromWindow() { shimmerAnim.cancel(); super.onDetachedFromWindow() }

    override fun onMeasure(wSpec: Int, hSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(wSpec), (54f * d).toInt())
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val bodyH = h - depth - 8f * d
        bodyP.shader = LinearGradient(0f, 0f, 0f, bodyH, 0xFFFF8CCB.toInt(), 0xFFE0268A.toInt(), Shader.TileMode.CLAMP)
        glossP.shader = LinearGradient(0f, 0f, 0f, bodyH * 0.55f, 0x88FFFFFF.toInt(), 0x00FFFFFF, Shader.TileMode.CLAMP)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { AppFeedback.tap(this); animatePress(1f); parent?.requestDisallowInterceptTouchEvent(true) }
            MotionEvent.ACTION_UP -> {
                animatePress(0f)
                if (e.x in 0f..width.toFloat() && e.y in 0f..height.toFloat()) { performClick() }
            }
            MotionEvent.ACTION_CANCEL -> animatePress(0f)
        }
        return true
    }

    override fun performClick(): Boolean { super.performClick(); return true }

    private fun animatePress(to: Float) {
        ValueAnimator.ofFloat(press, to).apply {
            duration = 110L; interpolator = DecelerateInterpolator()
            addUpdateListener { press = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val top = 4f * d
        val bodyH = h - depth - 8f * d
        val dy = depth * press

        // black soft shadow underneath (stacked translucent rounded rects)
        for (i in 0 until 4) {
            shadowP.alpha = (34 - i * 4).coerceAtLeast(6)
            val grow = i * 1.6f * d
            rect.set(6f * d - grow, top + depth + 6f * d - dy * 0.5f, w - 6f * d + grow, top + depth + bodyH + 8f * d + grow - dy * 0.5f)
            c.drawRoundRect(rect, rad + grow, rad + grow, shadowP)
        }
        // extrusion side
        rect.set(0f, top + depth, w, top + depth + bodyH)
        c.drawRoundRect(rect, rad, rad, sideP)

        // body (moves down when pressed)
        c.save()
        c.translate(0f, top + dy)
        rect.set(0f, 0f, w, bodyH)
        c.drawRoundRect(rect, rad, rad, bodyP)
        rect.set(3f * d, 2f * d, w - 3f * d, bodyH * 0.55f)
        c.drawRoundRect(rect, rad - 2f * d, rad - 2f * d, glossP)
        rect.set(0f, 0f, w, bodyH)
        c.drawRoundRect(rect, rad, rad, rimP)

        // shimmer sweep, clipped to body
        clip.reset(); clip.addRoundRect(rect, rad, rad, Path.Direction.CW)
        c.save(); c.clipPath(clip)
        val sx = w * shimmer
        shimmerP.shader = LinearGradient(sx - 60f * d, 0f, sx + 60f * d, bodyH * 0.6f,
            intArrayOf(0x00FFFFFF, 0x66FFFFFF, 0x00FFFFFF), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, bodyH, shimmerP)
        c.restore()

        // texts
        val cy = bodyH / 2f
        c.drawText(step, 16f * d, cy - 6f * d, stepP)
        c.drawText(title, 16f * d, cy + 10f * d, titleP)

        // status chip
        if (statusText.isNotEmpty()) {
            val tw = chipTx.measureText(statusText)
            val cw = tw + 22f * d; val ch = 20f * d
            val l = w - 12f * d - cw; val t = cy - ch / 2f
            chipBg.color = if (statusOk) 0xAA05301A.toInt() else 0xAA3A0020.toInt()
            rect.set(l, t, l + cw, t + ch)
            c.drawRoundRect(rect, ch / 2f, ch / 2f, chipBg)
            chipBg.color = if (statusOk) 0xFF7CFFB2.toInt() else 0xFFFFB0D8.toInt()
            c.drawCircle(l + 9f * d, cy, 2.6f * d, chipBg)
            chipTx.color = chipBg.color
            c.drawText(statusText, l + 16f * d, cy + 2.9f * d, chipTx)
        }
        c.restore()
    }
}
