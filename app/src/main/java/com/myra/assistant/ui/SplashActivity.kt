package com.myra.assistant.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.myra.assistant.R

/** Stylish animated splash: 3D pink artwork zooms in, emblem pops, M-Y-R-A letters cascade, neon loader, then Home. */
class SplashActivity : AppCompatActivity() {

    private var opened = false
    private var loader: ObjectAnimator? = null

    private fun dp(v: Float) = (v * resources.displayMetrics.density)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val root = FrameLayout(this).apply { setBackgroundColor(0xFF050005.toInt()) }

        // 1) artwork background: fade in + slow zoom-out
        val art = ImageView(this).apply {
            setImageResource(R.drawable.kb_splash_bg)
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0f; scaleX = 1.22f; scaleY = 1.22f
        }
        root.addView(art, FrameLayout.LayoutParams(-1, -1))
        art.animate().alpha(1f).scaleX(1.02f).scaleY(1.02f).setDuration(2800).setInterpolator(DecelerateInterpolator()).start()

        // 2) animated sparkle layer on top of artwork
        val fx = KbBackdropView(this, R.drawable.kb_splash_bg)
        fx.alpha = 0f
        root.addView(fx, FrameLayout.LayoutParams(-1, -1))
        fx.animate().alpha(0.9f).setDuration(1400).setStartDelay(500).start()

        // 3) centre column: emblem, MYRA letters, KEYBOARD, tagline
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        val logoSize = dp(150f).toInt()
        val logo = KbLogoView(this).apply { alpha = 0f; scaleX = 0.2f; scaleY = 0.2f; rotation = -120f }
        col.addView(logo, LinearLayout.LayoutParams(logoSize, logoSize))
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f).setDuration(1100).setStartDelay(350)
            .setInterpolator(OvershootInterpolator(1.3f)).start()

        val letters = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        "MYRA".forEachIndexed { i, ch ->
            val tv = TextView(this).apply {
                text = ch.toString()
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 38f)
                typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
                setShadowLayer(dp(18f), 0f, 0f, 0xFFFF4FA8.toInt())
                setPadding(dp(4f).toInt(), 0, dp(4f).toInt(), 0)
                alpha = 0f; translationY = dp(46f); scaleX = 0.4f; scaleY = 0.4f
            }
            letters.addView(tv)
            tv.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .setStartDelay(900L + i * 140L).setDuration(650).setInterpolator(OvershootInterpolator(2.2f)).start()
        }
        col.addView(letters, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(18f).toInt() })

        val sub = TextView(this).apply {
            text = "K E Y B O A R D"
            setTextColor(0xFFFF9CD0.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD; letterSpacing = 0.25f
            alpha = 0f; translationY = dp(14f)
        }
        col.addView(sub, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(4f).toInt() })
        sub.animate().alpha(1f).translationY(0f).setStartDelay(1500).setDuration(600).start()

        val tag = TextView(this).apply {
            text = getString(R.string.kb_tagline)
            setTextColor(0x99FFFFFF.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.MONOSPACE; letterSpacing = 0.35f; alpha = 0f
        }
        col.addView(tag, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(14f).toInt() })
        tag.animate().alpha(1f).setStartDelay(1800).setDuration(700).start()

        root.addView(col, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER).apply { bottomMargin = dp(40f).toInt() })

        // 4) neon loader at the bottom (grows left -> right with glow)
        val track = FrameLayout(this).apply { setBackgroundColor(0x33FFFFFF) }
        val bar = View(this).apply {
            setBackgroundColor(0xFFFF4FA8.toInt()); pivotX = 0f; scaleX = 0f
            elevation = dp(6f)
        }
        track.addView(bar, FrameLayout.LayoutParams(-1, -1))
        val trackW = dp(200f).toInt()
        root.addView(track, FrameLayout.LayoutParams(trackW, dp(4f).toInt(), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
            .apply { bottomMargin = dp(72f).toInt() })
        track.alpha = 0f
        track.animate().alpha(1f).setStartDelay(600).setDuration(500).start()

        setContentView(root, ViewGroup.LayoutParams(-1, -1))

        loader = ObjectAnimator.ofFloat(bar, "scaleX", 0f, 1f).apply {
            duration = 2600; startDelay = 600
            interpolator = AccelerateDecelerateInterpolator()
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) { openHome(root) }
            })
            start()
        }
    }

    private fun openHome(root: View) {
        if (opened || isFinishing || isDestroyed) return
        opened = true
        // flash of pink light, then fade into home
        root.animate().alpha(0f).scaleX(1.06f).scaleY(1.06f).setDuration(380).withEndAction {
            if (isFinishing || isDestroyed) return@withEndAction
            startActivity(Intent(this, HomeActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }.start()
    }

    override fun onDestroy() { loader?.removeAllListeners(); loader?.cancel(); super.onDestroy() }
}
