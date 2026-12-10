package com.myra.assistant.ui

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.myra.assistant.R
import kotlin.math.PI
import kotlin.math.sin

/**
 * Home: animated 3D pink backdrop, hidden-picture showcase box, the two keyboard buttons in the
 * middle of the screen, and a WhatsApp contact bar at the bottom.
 */
class HomeActivity : AppCompatActivity() {

    private lateinit var enableBtn: KbButton
    private lateinit var selectBtn: KbButton
    private var floater: ValueAnimator? = null

    private fun dp(v: Float) = (v * resources.displayMetrics.density)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.setDecorFitsSystemWindows(window, false)

        try { com.myra.assistant.keyboard.KbSound.ensure(this) } catch (e: Throwable) { }
        val root = FrameLayout(this).apply { setBackgroundColor(0xFF050005.toInt()) }
        root.addView(KbBackdropView(this, R.drawable.kb_home_bg), FrameLayout.LayoutParams(-1, -1))

        // scrollable column; the weighted spacers push the buttons to the middle of the screen
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        scroll.addView(col, ViewGroup.LayoutParams(-1, -2))
        root.addView(scroll, FrameLayout.LayoutParams(-1, -1))

        val boxW = dp(270f).toInt()
        fun spacer(weight: Float) = View(this).also { col.addView(it, LinearLayout.LayoutParams(-1, 0, weight)) }

        // ---- header ----
        val header = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        val logo = KbLogoView(this)
        header.addView(logo, LinearLayout.LayoutParams(dp(78f).toInt(), dp(78f).toInt()))
        val title = TextView(this).apply {
            text = "MYRA"
            setTextColor(Color.WHITE); setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD); letterSpacing = 0.16f
            setShadowLayer(dp(16f), 0f, 0f, 0xFFFF4FA8.toInt())
        }
        header.addView(title, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(4f).toInt() })
        header.addView(TextView(this).apply {
            text = "KEYBOARD"
            setTextColor(0xFFFF9CD0.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD; letterSpacing = 0.45f
        })
        header.addView(TextView(this).apply {
            text = getString(R.string.kb_tagline)
            setTextColor(0x99FFFFFF.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
            typeface = Typeface.MONOSPACE; letterSpacing = 0.3f
        }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(6f).toInt() })
        col.addView(header, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(22f).toInt() })

        spacer(0.35f)

        // ---- picture box (picture is hidden inside the code, see SecureArt) ----
        val showcase = KbShowcaseView(this)
        showcase.setArt(SecureArt.bitmap())
        col.addView(showcase, LinearLayout.LayoutParams(boxW + dp(20f).toInt(), dp(236f).toInt()))

        spacer(0.45f)

        // ---- the two keyboard buttons (middle of the screen) ----
        val buttons = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        enableBtn = KbButton(this, getString(R.string.kb_enable), getString(R.string.kb_step1))
        selectBtn = KbButton(this, getString(R.string.kb_select), getString(R.string.kb_step2))
        buttons.addView(enableBtn, LinearLayout.LayoutParams(-1, -2))
        buttons.addView(selectBtn, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8f).toInt() })
        col.addView(buttons, LinearLayout.LayoutParams(boxW, -2))

        spacer(0.45f)

        // ---- WhatsApp contact ----
        val contact = KbContactButton(this, "CONTACT ON WHATSAPP", NUMBER_SHOWN)
        contact.setOnClickListener { openWhatsApp() }
        col.addView(contact, LinearLayout.LayoutParams(boxW, -2).apply { bottomMargin = dp(26f).toInt() })

        setContentView(root, ViewGroup.LayoutParams(-1, -1))

        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            scroll.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        enableBtn.setOnClickListener { openEnableSettings() }
        selectBtn.setOnClickListener { showPicker() }

        // ---- entrance animations ----
        val parts = listOf<View>(header, showcase, buttons, contact)
        parts.forEachIndexed { i, v ->
            v.alpha = 0f; v.translationY = dp(60f); v.scaleX = 0.9f; v.scaleY = 0.9f
            v.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .setStartDelay(150L + i * 160L).setDuration(750).setInterpolator(OvershootInterpolator(1.3f)).start()
        }
        ObjectAnimator.ofFloat(title, "alpha", 0.82f, 1f).apply {
            duration = 1800; repeatCount = ValueAnimator.INFINITE; repeatMode = ValueAnimator.REVERSE; start()
        }

        // gentle floating motion after the entrance is done (seamless loop)
        floater = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 4800; repeatCount = ValueAnimator.INFINITE; interpolator = LinearInterpolator()
            startDelay = 1500
            addUpdateListener {
                val a = it.animatedFraction * 2.0 * PI
                logo.translationY = (sin(a) * dp(4f)).toFloat()
                showcase.translationY = (sin(a + 0.8) * dp(3f)).toFloat()
                enableBtn.translationY = (sin(a + 1.4) * dp(2f)).toFloat()
                selectBtn.translationY = (sin(a + 2.0) * dp(2f)).toFloat()
                contact.translationY = (sin(a + 2.6) * dp(2f)).toFloat()
            }
            start()
        }
    }

    override fun onResume() { super.onResume(); refreshStatus() }

    override fun onDestroy() { floater?.cancel(); super.onDestroy() }

    private fun isEnabled(): Boolean {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        return imm.enabledInputMethodList.any { it.packageName == packageName }
    }

    private fun isSelected(): Boolean {
        val cur = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: return false
        return cur.startsWith("$packageName/")
    }

    private fun refreshStatus() {
        val en = isEnabled(); val sel = en && isSelected()
        enableBtn.statusText = if (en) "ENABLED" else "NOT ENABLED"; enableBtn.statusOk = en
        selectBtn.statusText = if (sel) "ACTIVE" else "NOT ACTIVE"; selectBtn.statusOk = sel
    }

    private fun openEnableSettings() {
        try {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        } catch (e: Throwable) {
            Toast.makeText(this, "Open Settings > System > Keyboard and enable MYRA Keyboard", Toast.LENGTH_LONG).show()
        }
    }

    private fun showPicker() {
        if (!isEnabled()) {
            Toast.makeText(this, "Please enable MYRA Keyboard first", Toast.LENGTH_SHORT).show()
            openEnableSettings()
            return
        }
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showInputMethodPicker()
    }

    /** Opens a WhatsApp chat with the number (WhatsApp, WhatsApp Business, or the browser as fallback). */
    private fun openWhatsApp() {
        val uri = Uri.parse("https://wa.me/$NUMBER_WA")
        val tries = listOf("com.whatsapp", "com.whatsapp.w4b", null)
        for (pkg in tries) {
            try {
                val i = Intent(Intent.ACTION_VIEW, uri)
                if (pkg != null) i.setPackage(pkg)
                startActivity(i)
                return
            } catch (e: ActivityNotFoundException) {
                // try the next one
            } catch (e: Throwable) {
                // try the next one
            }
        }
        Toast.makeText(this, "WhatsApp: $NUMBER_SHOWN", Toast.LENGTH_LONG).show()
    }

    companion object {
        private const val NUMBER_SHOWN = "0330 74 99 677"
        private const val NUMBER_WA = "923307499677"   // +92 330 7499677
    }
}
