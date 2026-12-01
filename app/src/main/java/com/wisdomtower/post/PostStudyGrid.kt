package com.wisdomtower.post

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.Spannable
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * The edge-to-edge line-grid & physical stationery engine of the Chapter summaries (docs/CHAPTER_SUMMARIES_PLAN.md).
 *
 * Each of the six study-* templates renders a distinct physical paper stock, ruling geometry, and 3D binding hardware:
 *   1. study-cover     — Left Twisted Twin-Wire Spiral Ring Notebook on Warm Archival Cream Paper
 *   2. study-list      — Top-Wire Canary Yellow Legal Pad with Stitched Crimson Leatherette Head-Strip
 *   3. study-define    — Cornell 5mm 2D Engineering Coordinate Graph Grid with 3-Ring Loose-Leaf Binder Holes
 *   4. study-checklist — Botanical Sage-Mint Exam Clipboard Sheet with Zebra Rows, Corner Washi Tape & Tactile Checkboxes
 *   5. study-table     — Stitched Kraft Data Ledger with Saddle-Stitched Cloth Header, Brass Grommets & Bicolor Rules
 *   6. study-mnemonic  — Lavender Dot-Matrix + Ruled Flip-Pad with Grouped Top Twin-Ring Wire-O & 3D Acronym Keycap Tiles
 *
 * All six templates run edge-to-edge (92.2%–93.0% usable text width, 36 rules from 3.2% to 97.5% height) so dense study notes,
 * tables, and multi-line formulas fit with maximum efficiency across 4:3, 9:16, and 16:9.
 */
internal object PostStudyGrid {
    private const val FIRST = 0.032f
    private const val LAST = 0.975f
    private const val RULES = 36
    private const val LAST_CELL = RULES - 2
    private const val DOLLAR = "\u0024"

    /** How far above its rule a baseline sits, in cells. Keeps descenders off the rule and ascenders under the rule above. */
    private const val LIFT = 0.22f

    private val NAVY = Color.rgb(18, 42, 105)
    private val BLUE = Color.rgb(23, 107, 206)
    private val RED = Color.rgb(209, 26, 38)
    private val GREEN = Color.rgb(21, 128, 61)
    private val PURPLE = Color.rgb(124, 58, 237)
    private val AMBER_BROWN = Color.rgb(161, 62, 18)
    private val INK = Color.rgb(32, 38, 46)
    private val FORMULA = Color.rgb(0, 102, 153)

    /** Term colors, used in turn on the row styles that do not have one color of their own (checklist, numbered, bullets). */
    private val LABELS = intArrayOf(BLUE, RED, GREEN, PURPLE, NAVY)

    private val MARKS = listOf("★", "✦", "✧", "•", "✓", "✔", "☑", "☐", "→")
    private val NUMBERED = Regex("""^(\d+(?:\.\d+)*[.)])\s+(.+)$""")

    /** A whole row that is one environment, for example \begin{pmatrix} ... \end{pmatrix}. */
    private val BEGIN_ENV = Regex("""^\\begin\{([A-Za-z]+\*?)\}[\s\S]*\\end\{\1\}\z""")

    /** LaTeX that needs two dimensions, so a row that is only such a formula is drawn as a display formula. */
    private val NEEDS_2D = Regex(
        """\\(?:d?frac|tfrac|cfrac|binom|sqrt|sum|prod|iint|int|oint|lim|left|begin|over(?![A-Za-z])|underbrace|overbrace|overset|underset|substack|xrightarrow|xleftarrow|xrightleftharpoons|rightleftharpoons|ce)"""
    )

    internal class Fit(
        val slots: List<String>,
        val used: Int,
        val capacity: Int,
        val leftOut: Int,
        val firstLeftOut: String
    ) {
        val fits: Boolean get() = slots.isEmpty() && leftOut == 0

        fun counter(): String = "Lines " + used + " / " + capacity

        fun warning(): String {
            val more = if (leftOut > 1) " and " + (leftOut - 1) + " more" else ""
            val where = if (firstLeftOut.isEmpty()) "" else " Left out: \"" + firstLeftOut + "\"" + more + "."
            return "Does not fit, split this sheet." + where
        }
    }

    private enum class PaperKind {
        SPIRAL_LEFT_NOTEBOOK,
        TOP_WIRE_LEGAL_PAD,
        CORNELL_GRAPH_GRID,
        CLIPBOARD_EXAM_SHEET,
        STITCHED_KRAFT_LEDGER,
        TWIN_RING_DOT_MATRIX
    }

    /**
     * Complete visual & geometric profile for each of the 6 study templates.
     * Left-bound papers reserve a slim left gutter (leftFrac = 0.056f, widthFrac = 0.922f) for spiral coils or binder rings;
     * top-bound papers start even closer to the left edge (leftFrac = 0.048f, widthFrac = 0.930f) for edge-to-edge density.
     */
    private data class Look(
        val kind: PaperKind,
        val paperHex: String,
        val gutterHex: String,
        val ruleColor: Int,
        val marginColor: Int,
        val headMain: Int,
        val headRule: Int,
        val marker: Int,
        val list: ListStyle,
        val headCells: Int,
        val headScale: Float,
        val bodyScale: Float,
        val leftFrac: Float,
        val widthFrac: Float
    )

    private fun lookFor(id: String): Look = when (id) {
        "study-cover" -> Look(
            kind = PaperKind.SPIRAL_LEFT_NOTEBOOK,
            paperHex = "#FDF9EE",
            gutterHex = "#F3EBD9",
            ruleColor = Color.rgb(110, 158, 208),
            marginColor = Color.rgb(214, 58, 70),
            headMain = NAVY,
            headRule = RED,
            marker = RED,
            list = ListStyle.DOT,
            headCells = 2,
            headScale = 1.28f,
            bodyScale = 0.60f,
            leftFrac = 0.056f,
            widthFrac = 0.922f
        )
        "study-list" -> Look(
            kind = PaperKind.TOP_WIRE_LEGAL_PAD,
            paperHex = "#FFF6C2",
            gutterHex = "#F7E68A",
            ruleColor = Color.rgb(132, 168, 148),
            marginColor = Color.rgb(212, 48, 38),
            headMain = Color.rgb(88, 24, 18),
            headRule = Color.rgb(200, 40, 41),
            marker = Color.rgb(200, 40, 41),
            list = ListStyle.NUMBER,
            headCells = 1,
            headScale = 1.18f,
            bodyScale = 0.58f,
            leftFrac = 0.048f,
            widthFrac = 0.930f
        )
        "study-define" -> Look(
            kind = PaperKind.CORNELL_GRAPH_GRID,
            paperHex = "#F2F8FC",
            gutterHex = "#E1EFF8",
            ruleColor = Color.rgb(74, 148, 204),
            marginColor = Color.rgb(14, 116, 178),
            headMain = Color.rgb(12, 58, 108),
            headRule = Color.rgb(2, 132, 199),
            marker = Color.rgb(2, 132, 199),
            list = ListStyle.NONE,
            headCells = 1,
            headScale = 1.18f,
            bodyScale = 0.60f,
            leftFrac = 0.056f,
            widthFrac = 0.922f
        )
        "study-checklist" -> Look(
            kind = PaperKind.CLIPBOARD_EXAM_SHEET,
            paperHex = "#EFF7F1",
            gutterHex = "#E0EFE4",
            ruleColor = Color.rgb(104, 166, 126),
            marginColor = Color.rgb(21, 128, 61),
            headMain = Color.rgb(15, 76, 42),
            headRule = GREEN,
            marker = GREEN,
            list = ListStyle.CHECK,
            headCells = 1,
            headScale = 1.15f,
            bodyScale = 0.58f,
            leftFrac = 0.048f,
            widthFrac = 0.930f
        )
        "study-table" -> Look(
            kind = PaperKind.STITCHED_KRAFT_LEDGER,
            paperHex = "#F6EFE2",
            gutterHex = "#EAE0CD",
            ruleColor = Color.rgb(158, 136, 108),
            marginColor = Color.rgb(178, 56, 42),
            headMain = Color.rgb(58, 36, 22),
            headRule = AMBER_BROWN,
            marker = BLUE,
            list = ListStyle.ROW,
            headCells = 1,
            headScale = 1.15f,
            bodyScale = 0.58f,
            leftFrac = 0.048f,
            widthFrac = 0.930f
        )
        "study-mnemonic" -> Look(
            kind = PaperKind.TWIN_RING_DOT_MATRIX,
            paperHex = "#F6F2FD",
            gutterHex = "#EBE3FA",
            ruleColor = Color.rgb(156, 132, 214),
            marginColor = PURPLE,
            headMain = Color.rgb(68, 28, 138),
            headRule = PURPLE,
            marker = PURPLE,
            list = ListStyle.ROW,
            headCells = 1,
            headScale = 1.15f,
            bodyScale = 0.59f,
            leftFrac = 0.048f,
            widthFrac = 0.930f
        )
        else -> Look(
            kind = PaperKind.SPIRAL_LEFT_NOTEBOOK,
            paperHex = "#FDF9EE",
            gutterHex = "#F3EBD9",
            ruleColor = Color.rgb(110, 158, 208),
            marginColor = RED,
            headMain = NAVY,
            headRule = RED,
            marker = RED,
            list = ListStyle.DOT,
            headCells = 1,
            headScale = 1.15f,
            bodyScale = 0.58f,
            leftFrac = 0.056f,
            widthFrac = 0.922f
        )
    }

    // ---- dark backgrounds ----

    private fun isDark(doc: PostDoc): Boolean {
        if (doc.bgMode == BgMode.TEMPLATE) {
            val spec = postTemplate(doc.templateId)
            val chosenLook = spec.looks.getOrNull(doc.lookIndex)
            if (chosenLook?.base == PostBase.DARK) return true
            val hex = chosenLook?.bgHex ?: return false
            val c = parseColor(hex) ?: return false
            val lum = (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)) / 255.0
            return lum < 0.45
        }
        val a = parseColor(doc.bgStartHex) ?: return false
        val b = if (doc.bgMode == BgMode.GRADIENT) (parseColor(doc.bgEndHex) ?: a) else a
        fun lum(c: Int): Double = (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)) / 255.0
        return (lum(a) + lum(b)) / 2.0 < 0.5
    }

    private fun lift(c: Int): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(c, hsv)
        hsv[1] = min(hsv[1], 0.55f)
        hsv[2] = max(hsv[2], 0.9f)
        return Color.HSVToColor(Color.alpha(c), hsv)
    }

    private fun deepen(c: Int): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(c, hsv)
        hsv[2] = hsv[2] * 0.4f
        return Color.HSVToColor(Color.alpha(c), hsv)
    }

    private fun adaptSpans(text: Spannable) {
        for (s in text.getSpans(0, text.length, ForegroundColorSpan::class.java)) {
            val a = text.getSpanStart(s)
            val b = text.getSpanEnd(s)
            val f = text.getSpanFlags(s)
            text.removeSpan(s)
            text.setSpan(ForegroundColorSpan(lift(s.foregroundColor)), a, b, f)
        }
        for (s in text.getSpans(0, text.length, BackgroundColorSpan::class.java)) {
            val a = text.getSpanStart(s)
            val b = text.getSpanEnd(s)
            val f = text.getSpanFlags(s)
            text.removeSpan(s)
            text.setSpan(BackgroundColorSpan(deepen(s.backgroundColor)), a, b, f)
        }
    }

    // ---- handwriting fonts ----

    private var handRegular: Typeface? = null
    private var handBold: Typeface? = null
    private var handLoaded = false

    private const val BUNDLED_HAND = "fonts/english/PatrickHand-Regular.ttf"

    private fun hand(context: Context, doc: PostDoc, bold: Boolean, own: String? = null): Typeface {
        PostFonts.typeface(context, own ?: doc.fontEnglish)?.let { return it }
        runCatching { Typeface.createFromAsset(context.assets, BUNDLED_HAND) }.getOrNull()?.let {
            return if (bold) Typeface.create(it, Typeface.BOLD) else it
        }
        synchronized(this) {
            if (!handLoaded) {
                handLoaded = true
                val names = (runCatching { context.assets.list("fonts/hand") }.getOrNull() ?: emptyArray<String>())
                    .filter { it.endsWith(".ttf", true) || it.endsWith(".otf", true) }
                    .sorted()
                fun load(path: String): Typeface? =
                    runCatching { Typeface.createFromAsset(context.assets, path) }.getOrNull()
                val boldName = names.firstOrNull { it.contains("bold", true) }
                val regularName = names.firstOrNull { !it.contains("bold", true) } ?: names.firstOrNull()
                handRegular = regularName?.let { load("fonts/hand/" + it) } ?: load(BUNDLED_HAND)
                handBold = boldName?.let { load("fonts/hand/" + it) } ?: handRegular?.let { Typeface.create(it, Typeface.BOLD) }
            }
        }
        val found = if (bold) handBold else handRegular
        return found ?: Typeface.create("casual", if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun parseColor(hex: String?): Int? {
        if (hex.isNullOrBlank()) return null
        return runCatching { Color.parseColor(if (hex.startsWith("#")) hex else "#" + hex) }.getOrNull()
    }

    private fun withAlpha(c: Int, a: Int): Int =
        Color.argb(a.coerceIn(0, 255), Color.red(c), Color.green(c), Color.blue(c))

    private fun hexOf(color: Int): String = String.format(java.util.Locale.US, "#%06X", color and 0xFFFFFF)

    private fun markColor(symbol: String, look: Look): Int = when (symbol) {
        "✓", "✔", "☑" -> GREEN
        "★" -> RED
        "→" -> BLUE
        "☐" -> INK
        else -> look.marker
    }

    private fun splitRow(line: String): Pair<String, String>? {
        splitColon(line)?.let { return it }
        for (separator in listOf(" — ", " – ", " - ")) {
            val at = line.indexOf(separator)
            if (at in 1..42) return line.substring(0, at).trim() to line.substring(at + separator.length).trim()
        }
        return null
    }

    private fun splitColon(line: String): Pair<String, String>? {
        val colon = line.indexOf(':')
        val markup = line.indexOf("[[")
        if (colon in 1..42 && !(markup in 0 until colon)) {
            return line.substring(0, colon).trim() to line.substring(colon + 1).trim()
        }
        return null
    }

    private fun goodLabel(label: String): Boolean =
        label.isNotEmpty() && label.split(' ').filter { it.isNotEmpty() }.size <= 3 &&
            label.none { it == '.' || it == ';' || it == '(' || it == '=' }

    private fun labelled(label: String, rest: String, color: Int): String =
        "[[" + hexOf(color) + ";B:" + label + "]]" + (if (rest.isEmpty()) "" else " – " + rest)

    private val COLOR_MARK = Regex("\\[\\[(?:#[0-9A-Fa-f]{6}(?:[0-9A-Fa-f]{2})?(?:;[BUIH]+)?:)?")
    private val SPACES = Regex("\\s+")

    private fun plainLabel(raw: String): String {
        val noise = "*`\\\u0024"
        val text = raw.replace(COLOR_MARK, "").replace("]]", "").replace("==", "")
            .filterNot { it in noise }
            .replace(SPACES, " ")
            .trim()
            .trimStart { it == '-' || it == ' ' || it == '•' || it == '★' || it == '✓' || it == '→' || it == '>' || it == '#' }
        return if (text.length > 34) text.take(33).trimEnd() + "…" else text
    }

    // ---- display formulas ----

    private fun displayLatex(t: String): String? {
        if (t.length > 4 && t.startsWith(DOLLAR + DOLLAR) && t.endsWith(DOLLAR + DOLLAR)) return t.substring(2, t.length - 2).trim()
        if (t.length > 4 && t.startsWith("\\[") && t.endsWith("\\]")) return t.substring(2, t.length - 2).trim()
        if (BEGIN_ENV.matches(t)) return t
        if (t.length > 2 && t.startsWith(DOLLAR) && t.endsWith(DOLLAR) && t.indexOf(DOLLAR, 1) == t.length - 1) {
            val inner = t.substring(1, t.length - 1).trim()
            if (NEEDS_2D.containsMatchIn(inner)) return inner
        }
        return null
    }

    private fun opener(t: String): String? = when {
        t.startsWith(DOLLAR + DOLLAR) -> DOLLAR + DOLLAR
        t.startsWith("\\[") -> "\\["
        t.startsWith("\\begin{") -> "\\begin"
        else -> null
    }

    private fun isClosed(text: String, opener: String): Boolean = when (opener) {
        DOLLAR + DOLLAR -> text.length > 4 && text.endsWith(DOLLAR + DOLLAR)
        "\\[" -> text.length > 3 && text.endsWith("\\]")
        else -> BEGIN_ENV.matches(text)
    }

    private fun mergeMath(src: List<String>): List<String> {
        val out = ArrayList<String>()
        var i = 0
        while (i < src.size) {
            val t = src[i].trim()
            val open = opener(t)
            val hasClose = when (open) {
                null -> true
                DOLLAR + DOLLAR -> t.indexOf(DOLLAR + DOLLAR, 2) >= 0
                "\\[" -> t.contains("\\]")
                else -> t.contains("\\end{")
            }
            if (open != null && !hasClose) {
                val sb = StringBuilder(t)
                var j = i + 1
                var done = false
                while (j < src.size && j < i + 40) {
                    sb.append(' ').append(src[j].trim())
                    if (isClosed(sb.toString(), open)) {
                        done = true
                        break
                    }
                    j++
                }
                if (done) {
                    out.add(sb.toString())
                    i = j + 1
                    continue
                }
            }
            out.add(src[i])
            i++
        }
        return out
    }

    // ---- the page ----

    private class Page(
        val context: Context,
        val canvas: Canvas?,
        val doc: PostDoc,
        val w: Int,
        val h: Int,
        val look: Look,
        val lastCell: Int,
        val fitScale: Float = 1f,
        val brand: PostBrand = PostBrand()
    ) {
        val step: Float = h * (LAST - FIRST) / (RULES - 1)
        val left: Float = w * look.leftFrac
        val width: Float = w * look.widthFrac
        val unit: Float = min(w, h).toFloat()

        val activeTheme: PostGlobalTheme? = if (!doc.themeLock) PostThemes.byId(brand.globalThemeId) else null
        val dark: Boolean = isDark(doc)

        val userInk: Int? = parseColor(doc.textHex)
        val bodyInk: Int = userInk ?: tone(activeTheme?.notesInkInt ?: INK)
        var cell = 0
        val overflow = LinkedHashSet<String>()

        var leftOut = 0
        var firstLeftOut = ""

        fun tone(c: Int): Int = if (dark) lift(c) else c

        fun scaleOf(slot: String): Float = doc.textScale.coerceIn(0.6f, 1.8f) * (doc.slotStyles[slot]?.scale ?: 1f) * fitScale

        fun bodyPx(slot: String): Float = max(step * 0.54f, step * look.bodyScale * scaleOf(slot))

        fun ruleY(k: Int): Float = h * FIRST + k * step
        fun baseline(c: Int): Float = ruleY(c + 1) - step * LIFT
        fun full(): Boolean = cell > lastCell
        fun gap() { cell += 1 }

        fun miss(slot: String, raw: String, count: Int = 1) {
            overflow.add(slot)
            leftOut += max(1, count)
            if (firstLeftOut.isEmpty()) firstLeftOut = plainLabel(raw)
        }

        fun room(@Suppress("UNUSED_PARAMETER") c: Int, avail: Float): Float = avail

        fun paint(bold: Boolean, size: Float, color: Int, slot: String = ""): TextPaint {
            val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
            p.typeface = hand(context, doc, bold, doc.slotStyles[slot]?.fontEn)
            p.textSize = size
            p.color = color
            return p
        }

        fun styled(slot: String, raw: String, auto: Boolean = true): CharSequence {
            val out = PostStudyInline.render(context, raw, doc, doc.slotStyles[slot]?.fontAm, auto)
            if (dark && out is Spannable) adaptSpans(out)
            return out
        }

        fun layout(text: CharSequence, paint: TextPaint, width: Int): StaticLayout =
            StaticLayout.Builder.obtain(text, 0, text.length, paint, max(1, width))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1f)
                .setIncludePad(false)
                .build()

        fun drawLayout(lay: StaticLayout, x: Float, firstCell: Int) {
            val cv = canvas ?: return
            for (i in 0 until lay.lineCount) {
                val c = firstCell + i
                if (c > lastCell) break
                cv.save()
                cv.translate(x, baseline(c) - lay.getLineBaseline(i))
                cv.clipRect(-step, lay.getLineTop(i).toFloat(), lay.width + step, lay.getLineBottom(i).toFloat())
                lay.draw(cv)
                cv.restore()
            }
        }

        // ---- 6 Distinct Paper Stocks, Rulings & 3D Binding Hardware ----

        fun drawPaperAndBinding(eyebrow: String) {
            val cv = canvas ?: return
            val fw = w.toFloat()
            val fh = h.toFloat()
            val spec = postTemplate(doc.templateId)
            val chosenLook = spec.looks.getOrNull(doc.lookIndex)
            val hasBgPhoto = !doc.backgroundPhotoUri.isNullOrBlank() && doc.backgroundPhotoOpacity > 0.01f
            val paperAlpha = if (hasBgPhoto) 218 else 255

            // 1. Base Paper Stock Fill (when in template background mode)
            if (doc.bgMode == BgMode.TEMPLATE) {
                val baseColor = parseColor(chosenLook?.bgHex ?: look.paperHex) ?: Color.parseColor(look.paperHex)
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(baseColor, paperAlpha)
                }
                cv.drawRect(0f, 0f, fw, fh, bgPaint)

                // Left gutter column tint
                val gutterColor = if (dark) {
                    Color.argb(65, 255, 255, 255)
                } else {
                    withAlpha(parseColor(look.gutterHex) ?: baseColor, if (hasBgPhoto) 180 else 255)
                }
                val marginX = fw * (look.leftFrac - 0.010f)
                val gutterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gutterColor }
                cv.drawRect(0f, 0f, marginX, fh, gutterPaint)
            }

            // 2. Paper-specific ruling geometry + 3D binding hardware
            when (look.kind) {
                PaperKind.SPIRAL_LEFT_NOTEBOOK -> drawSpiralLeftNotebook(cv, fw, fh)
                PaperKind.TOP_WIRE_LEGAL_PAD -> drawTopWireLegalPad(cv, fw, fh)
                PaperKind.CORNELL_GRAPH_GRID -> drawCornellGraphGrid(cv, fw, fh)
                PaperKind.CLIPBOARD_EXAM_SHEET -> drawClipboardExamSheet(cv, fw, fh)
                PaperKind.STITCHED_KRAFT_LEDGER -> drawStitchedKraftLedger(cv, fw, fh)
                PaperKind.TWIN_RING_DOT_MATRIX -> drawTwinRingDotMatrix(cv, fw, fh)
            }

            // 3. Top-right Eyebrow Subject/Chapter Stamp in the top header zone (takes 0 text lines)
            if (eyebrow.isNotBlank() && eyebrow != "IGNORED ABOVE TITLE") {
                drawTopEyebrowStamp(cv, eyebrow, fw, fh)
            }
        }

        /**
         * 1. SPIRAL_LEFT_NOTEBOOK (`study-cover`):
         * Archival cream college-ruled paper + double red margin line + 18 realistic 3D twisted twin-wire spiral rings along the left edge.
         */
        private fun drawSpiralLeftNotebook(cv: Canvas, fw: Float, fh: Float) {
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.ruleColor), if (dark) 75 else 115)
                strokeWidth = max(1.6f, unit * 0.0018f)
            }
            for (k in 0 until RULES) {
                val y = ruleY(k)
                cv.drawLine(fw * 0.022f, y, fw * 0.986f, y, rulePaint)
            }

            // Double vertical red margin rules
            val mx1 = fw * 0.044f
            val mx2 = fw * 0.0485f
            val marginPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.marginColor), if (dark) 165 else 190)
                strokeWidth = max(1.8f, unit * 0.0020f)
            }
            cv.drawLine(mx1, ruleY(0), mx1, ruleY(RULES - 1), marginPaint)
            marginPaint.alpha = if (dark) 105 else 125
            cv.drawLine(mx2, ruleY(0), mx2, ruleY(RULES - 1), marginPaint)

            // Left spine contact shadow
            val spineShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, fw * 0.036f, 0f,
                    intArrayOf(Color.argb(48, 0, 0, 0), Color.argb(0, 0, 0, 0)),
                    null, Shader.TileMode.CLAMP
                )
            }
            cv.drawRect(0f, 0f, fw * 0.036f, fh, spineShadow)

            // 18 Twisted Twin-Wire Spiral Rings punching through square holes along the left edge
            val ringCount = 18
            val firstY = fh * 0.048f
            val lastY = fh * 0.952f
            val pitch = (lastY - firstY) / (ringCount - 1)
            val holeW = fw * 0.014f
            val holeH = min(pitch * 0.34f, unit * 0.017f)
            val holeLeft = fw * 0.019f

            val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(34, 30, 28) }
            val holeRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1f, unit * 0.0012f)
                color = Color.argb(90, 120, 100, 80)
            }
            val wireShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(2.8f, unit * 0.0036f)
                color = Color.argb(65, 0, 0, 0)
            }
            val wireBase = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(3.0f, unit * 0.0036f)
                color = Color.rgb(71, 85, 105)
            }
            val wireChrome = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(1.8f, unit * 0.0021f)
                color = Color.rgb(203, 213, 225)
            }
            val wireSpec = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(1.0f, unit * 0.0011f)
                color = Color.argb(235, 255, 255, 255)
            }

            for (i in 0 until ringCount) {
                val cy = firstY + i * pitch
                val hr = RectF(holeLeft, cy - holeH * 0.5f, holeLeft + holeW, cy + holeH * 0.5f)
                cv.drawRoundRect(hr, holeH * 0.22f, holeH * 0.22f, holePaint)
                cv.drawRoundRect(hr, holeH * 0.22f, holeH * 0.22f, holeRim)

                // Twin twisted wires emerging from the hole and crossing over at the spine
                val spread = holeH * 0.27f
                val xIn = holeLeft + holeW * 0.48f
                val xEdge = -fw * 0.004f
                for (wIdx in -1..1 step 2) {
                    val yStart = cy + wIdx * spread
                    val yEnd = cy - wIdx * spread * 1.15f
                    val yCtrl = cy + wIdx * spread * 1.65f - pitch * 0.08f
                    val path = Path().apply {
                        moveTo(xEdge, yEnd)
                        quadTo(fw * 0.009f, yCtrl, xIn, yStart)
                    }
                    cv.save()
                    cv.translate(0f, unit * 0.0024f)
                    cv.drawPath(path, wireShadow)
                    cv.restore()
                    cv.drawPath(path, wireBase)
                    cv.drawPath(path, wireChrome)
                    cv.drawPath(path, wireSpec)
                }
            }
        }

        /**
         * 2. TOP_WIRE_LEGAL_PAD (`study-list`):
         * Canary yellow legal pad paper + double vertical red-orange legal margin + crimson leatherette stitched head-strip & top twisted wire loops.
         */
        private fun drawTopWireLegalPad(cv: Canvas, fw: Float, fh: Float) {
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.ruleColor), if (dark) 80 else 135)
                strokeWidth = max(1.6f, unit * 0.0018f)
            }
            for (k in 0 until RULES) {
                val y = ruleY(k)
                cv.drawLine(fw * 0.008f, y, fw * 0.992f, y, rulePaint)
            }

            // Double vertical red-orange legal pad margin lines
            val mx1 = fw * 0.036f
            val mx2 = fw * 0.041f
            val marginPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.marginColor), if (dark) 175 else 205)
                strokeWidth = max(1.9f, unit * 0.0021f)
            }
            cv.drawLine(mx1, ruleY(0), mx1, ruleY(RULES - 1), marginPaint)
            cv.drawLine(mx2, ruleY(0), mx2, ruleY(RULES - 1), marginPaint)

            // Crimson-brown leatherette head-strip across the top edge (y = 0..h * 0.026f)
            val headH = fh * 0.026f
            val headShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, headH, 0f, headH + fh * 0.010f,
                    intArrayOf(Color.argb(65, 60, 20, 10), Color.argb(0, 60, 20, 10)),
                    null, Shader.TileMode.CLAMP
                )
            }
            cv.drawRect(0f, headH, fw, headH + fh * 0.010f, headShadow)

            val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, headH,
                    intArrayOf(Color.rgb(108, 28, 24), Color.rgb(68, 16, 14)),
                    null, Shader.TileMode.CLAMP
                )
            }
            cv.drawRect(0f, 0f, fw, headH, headPaint)

            // Gold foil trim rule & saddle stitching along the leatherette strip
            val goldTrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(190, 245, 198, 105)
                strokeWidth = max(1.5f, unit * 0.0018f)
            }
            cv.drawLine(0f, headH - unit * 0.002f, fw, headH - unit * 0.002f, goldTrim)

            // Micro-perforation tear line right below the head-strip
            val perfPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(120, 140, 95, 45)
                strokeWidth = max(1.4f, unit * 0.0016f)
                pathEffect = DashPathEffect(floatArrayOf(unit * 0.006f, unit * 0.006f), 0f)
            }
            cv.drawLine(fw * 0.01f, headH + fh * 0.003f, fw * 0.99f, headH + fh * 0.003f, perfPaint)

            // Top twisted twin-wire spiral loops across the top edge
            val coilCount = 20
            val startX = fw * 0.045f
            val endX = fw * 0.955f
            val stepX = (endX - startX) / (coilCount - 1)
            val wireBase = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(2.4f, unit * 0.0028f)
                color = Color.rgb(180, 190, 205)
            }
            val wireHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(1.1f, unit * 0.0013f)
                color = Color.WHITE
            }
            val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(30, 10, 8) }
            for (i in 0 until coilCount) {
                val cx = startX + i * stepX
                val holeR = unit * 0.0032f
                cv.drawCircle(cx - holeR * 1.1f, headH * 0.68f, holeR, holePaint)
                cv.drawCircle(cx + holeR * 1.1f, headH * 0.68f, holeR, holePaint)
                cv.drawLine(cx - holeR * 1.1f, -unit * 0.002f, cx - holeR * 0.4f, headH * 0.68f, wireBase)
                cv.drawLine(cx + holeR * 1.1f, -unit * 0.002f, cx + holeR * 0.4f, headH * 0.68f, wireBase)
                cv.drawLine(cx - holeR * 1.0f, 0f, cx - holeR * 0.4f, headH * 0.58f, wireHighlight)
            }
        }

        /**
         * 3. CORNELL_GRAPH_GRID (`study-define`):
         * Full 2D 5mm Engineering Coordinate Graph Grid (minor sub-grid, cell grid, and 5x major grid lines) +
         * tinted Cornell cue column + 3-ring loose-leaf binder holes with reinforcement washers & 3D chrome rings.
         */
        private fun drawCornellGraphGrid(cv: Canvas, fw: Float, fh: Float) {
            val gridLeft = fw * 0.010f
            val gridRight = fw * 0.988f
            val gridTop = ruleY(0)
            val gridBottom = ruleY(RULES - 1)
            val cTone = tone(look.ruleColor)

            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(cTone, if (dark) 28 else 42)
                strokeWidth = max(1f, unit * 0.0010f)
            }
            val minorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(cTone, if (dark) 58 else 85)
                strokeWidth = max(1.3f, unit * 0.0014f)
            }
            val majorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(cTone, if (dark) 115 else 150)
                strokeWidth = max(2.0f, unit * 0.0022f)
            }

            // Horizontal coordinate lines (half-step sub-grid + cell rules + every 5th major rule)
            for (k in 0 until RULES) {
                val y = ruleY(k)
                if (k < RULES - 1) {
                    val midY = y + step * 0.5f
                    cv.drawLine(gridLeft, midY, gridRight, midY, subPaint)
                }
                cv.drawLine(gridLeft, y, gridRight, y, if (k % 5 == 0) majorPaint else minorPaint)
            }

            // Vertical coordinate lines matched to step square size
            val colStep = step
            var vx = fw * look.leftFrac - colStep
            var colIdx = -1
            while (vx <= gridRight + 1f) {
                if (vx >= gridLeft) {
                    cv.drawLine(vx, gridTop, vx, gridBottom, if (colIdx % 5 == 0) majorPaint else minorPaint)
                }
                val midX = vx + colStep * 0.5f
                if (midX in gridLeft..gridRight) {
                    cv.drawLine(midX, gridTop, midX, gridBottom, subPaint)
                }
                vx += colStep
                colIdx++
            }

            // Technical outer blueprint frame + Cornell vertical divider rule
            val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = withAlpha(tone(look.marginColor), if (dark) 160 else 195)
                strokeWidth = max(2.2f, unit * 0.0024f)
            }
            cv.drawRect(gridLeft, gridTop, gridRight, gridBottom, framePaint)
            val dividerX = fw * 0.046f
            cv.drawLine(dividerX, gridTop, dividerX, gridBottom, framePaint)

            // 3-Ring Loose-Leaf Punched Binder Holes & Chrome Rings along the left Cornell strip
            val holePositions = floatArrayOf(0.18f, 0.50f, 0.82f)
            val holeCx = fw * 0.025f
            val outerR = unit * 0.017f
            val innerR = unit * 0.0095f

            val washerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (dark) Color.argb(120, 148, 163, 184) else Color.rgb(226, 213, 188)
            }
            val washerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.2f, unit * 0.0014f)
                color = Color.argb(130, 140, 120, 95)
            }
            val punchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (dark) Color.rgb(8, 12, 20) else Color.rgb(36, 44, 54)
            }
            val ringShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(4.2f, unit * 0.0052f)
                color = Color.argb(70, 0, 0, 0)
            }
            val ringBase = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(4.0f, unit * 0.0048f)
                color = Color.rgb(100, 116, 139)
            }
            val ringHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(1.6f, unit * 0.0020f)
                color = Color.rgb(241, 245, 249)
            }

            for (yf in holePositions) {
                val hy = fh * yf
                cv.drawCircle(holeCx, hy, outerR, washerPaint)
                cv.drawCircle(holeCx, hy, outerR, washerBorder)
                cv.drawCircle(holeCx, hy, innerR, punchPaint)

                // Curved 3D metallic binder ring hooking from left edge into the hole
                val ringRect = RectF(-fw * 0.018f, hy - innerR * 0.85f, holeCx + innerR * 0.25f, hy + innerR * 0.85f)
                cv.save()
                cv.translate(0f, unit * 0.0025f)
                cv.drawArc(ringRect, -70f, 145f, false, ringShadow)
                cv.restore()
                cv.drawArc(ringRect, -70f, 145f, false, ringBase)
                cv.drawArc(ringRect, -62f, 125f, false, ringHighlight)
            }
        }

        /**
         * 4. CLIPBOARD_EXAM_SHEET (`study-checklist`):
         * Botanical sage-mint paper + alternating zebra bands on even rows + top metallic clipboard clamp + corner washi tape.
         */
        private fun drawClipboardExamSheet(cv: Canvas, fw: Float, fh: Float) {
            // Subtle alternating zebra row bands for rapid eye tracking across dense exam checklists
            val zebraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (dark) Color.argb(26, 74, 222, 128) else Color.argb(115, 222, 241, 228)
            }
            for (c in 1..lastCell) {
                if (c % 2 == 1) {
                    cv.drawRect(fw * 0.038f, ruleY(c), fw * 0.988f, ruleY(c + 1), zebraPaint)
                }
            }

            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.ruleColor), if (dark) 80 else 125)
                strokeWidth = max(1.5f, unit * 0.0017f)
            }
            for (k in 0 until RULES) {
                val y = ruleY(k)
                cv.drawLine(fw * 0.010f, y, fw * 0.990f, y, rulePaint)
            }

            // Vertical dashed tear-perforation margin line
            val mx = fw * 0.038f
            val dashMargin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.marginColor), if (dark) 165 else 185)
                strokeWidth = max(1.8f, unit * 0.0020f)
                pathEffect = DashPathEffect(floatArrayOf(unit * 0.010f, unit * 0.006f), 0f)
            }
            cv.drawLine(mx, ruleY(0), mx, ruleY(RULES - 1), dashMargin)

            // Angled translucent amber/terracotta washi tape at top-left corner
            val tapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(155, 245, 178, 86)
            }
            val tapeStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1f, unit * 0.0012f)
                color = Color.argb(120, 194, 110, 32)
            }
            cv.save()
            cv.rotate(-28f, fw * 0.045f, fh * 0.022f)
            val tlTape = RectF(-fw * 0.01f, fh * 0.008f, fw * 0.11f, fh * 0.030f)
            cv.drawRoundRect(tlTape, unit * 0.003f, unit * 0.003f, tapePaint)
            cv.drawRoundRect(tlTape, unit * 0.003f, unit * 0.003f, tapeStroke)
            cv.restore()

            // Top-center brushed metallic clipboard clamp (x = 0.34f..0.66f, y = 0..h * 0.026f)
            val clipLeft = fw * 0.35f
            val clipRight = fw * 0.65f
            val clipBottom = fh * 0.025f
            val r = unit * 0.008f

            val clipShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(55, 0, 0, 0) }
            cv.drawRoundRect(RectF(clipLeft, -r, clipRight, clipBottom + unit * 0.0035f), r, r, clipShadow)

            val clipBody = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, clipBottom,
                    intArrayOf(Color.rgb(226, 232, 240), Color.rgb(148, 163, 184), Color.rgb(203, 213, 225)),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            val clipRect = RectF(clipLeft, -r, clipRight, clipBottom)
            cv.drawRoundRect(clipRect, r, r, clipBody)

            val clipRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.5f, unit * 0.0018f)
                color = Color.rgb(100, 116, 139)
            }
            cv.drawRoundRect(clipRect, r, r, clipRim)

            // Twin brass rivets on the clipboard clamp
            val rivetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(71, 85, 105) }
            val rivetSpec = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            val rivetR = unit * 0.0035f
            for (rx in floatArrayOf(clipLeft + fw * 0.035f, clipRight - fw * 0.035f)) {
                val ry = clipBottom * 0.52f
                cv.drawCircle(rx, ry, rivetR, rivetPaint)
                cv.drawCircle(rx - rivetR * 0.25f, ry - rivetR * 0.25f, rivetR * 0.38f, rivetSpec)
            }
        }

        /**
         * 5. STITCHED_KRAFT_LEDGER (`study-table`):
         * Warm manila ledger stock + bicolor double margin rules + top saddle-stitched kraft cloth header tape with brass grommets.
         */
        private fun drawStitchedKraftLedger(cv: Canvas, fw: Float, fh: Float) {
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.ruleColor), if (dark) 75 else 125)
                strokeWidth = max(1.5f, unit * 0.0017f)
            }
            for (k in 0 until RULES) {
                val y = ruleY(k)
                cv.drawLine(fw * 0.010f, y, fw * 0.990f, y, rulePaint)
            }

            // Ruler column ticks along the top and bottom rules
            val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.ruleColor), if (dark) 120 else 175)
                strokeWidth = max(1.3f, unit * 0.0015f)
            }
            val topY = ruleY(0)
            val botY = ruleY(RULES - 1)
            for (t in 1..18) {
                val tx = fw * (0.048f + t * 0.05f)
                if (tx < fw * 0.98f) {
                    val tickH = if (t % 2 == 0) step * 0.22f else step * 0.12f
                    cv.drawLine(tx, topY, tx, topY + tickH, tickPaint)
                    cv.drawLine(tx, botY - tickH, tx, botY, tickPaint)
                }
            }

            // Classic accounting bicolor double vertical margin rules (crimson + navy)
            val mx1 = fw * 0.037f
            val mx2 = fw * 0.0415f
            val redMargin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.marginColor), if (dark) 175 else 200)
                strokeWidth = max(1.8f, unit * 0.0020f)
            }
            val navyMargin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(NAVY), if (dark) 155 else 175)
                strokeWidth = max(1.6f, unit * 0.0018f)
            }
            cv.drawLine(mx1, topY, mx1, botY, redMargin)
            cv.drawLine(mx2, topY, mx2, botY, navyMargin)

            // Top Kraft Bookbinding Cloth Strip (y = 0..h * 0.026f)
            val stripH = fh * 0.026f
            val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, stripH,
                    intArrayOf(Color.rgb(92, 64, 44), Color.rgb(66, 45, 30)),
                    null, Shader.TileMode.CLAMP
                )
            }
            cv.drawRect(0f, 0f, fw, stripH, stripPaint)

            // Saddle-stitch dashed cream sewing thread across the kraft header tape
            val stitchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(215, 245, 232, 208)
                strokeWidth = max(1.8f, unit * 0.0020f)
                strokeCap = Paint.Cap.ROUND
                pathEffect = DashPathEffect(floatArrayOf(unit * 0.011f, unit * 0.007f), 0f)
            }
            cv.drawLine(fw * 0.03f, stripH * 0.52f, fw * 0.97f, stripH * 0.52f, stitchPaint)

            // Brass grommet eyelets at left & right of the binding strip
            val grommetOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(217, 167, 74) }
            val grommetInner = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(38, 26, 18) }
            val grommetRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.2f, unit * 0.0013f)
                color = Color.rgb(254, 240, 188)
            }
            val gR = min(stripH * 0.34f, unit * 0.007f)
            for (gx in floatArrayOf(fw * 0.09f, fw * 0.24f)) {
                val gy = stripH * 0.52f
                cv.drawCircle(gx, gy, gR, grommetOuter)
                cv.drawCircle(gx, gy, gR * 0.85f, grommetRim)
                cv.drawCircle(gx, gy, gR * 0.48f, grommetInner)
            }
        }

        /**
         * 6. TWIN_RING_DOT_MATRIX (`study-mnemonic`):
         * Lavender dot-matrix + ruled flip-pad + bold violet left accent rail + grouped top Wire-O twin-ring clusters.
         */
        private fun drawTwinRingDotMatrix(cv: Canvas, fw: Float, fh: Float) {
            val cTone = tone(look.ruleColor)
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(cTone, if (dark) 65 else 98)
                strokeWidth = max(1.4f, unit * 0.0015f)
            }
            for (k in 0 until RULES) {
                val y = ruleY(k)
                cv.drawLine(fw * 0.012f, y, fw * 0.988f, y, rulePaint)
            }

            // Isometric Dot-Matrix Grid across the page
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.marginColor), if (dark) 95 else 115)
            }
            val dotR = max(1.3f, unit * 0.0016f)
            val dotStepX = step * 0.75f
            for (k in 0 until RULES - 1) {
                val midY = ruleY(k) + step * 0.5f
                var dx = fw * look.leftFrac
                while (dx <= fw * 0.98f) {
                    cv.drawCircle(dx, midY, dotR, dotPaint)
                    dx += dotStepX
                }
            }

            // Bold violet vertical accent rail on the left
            val railX = fw * 0.038f
            val railPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tone(look.marginColor), if (dark) 190 else 210)
                strokeWidth = max(2.6f, unit * 0.0028f)
            }
            cv.drawLine(railX, ruleY(0), railX, ruleY(RULES - 1), railPaint)

            // Grouped Top Twin-Ring Wire-O Flip-Pad Binding (5 clusters of 3 twin-wire pairs along top edge)
            val slotY = fh * 0.017f
            val slotH = fh * 0.010f
            val slotW = fw * 0.015f
            val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(34, 24, 52) }
            val wireShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(2.8f, unit * 0.0034f)
                color = Color.argb(65, 0, 0, 0)
            }
            val wireDark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(2.8f, unit * 0.0034f)
                color = Color.rgb(76, 62, 108)
            }
            val wireChrome = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(1.4f, unit * 0.0017f)
                color = Color.rgb(226, 218, 248)
            }

            val clusterCenters = floatArrayOf(0.11f, 0.27f, 0.43f, 0.59f, 0.75f)
            val pairSpacing = fw * 0.028f
            for (cc in clusterCenters) {
                for (p in -1..1) {
                    val cx = fw * cc + p * pairSpacing
                    val sr = RectF(cx - slotW * 0.5f, slotY, cx + slotW * 0.5f, slotY + slotH)
                    cv.drawRoundRect(sr, slotH * 0.3f, slotH * 0.3f, holePaint)

                    val spread = slotW * 0.26f
                    for (side in -1..1 step 2) {
                        val wx = cx + side * spread
                        cv.drawLine(wx + unit * 0.0015f, -unit * 0.003f, wx + unit * 0.0015f, slotY + slotH * 0.62f, wireShadow)
                        cv.drawLine(wx, -unit * 0.003f, wx, slotY + slotH * 0.62f, wireDark)
                        cv.drawLine(wx - unit * 0.0005f, 0f, wx - unit * 0.0005f, slotY + slotH * 0.48f, wireChrome)
                    }
                }
            }
        }

        /**
         * Draws a compact subject/chapter Eyebrow badge in the top-right header margin above ruleY(0),
         * so it never consumes a text line or collides with the main headline.
         */
        private fun drawTopEyebrowStamp(cv: Canvas, raw: String, fw: Float, fh: Float) {
            val label = raw.trim().uppercase()
            if (label.isEmpty()) return
            val stampColor = tone(look.headRule)
            val textSize = min(fh * 0.0155f, step * 0.44f)
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
                this.textSize = textSize
                letterSpacing = 0.06f
                color = if (look.kind == PaperKind.TOP_WIRE_LEGAL_PAD || look.kind == PaperKind.STITCHED_KRAFT_LEDGER) {
                    Color.rgb(255, 243, 214)
                } else {
                    stampColor
                }
            }
            val maxW = fw * 0.42f
            var shown = label
            while (tp.measureText(shown) > maxW && shown.length > 6) {
                shown = shown.dropLast(2).trimEnd() + "…"
            }
            val tw = tp.measureText(shown)
            val padX = textSize * 0.55f
            val pillH = textSize * 1.38f
            val right = fw * 0.978f
            val leftX = right - tw - padX * 2f
            val centerY = fh * (FIRST * 0.52f)
            val pillRect = RectF(leftX, centerY - pillH * 0.5f, right, centerY + pillH * 0.5f)

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (look.kind == PaperKind.TOP_WIRE_LEGAL_PAD || look.kind == PaperKind.STITCHED_KRAFT_LEDGER) {
                    Color.argb(175, 28, 12, 8)
                } else {
                    withAlpha(stampColor, if (dark) 48 else 28)
                }
            }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.2f, unit * 0.0014f)
                color = if (look.kind == PaperKind.TOP_WIRE_LEGAL_PAD || look.kind == PaperKind.STITCHED_KRAFT_LEDGER) {
                    Color.argb(185, 245, 198, 105)
                } else {
                    withAlpha(stampColor, 150)
                }
            }
            cv.drawRoundRect(pillRect, pillH * 0.35f, pillH * 0.35f, fillPaint)
            cv.drawRoundRect(pillRect, pillH * 0.35f, pillH * 0.35f, strokePaint)
            val fm = tp.fontMetrics
            val baseY = centerY - (fm.ascent + fm.descent) * 0.5f
            cv.drawText(shown, leftX + padX, baseY, tp)
        }

        /**
         * Title / section heading with template-specific banner framing (highlighter strip on spiral cover,
         * blueprint title block on Cornell grid, tinted header ribbon on exam/ledger/mnemonic).
         */
        fun heading(
            slot: String,
            raw: String,
            scale: Float,
            inkColor: Int,
            cells: Int,
            underline: Float,
            underlineColor: Int? = null,
            caps: Boolean = false,
            spacing: Float = 0f,
            isMainTitle: Boolean = false
        ) {
            if (raw.isBlank()) return
            if (cell + cells - 1 > lastCell) {
                miss(slot, raw)
                cell = lastCell + 1
                return
            }
            val own = doc.slotStyles[slot]
            val ink = parseColor(own?.colorHex) ?: userInk ?: tone(inkColor)
            var size = step * scale * doc.textScale.coerceIn(0.6f, 1.8f) * (doc.slotStyles[slot]?.scale ?: 1f)
            val text = styled(slot, if (caps) raw.uppercase() else raw, false)
            val avail = room(cell, width)
            val p = paint(true, size, ink, slot)
            p.letterSpacing = spacing
            val minSize = size * 0.45f
            while (p.measureText(text, 0, text.length) > avail && size > minSize) {
                size *= 0.94f
                p.textSize = size
            }
            val lay = layout(text, p, avail.toInt())
            val lines = lay.lineCount
            val used = max(cells, lines)
            if (cell + used - 1 > lastCell) {
                miss(slot, raw)
                cell = lastCell + 1
                return
            }
            val first = cell + (used - lines)
            val ruleCol = underlineColor?.let { tone(it) } ?: ink
            val textW = (0 until lines).maxOfOrNull { lay.getLineWidth(it) } ?: avail

            // Template-specific Main Title Banner decoration (drawn behind the title text)
            if (isMainTitle && canvas != null) {
                val topY = ruleY(cell) + step * 0.08f
                val botY = ruleY(cell + used) - step * 0.06f
                when (look.kind) {
                    PaperKind.SPIRAL_LEFT_NOTEBOOK -> {
                        // Warm angled yellow-gold highlighter marker wash behind the chapter title
                        val hlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = if (dark) Color.argb(65, 250, 204, 21) else Color.argb(145, 253, 230, 138)
                        }
                        val hlW = min(avail, textW + step * 0.55f)
                        val hlTop = ruleY(first) + step * 0.14f
                        canvas.drawRoundRect(
                            RectF(left - step * 0.12f, hlTop, left + hlW, botY - step * 0.04f),
                            step * 0.25f, step * 0.25f, hlPaint
                        )
                    }
                    PaperKind.CORNELL_GRAPH_GRID -> {
                        // Engineering Blueprint Title Block Box
                        val boxFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = withAlpha(ruleCol, if (dark) 38 else 24)
                        }
                        val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            strokeWidth = max(2f, step * 0.055f)
                            color = withAlpha(ruleCol, 180)
                        }
                        val boxRect = RectF(left - step * 0.12f, topY, left + avail, botY)
                        canvas.drawRect(boxRect, boxFill)
                        canvas.drawRect(boxRect, boxStroke)
                    }
                    PaperKind.CLIPBOARD_EXAM_SHEET, PaperKind.TWIN_RING_DOT_MATRIX -> {
                        // Tinted rounded header pill bar with left accent stripe
                        val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = withAlpha(ruleCol, if (dark) 36 else 22)
                        }
                        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ruleCol }
                        val rect = RectF(left - step * 0.08f, topY, left + avail, botY)
                        canvas.drawRoundRect(rect, step * 0.20f, step * 0.20f, pillFill)
                        canvas.drawRoundRect(
                            RectF(rect.left, rect.top, rect.left + step * 0.14f, rect.bottom),
                            step * 0.08f, step * 0.08f, barPaint
                        )
                    }
                    PaperKind.STITCHED_KRAFT_LEDGER -> {
                        // Warm ledger header band
                        val bandFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = if (dark) Color.argb(35, 245, 158, 11) else Color.argb(95, 232, 218, 195)
                        }
                        canvas.drawRect(left - step * 0.10f, topY, left + avail, botY, bandFill)
                    }
                    PaperKind.TOP_WIRE_LEGAL_PAD -> Unit
                }
            }

            val titleOffsetX = if (isMainTitle && (look.kind == PaperKind.CLIPBOARD_EXAM_SHEET || look.kind == PaperKind.TWIN_RING_DOT_MATRIX)) {
                left + step * 0.22f
            } else {
                left
            }
            drawLayout(lay, titleOffsetX, first)

            if (underline > 0f && canvas != null) {
                val u = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ruleCol
                    alpha = 220
                    strokeWidth = step * underline
                    strokeCap = Paint.Cap.ROUND
                }
                val y = ruleY(first + lines) - step * 0.11f
                val len = if (isMainTitle && (look.kind == PaperKind.TOP_WIRE_LEGAL_PAD || look.kind == PaperKind.STITCHED_KRAFT_LEDGER)) {
                    avail
                } else {
                    min(avail, textW + step * 0.35f)
                }
                canvas.drawLine(left, y, left + len, y, u)
                if (isMainTitle && (look.kind == PaperKind.SPIRAL_LEFT_NOTEBOOK || look.kind == PaperKind.TOP_WIRE_LEGAL_PAD || look.kind == PaperKind.STITCHED_KRAFT_LEDGER)) {
                    u.strokeWidth = step * underline * 0.45f
                    u.alpha = 155
                    canvas.drawLine(left, y + step * 0.09f, left + len, y + step * 0.09f, u)
                }
            }
            cell += used
        }

        /**
         * Renders the NUMBER slot (e.g. mnemonic acronym "SQ3R") as tactile 3D keycap tiles on `study-mnemonic`
         * or a bold accented badge strip on other study sheets.
         */
        fun acronymHeading(raw: String, inkColor: Int) {
            val clean = raw.trim()
            if (clean.isEmpty()) return
            val cells = 2
            if (cell + cells - 1 > lastCell) {
                miss(PostSlots.NUMBER, raw)
                cell = lastCell + 1
                return
            }
            if (clean.length > 10 || look.kind != PaperKind.TWIN_RING_DOT_MATRIX) {
                heading(PostSlots.NUMBER, clean, 1.42f, inkColor, cells, 0f)
                return
            }
            if (canvas != null) {
                val accent = tone(inkColor)
                val tileH = step * 1.48f
                val tileW = min(step * 1.38f, (width - step * 0.4f) / clean.length.coerceAtLeast(1) - step * 0.16f)
                val gap = step * 0.18f
                val topY = ruleY(cell) + (step * 2f - tileH) * 0.5f
                val radius = step * 0.24f

                val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(accent, if (dark) 95 else 75)
                }
                val tileFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, topY, 0f, topY + tileH,
                        intArrayOf(accent, Color.rgb(
                            (Color.red(accent) * 0.78f).toInt(),
                            (Color.green(accent) * 0.78f).toInt(),
                            (Color.blue(accent) * 0.85f).toInt()
                        )),
                        null, Shader.TileMode.CLAMP
                    )
                }
                val tileRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = max(1.6f, step * 0.045f)
                    color = Color.argb(180, 255, 255, 255)
                }
                val letterPaint = paint(true, tileH * 0.64f, Color.WHITE, PostSlots.NUMBER).apply {
                    textAlign = Paint.Align.CENTER
                }
                val fm = letterPaint.fontMetrics

                var curX = left
                for (ch in clean) {
                    val r = RectF(curX, topY, curX + tileW, topY + tileH)
                    val sr = RectF(curX, topY + step * 0.09f, curX + tileW, topY + tileH + step * 0.09f)
                    canvas.drawRoundRect(sr, radius, radius, shadowPaint)
                    canvas.drawRoundRect(r, radius, radius, tileFill)
                    canvas.drawRoundRect(r, radius, radius, tileRim)
                    val baseY = r.centerY() - (fm.ascent + fm.descent) * 0.5f
                    canvas.drawText(ch.toString(), r.centerX(), baseY, letterPaint)
                    curX += tileW + gap
                }
            }
            cell += cells
        }

        /**
         * One row: an optional marker (tactile checkbox on exam sheet, numbered pill badge on legal pad,
         * or bullet dot/symbol), then the text wrapped over as many cells as it needs, with a hanging indent.
         */
        fun item(slot: String, marker: String, raw: String, level: Int, markerColor: Int, ink: Int, bold: Boolean = false) {
            if (full()) {
                miss(slot, raw)
                return
            }
            val size = bodyPx(slot)
            val nest = level * size * 0.9f
            val x0 = left + nest
            val digits = marker.firstOrNull()?.isDigit() == true
            val isCheck = marker == "✓" || marker == "✔" || marker == "☑" || marker == "☐"
            val indent = when {
                marker.isEmpty() -> 0f
                digits -> size * 1.95f
                isCheck -> size * 1.38f
                else -> size * 1.2f
            }
            val avail = room(cell, width - nest) - indent
            val lay = layout(styled(slot, raw.ifEmpty { " " }), paint(bold, size, ink, slot), avail.toInt())
            val need = lay.lineCount
            if (cell + need - 1 > lastCell) {
                miss(slot, raw)
                cell = lastCell + 1
                return
            }
            if (canvas != null) {
                val mCol = tone(markerColor)
                if (isCheck) {
                    // Tactile rounded-square checkbox + crisp hand-drawn vector checkmark
                    val boxS = size * 0.72f
                    val boxTop = baseline(cell) - boxS * 0.86f
                    val boxRect = RectF(x0 + size * 0.06f, boxTop, x0 + size * 0.06f + boxS, boxTop + boxS)
                    val boxR = boxS * 0.22f
                    val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = withAlpha(mCol, if (dark) 48 else 32)
                    }
                    val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = max(1.8f, size * 0.075f)
                        color = mCol
                    }
                    canvas.drawRoundRect(boxRect, boxR, boxR, fillP)
                    canvas.drawRoundRect(boxRect, boxR, boxR, strokeP)

                    if (marker != "☐") {
                        val checkPath = Path().apply {
                            moveTo(boxRect.left + boxS * 0.22f, boxRect.top + boxS * 0.54f)
                            lineTo(boxRect.left + boxS * 0.44f, boxRect.top + boxS * 0.76f)
                            lineTo(boxRect.left + boxS * 0.88f, boxRect.top + boxS * 0.16f)
                        }
                        val checkP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            strokeCap = Paint.Cap.ROUND
                            strokeJoin = Paint.Join.ROUND
                            strokeWidth = max(2.2f, size * 0.105f)
                            color = mCol
                        }
                        canvas.drawPath(checkPath, checkP)
                    }
                } else if (digits && level == 0 && marker.length <= 3) {
                    // Numbered pill badge (e.g. "1", "2", "3")
                    val cleanNum = marker.trimEnd('.', ')')
                    val badgeH = size * 0.82f
                    val badgeW = max(badgeH, size * (0.55f + cleanNum.length * 0.36f))
                    val badgeTop = baseline(cell) - badgeH * 0.84f
                    val badgeRect = RectF(x0, badgeTop, x0 + badgeW, badgeTop + badgeH)
                    val pillP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = mCol }
                    canvas.drawRoundRect(badgeRect, badgeH * 0.35f, badgeH * 0.35f, pillP)
                    val numP = paint(true, size * 0.72f, if (dark) Color.rgb(15, 23, 42) else Color.WHITE, slot).apply {
                        textAlign = Paint.Align.CENTER
                    }
                    val fm = numP.fontMetrics
                    val numBase = badgeRect.centerY() - (fm.ascent + fm.descent) * 0.5f
                    canvas.drawText(cleanNum, badgeRect.centerX(), numBase, numP)
                } else if (marker == "•") {
                    val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = mCol }
                    if (look.kind == PaperKind.CORNELL_GRAPH_GRID || look.kind == PaperKind.TWIN_RING_DOT_MATRIX) {
                        val s = size * 0.14f
                        val cx = x0 + size * 0.32f
                        val cy = baseline(cell) - size * 0.30f
                        canvas.drawRoundRect(RectF(cx - s, cy - s, cx + s, cy + s), s * 0.4f, s * 0.4f, dot)
                    } else {
                        canvas.drawCircle(x0 + size * 0.32f, baseline(cell) - size * 0.30f, size * 0.135f, dot)
                    }
                } else if (marker.isNotEmpty()) {
                    canvas.drawText(marker, x0, baseline(cell), paint(true, size, mCol, slot))
                }
            }
            drawLayout(lay, x0 + indent, cell)
            cell += need
        }

        fun callout(slot: String, raw: String, warn: Boolean) {
            if (full()) {
                miss(slot, raw)
                return
            }
            val bar = tone(if (warn) RED else GREEN)
            val size = bodyPx(slot)
            val pad = size * 0.55f
            val indent = size * 1.4f
            val avail = room(cell, width) - pad - indent - size * 0.2f
            val lay = layout(styled(slot, raw), paint(true, size, bodyInk, slot), avail.toInt())
            val need = lay.lineCount
            if (cell + need - 1 > lastCell) {
                miss(slot, raw)
                cell = lastCell + 1
                return
            }
            if (canvas != null) {
                val top = ruleY(cell) + step * 0.08f
                val bottom = ruleY(cell + need) - step * 0.08f
                val fill = Paint(Paint.ANTI_ALIAS_FLAG)
                fill.color = Color.argb(42, Color.red(bar), Color.green(bar), Color.blue(bar))
                canvas.drawRoundRect(RectF(left, top, left + width, bottom), step * 0.16f, step * 0.16f, fill)
                val edge = Paint(Paint.ANTI_ALIAS_FLAG)
                edge.color = bar
                canvas.drawRoundRect(RectF(left, top, left + size * 0.15f, bottom), step * 0.08f, step * 0.08f, edge)
                canvas.drawText(if (warn) "!" else "★", left + pad, baseline(cell), paint(true, size, bar, slot))
            }
            drawLayout(lay, left + pad + indent, cell)
            cell += need
        }

        fun keyPoint(slot: String, raw: String) {
            if (full()) {
                miss(slot, raw)
                return
            }
            var label = "Key Point"
            var body = raw.trim()
            val bar = body.indexOf(" | ")
            if (bar in 1..30) {
                label = body.substring(0, bar).trim()
                body = body.substring(bar + 3).trim()
            }
            val green = tone(GREEN)
            val size = bodyPx(slot)
            val pad = size * 0.6f
            val avail = room(cell, width) - pad * 2
            val lay = layout(styled(slot, body.ifEmpty { " " }), paint(false, size, bodyInk, slot), avail.toInt())
            val need = 1 + lay.lineCount
            if (cell + need - 1 > lastCell) {
                miss(slot, raw)
                cell = lastCell + 1
                return
            }
            if (canvas != null) {
                val top = ruleY(cell) + step * 0.06f
                val bottom = ruleY(cell + need) - step * 0.06f
                val radius = step * 0.28f
                val fill = Paint(Paint.ANTI_ALIAS_FLAG)
                fill.color = Color.argb(34, Color.red(green), Color.green(green), Color.blue(green))
                canvas.drawRoundRect(left, top, left + width, bottom, radius, radius, fill)
                val edge = Paint(Paint.ANTI_ALIAS_FLAG)
                edge.style = Paint.Style.STROKE
                edge.color = green
                edge.strokeWidth = max(2.5f, step * 0.07f)
                canvas.drawRoundRect(left, top, left + width, bottom, radius, radius, edge)
                canvas.drawText("★ " + label, left + pad, baseline(cell), paint(true, size, green, slot))
            }
            drawLayout(lay, left + pad, cell + 1)
            cell += need
        }

        fun math(slot: String, latex: String) {
            if (full()) {
                miss(slot, "formula " + latex)
                return
            }
            val own = doc.slotStyles[slot]
            val size = bodyPx(slot) * 1.16f
            val ink = parseColor(own?.colorHex) ?: tone(FORMULA)
            val usable = room(cell, width)
            val avail = max(usable - size * 0.9f, size * 4f)
            val boxes = PostTex.typeset(latex, size, ink, avail)
            if (boxes == null || boxes.isEmpty()) {
                item(slot, "", DOLLAR + latex.replace('\n', ' ').trim() + DOLLAR, 0, look.marker, bodyInk)
                return
            }
            val scales = ArrayList<Float>()
            val heights = ArrayList<Int>()
            var need = 0
            for (b in boxes) {
                val k = if (b.w > avail && b.w > 0f) avail / b.w else 1f
                val cells = max(1, ceil(((b.asc + b.desc) * k + step * 0.2f) / step).toInt())
                scales.add(k)
                heights.add(cells)
                need += cells
            }
            if (cell + need - 1 > lastCell) {
                miss(slot, "formula " + latex)
                cell = lastCell + 1
                return
            }
            if (canvas != null) {
                val panel = Paint(Paint.ANTI_ALIAS_FLAG)
                panel.color = Color.argb(26, Color.red(ink), Color.green(ink), Color.blue(ink))
                val radius = step * 0.28f
                canvas.drawRoundRect(left, ruleY(cell) + step * 0.06f, left + usable, ruleY(cell + need) - step * 0.06f, radius, radius, panel)
                var c0 = cell
                for ((n, b) in boxes.withIndex()) {
                    val k = scales[n]
                    val cells = heights[n]
                    val mid = (ruleY(c0) + ruleY(c0 + cells)) / 2f
                    val base = mid + (b.asc - b.desc) * k / 2f
                    val x = left + (usable - b.w * k) / 2f
                    canvas.save()
                    canvas.translate(x, base)
                    canvas.scale(k, k)
                    b.draw(canvas, 0f, 0f)
                    canvas.restore()
                    c0 += cells
                }
            }
            cell += need
        }

        fun table(slot: String, rows: List<List<String>>) {
            if (rows.isEmpty()) return
            if (full()) {
                miss(slot, rows[0].firstOrNull().orEmpty(), rows.size)
                return
            }
            val columns = max(1, rows.maxOf { it.size })
            val colFactor = when {
                columns >= 7 -> 0.64f
                columns >= 5 -> 0.75f
                columns == 4 -> 0.85f
                else -> 0.94f
            }
            val size = max(step * 0.48f, bodyPx(slot) * colFactor)
            val padX = size * (if (columns >= 5) 0.18f else 0.28f)
            val usable = room(cell, width)
            val weights = FloatArray(columns) { c ->
                val longest = rows.maxOf { r -> r.getOrElse(c) { "" }.length }
                max(4f, min(32f, longest.toFloat()))
            }
            val total = max(1f, weights.sum())
            val minColW = usable / max(2f, columns * 1.65f)
            val widths = FloatArray(columns) { max(minColW, usable * weights[it] / total) }
            val fitScaleW = usable / max(1f, widths.sum())
            for (c in widths.indices) widths[c] *= fitScaleW

            val tableAccent = if (look.kind == PaperKind.STITCHED_KRAFT_LEDGER) tone(AMBER_BROWN) else tone(BLUE)
            val laid = ArrayList<Pair<List<StaticLayout>, Int>>()
            for ((r, row) in rows.withIndex()) {
                val header = r == 0
                val lays = (0 until columns).map { c ->
                    val ink = if (header) tone(look.headMain) else if (c == 0) tone(look.marker) else bodyInk
                    val cellText = styled(slot, row.getOrElse(c) { "" }.ifEmpty { " " })
                    val cellAvail = max(1, (widths[c] - padX * 2).toInt())
                    var cellPaint = paint(header || c == 0, size, ink, slot)
                    val maxWord = cellText.toString().split(' ').maxOfOrNull { cellPaint.measureText(it) } ?: 0f
                    if (maxWord > cellAvail && size > step * 0.46f) {
                        val shrunk = max(step * 0.46f, size * (cellAvail / maxWord).coerceIn(0.68f, 1f))
                        cellPaint = paint(header || c == 0, shrunk, ink, slot)
                    }
                    layout(cellText, cellPaint, cellAvail)
                }
                laid.add(lays to max(1, lays.maxOf { it.lineCount }))
            }

            var used = 0
            var partial = false
            val shown = ArrayList<Pair<List<StaticLayout>, Int>>()
            for ((index, row) in laid.withIndex()) {
                if (cell + used + row.second - 1 > lastCell) {
                    miss(slot, rows[index].firstOrNull().orEmpty(), laid.size - index)
                    partial = true
                    break
                }
                used += row.second
                shown.add(row)
            }
            if (shown.isEmpty()) {
                cell = lastCell + 1
                return
            }

            if (canvas != null) {
                val top = ruleY(cell)
                val bottom = ruleY(cell + used)
                val right = left + usable

                // Header fill + alternating zebra data row fills
                val headFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(if (dark) 62 else 48, Color.red(tableAccent), Color.green(tableAccent), Color.blue(tableAccent))
                }
                canvas.drawRect(left, top, right, ruleY(cell + shown[0].second), headFill)

                val zebraFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(if (dark) 22 else 18, Color.red(tableAccent), Color.green(tableAccent), Color.blue(tableAccent))
                }
                var zCell = cell + shown[0].second
                for (rIdx in 1 until shown.size) {
                    val rH = shown[rIdx].second
                    if (rIdx % 2 == 0) {
                        canvas.drawRect(left, ruleY(zCell), right, ruleY(zCell + rH), zebraFill)
                    }
                    zCell += rH
                }

                val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = tableAccent
                    strokeWidth = max(2f, step * 0.052f)
                    strokeCap = Paint.Cap.SQUARE
                }
                var rowCell = cell
                canvas.drawLine(left, top, right, top, line)
                for ((rIdx, row) in shown.withIndex()) {
                    rowCell += row.second
                    line.strokeWidth = if (rIdx == 0 || rIdx == shown.lastIndex) max(2.4f, step * 0.065f) else max(1.6f, step * 0.042f)
                    canvas.drawLine(left, ruleY(rowCell), right, ruleY(rowCell), line)
                }
                line.strokeWidth = max(1.8f, step * 0.048f)
                var x = left
                canvas.drawLine(x, top, x, bottom, line)
                for (c in 0 until columns) {
                    x += widths[c]
                    canvas.drawLine(x, top, x, bottom, line)
                }

                rowCell = cell
                for (row in shown) {
                    var cx = left
                    for (c in 0 until columns) {
                        drawLayout(row.first[c], cx + padX, rowCell)
                        cx += widths[c]
                    }
                    rowCell += row.second
                }
            }
            cell += used
            if (partial) cell = lastCell + 1
        }
    }

    fun draw(context: Context, canvas: Canvas, doc: PostDoc, w: Int, h: Int, slots: Set<String>, brand: PostBrand = PostBrand()): List<String> =
        drawFit(context, canvas, doc, w, h, slots, brand).slots

    fun measure(context: Context, doc: PostDoc, brand: PostBrand = PostBrand()): Fit {
        val w = doc.size.width
        val h = doc.size.height
        val slots = postTemplate(doc.templateId).layout(doc.size).slots
            .filter { it.literal == null }
            .map { it.slot }
            .toSet()
        return drawFit(context, null, doc, w, h, slots, brand)
    }

    fun drawFit(context: Context, canvas: Canvas?, doc: PostDoc, w: Int, h: Int, slots: Set<String>, brand: PostBrand = PostBrand()): Fit {
        val candidateScales = floatArrayOf(1.0f, 0.90f, 0.82f, 0.75f, 0.68f)
        var chosenScale = 1.0f
        var lastProbeFit: Fit? = null
        for (sc in candidateScales) {
            val fit = drawFitOnce(context, null, doc, w, h, slots, sc, brand)
            lastProbeFit = fit
            chosenScale = sc
            if (fit.fits) break
        }
        if (canvas == null && lastProbeFit != null) {
            return lastProbeFit
        }
        return drawFitOnce(context, canvas, doc, w, h, slots, chosenScale, brand)
    }

    private fun drawFitOnce(
        context: Context,
        canvas: Canvas?,
        doc: PostDoc,
        w: Int,
        h: Int,
        slots: Set<String>,
        fitScale: Float,
        brand: PostBrand = PostBrand()
    ): Fit {
        val activeTheme = if (!doc.themeLock) PostThemes.byId(brand.globalThemeId) else null
        val spec = postTemplate(doc.templateId)
        val chosenLook = spec.looks.getOrNull(doc.lookIndex)
        val lookAccent = parseColor(chosenLook?.accentHex)
        val baseLook = lookFor(doc.templateId)
        val look = when {
            activeTheme != null -> baseLook.copy(marker = activeTheme.accentInt, headRule = activeTheme.accentInt)
            lookAccent != null -> baseLook.copy(marker = lookAccent, headRule = lookAccent)
            else -> baseLook
        }
        val headMain = activeTheme?.notesInkInt ?: look.headMain
        val headSub = activeTheme?.secondaryInt ?: BLUE
        val headRule = activeTheme?.accentInt ?: look.headRule
        val page = Page(context, canvas, doc, w, h, look, if (doc.showFooter) LAST_CELL - 1 else LAST_CELL, fitScale, brand)

        fun text(slot: String): String =
            if (slot in slots && slot !in doc.hiddenTextSlots) doc.texts[slot].orEmpty().trim() else ""

        // Draw the template's distinct physical paper stock, ruling/grid geometry, 3D binding hardware & top eyebrow stamp
        page.drawPaperAndBinding(text(PostSlots.EYEBROW))

        var labelIdx = 0

        fun lab(text: String, rowStyle: Boolean): String {
            val row = (if (rowStyle) splitRow(text) else splitColon(text)) ?: return text
            if (!rowStyle && !goodLabel(row.first)) return text
            val color = if (rowStyle) look.marker else LABELS[labelIdx++ % LABELS.size]
            return labelled(row.first, row.second, color)
        }

        fun flow(slot: String, raw: String, style: ListStyle) {
            if (raw.isEmpty()) return
            var counter = 0
            val lines = mergeMath(raw.split('\n').map { it.trimEnd() }.filter { it.isNotBlank() })
            var i = 0
            while (i < lines.size) {
                val line = lines[i]
                i++
                if (page.full()) {
                    val rest = lines.drop(i - 1).filter { it.trim() != "---" }
                    if (rest.isNotEmpty()) page.miss(slot, rest[0], rest.size)
                    return
                }
                val t = line.trim()
                val level = min(2, (line.length - line.trimStart().length) / 2)

                val tex = displayLatex(t)
                if (tex != null) {
                    page.math(slot, tex)
                    continue
                }
                if (t.startsWith("### ")) {
                    page.heading(slot, t.drop(4), 0.72f, look.marker, 1, 0f)
                    counter = 0
                    continue
                }
                if (t.startsWith("## ")) {
                    page.heading(slot, t.drop(3), 0.80f, headSub, 1, 0.06f)
                    counter = 0
                    continue
                }
                if (t.startsWith("# ")) {
                    page.heading(slot, t.drop(2), 0.88f, headMain, 1, 0.07f, headRule)
                    counter = 0
                    continue
                }
                if (t == "---") {
                    page.gap()
                    continue
                }
                if (t.startsWith(">>")) {
                    page.keyPoint(slot, t.drop(2).trim())
                    continue
                }
                if (t.startsWith(">")) {
                    val body = t.drop(1).trim()
                    val upper = body.uppercase()
                    val warn = listOf("NB", "WARNING", "CAUTION", "TRAP", "EXAM TRAP", "AVOID").any { upper.startsWith(it) }
                    page.callout(slot, body, warn)
                    continue
                }
                if (t.startsWith("|")) {
                    val rows = ArrayList<List<String>>()
                    var current = t
                    while (true) {
                        val cells = current.trim('|').split('|').map { it.trim() }
                        val separator = cells.all { c -> c.isNotEmpty() && c.all { ch -> ch == '-' || ch == ':' } }
                        if (!separator) rows.add(cells)
                        if (i < lines.size && lines[i].trim().startsWith("|")) {
                            current = lines[i].trim()
                            i++
                        } else {
                            break
                        }
                    }
                    page.table(slot, rows)
                    counter = 0
                    continue
                }

                var body = t
                var dash = false
                if (body.startsWith("- ") || body.startsWith("* ")) {
                    body = body.drop(2).trim()
                    dash = true
                }
                val symbol = MARKS.firstOrNull { body.startsWith("$it ") }
                val numbered = NUMBERED.matchEntire(body)
                val ink = page.bodyInk
                if (symbol != null) {
                    page.item(slot, symbol, lab(body.drop(symbol.length).trim(), false), level, markColor(symbol, look), ink)
                } else if (numbered != null) {
                    page.item(slot, numbered.groupValues[1], lab(numbered.groupValues[2], false), level, look.marker, ink)
                } else if (dash) {
                    page.item(slot, "•", lab(body, false), level, look.marker, ink)
                } else {
                    when (style) {
                        ListStyle.NUMBER -> {
                            counter++
                            page.item(slot, "$counter.", lab(body, false), level, look.marker, ink)
                        }
                        ListStyle.CHECK -> page.item(slot, "✓", lab(body, false), level, GREEN, ink)
                        ListStyle.DOT -> page.item(slot, "•", lab(body, false), level, look.marker, ink)
                        ListStyle.LETTER -> {
                            counter++
                            page.item(slot, ('A' + counter - 1).toString() + ".", lab(body, false), level, look.marker, ink)
                        }
                        ListStyle.ROW -> page.item(slot, "•", lab(body, true), level, look.marker, ink)
                        ListStyle.NONE -> page.item(slot, "", lab(body, false), level, look.marker, ink)
                    }
                }
            }
        }

        val acronym = text(PostSlots.NUMBER)
        val headline = text(PostSlots.HEADLINE)
        if (headline.isNotEmpty()) {
            page.heading(
                slot = PostSlots.HEADLINE,
                raw = headline,
                scale = look.headScale,
                inkColor = headMain,
                cells = look.headCells,
                underline = if (look.kind == PaperKind.CORNELL_GRAPH_GRID) 0f else 0.08f,
                underlineColor = headRule,
                isMainTitle = true
            )
        }
        if (acronym.isNotEmpty()) {
            page.acronymHeading(acronym, activeTheme?.secondaryInt ?: look.marker)
        }

        flow(PostSlots.BODY, text(PostSlots.BODY), ListStyle.NONE)
        flow(PostSlots.LIST, text(PostSlots.LIST), look.list)

        val button = text(PostSlots.BUTTON)
        if (button.isNotEmpty()) page.callout(PostSlots.BUTTON, button, false)

        val capacity = page.lastCell + 1
        return Fit(page.overflow.toList(), min(page.cell, capacity), capacity, page.leftOut, page.firstLeftOut)
    }
}
