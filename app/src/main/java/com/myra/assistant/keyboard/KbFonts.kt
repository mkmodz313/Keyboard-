package com.myra.assistant.keyboard

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * One font style: tf turns plain letters into the stylish letters, reverse flips the order (upside down).
 * keycap() is what the keys of the keyboard show when this font is active.
 */
class KbFontStyle(
    val id: String,
    val name: String,
    val reverse: Boolean = false,
    val tf: ((String) -> String)? = null,
    val sample: String = "Myra Keyboard 786",
    val plainKeys: Boolean = false
) {
    fun keycap(s: String): String {
        if (plainKeys) return s
        val f = tf
        return if (f != null) f(s) else s
    }

    fun render(raw: String): String {
        val f = tf
        var body = if (f != null) f(raw) else raw
        if (reverse) {
            val sb = StringBuilder()
            var i = body.length
            while (i > 0) {
                val c = body.codePointBefore(i)
                sb.appendCodePoint(c)
                i -= Character.charCount(c)
            }
            body = sb.toString()
        }
        return body
    }
}

object KbFonts {

    private fun cp(c: Int): String = String(Character.toChars(c))

    private fun mathMap(
        upper: Int, lower: Int, digit: Int = -1, exc: Map<Char, String> = emptyMap()
    ): (String) -> String = { s ->
        val sb = StringBuilder()
        for (ch in s) {
            val e = exc[ch]
            when {
                e != null -> sb.append(e)
                ch in 'A'..'Z' -> sb.append(cp(upper + (ch - 'A')))
                ch in 'a'..'z' -> sb.append(cp(lower + (ch - 'a')))
                ch in '0'..'9' && digit >= 0 -> sb.append(cp(digit + (ch - '0')))
                else -> sb.append(ch)
            }
        }
        sb.toString()
    }

    private fun parts(s: String): List<String> {
        val out = ArrayList<String>()
        var i = 0
        while (i < s.length) {
            val c = s.codePointAt(i)
            out.add(cp(c))
            i += Character.charCount(c)
        }
        return out
    }

    /** upper = 26 look-alike letters (A..Z); lower = 26 more or null (then upper is used for both). */
    private fun tableMap(upper: String, lower: String? = null, digits: String? = null): (String) -> String {
        val u = parts(upper)
        val l = parts(lower ?: upper)
        val d = if (digits != null) parts(digits) else emptyList()
        return { s ->
            val sb = StringBuilder()
            for (ch in s) {
                when {
                    ch in 'A'..'Z' -> sb.append(u[ch - 'A'])
                    ch in 'a'..'z' -> sb.append(l[ch - 'a'])
                    ch in '0'..'9' && d.size == 10 -> sb.append(d[ch - '0'])
                    else -> sb.append(ch)
                }
            }
            sb.toString()
        }
    }

    private fun combine(mark: Char): (String) -> String = { s ->
        val sb = StringBuilder()
        for (ch in s) {
            sb.append(ch)
            if (ch.isLetterOrDigit()) sb.append(mark)
        }
        sb.toString()
    }

    private val full: (String) -> String = { s ->
        val sb = StringBuilder()
        for (ch in s) {
            if (ch.code in 33..126) sb.append((ch.code - 33 + 0xFF01).toChar()) else sb.append(ch)
        }
        sb.toString()
    }

    private fun circledDigits(): Map<Char, String> {
        val ex = HashMap<Char, String>()
        ex['0'] = "⓪"
        for (d in 1..9) ex['0' + d] = cp(0x2460 + d - 1)
        return ex
    }

    private fun negCircledDigits(): Map<Char, String> {
        val ex = HashMap<Char, String>()
        ex['0'] = "⓿"
        for (d in 1..9) ex['0' + d] = cp(0x2776 + d - 1)
        return ex
    }

    private fun parenDigits(): Map<Char, String> {
        val ex = HashMap<Char, String>()
        for (d in 1..9) ex['0' + d] = cp(0x2474 + d - 1)
        return ex
    }

    private fun upperOnly(f: (String) -> String): (String) -> String = { s -> f(s.uppercase()) }

    private val script = mathMap(
        0x1D49C, 0x1D4B6, -1,
        mapOf(
            'B' to "ℬ", 'E' to "ℰ", 'F' to "ℱ", 'H' to "ℋ", 'I' to "ℐ", 'L' to "ℒ", 'M' to "ℳ", 'R' to "ℛ",
            'e' to "ℯ", 'g' to "ℊ", 'o' to "ℴ"
        )
    )
    private val fraktur = mathMap(
        0x1D504, 0x1D51E, -1,
        mapOf('C' to "ℭ", 'H' to "ℌ", 'I' to "ℑ", 'R' to "ℜ", 'Z' to "ℨ")
    )
    private val dbl = mathMap(
        0x1D538, 0x1D552, 0x1D7D8,
        mapOf('C' to "ℂ", 'H' to "ℍ", 'N' to "ℕ", 'P' to "ℙ", 'Q' to "ℚ", 'R' to "ℝ", 'Z' to "ℤ")
    )
    private val SMALL = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ"
    private val smallCaps: (String) -> String = { s ->
        val sb = StringBuilder()
        for (ch in s) {
            val l = ch.lowercaseChar()
            if (l in 'a'..'z') sb.append(SMALL[l - 'a']) else sb.append(ch)
        }
        sb.toString()
    }

    // ------------------------------------------------------------------ Urdu fonts
    // Urdu styles stretch the joined letters with kashida (tatweel) and put small
    // decoration marks on the stretch, e.g.  مــ۬ـٰ۬ـ۬ـحــبــٰ۬͜ـٰ۬ـٖت
    private const val TW = "\u0640"
    private val RIGHT_ONLY: Set<Int> = setOf(
        0x0621, 0x0622, 0x0623, 0x0624, 0x0625, 0x0627, 0x0629, 0x062F, 0x0630, 0x0631, 0x0632,
        0x0648, 0x0671, 0x0688, 0x0691, 0x0698, 0x06C0, 0x06C2, 0x06C3, 0x06D2, 0x06D3
    )

    private fun isArMark(c: Char): Boolean {
        val x = c.code
        return x in 0x064B..0x065F || x == 0x0670 || x in 0x06D6..0x06DC || x in 0x06DF..0x06E4 ||
            x in 0x06E7..0x06E8 || x in 0x06EA..0x06ED || x in 0x08D3..0x08FF || x in 0x0300..0x036F
    }

    private fun isArLetter(c: Char): Boolean {
        if (isArMark(c)) return false
        val x = c.code
        return x in 0x0621..0x064A || x in 0x066E..0x06D3 || x in 0x06FA..0x06FC
    }

    /** decors are cycled letter by letter; mark (optional) is put on every Urdu letter. */
    private fun urdu(decors: List<String>, mark: String = ""): (String) -> String = { s ->
        val sb = StringBuilder()
        var n = 0
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            sb.append(ch)
            i++
            if (!isArLetter(ch)) continue
            while (i < s.length && isArMark(s[i])) { sb.append(s[i]); i++ }
            if (mark.isNotEmpty()) sb.append(mark)
            if (ch.code !in RIGHT_ONLY && i < s.length && isArLetter(s[i]) && decors.isNotEmpty()) {
                sb.append(decors[n % decors.size])
            }
            n++
        }
        sb.toString()
    }

    // decoration pieces (each one sits between two joined letters)
    private val D_NOOR = TW + "\u0670\u06EC" + TW + "\u06EC" + TW
    private val D_SITARA = TW + "\u06DB" + TW
    private val D_GULAB = TW + "\u06E4" + TW + "\u08F1\u08F6" + TW
    private val D_MEHFIL = TW + "\u06E7\u06DB" + TW + "\uD834\uDD8A\u06EC" + TW
    private val D_ZEENAT = TW + "\u0670\u06EC\u035C" + TW + "\u0670\u06EC" + TW + "\u0656"
    private val D_PYAAR = TW + "\u0651" + TW
    private val D_TAJ = TW + "\u06EA" + TW + "\u0653" + TW
    private val D_SHAAN = TW + "\u06E1" + TW + "\u06DC" + TW

    // ---- more Urdu decoration pieces (added) : symbols sit between two kashida stretches ----
    private fun sym(s: String): String = TW + s + TW
    private val D_HEART = sym("♡")
    private val D_HEART2 = sym("❥")
    private val D_HEART3 = sym("ღ")
    private val D_FLOWER = sym("✿")
    private val D_FLOWER2 = sym("❀")
    private val D_FLOWER3 = sym("❁")
    private val D_FLOWER4 = sym("✾")
    private val D_STAR1 = sym("✦")
    private val D_STAR2 = sym("✧")
    private val D_STAR3 = sym("★")
    private val D_MOON = sym("☪")
    private val D_CROWN = sym("♛")
    private val D_DIAMOND = sym("❖")
    private val D_CLOVER = sym("☘")
    private val D_NOOR_HEART = TW + "ٰ۬" + TW + "♡" + TW
    private val D_ZAFRAN = TW + "ٗ" + TW
    private val D_SHABNAM = TW + "٘" + TW
    private val D_MOTI = TW + "ۚ" + TW + "ۗ" + TW
    private val D_AAINA = TW + "ؕ" + TW
    private val D_CHANDNI = TW + "ٔ" + TW + "ٕ" + TW
    private val D_MEHR = TW + "۫" + TW + "۪" + TW
    private val D_RAAZ = TW + "ٚ" + TW + "ٛ" + TW
    private val D_BAHAR = TW + "͡" + TW
    private val D_ZULF = TW + "̃" + TW
    private val D_ISHQ = TW + "♡" + TW + "♡" + TW
    private val D_SITARA_HEART = TW + "ۛ" + TW + "♡" + TW
    private val D_ROYAL_CROWN = TW + "ۡ" + TW + "♛" + TW
    private val D_JANNAT = TW + "ٰ۬" + TW + "✿" + TW + "۬" + TW

    /** Puts the same ornament before and after the text (use with the "Convert" button for a name / bio). */
    private fun framed(open: String, close: String, inner: (String) -> String): (String) -> String =
        { s -> if (s.isEmpty()) s else open + inner(s) + close }

    private val URDU_SAMPLE = "محبت اور سکون"

    private fun uf(id: String, name: String, tf: (String) -> String) =
        KbFontStyle(id, name, tf = tf, sample = URDU_SAMPLE, plainKeys = true)

    val normal = KbFontStyle("normal", "Normal (default)")

    /** 30 different modern fonts (letter shapes only - no decoration symbols). */
    val all: List<KbFontStyle> = listOf(
        normal,
        KbFontStyle("f01", "Bold", tf = mathMap(0x1D400, 0x1D41A, 0x1D7CE)),
        KbFontStyle("f02", "Italic", tf = mathMap(0x1D434, 0x1D44E, -1, mapOf('h' to "ℎ"))),
        KbFontStyle("f03", "Bold Italic", tf = mathMap(0x1D468, 0x1D482)),
        KbFontStyle("f04", "Script", tf = script),
        KbFontStyle("f05", "Bold Script", tf = mathMap(0x1D4D0, 0x1D4EA)),
        KbFontStyle("f06", "Fraktur", tf = fraktur),
        KbFontStyle("f07", "Bold Fraktur", tf = mathMap(0x1D56C, 0x1D586)),
        KbFontStyle("f08", "Double Line", tf = dbl),
        KbFontStyle("f09", "Sans", tf = mathMap(0x1D5A0, 0x1D5BA, 0x1D7E2)),
        KbFontStyle("f10", "Sans Bold", tf = mathMap(0x1D5D4, 0x1D5EE, 0x1D7EC)),
        KbFontStyle("f11", "Sans Italic", tf = mathMap(0x1D608, 0x1D622, 0x1D7E2)),
        KbFontStyle("f12", "Sans Bold Italic", tf = mathMap(0x1D63C, 0x1D656, 0x1D7EC)),
        KbFontStyle("f13", "Typewriter", tf = mathMap(0x1D670, 0x1D68A, 0x1D7F6)),
        KbFontStyle("f14", "Bubble", tf = mathMap(0x24B6, 0x24D0, -1, circledDigits())),
        KbFontStyle("f15", "Black Bubble", tf = upperOnly(mathMap(0x1F150, 0x1F150, -1, negCircledDigits()))),
        KbFontStyle("f16", "Square", tf = upperOnly(mathMap(0x1F130, 0x1F130))),
        KbFontStyle("f17", "Black Square", tf = upperOnly(mathMap(0x1F170, 0x1F170))),
        KbFontStyle("f18", "Bracket", tf = mathMap(0x1F110, 0x249C, -1, parenDigits())),
        KbFontStyle("f19", "Wide", tf = full),
        KbFontStyle("f20", "Small Caps", tf = smallCaps),
        KbFontStyle(
            "f21", "Tiny",
            tf = tableMap(
                "ᵃᵇᶜᵈᵉᶠᵍʰⁱʲᵏˡᵐⁿᵒᵖᑫʳˢᵗᵘᵛʷˣʸᶻ", null, "⁰¹²³⁴⁵⁶⁷⁸⁹"
            )
        ),
        KbFontStyle(
            "f22", "Upside Down", reverse = true,
            tf = tableMap("∀ᗺƆᗡƎℲ⅁HIſ⋊˥WNOԀꝹᴚS⊥∩ΛMX⅄Z", "ɐqɔpǝɟƃɥᴉɾʞlɯuodbɹsʇnʌʍxʎz")
        ),
        KbFontStyle("f23", "Canadian", tf = tableMap("ᗩᗷᑕᗪᗴᖴᘜᕼᎥᒍᛕᒪᗰᑎᗝᑭᑫᖇᔕ丅ᑌᐯᗯ᙭Ƴᘔ")),
        KbFontStyle("f24", "Kanji", tf = tableMap("卂乃匚刀乇下厶卄工丁长乚从ん口尸㔿尺丂丅凵リ山乂丫乙")),
        KbFontStyle("f25", "Cash", tf = tableMap("₳฿₵ĐɆ₣₲ⱧłJ₭Ⱡ₥₦Ø₱QⱤ₴₮ɄV₩ӾɎⱫ")),
        KbFontStyle("f26", "Strike", tf = combine('\u0336')),
        KbFontStyle("f27", "Underline", tf = combine('\u0332')),
        KbFontStyle("f28", "Slash", tf = combine('\u0338')),
        KbFontStyle("f29", "Double Underline", tf = combine('\u0333')),
        KbFontStyle("f30", "Tilde", tf = combine('\u0303')),

        // ---- Urdu fonts ----
        uf("u01", "اردو · Kashida", urdu(listOf(TW + TW + TW))),
        uf("u02", "اردو · Long Kashida", urdu(listOf(TW + TW + TW + TW + TW + TW))),
        uf("u03", "اردو · Noor", urdu(listOf(D_NOOR))),
        uf("u04", "اردو · Sitara", urdu(listOf(D_SITARA))),
        uf("u05", "اردو · Gulab", urdu(listOf(D_GULAB))),
        uf("u06", "اردو · Mehfil", urdu(listOf(D_MEHFIL))),
        uf("u07", "اردو · Zeenat", urdu(listOf(D_ZEENAT))),
        uf("u08", "اردو · Pyaar", urdu(listOf(D_PYAAR))),
        uf("u09", "اردو · Taj", urdu(listOf(D_TAJ))),
        uf("u10", "اردو · Shaan", urdu(listOf(D_SHAAN))),
        uf("u11", "اردو · Royal Mix", urdu(listOf(D_NOOR, D_GULAB, D_MEHFIL, D_ZEENAT))),
        uf("u12", "اردو · Royal Mix 2", urdu(listOf(D_MEHFIL, D_SITARA, D_ZEENAT, D_GULAB, D_TAJ))),
        uf("u13", "اردو · Dots", urdu(listOf(TW), "\u06DB")),

        // ---- more Urdu fonts (added) ----
        uf("u14", "اردو · Dil (Hearts)", urdu(listOf(D_HEART))),
        uf("u15", "اردو · Dil Mix", urdu(listOf(D_HEART, D_HEART2, D_HEART3))),
        uf("u16", "اردو · Gul (Flower)", urdu(listOf(D_FLOWER))),
        uf("u17", "اردو · Gulshan (Garden)", urdu(listOf(D_FLOWER, D_FLOWER2, D_FLOWER3, D_FLOWER4))),
        uf("u18", "اردو · Sitaray (Stars)", urdu(listOf(D_STAR1, D_STAR2, D_STAR3))),
        uf("u19", "اردو · Hilal (Crescent)", urdu(listOf(D_MOON))),
        uf("u20", "اردو · Taaj (Crown)", urdu(listOf(D_CROWN))),
        uf("u21", "اردو · Noor + Dil", urdu(listOf(D_NOOR_HEART))),
        uf("u22", "اردو · Jannat", urdu(listOf(D_JANNAT))),
        uf("u23", "اردو · Zafran", urdu(listOf(D_ZAFRAN))),
        uf("u24", "اردو · Shabnam", urdu(listOf(D_SHABNAM))),
        uf("u25", "اردو · Moti", urdu(listOf(D_MOTI))),
        uf("u26", "اردو · Aaina", urdu(listOf(D_AAINA))),
        uf("u27", "اردو · Chandni", urdu(listOf(D_CHANDNI))),
        uf("u28", "اردو · Mehr", urdu(listOf(D_MEHR))),
        uf("u29", "اردو · Raaz", urdu(listOf(D_RAAZ))),
        uf("u30", "اردو · Bahar", urdu(listOf(D_BAHAR))),
        uf("u31", "اردو · Zulf (Wave)", urdu(listOf(D_ZULF))),
        uf("u32", "اردو · Anmol (Diamond)", urdu(listOf(D_DIAMOND))),
        uf("u33", "اردو · Sabz (Clover)", urdu(listOf(D_CLOVER))),
        uf("u34", "اردو · Ishq", urdu(listOf(D_ISHQ))),
        uf("u35", "اردو · Mehboob", urdu(listOf(D_SITARA_HEART))),
        uf("u36", "اردو · Shehzadi", urdu(listOf(D_ROYAL_CROWN))),
        uf("u37", "اردو · Malika Mix", urdu(listOf(D_CROWN, D_HEART, D_STAR1, D_FLOWER))),
        uf("u38", "اردو · Dilnasheen Mix", urdu(listOf(D_NOOR_HEART, D_SITARA_HEART, D_JANNAT, D_ISHQ))),
        uf("u39", "اردو · Gulzar Mix", urdu(listOf(D_FLOWER2, D_ZAFRAN, D_FLOWER3, D_SHABNAM, D_FLOWER))),
        uf("u40", "اردو · Zabar", urdu(listOf(TW), "\u064E")),
        uf("u41", "اردو · Pesh", urdu(listOf(TW), "\u064F")),
        uf("u42", "اردو · Shadda", urdu(listOf(TW + TW), "\u0651")),
        uf("u43", "اردو · Frame Gul", framed("✿", "✿", urdu(listOf(D_NOOR)))),
        uf("u44", "اردو · Frame Dil", framed("♡", "♡", urdu(listOf(D_HEART)))),
        uf("u45", "اردو · Frame Taaj", framed("♛", "♛", urdu(listOf(D_TAJ)))),
        uf("u46", "اردو · Frame Hilal", framed("☪", "☪", urdu(listOf(D_SITARA)))),
        uf("u47", "اردو · Frame Royal", framed("꧁", "꧂", urdu(listOf(D_NOOR_HEART, D_ROYAL_CROWN)))),
        uf("u48", "اردو · Frame Sitara", framed("✦", "✦", urdu(listOf(D_STAR2, D_SITARA))))
    )

    private var visibleCache: List<KbFontStyle>? = null

    /** Only the fonts this phone can really draw are shown (no empty boxes). */
    fun visible(): List<KbFontStyle> {
        val c = visibleCache
        if (c != null) return c
        visibleCache = all
        return all
    }

    fun byId(id: String): KbFontStyle = all.firstOrNull { it.id == id } ?: normal
}

class KbFontVH(val tv: TextView) : RecyclerView.ViewHolder(tv)

/** The list of fonts shown in the keyboard's font panel. */
class KbFontAdapter(
    private val themeOf: () -> KbTheme,
    private val selectedId: () -> String,
    private val onPick: (KbFontStyle) -> Unit
) : RecyclerView.Adapter<KbFontVH>() {

    private fun dp(c: Context, v: Int): Int = (v * c.resources.displayMetrics.density).toInt()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KbFontVH {
        val c = parent.context
        val tv = TextView(c)
        tv.gravity = Gravity.CENTER
        tv.textSize = 19f
        tv.setPadding(dp(c, 14), dp(c, 8), dp(c, 14), dp(c, 14))
        val lp = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.setMargins(dp(c, 4), dp(c, 3), dp(c, 4), dp(c, 3))
        tv.layoutParams = lp
        return KbFontVH(tv)
    }

    override fun onBindViewHolder(holder: KbFontVH, position: Int) {
        val st = KbFonts.visible()[position]
        val th = themeOf()
        val c = holder.tv.context
        val sel = st.id == selectedId()
        val sb = SpannableStringBuilder()
        sb.append(st.name).append("\n")
        sb.setSpan(RelativeSizeSpan(0.6f), 0, st.name.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        sb.setSpan(ForegroundColorSpan(th.accent), 0, st.name.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        sb.setSpan(StyleSpan(Typeface.BOLD), 0, st.name.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        val start = sb.length
        sb.append(st.render(st.sample))
        sb.setSpan(ForegroundColorSpan(th.text), start, sb.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        holder.tv.text = sb
        val dr = KbShiny.make(c, th, th.keyFill, 14f, sel)
        holder.tv.background = dr
        sb.setSpan(ForegroundColorSpan(dr.textColor()), start, sb.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        holder.tv.text = sb
        holder.tv.setOnClickListener { onPick(st) }
    }

    override fun getItemCount(): Int = KbFonts.visible().size
}
