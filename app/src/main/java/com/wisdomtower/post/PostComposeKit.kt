package com.wisdomtower.post

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Camera
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.util.LruCache
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Showcase Composition Kit (docs/SHOWCASE_TEMPLATES_PLAN.md Phases P1 & P3):
 * - P1: Transparent brand mark extraction (strips baked dark background from new_logo.png),
 *       auto-contrast luminance sampling, 12 anchor placements, 5 mark styles, keep-out collision avoidance.
 * - P3: 3D tilted device frames, cutout stack with rim glow/sticker edge & default silhouette,
 *       special text FX (GLITCH_SPLIT, CURVE_ARC, VERTICAL, STRIKE_REVEAL, OUTLINE_STACK),
 *       and 3D/abstract showcase decor shapes.
 */
object PostComposeKit {

    private val cleanLogoCache = LruCache<String, Bitmap>(12)
    private val tintedLogoCache = LruCache<String, Bitmap>(32)

    /**
     * Strips baked solid/dark background pixels from a logo bitmap using corner flood/color-distance alpha keying,
     * then trims excess transparent padding so the mark scales predictably.
     */
    @Synchronized
    fun obtainCleanLogo(raw: Bitmap, cacheKey: String): Bitmap {
        cleanLogoCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return it }

        if (raw.isRecycled || raw.width <= 4 || raw.height <= 4) return raw

        val maxLogoSide = 320
        val src: Bitmap = if (raw.width > maxLogoSide || raw.height > maxLogoSide || raw.config != Bitmap.Config.ARGB_8888) {
            val scale = min(1f, maxLogoSide.toFloat() / max(raw.width, raw.height).toFloat())
            val sw = (raw.width * scale).roundToInt().coerceAtLeast(8)
            val sh = (raw.height * scale).roundToInt().coerceAtLeast(8)
            val bmp = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            c.drawBitmap(raw, null, RectF(0f, 0f, sw.toFloat(), sh.toFloat()), p)
            bmp
        } else {
            raw
        }

        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        // Sample the 4 corners (3x3 patches) to detect baked background color
        val cornerSamples = mutableListOf<Int>()
        val patch = min(4, min(w, h) / 6).coerceAtLeast(1)
        for (cy in 0 until patch) {
            for (cx in 0 until patch) {
                cornerSamples.add(pixels[cy * w + cx])
                cornerSamples.add(pixels[cy * w + (w - 1 - cx)])
                cornerSamples.add(pixels[(h - 1 - cy) * w + cx])
                cornerSamples.add(pixels[(h - 1 - cy) * w + (w - 1 - cx)])
            }
        }

        val avgAlpha = cornerSamples.map { Color.alpha(it) }.average()
        val out = IntArray(w * h)

        if (avgAlpha > 200.0) {
            // The logo has an opaque background box (like new_logo.png's dark square).
            val bgR = cornerSamples.map { Color.red(it) }.average().toFloat()
            val bgG = cornerSamples.map { Color.green(it) }.average().toFloat()
            val bgB = cornerSamples.map { Color.blue(it) }.average().toFloat()

            val lowThresh = 26f
            val highThresh = 78f

            for (i in pixels.indices) {
                val c = pixels[i]
                val a = Color.alpha(c)
                if (a == 0) {
                    out[i] = 0
                    continue
                }
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)
                val dr = r - bgR
                val dg = g - bgG
                val db = b - bgB
                val dist = sqrt(dr * dr + dg * dg + db * db)

                // Also check brightness lift for glowing gold/cyan marks on dark backgrounds
                val lumDiff = abs((0.299f * r + 0.587f * g + 0.114f * b) - (0.299f * bgR + 0.587f * bgG + 0.114f * bgB))
                val metric = max(dist, lumDiff * 1.35f)

                when {
                    metric <= lowThresh -> out[i] = 0
                    metric >= highThresh -> out[i] = c
                    else -> {
                        val t = ((metric - lowThresh) / (highThresh - lowThresh)).coerceIn(0f, 1f)
                        val smoothA = (a * t * t * (3f - 2f * t)).roundToInt().coerceIn(0, 255)
                        out[i] = Color.argb(smoothA, r, g, b)
                    }
                }
            }
        } else {
            System.arraycopy(pixels, 0, out, 0, pixels.size)
        }

        // Find non-transparent bounding box to trim blank borders
        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                if (Color.alpha(out[row + x]) > 18) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        val cleaned = if (maxX > minX && maxY > minY) {
            val pad = max(2, min(w, h) / 40)
            val cropL = (minX - pad).coerceAtLeast(0)
            val cropT = (minY - pad).coerceAtLeast(0)
            val cropR = (maxX + pad).coerceAtMost(w - 1)
            val cropB = (maxY + pad).coerceAtMost(h - 1)
            val cw = (cropR - cropL + 1).coerceAtLeast(1)
            val ch = (cropB - cropT + 1).coerceAtLeast(1)
            val cropped = Bitmap.createBitmap(cw, ch, Bitmap.Config.ARGB_8888)
            for (y in 0 until ch) {
                cropped.setPixels(out, (cropT + y) * w + cropL, cw, 0, y, cw, 1)
            }
            cropped
        } else {
            Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
                setPixels(out, 0, w, 0, 0, w, h)
            }
        }

        cleanLogoCache.put(cacheKey, cleaned)
        return cleaned
    }

    /**
     * Produces a crisp monochrome or accent-tinted version of the clean transparent logo while preserving anti-aliased alpha.
     */
    @Synchronized
    fun obtainTintedLogo(clean: Bitmap, baseKey: String, targetColor: Int): Bitmap {
        val key = "$baseKey|${Integer.toHexString(targetColor)}"
        tintedLogoCache.get(key)?.takeIf { !it.isRecycled }?.let { return it }

        val w = clean.width.coerceAtLeast(1)
        val h = clean.height.coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(targetColor, PorterDuff.Mode.SRC_IN)
        }
        c.drawBitmap(clean, 0f, 0f, p)
        tintedLogoCache.put(key, bmp)
        return bmp
    }

    /**
     * Samples a 5-point grid in [rect] (given in logical canvas coordinates 0..canvasW, 0..canvasH)
     * mapped accurately onto [canvasBitmap] (which may be scaled down in preview).
     */
    fun sampleRectLuminance(
        canvasBitmap: Bitmap,
        rect: RectF,
        canvasW: Float = canvasBitmap.width.toFloat(),
        canvasH: Float = canvasBitmap.height.toFloat()
    ): Float {
        if (canvasBitmap.isRecycled) return 0.1f
        val bw = canvasBitmap.width
        val bh = canvasBitmap.height
        if (bw <= 0 || bh <= 0 || canvasW <= 0f || canvasH <= 0f) return 0.1f

        val sx = bw / canvasW
        val sy = bh / canvasH
        val points = arrayOf(
            rect.centerX() to rect.centerY(),
            (rect.left * 0.7f + rect.right * 0.3f) to (rect.top * 0.7f + rect.bottom * 0.3f),
            (rect.left * 0.3f + rect.right * 0.7f) to (rect.top * 0.7f + rect.bottom * 0.3f),
            (rect.left * 0.7f + rect.right * 0.3f) to (rect.top * 0.3f + rect.bottom * 0.7f),
            (rect.left * 0.3f + rect.right * 0.7f) to (rect.top * 0.3f + rect.bottom * 0.7f)
        )
        var sum = 0f
        var count = 0
        for ((lx, ly) in points) {
            val px = (lx * sx).toInt().coerceIn(0, bw - 1)
            val py = (ly * sy).toInt().coerceIn(0, bh - 1)
            val c = runCatching { canvasBitmap.getPixel(px, py) }.getOrNull() ?: continue
            sum += relativeLuminance(c)
            count++
        }
        return if (count > 0) sum / count else 0.1f
    }

    fun relativeLuminance(color: Int): Float {
        fun ch(v: Int): Float {
            val s = v / 255f
            return if (s <= 0.03928f) s / 12.92f else ((s + 0.055f) / 1.055f).pow(2.4f)
        }
        return 0.2126f * ch(Color.red(color)) + 0.7152f * ch(Color.green(color)) + 0.0722f * ch(Color.blue(color))
    }

    fun resolveLogoAnchor(doc: PostDoc, brand: PostBrand, layout: TemplateLayout): LogoAnchor {
        if (!doc.showLogo) return LogoAnchor.NONE
        if (doc.logoAnchor != LogoAnchor.AUTO) return doc.logoAnchor
        if (doc.templateId.startsWith("study-")) return LogoAnchor.BOTTOM_RIGHT
        if (brand.logoAnchor != LogoAnchor.AUTO) return brand.logoAnchor
        return layout.logoAnchor
    }

    fun resolveLogoStyle(doc: PostDoc, brand: PostBrand): LogoStyle =
        doc.logoStyle ?: brand.logoStyle

    fun computeLogoRect(
        doc: PostDoc,
        brand: PostBrand,
        layout: TemplateLayout,
        w: Float,
        h: Float
    ): RectF {
        val unit = min(w, h)
        val anchor = resolveLogoAnchor(doc, brand, layout)
        val style = resolveLogoStyle(doc, brand)
        val isStudy = doc.templateId.startsWith("study-")
        val baseScale = (brand.logoScale * doc.logoSize * (if (isStudy) 0.82f else 1f)).coerceIn(0.42f, 2.6f)
        val markSize = when (anchor) {
            LogoAnchor.LARGE_WATERMARK -> unit * 0.42f * baseScale
            LogoAnchor.CORNER_WATERMARK -> unit * 0.095f * baseScale
            LogoAnchor.STAMP -> unit * 0.115f * baseScale
            LogoAnchor.INLINE_FOOTER -> unit * 0.044f * baseScale
            else -> unit * 0.072f * baseScale
        }
        val boxW = when (style) {
            LogoStyle.MARK_AND_WORDMARK -> markSize * 2.65f
            LogoStyle.WORDMARK_ONLY -> markSize * 2.25f
            LogoStyle.GLASS_CHIP -> markSize * 1.25f
            else -> markSize
        }
        val boxH = when (style) {
            LogoStyle.WORDMARK_ONLY -> markSize * 0.58f
            else -> markSize
        }

        val isStorySafe = doc.size == PostSize.STORY && brand.footerPosition == FooterPosition.SAFE && !isStudy
        val padX = if (isStudy) w * 0.032f else w * 0.055f
        val padTop = if (isStorySafe) h * 0.075f else if (isStudy) h * 0.035f else h * 0.048f
        val footerBaseY = if (isStorySafe) h * 0.82f else if (isStudy) h * 0.964f else h * 0.945f
        val footerReserve = if (isStorySafe) {
            h - footerBaseY + (if (doc.showFooter && anchor != LogoAnchor.INLINE_FOOTER) h * 0.042f else h * 0.015f)
        } else if (isStudy) {
            if (doc.showFooter && anchor != LogoAnchor.INLINE_FOOTER) h * 0.052f else h * 0.024f
        } else {
            if (doc.showFooter && anchor != LogoAnchor.INLINE_FOOTER) h * 0.068f else h * 0.038f
        }

        var cx: Float
        var cy: Float
        if (doc.logoCx != null && doc.logoCy != null) {
            cx = doc.logoCx * w
            cy = doc.logoCy * h
        } else {
            when (anchor) {
                LogoAnchor.TOP_LEFT, LogoAnchor.AUTO -> {
                    cx = padX + boxW * 0.5f
                    cy = padTop + boxH * 0.5f
                }
                LogoAnchor.TOP_RIGHT -> {
                    cx = w - padX - boxW * 0.5f
                    cy = padTop + boxH * 0.5f
                }
                LogoAnchor.TOP_CENTER -> {
                    cx = w * 0.5f
                    cy = padTop + boxH * 0.5f
                }
                LogoAnchor.BOTTOM_LEFT -> {
                    cx = padX + boxW * 0.5f
                    cy = h - footerReserve - boxH * 0.5f
                }
                LogoAnchor.BOTTOM_RIGHT, LogoAnchor.CORNER_WATERMARK, LogoAnchor.STAMP -> {
                    cx = w - padX - boxW * 0.5f
                    cy = h - footerReserve - boxH * 0.5f
                }
                LogoAnchor.BOTTOM_CENTER -> {
                    cx = w * 0.5f
                    cy = h - footerReserve - boxH * 0.5f
                }
                LogoAnchor.INLINE_FOOTER -> {
                    cx = padX + boxW * 0.5f
                    cy = footerBaseY
                }
                LogoAnchor.VERTICAL_EDGE -> {
                    cx = w - padX * 0.65f
                    cy = h * 0.5f
                }
                LogoAnchor.LARGE_WATERMARK -> {
                    cx = w * 0.76f
                    cy = h * 0.72f
                }
                LogoAnchor.NONE -> {
                    return RectF(0f, 0f, 0f, 0f)
                }
            }
        }

        var rect = RectF(cx - boxW / 2f, cy - boxH / 2f, cx + boxW / 2f, cy + boxH / 2f)

        // Respect template's logoKeepOut zone when user hasn't manually dragged the logo
        val keepOut = layout.logoKeepOut
        if (keepOut != null && doc.logoCx == null && doc.logoCy == null) {
            val koPx = RectF(keepOut.left * w, keepOut.top * h, keepOut.right * w, keepOut.bottom * h)
            if (RectF.intersects(rect, koPx)) {
                // Shift to opposite horizontal corner first
                val flippedCx = w - cx
                val alt = RectF(flippedCx - boxW / 2f, rect.top, flippedCx + boxW / 2f, rect.bottom)
                rect = if (!RectF.intersects(alt, koPx)) {
                    alt
                } else {
                    val botCy = h - footerReserve - boxH * 0.5f
                    RectF(w - padX - boxW, botCy - boxH / 2f, w - padX, botCy + boxH / 2f)
                }
            }
        }
        return rect
    }

    /**
     * Renders the brand mark according to Phase 1 of SHOWCASE_TEMPLATES_PLAN.md:
     * - Transparent background (no dark box)
     * - Automatic contrast detection against the pixels directly under the mark
     * - Mark only, Wordmark, Mark + Wordmark, Sticker outline, or Glass chip
     */
    fun drawBrandMark(
        context: Context,
        canvas: Canvas,
        canvasBitmap: Bitmap,
        rawLogo: Bitmap?,
        logoCacheKey: String,
        doc: PostDoc,
        brand: PostBrand,
        layout: TemplateLayout,
        accentColor: Int,
        lightColor: Int,
        darkColor: Int,
        w: Float,
        h: Float
    ) {
        val anchor = resolveLogoAnchor(doc, brand, layout)
        if (anchor == LogoAnchor.NONE || !doc.showLogo) return

        val rect = computeLogoRect(doc, brand, layout, w, h)
        if (rect.width() <= 2f || rect.height() <= 2f) return

        val style = resolveLogoStyle(doc, brand)
        val contrastMode = if (doc.logoContrast != LogoContrast.AUTO) doc.logoContrast else brand.logoContrast
        val bgLum = sampleRectLuminance(canvasBitmap, rect, w, h)
        val isDarkBg = bgLum < 0.42f

        val targetTint: Int? = when (contrastMode) {
            LogoContrast.LIGHT -> lightColor
            LogoContrast.DARK -> darkColor
            LogoContrast.ACCENT -> accentColor
            LogoContrast.ORIGINAL -> null
            LogoContrast.AUTO -> {
                // On light backgrounds, tint dark so light/gold marks never vanish; on dark backgrounds, keep original or light
                if (!isDarkBg) darkColor else null
            }
        }

        val baseAlpha = when (anchor) {
            LogoAnchor.LARGE_WATERMARK -> 32
            LogoAnchor.CORNER_WATERMARK -> 150
            else -> (255 * (doc.logoOpacity * brand.logoOpacity).coerceIn(0.1f, 1f)).roundToInt().coerceIn(25, 255)
        }

        val cleanLogo = rawLogo?.let { obtainCleanLogo(it, logoCacheKey) }
        val unit = min(w, h)

        canvas.save()
        if (anchor == LogoAnchor.VERTICAL_EDGE) {
            canvas.rotate(-90f, rect.centerX(), rect.centerY())
        } else if (anchor == LogoAnchor.STAMP) {
            canvas.rotate(-8f, rect.centerX(), rect.centerY())
        }

        // Optional backdrop only if explicitly requested via GLASS_CHIP
        if (style == LogoStyle.GLASS_CHIP) {
            val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDarkBg) Color.argb((baseAlpha * 0.48f).roundToInt(), 255, 255, 255)
                else Color.argb((baseAlpha * 0.55f).roundToInt(), 10, 14, 24)
            }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE
                strokeWidth = max(1.5f, unit * 0.002f)
                color = withAlpha(if (isDarkBg) lightColor else darkColor, (baseAlpha * 0.4f).roundToInt())
            }
            val r = rect.height() * 0.32f
            canvas.drawRoundRect(rect, r, r, chipPaint)
            canvas.drawRoundRect(rect, r, r, borderPaint)
        }

        // Stamp circular seal ring when anchor == STAMP
        if (anchor == LogoAnchor.STAMP) {
            val ringColor = targetTint ?: if (isDarkBg) accentColor else darkColor
            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE
                strokeWidth = max(2f, unit * 0.003f)
                color = withAlpha(ringColor, (baseAlpha * 0.75f).roundToInt())
            }
            val rad = max(rect.width(), rect.height()) * 0.56f
            canvas.drawCircle(rect.centerX(), rect.centerY(), rad, ringPaint)
        }

        val wordmarkColor = targetTint ?: if (isDarkBg) lightColor else darkColor

        if (style == LogoStyle.WORDMARK_ONLY || cleanLogo == null) {
            drawWordmarkText(context, canvas, doc, brand, rect, wordmarkColor, baseAlpha)
            canvas.restore()
            return
        }

        val markRect = if (style == LogoStyle.MARK_AND_WORDMARK) {
            val mSize = rect.height()
            RectF(rect.left, rect.top, rect.left + mSize, rect.bottom)
        } else if (style == LogoStyle.GLASS_CHIP) {
            val inset = rect.height() * 0.14f
            RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
        } else {
            rect
        }

        // Fit cleanLogo inside markRect preserving aspect ratio
        val srcRatio = cleanLogo.width.toFloat() / max(1, cleanLogo.height).toFloat()
        val dstW: Float
        val dstH: Float
        if (srcRatio >= 1f) {
            dstW = markRect.width()
            dstH = dstW / srcRatio
        } else {
            dstH = markRect.height()
            dstW = dstH * srcRatio
        }
        val drawRect = RectF(
            markRect.centerX() - dstW / 2f,
            markRect.centerY() - dstH / 2f,
            markRect.centerX() + dstW / 2f,
            markRect.centerY() + dstH / 2f
        )

        // Sticker die-cut white outline when LogoStyle.STICKER is selected
        if (style == LogoStyle.STICKER) {
            val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = baseAlpha
                colorFilter = PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN)
            }
            val off = max(2.5f, min(dstW, dstH) * 0.055f)
            for (angleDeg in 0 until 360 step 30) {
                val rad = Math.toRadians(angleDeg.toDouble())
                val dx = (cos(rad) * off).toFloat()
                val dy = (sin(rad) * off).toFloat()
                val r = RectF(drawRect.left + dx, drawRect.top + dy, drawRect.right + dx, drawRect.bottom + dy)
                canvas.drawBitmap(cleanLogo, null, r, outlinePaint)
            }
        } else if (anchor != LogoAnchor.LARGE_WATERMARK && anchor != LogoAnchor.CORNER_WATERMARK) {
            // Subtle contrast halo/drop shadow so the mark is crisp over busy photos without any box
            val shadowColor = if (isDarkBg) Color.argb((baseAlpha * 0.45f).roundToInt(), 0, 0, 0)
            else Color.argb((baseAlpha * 0.28f).roundToInt(), 255, 255, 255)
            val sp = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = PorterDuffColorFilter(shadowColor, PorterDuff.Mode.SRC_IN)
            }
            val dy = max(1.5f, dstH * 0.025f)
            canvas.drawBitmap(cleanLogo, null, RectF(drawRect.left, drawRect.top + dy, drawRect.right, drawRect.bottom + dy), sp)
        }

        val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            alpha = baseAlpha
            if (targetTint != null) {
                colorFilter = PorterDuffColorFilter(targetTint, PorterDuff.Mode.SRC_IN)
            }
        }
        canvas.drawBitmap(cleanLogo, null, drawRect, mainPaint)

        if (style == LogoStyle.MARK_AND_WORDMARK) {
            val textRect = RectF(markRect.right + rect.height() * 0.14f, rect.top, rect.right, rect.bottom)
            drawWordmarkText(context, canvas, doc, brand, textRect, wordmarkColor, baseAlpha, leftAlign = true)
        }

        canvas.restore()
    }

    private fun drawWordmarkText(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        brand: PostBrand,
        rect: RectF,
        color: Int,
        alpha: Int,
        leftAlign: Boolean = false
    ) {
        val label = brand.name.ifBlank { "WISDOM TOWER" }.uppercase()
        val tf = PostFonts.get(context, PostFont.BOLD, label, doc)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            this.color = withAlpha(color, alpha)
            letterSpacing = 0.08f
            textSize = (rect.height() * 0.42f).coerceIn(14f, 64f)
        }
        val measured = tp.measureText(label)
        if (measured > rect.width() && measured > 1f) {
            tp.textSize *= (rect.width() / measured)
        }
        val fm = tp.fontMetrics
        val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
        val x = if (leftAlign) rect.left else rect.centerX() - tp.measureText(label) / 2f
        canvas.drawText(label, x, baseline, tp)
    }

    // ========================================================================
    // P3.1 — 3D DEVICE FRAMES (Single 3D, Opposing Pair, Trio Scroll, Tablet+Phone)
    // ========================================================================

    fun drawDevice3D(
        context: Context,
        canvas: Canvas,
        box: DecorBox,
        rect: RectF,
        doc: PostDoc,
        primaryPhoto: Bitmap?,
        secondaryPhoto: Bitmap?,
        tertiaryPhoto: Bitmap?,
        quaternaryPhoto: Bitmap? = null,
        accentColor: Int,
        secondaryColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        w: Float,
        h: Float
    ) {
        val slot2Photo = secondaryPhoto ?: if (doc.fillEmptyWithFirst) primaryPhoto else null
        val slot3Photo = tertiaryPhoto ?: if (doc.fillEmptyWithFirst) primaryPhoto else null

        when (box.variant) {
            1 -> {
                // Variant 1: Opposing 3D phone pair (info-twinphones)
                val gap = rect.width() * 0.05f
                val pw = (rect.width() - gap) * 0.48f
                val ph = rect.height() * 0.92f
                val leftR = RectF(rect.left, rect.top + rect.height() * 0.05f, rect.left + pw, rect.top + rect.height() * 0.05f + ph)
                val rightR = RectF(rect.right - pw, rect.top, rect.right, rect.top + ph)

                drawSingle3DDevice(
                    context = context,
                    canvas = canvas,
                    rect = leftR,
                    rotZ = -7.5f,
                    tiltX = 6f,
                    tiltY = 14f,
                    screenPhoto = primaryPhoto,
                    slotIndex = 0,
                    accentColor = accentColor,
                    lightColor = lightColor,
                    darkColor = darkColor,
                    deepColor = deepColor,
                    doc = doc,
                    isTablet = false
                )
                drawSingle3DDevice(
                    context = context,
                    canvas = canvas,
                    rect = rightR,
                    rotZ = 7.5f,
                    tiltX = 6f,
                    tiltY = -14f,
                    screenPhoto = slot2Photo,
                    slotIndex = 1,
                    accentColor = secondaryColor,
                    lightColor = lightColor,
                    darkColor = darkColor,
                    deepColor = deepColor,
                    doc = doc,
                    isTablet = false
                )
            }
            2 -> {
                // Variant 2: Trio of 3D phones in a staggered scroll showcase (device-trio-scroll)
                val pw = rect.width() * 0.36f
                val ph = rect.height() * 0.84f
                val leftR = RectF(rect.left, rect.top + rect.height() * 0.12f, rect.left + pw, rect.top + rect.height() * 0.12f + ph)
                val rightR = RectF(rect.right - pw, rect.top + rect.height() * 0.12f, rect.right, rect.top + rect.height() * 0.12f + ph)
                val centerW = rect.width() * 0.42f
                val centerH = rect.height() * 0.94f
                val centerR = RectF(
                    rect.centerX() - centerW * 0.5f,
                    rect.top,
                    rect.centerX() + centerW * 0.5f,
                    rect.top + centerH
                )

                drawSingle3DDevice(context, canvas, leftR, -11f, 5f, 15f, slot2Photo, 1, secondaryColor, lightColor, darkColor, deepColor, doc, false)
                drawSingle3DDevice(context, canvas, rightR, 11f, 5f, -15f, slot3Photo, 2, secondaryColor, lightColor, darkColor, deepColor, doc, false)
                drawSingle3DDevice(context, canvas, centerR, 0f, 4f, 0f, primaryPhoto, 0, accentColor, lightColor, darkColor, deepColor, doc, false)
            }
            3 -> {
                // Variant 3: Wide 3D Tablet + Foreground 3D Phone pair (device-tablet-duo)
                val tabRect = RectF(
                    rect.left,
                    rect.top,
                    rect.left + rect.width() * 0.82f,
                    rect.top + rect.height() * 0.78f
                )
                val phoneRect = RectF(
                    rect.right - rect.width() * 0.36f,
                    rect.bottom - rect.height() * 0.76f,
                    rect.right,
                    rect.bottom
                )
                drawSingle3DDevice(context, canvas, tabRect, -3.5f, 5f, 8f, slot2Photo, 1, secondaryColor, lightColor, darkColor, deepColor, doc, isTablet = true)
                drawSingle3DDevice(context, canvas, phoneRect, 6.5f, 4f, -10f, primaryPhoto, 0, accentColor, lightColor, darkColor, deepColor, doc, isTablet = false)
            }
            4 -> {
                // Variant 4: 45° 3D Layered Mobile Mockup (1, 2, 3, or 4 images)
                drawLayered45Phones(
                    context = context,
                    canvas = canvas,
                    rect = rect,
                    doc = doc,
                    p1 = primaryPhoto,
                    p2 = secondaryPhoto,
                    p3 = tertiaryPhoto,
                    p4 = quaternaryPhoto,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    lightColor = lightColor,
                    darkColor = darkColor,
                    deepColor = deepColor
                )
            }
            5 -> {
                // Variant 5: 45° 3D Layered Closed Book Mockup (1, 2, 3, or 4 images)
                drawLayered45Books(
                    context = context,
                    canvas = canvas,
                    rect = rect,
                    doc = doc,
                    p1 = primaryPhoto,
                    p2 = secondaryPhoto,
                    p3 = tertiaryPhoto,
                    p4 = quaternaryPhoto,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    lightColor = lightColor,
                    darkColor = darkColor,
                    deepColor = deepColor
                )
            }
            in 6..35 -> {
                PostEduMockups.draw(
                    context = context,
                    canvas = canvas,
                    box = box,
                    rect = rect,
                    doc = doc,
                    primaryPhoto = primaryPhoto,
                    secondaryPhoto = secondaryPhoto,
                    tertiaryPhoto = tertiaryPhoto,
                    quaternaryPhoto = quaternaryPhoto,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    lightColor = lightColor,
                    darkColor = darkColor,
                    deepColor = deepColor
                )
            }
            else -> {
                // Variant 0: Single 3D tilted hero phone
                drawSingle3DDevice(
                    context = context,
                    canvas = canvas,
                    rect = rect,
                    rotZ = box.rotate,
                    tiltX = if (box.tiltX != 0f) box.tiltX else 6f,
                    tiltY = if (box.tiltY != 0f) box.tiltY else -12f,
                    screenPhoto = primaryPhoto,
                    slotIndex = 0,
                    accentColor = accentColor,
                    lightColor = lightColor,
                    darkColor = darkColor,
                    deepColor = deepColor,
                    doc = doc,
                    isTablet = false
                )
            }
        }
    }

    private data class LayeredPhoneSlot(val bitmap: Bitmap?, val slotIndex: Int)

    /**
     * 45° 3D layered mobile screen mockup (normal phone screen ratio 1080:2436):
     * - Dynamically adapts to 1, 2, 3, or 4 inserted images:
     *   - 1 image inserted -> renders only the base 3D mobile mockup (1 layer, centered)
     *   - 2 images inserted -> renders base 3D mobile mockup + 1 floating layer (2 layers)
     *   - 3 images inserted -> renders base 3D mobile mockup + 2 floating layers (3 layers)
     *   - 4 images inserted -> renders base 3D mobile mockup + 3 floating layers (4 layers)
     *   - 0 images inserted (default gallery preview) -> renders all 4 layers with sleek app UI placeholders
     * - Layer 0 (first image) sits inside the realistic 3D phone chassis at the bottom-left.
     * - Higher layers step out to the top-right by ~half a screen width so half of each layer's face remains visible.
     */
    private fun drawLayered45Phones(
        context: Context,
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        p1: Bitmap?,
        p2: Bitmap?,
        p3: Bitmap?,
        p4: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int
    ) {
        if (rect.width() <= 12f || rect.height() <= 12f) return

        val rawSlots = listOf(
            LayeredPhoneSlot(p1?.takeIf { !it.isRecycled }, 0),
            LayeredPhoneSlot(p2?.takeIf { !it.isRecycled }, 1),
            LayeredPhoneSlot(p3?.takeIf { !it.isRecycled }, 2),
            LayeredPhoneSlot(p4?.takeIf { !it.isRecycled }, 3)
        )
        val loadedSlots = rawSlots.filter { it.bitmap != null }

        val activeLayers: List<LayeredPhoneSlot> = when {
            doc.fillEmptyWithFirst && loadedSlots.isNotEmpty() -> {
                val firstBmp = loadedSlots.first().bitmap
                val firstIdx = loadedSlots.first().slotIndex
                rawSlots.map { slot ->
                    if (slot.bitmap != null) slot else LayeredPhoneSlot(firstBmp, firstIdx)
                }
            }
            loadedSlots.isNotEmpty() -> loadedSlots
            else -> rawSlots // 0 images loaded yet: show 4-layer preview in template strip & canvas
        }

        val count = activeLayers.size.coerceIn(1, 4)

        // Canonical phone screen dimensions with exact device mockup ratio (1080 / 2436 = 0.44335f)
        val sh = 1000f
        val sw = sh * (1080f / 2436f) // 443.35f
        val screenR = sw * 0.115f
        val bezel = sw * 0.040f
        val rim = sw * 0.015f
        val frontR = screenR + bezel * 0.85f
        val bodyR = frontR + rim

        // 45° 3D axonometric basis vectors matching the reference screenshot:
        // Horizontal screen axis u -> (ux, uy), Vertical screen axis v -> (vx, vy)
        val ux = 0.82f
        val uy = 0.072f
        val vx = 0.235f
        val vy = 0.92f

        // 2D projected screen width & height of one layer
        val projScreenW = sw * ux
        val projScreenH = sh * vy

        // Each floating layer steps right by ~49% of the projected screen width and up along the 3D normal
        val stepX = projScreenW * 0.49f
        val stepY = -projScreenH * 0.123f

        // 3D chassis thickness extrusion vector for the base phone (down and left, opposite to the normal)
        val extX = -25f
        val extY = 16f

        // Compute exact unscaled 2D bounding box across all active layers (0 until count) + base 3D chassis
        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY

        fun includeCanonicalPoint(layerIdx: Int, cx: Float, cy: Float, extraDx: Float = 0f, extraDy: Float = 0f) {
            val px = layerIdx * stepX + cx * ux + cy * vx + extraDx
            val py = layerIdx * stepY + cx * uy + cy * vy + extraDy
            if (px < minX) minX = px
            if (px > maxX) maxX = px
            if (py < minY) minY = py
            if (py > maxY) maxY = py
        }

        val bLeft = -bezel - rim
        val bTop = -bezel - rim
        val bRight = sw + bezel + rim
        val bBottom = sh + bezel + rim

        // Base layer (index 0) includes bezel, rim, and 3D chassis depth extrusion
        for ((cx, cy) in arrayOf(
            bLeft to bTop,
            bRight to bTop,
            bRight to bBottom,
            bLeft to bBottom
        )) {
            includeCanonicalPoint(0, cx, cy, 0f, 0f)
            includeCanonicalPoint(0, cx, cy, extX * 1.15f, extY * 1.15f)
        }

        // Floating layers (1 until count)
        for (i in 1 until count) {
            for ((cx, cy) in arrayOf(
                0f to 0f,
                sw to 0f,
                sw to sh,
                0f to sh
            )) {
                includeCanonicalPoint(i, cx, cy, 0f, 0f)
            }
        }

        val unscaledW = (maxX - minX).coerceAtLeast(1f)
        val unscaledH = (maxY - minY).coerceAtLeast(1f)
        val fitScale = min(rect.width() / unscaledW, rect.height() / unscaledH)
        val fitTx = rect.centerX() - (minX + maxX) * 0.5f * fitScale
        val fitTy = rect.centerY() - (minY + maxY) * 0.5f * fitScale

        fun buildLayerMatrix(layerIdx: Int, extraDx: Float = 0f, extraDy: Float = 0f): Matrix {
            val ox = layerIdx * stepX + extraDx
            val oy = layerIdx * stepY + extraDy
            return Matrix().apply {
                setValues(
                    floatArrayOf(
                        ux, vx, ox,
                        uy, vy, oy,
                        0f, 0f, 1f
                    )
                )
                postScale(fitScale, fitScale)
                postTranslate(fitTx, fitTy)
            }
        }

        val screenRect = RectF(0f, 0f, sw, sh)
        val frontRect = RectF(-bezel, -bezel, sw + bezel, sh + bezel)
        val bodyRect = RectF(bLeft, bTop, bRight, bBottom)
        val screenPath = Path().apply { addRoundRect(screenRect, screenR, screenR, Path.Direction.CW) }

        // Draw layers in back-to-front order: Layer 0 (base 3D phone) -> Layer 1 -> Layer 2 -> Layer 3
        for (layerIdx in 0 until count) {
            val item = activeLayers[layerIdx]
            if (layerIdx == 0) {
                // ============================================================
                // LAYER 0: BASE 3D MOBILE PHONE CHASSIS + SCREEN 1
                // ============================================================
                // 1. Deep floor drop shadow under the 3D phone chassis
                canvas.save()
                canvas.concat(buildLayerMatrix(0, extX * 1.75f, extY * 1.95f))
                val baseShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((175 * doc.sceneShadowStrength.coerceIn(0.2f, 1f)).roundToInt(), 0, 0, 0)
                    maskFilter = BlurMaskFilter(36f, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawRoundRect(bodyRect, bodyR, bodyR, baseShadowPaint)
                canvas.restore()

                // 2. 3D Extruded metallic side rail (left wall, bottom-left curve, bottom wall)
                val railPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        bodyRect.left,
                        bodyRect.top,
                        bodyRect.right,
                        bodyRect.bottom,
                        intArrayOf(
                            Color.rgb(208, 216, 228), // Top-left corner specular
                            Color.rgb(30, 35, 46),    // Upper-left dark anodized rail
                            Color.rgb(92, 102, 118),  // Mid-left metallic sheen
                            Color.rgb(24, 28, 38),    // Lower-left dark rail
                            Color.rgb(225, 232, 242), // Bottom-left corner bright highlight
                            Color.rgb(34, 40, 52),    // Bottom rail dark metal
                            Color.rgb(120, 130, 148)  // Bottom-right corner glint
                        ),
                        floatArrayOf(0f, 0.14f, 0.36f, 0.56f, 0.72f, 0.88f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                val sliceCount = 20
                for (s in sliceCount downTo 1) {
                    val f = s / sliceCount.toFloat()
                    canvas.save()
                    canvas.concat(buildLayerMatrix(0, extX * f, extY * f))
                    canvas.drawRoundRect(bodyRect, bodyR, bodyR, railPaint)
                    canvas.restore()
                }

                // 3. Hardware details on the 3D extruded left & bottom rails (antenna bands, button, speaker & USB-C)
                canvas.save()
                canvas.concat(buildLayerMatrix(0, extX * 0.52f, extY * 0.52f))
                val antennaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(185, 210, 220, 235)
                    style = Paint.Style.FILL
                }
                // Upper-left and lower-left antenna bands
                canvas.drawRect(RectF(bodyRect.left - 3f, sh * 0.08f, bodyRect.left + rim * 1.4f, sh * 0.092f), antennaPaint)
                canvas.drawRect(RectF(bodyRect.left - 3f, sh * 0.89f, bodyRect.left + rim * 1.4f, sh * 0.902f), antennaPaint)
                // Bottom-left antenna band
                canvas.drawRect(RectF(sw * 0.14f, bodyRect.bottom - rim * 1.2f, sw * 0.165f, bodyRect.bottom + 3f), antennaPaint)

                // Side action/volume button on upper-left rail
                val btnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        bodyRect.left - 4f, sh * 0.21f, bodyRect.left + 4f, sh * 0.33f,
                        intArrayOf(Color.rgb(180, 190, 206), Color.rgb(42, 48, 60), Color.rgb(150, 160, 176)),
                        null, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(
                    RectF(bodyRect.left - 3.2f, sh * 0.21f, bodyRect.left + 2.5f, sh * 0.31f),
                    4f, 4f, btnPaint
                )

                // Bottom edge USB-C charging port and speaker grille dots
                val portPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(10, 12, 16) }
                val portRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                    color = Color.argb(150, 180, 192, 210)
                }
                val portRect = RectF(sw * 0.43f, bodyRect.bottom - 4.5f, sw * 0.57f, bodyRect.bottom + 4.5f)
                canvas.drawRoundRect(portRect, 5f, 5f, portPaint)
                canvas.drawRoundRect(portRect, 5f, 5f, portRimPaint)

                val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(14, 17, 24) }
                for (g in 0 until 5) {
                    val lx = sw * (0.23f + g * 0.034f)
                    val rx = sw * (0.63f + g * 0.034f)
                    val cy = bodyRect.bottom + 0.5f
                    canvas.drawCircle(lx, cy, 2.8f, holePaint)
                    canvas.drawCircle(rx, cy, 2.8f, holePaint)
                }
                canvas.restore()

                // 4. Front phone face (metallic rim + obsidian black glass bezel + screen 1)
                canvas.save()
                canvas.concat(buildLayerMatrix(0))

                // Metallic outer rim
                val frontRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        bodyRect.left, bodyRect.top, bodyRect.right, bodyRect.bottom,
                        intArrayOf(
                            Color.rgb(235, 240, 248),
                            Color.rgb(95, 105, 122),
                            Color.rgb(36, 42, 54),
                            Color.rgb(195, 205, 220)
                        ),
                        floatArrayOf(0f, 0.35f, 0.72f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(bodyRect, bodyR, bodyR, frontRimPaint)

                // Specular highlight stroke on outer rim
                val rimHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.4f
                    shader = LinearGradient(
                        bodyRect.left, bodyRect.top, bodyRect.right, bodyRect.bottom,
                        intArrayOf(
                            Color.argb(245, 255, 255, 255),
                            Color.argb(40, 255, 255, 255),
                            Color.argb(190, 255, 255, 255)
                        ),
                        floatArrayOf(0f, 0.55f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(bodyRect, bodyR, bodyR, rimHighlight)

                // Black glass bezel
                val bezelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        frontRect.left, frontRect.top, frontRect.right, frontRect.bottom,
                        intArrayOf(Color.rgb(15, 18, 24), Color.rgb(5, 7, 10), Color.rgb(12, 15, 20)),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(frontRect, frontR, frontR, bezelPaint)

                // Dark groove between metallic rim and glass bezel
                canvas.drawRoundRect(
                    frontRect,
                    frontR,
                    frontR,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 2f
                        color = Color.argb(210, 0, 0, 0)
                    }
                )

                // Screen 1 bitmap or placeholder
                canvas.save()
                canvas.clipPath(screenPath)
                drawLayeredPhoneScreenContent(
                    context = context,
                    canvas = canvas,
                    screenRect = screenRect,
                    item = item,
                    layerIdx = 0,
                    totalLayers = count,
                    doc = doc,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    lightColor = lightColor,
                    darkColor = darkColor,
                    deepColor = deepColor
                )
                canvas.restore()

                // Subtle inner rim around screen window
                canvas.drawPath(
                    screenPath,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 1.8f
                        color = Color.argb(75, 255, 255, 255)
                    }
                )

                // Solid black Dynamic Island pill + camera lens on the base phone
                val islandW = sw * 0.255f
                val islandH = sh * 0.0225f
                val islandRect = RectF(
                    sw * 0.5f - islandW * 0.5f,
                    sh * 0.015f,
                    sw * 0.5f + islandW * 0.5f,
                    sh * 0.015f + islandH
                )
                canvas.drawRoundRect(
                    islandRect,
                    islandH * 0.5f,
                    islandH * 0.5f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(5, 7, 11) }
                )
                // Subtle camera lens dot inside the right side of the Dynamic Island
                val lensCx = islandRect.right - islandH * 0.52f
                val lensCy = islandRect.centerY()
                val lensR = islandH * 0.24f
                canvas.drawCircle(
                    lensCx,
                    lensCy,
                    lensR,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(22, 32, 58) }
                )
                canvas.drawCircle(
                    lensCx - lensR * 0.25f,
                    lensCy - lensR * 0.25f,
                    lensR * 0.35f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(160, 180, 215, 255) }
                )

                canvas.restore()
            } else {
                // ============================================================
                // LAYERS 1..3: FLOATING OFFSET 3D SCREEN CARDS
                // ============================================================
                // 1. Soft 3D cast drop shadow onto the layer below (to the bottom-left)
                canvas.save()
                canvas.concat(buildLayerMatrix(layerIdx, -24f, 16f))
                val wideShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((155 * doc.sceneShadowStrength.coerceIn(0.2f, 1f)).roundToInt(), 0, 0, 0)
                    maskFilter = BlurMaskFilter(28f, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawRoundRect(screenRect, screenR, screenR, wideShadow)
                canvas.restore()

                canvas.save()
                canvas.concat(buildLayerMatrix(layerIdx, -9f, 6f))
                val tightShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((110 * doc.sceneShadowStrength.coerceIn(0.2f, 1f)).roundToInt(), 0, 0, 0)
                    maskFilter = BlurMaskFilter(10f, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawRoundRect(screenRect, screenR, screenR, tightShadow)
                canvas.restore()

                // 2. Subtle 3D glass card edge thickness on the bottom-left rim
                canvas.save()
                canvas.concat(buildLayerMatrix(layerIdx, -2.6f, 1.8f))
                val glassEdge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, sw, sh,
                        intArrayOf(
                            Color.argb(150, 225, 236, 255),
                            Color.argb(95, 160, 185, 225),
                            Color.argb(145, 215, 228, 250)
                        ),
                        null, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(screenRect, screenR, screenR, glassEdge)
                canvas.restore()

                // 3. Floating screen face
                canvas.save()
                canvas.concat(buildLayerMatrix(layerIdx))

                canvas.save()
                canvas.clipPath(screenPath)
                drawLayeredPhoneScreenContent(
                    context = context,
                    canvas = canvas,
                    screenRect = screenRect,
                    item = item,
                    layerIdx = layerIdx,
                    totalLayers = count,
                    doc = doc,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    lightColor = lightColor,
                    darkColor = darkColor,
                    deepColor = deepColor
                )
                canvas.restore()

                // Crisp glass rim border around the floating screen card
                val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.0f
                    shader = LinearGradient(
                        0f, 0f, sw, sh,
                        intArrayOf(
                            Color.argb(190, 255, 255, 255),
                            Color.argb(75, 255, 255, 255),
                            Color.argb(135, 255, 255, 255)
                        ),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawPath(screenPath, cardBorder)

                // Translucent glass Dynamic Island pill at top-center of floating screen (matching reference screenshot)
                val islandW = sw * 0.24f
                val islandH = sh * 0.021f
                val islandRect = RectF(
                    sw * 0.5f - islandW * 0.5f,
                    sh * 0.015f,
                    sw * 0.5f + islandW * 0.5f,
                    sh * 0.015f + islandH
                )
                canvas.drawRoundRect(
                    islandRect,
                    islandH * 0.5f,
                    islandH * 0.5f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 10, 18, 36) }
                )
                canvas.drawRoundRect(
                    islandRect,
                    islandH * 0.5f,
                    islandH * 0.5f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 1.2f
                        color = Color.argb(80, 255, 255, 255)
                    }
                )

                canvas.restore()
            }
        }
    }

    private fun drawLayeredPhoneScreenContent(
        context: Context,
        canvas: Canvas,
        screenRect: RectF,
        item: LayeredPhoneSlot,
        layerIdx: Int,
        totalLayers: Int,
        doc: PostDoc,
        accentColor: Int,
        secondaryColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int
    ) {
        val bmp = item.bitmap
        val adj = doc.slotAdjust(item.slotIndex)
        if (bmp != null && !bmp.isRecycled) {
            // Solid white backing in case a screenshot has transparent areas
            canvas.drawRect(screenRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
            drawBitmapCenterCrop(canvas, bmp, screenRect, adj.zoom, adj.focusX, adj.focusY)
        } else {
            // Sleek app-screen placeholder for empty gallery preview
            val sw = screenRect.width()
            val sh = screenRect.height()
            val isLightCard = layerIdx > 0
            val cardBg = if (isLightCard) Color.rgb(244, 247, 252) else Color.rgb(248, 250, 254)
            canvas.drawRect(screenRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg })

            // Top app bar header
            val headerH = sh * 0.135f
            val headerRect = RectF(0f, 0f, sw, headerH)
            val headerColor = when (layerIdx) {
                0 -> blendColors(Color.rgb(18, 88, 208), accentColor, 0.25f)
                1 -> Color.rgb(12, 34, 78)
                2 -> Color.rgb(22, 92, 206)
                else -> Color.rgb(26, 102, 218)
            }
            canvas.drawRect(
                headerRect,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, sw, headerH,
                        intArrayOf(headerColor, PostDepth.darken(headerColor, 0.18f)),
                        null, Shader.TileMode.CLAMP
                    )
                }
            )

            // App bar title pill & back circle in the visible left portion
            val backCx = sw * 0.12f
            val backCy = headerH * 0.62f
            canvas.drawCircle(
                backCx,
                backCy,
                sw * 0.048f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(55, 255, 255, 255) }
            )
            canvas.drawRoundRect(
                RectF(sw * 0.20f, backCy - sh * 0.012f, sw * 0.56f, backCy + sh * 0.012f),
                10f, 10f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(215, 255, 255, 255) }
            )

            // "+ PHOTO N" badge positioned in the visible left side on overlapped layers (0..totalLayers-2), or centered on top layer
            val isOverlapped = layerIdx < totalLayers - 1
            val badgeCenterX = if (isOverlapped) sw * 0.27f else sw * 0.50f
            val badgeW = if (isOverlapped) sw * 0.42f else sw * 0.56f
            val badgeH = sh * 0.052f
            val badgeTop = sh * 0.18f
            val badgeRect = RectF(
                badgeCenterX - badgeW * 0.5f,
                badgeTop,
                badgeCenterX + badgeW * 0.5f,
                badgeTop + badgeH
            )
            canvas.drawRoundRect(
                badgeRect,
                badgeH * 0.5f,
                badgeH * 0.5f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = headerColor }
            )

            val hintLabel = "+ PHOTO ${item.slotIndex + 1}"
            val hintTf = PostFonts.get(context, PostFont.BOLD, hintLabel, doc)
            val hPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = hintTf
                color = Color.WHITE
                textSize = (badgeH * 0.42f).coerceIn(14f, 26f)
            }
            val hfm = hPaint.fontMetrics
            canvas.drawText(
                hintLabel,
                badgeRect.centerX() - hPaint.measureText(hintLabel) * 0.5f,
                badgeRect.centerY() - (hfm.ascent + hfm.descent) * 0.5f,
                hPaint
            )

            // Decorative app UI cards below badge
            val padX = sw * 0.06f
            var curY = badgeRect.bottom + sh * 0.035f
            val cardPalette = intArrayOf(
                Color.rgb(218, 236, 224),
                Color.rgb(214, 232, 250),
                Color.rgb(225, 234, 252),
                Color.rgb(238, 228, 248)
            )
            for (row in 0 until 4) {
                val cardH = sh * 0.145f
                val cardR = RectF(padX, curY, sw - padX, curY + cardH)
                val fillCol = if (layerIdx == 1) cardPalette[row % cardPalette.size] else Color.WHITE
                canvas.drawRoundRect(
                    cardR,
                    24f, 24f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillCol }
                )
                canvas.drawRoundRect(
                    cardR,
                    24f, 24f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 2f
                        color = Color.argb(30, 15, 23, 42)
                    }
                )
                val iconCx = cardR.left + sw * 0.14f
                val iconCy = cardR.centerY()
                canvas.drawCircle(
                    iconCx,
                    iconCy,
                    sw * 0.075f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(headerColor, 215) }
                )
                canvas.drawRoundRect(
                    RectF(iconCx + sw * 0.11f, iconCy - sh * 0.016f, cardR.right - sw * 0.12f, iconCy - sh * 0.002f),
                    8f, 8f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(30, 41, 59) }
                )
                canvas.drawRoundRect(
                    RectF(iconCx + sw * 0.11f, iconCy + sh * 0.008f, cardR.right - sw * 0.24f, iconCy + sh * 0.020f),
                    8f, 8f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(148, 163, 184) }
                )
                curY += cardH + sh * 0.022f
            }

            // Bottom navigation bar pill
            val navRect = RectF(sw * 0.04f, sh * 0.90f, sw * 0.96f, sh * 0.978f)
            canvas.drawRoundRect(
                navRect,
                32f, 32f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = headerColor }
            )
        }

        // Subtle diagonal glass sheen across the screen
        val glassPath = Path().apply {
            moveTo(screenRect.left, screenRect.top)
            lineTo(screenRect.left + screenRect.width() * 0.55f, screenRect.top)
            lineTo(screenRect.left + screenRect.width() * 0.15f, screenRect.bottom)
            lineTo(screenRect.left, screenRect.bottom)
            close()
        }
        val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                screenRect.left, screenRect.top,
                screenRect.left + screenRect.width() * 0.55f, screenRect.bottom * 0.55f,
                intArrayOf(Color.argb(28, 255, 255, 255), Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(glassPath, glassPaint)
    }

    /**
     * 45° 3D layered closed book mockup (same 45° axonometric angle and 1..4 dynamic layer design as drawLayered45Phones):
     * - 1 image inserted -> renders only the base 3D closed book (1 layer, centered)
     * - 2 images inserted -> renders base 3D closed book + 1 floating book layer (2 layers)
     * - 3 images inserted -> renders base 3D closed book + 2 floating book layers (3 layers)
     * - 4 images inserted -> renders base 3D closed book + 3 floating book layers (4 layers)
     * - 0 images inserted (default gallery preview) -> renders all 4 layers with sleek book cover / chapter placeholders
     * - Layer 0 (first image) is the 3D closed hardcover book at the bottom-left with a curved 3D spine on the left,
     *   recessed cream paper page block with riffle lines on the bottom edge, overhanging back cover board, and
     *   French-joint spine hinge groove on the front cover.
     * - Higher layers (1..3) step out to the top-right by ~half a book width so half of each layer remains visible.
     */
    private fun drawLayered45Books(
        context: Context,
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        p1: Bitmap?,
        p2: Bitmap?,
        p3: Bitmap?,
        p4: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int
    ) {
        if (rect.width() <= 12f || rect.height() <= 12f) return

        val rawSlots = listOf(
            LayeredPhoneSlot(p1?.takeIf { !it.isRecycled }, 0),
            LayeredPhoneSlot(p2?.takeIf { !it.isRecycled }, 1),
            LayeredPhoneSlot(p3?.takeIf { !it.isRecycled }, 2),
            LayeredPhoneSlot(p4?.takeIf { !it.isRecycled }, 3)
        )
        val loadedSlots = rawSlots.filter { it.bitmap != null }

        val activeLayers: List<LayeredPhoneSlot> = when {
            doc.fillEmptyWithFirst && loadedSlots.isNotEmpty() -> {
                val firstBmp = loadedSlots.first().bitmap
                val firstIdx = loadedSlots.first().slotIndex
                rawSlots.map { slot ->
                    if (slot.bitmap != null) slot else LayeredPhoneSlot(firstBmp, firstIdx)
                }
            }
            loadedSlots.isNotEmpty() -> loadedSlots
            else -> rawSlots // 0 images loaded yet: show 4-layer book preview in template strip & canvas
        }

        val count = activeLayers.size.coerceIn(1, 4)

        // Canonical hardcover book proportions (680 x 1000)
        val bh = 1000f
        val bw = 680f
        val rSpine = 10f
        val rFore = 24f
        val coverRadii = floatArrayOf(
            rSpine, rSpine,
            rFore, rFore,
            rFore, rFore,
            rSpine, rSpine
        )

        // Exact same 45° 3D axonometric basis vectors as the layered phone screens:
        val ux = 0.82f
        val uy = 0.072f
        val vx = 0.235f
        val vy = 0.92f

        val projBookW = bw * ux
        val projBookH = bh * vy

        // Each floating book layer steps right by ~49% of the projected book width and up along the 3D normal
        val stepX = projBookW * 0.49f
        val stepY = -projBookH * 0.123f

        // 3D book thickness extrusion vector for the base closed book (down and left)
        val extX = -44f
        val extY = 29f

        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY

        fun includeCanonicalPoint(layerIdx: Int, cx: Float, cy: Float, extraDx: Float = 0f, extraDy: Float = 0f) {
            val px = layerIdx * stepX + cx * ux + cy * vx + extraDx
            val py = layerIdx * stepY + cx * uy + cy * vy + extraDy
            if (px < minX) minX = px
            if (px > maxX) maxX = px
            if (py < minY) minY = py
            if (py > maxY) maxY = py
        }

        // Base layer (index 0) includes the 3D book spine & bottom page block thickness extrusion
        for ((cx, cy) in arrayOf(
            -8f to -4f,
            bw + 4f to -4f,
            bw + 4f to bh + 6f,
            -8f to bh + 6f
        )) {
            includeCanonicalPoint(0, cx, cy, 0f, 0f)
            includeCanonicalPoint(0, cx, cy, extX * 1.15f, extY * 1.15f)
        }

        // Floating layers (1 until count)
        for (i in 1 until count) {
            for ((cx, cy) in arrayOf(
                0f to 0f,
                bw to 0f,
                bw to bh,
                0f to bh
            )) {
                includeCanonicalPoint(i, cx, cy, 0f, 0f)
            }
        }

        val unscaledW = (maxX - minX).coerceAtLeast(1f)
        val unscaledH = (maxY - minY).coerceAtLeast(1f)
        val fitScale = min(rect.width() / unscaledW, rect.height() / unscaledH)
        val fitTx = rect.centerX() - (minX + maxX) * 0.5f * fitScale
        val fitTy = rect.centerY() - (minY + maxY) * 0.5f * fitScale

        fun buildLayerMatrix(layerIdx: Int, extraDx: Float = 0f, extraDy: Float = 0f): Matrix {
            val ox = layerIdx * stepX + extraDx
            val oy = layerIdx * stepY + extraDy
            return Matrix().apply {
                setValues(
                    floatArrayOf(
                        ux, vx, ox,
                        uy, vy, oy,
                        0f, 0f, 1f
                    )
                )
                postScale(fitScale, fitScale)
                postTranslate(fitTx, fitTy)
            }
        }

        val coverRect = RectF(0f, 0f, bw, bh)
        val coverPath = Path().apply { addRoundRect(coverRect, coverRadii, Path.Direction.CW) }

        // Rich book-cloth / hardcover spine palette harmonized with the look accent
        val spineBase = blendColors(Color.rgb(18, 28, 48), accentColor, 0.24f)
        val spineDark = PostDepth.darken(spineBase, 0.48f)
        val spineLight = PostDepth.lighten(spineBase, 0.30f)
        val foilGold = blendColors(Color.rgb(245, 198, 92), accentColor, 0.35f)

        // Draw layers in back-to-front order: Layer 0 (base 3D closed book) -> Layer 1 -> Layer 2 -> Layer 3
        for (layerIdx in 0 until count) {
            val item = activeLayers[layerIdx]
            if (layerIdx == 0) {
                // ============================================================
                // LAYER 0: BASE 3D CLOSED HARDCOVER BOOK + COVER 1
                // ============================================================
                // 1. Deep floor drop shadow under the 3D closed book
                canvas.save()
                canvas.concat(buildLayerMatrix(0, extX * 1.65f, extY * 1.85f))
                val baseShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((180 * doc.sceneShadowStrength.coerceIn(0.2f, 1f)).roundToInt(), 0, 0, 0)
                    maskFilter = BlurMaskFilter(38f, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawPath(coverPath, baseShadowPaint)
                canvas.restore()

                // 2. Back Hardcover Board (at full 3D extrusion depth f = 0.88..1.0)
                val backBoardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, bw, bh,
                        intArrayOf(spineDark, spineBase, spineDark),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                for (s in 24 downTo 21) {
                    val f = s / 24f
                    canvas.save()
                    canvas.concat(buildLayerMatrix(0, extX * f, extY * f))
                    canvas.drawPath(coverPath, backBoardPaint)
                    canvas.restore()
                }

                // 3. Recessed 3D Closed Paper Page Block (visible along the bottom & fore-edge between back and front covers)
                // Inset slightly from the right and bottom so the hardcover boards overhang the paper block like a real book
                val pageBlockRect = RectF(bw * 0.045f, bh * 0.015f, bw - 12f, bh - 7f)
                val pageBlockRadii = floatArrayOf(
                    4f, 4f,
                    16f, 16f,
                    16f, 16f,
                    4f, 4f
                )
                val pageBlockPath = Path().apply { addRoundRect(pageBlockRect, pageBlockRadii, Path.Direction.CW) }
                val totalSlices = 28
                for (s in 24 downTo 4) {
                    val f = s / totalSlices.toFloat()
                    // Alternating fine cream/ivory paper tone across page slices for realistic paper riffle texture
                    val riffle = if (s % 2 == 0) 0 else -11
                    // Subtle shadow near the front cover overhang (s <= 6) and back cover (s >= 22)
                    val shade = when {
                        s <= 6 -> -18
                        s >= 23 -> -12
                        else -> 0
                    }
                    val rCol = (244 + riffle + shade).coerceIn(180, 252)
                    val gCol = (239 + riffle + shade).coerceIn(175, 248)
                    val bCol = (226 + riffle + shade).coerceIn(162, 238)
                    val pagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            pageBlockRect.left, pageBlockRect.bottom - 30f, pageBlockRect.right, pageBlockRect.bottom,
                            intArrayOf(
                                Color.rgb((rCol - 18).coerceAtLeast(150), (gCol - 18).coerceAtLeast(145), (bCol - 18).coerceAtLeast(135)),
                                Color.rgb(rCol, gCol, bCol),
                                Color.rgb((rCol - 10).coerceAtLeast(160), (gCol - 10).coerceAtLeast(155), (bCol - 10).coerceAtLeast(145))
                            ),
                            floatArrayOf(0f, 0.45f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.save()
                    canvas.concat(buildLayerMatrix(0, extX * f, extY * f))
                    canvas.drawPath(pageBlockPath, pagePaint)
                    canvas.restore()
                }

                // Cloth headband tucked at the bottom-left spine corner of the page block
                canvas.save()
                canvas.concat(buildLayerMatrix(0, extX * 0.50f, extY * 0.50f))
                val headbandRect = RectF(bw * 0.035f, bh - 14f, bw * 0.088f, bh - 4f)
                canvas.drawRoundRect(
                    headbandRect,
                    4f, 4f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = foilGold }
                )
                canvas.restore()

                // 4. 3D Curved Hardcover Book Spine along the Left Wall (extruded across f = 1.0 down to 0.0)
                val spineStripRect = RectF(-4f, 0f, bw * 0.068f, bh)
                val spineRadii = floatArrayOf(12f, 12f, 4f, 4f, 4f, 4f, 12f, 12f)
                val spineStripPath = Path().apply { addRoundRect(spineStripRect, spineRadii, Path.Direction.CW) }
                for (s in totalSlices downTo 1) {
                    val f = s / totalSlices.toFloat()
                    // Cylindrical lighting curve across the 3D rounded book spine
                    val spineSliceColor = when {
                        f > 0.78f -> blendColors(spineDark, Color.BLACK, ((f - 0.78f) / 0.22f) * 0.45f)
                        f > 0.42f -> blendColors(spineBase, spineDark, (f - 0.42f) / 0.36f)
                        f > 0.18f -> blendColors(spineLight, spineBase, (f - 0.18f) / 0.24f)
                        else -> blendColors(spineBase, spineLight, f / 0.18f)
                    }
                    val spinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spineSliceColor }
                    // Bulge the middle slices slightly outward to the left so the spine has a true rounded 3D profile
                    val curveBulge = kotlin.math.sin(f * Math.PI).toFloat() * (-5.5f)
                    canvas.save()
                    canvas.concat(buildLayerMatrix(0, extX * f + curveBulge, extY * f))
                    canvas.drawPath(spineStripPath, spinePaint)
                    canvas.restore()
                }

                // Raised spine ribs / gold foil bands wrapping across the curved 3D spine wall
                val ribFractions = floatArrayOf(0.09f, 0.16f, 0.84f, 0.91f)
                for (rf in ribFractions) {
                    val ribRect = RectF(-4.5f, bh * rf - 3.5f, bw * 0.064f, bh * rf + 3.5f)
                    for (s in totalSlices downTo 2 step 2) {
                        val f = s / totalSlices.toFloat()
                        val curveBulge = kotlin.math.sin(f * Math.PI).toFloat() * (-6.2f)
                        val ribCol = if (f in 0.18f..0.52f) PostDepth.lighten(foilGold, 0.22f) else PostDepth.darken(foilGold, 0.25f)
                        canvas.save()
                        canvas.concat(buildLayerMatrix(0, extX * f + curveBulge, extY * f))
                        canvas.drawRoundRect(
                            ribRect,
                            3f, 3f,
                            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(ribCol, 210) }
                        )
                        canvas.restore()
                    }
                }

                // 5. Front Hardcover Board Thickness Lip (f = 0.11 down to 0.02)
                val frontBoardEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, bw, bh,
                        intArrayOf(spineLight, spineBase, spineDark, spineLight),
                        floatArrayOf(0f, 0.35f, 0.75f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                for (s in 3 downTo 1) {
                    val f = s / totalSlices.toFloat()
                    canvas.save()
                    canvas.concat(buildLayerMatrix(0, extX * f, extY * f))
                    canvas.drawPath(coverPath, frontBoardEdgePaint)
                    canvas.restore()
                }

                // 6. Front Hardcover Face (Book Cover 1)
                canvas.save()
                canvas.concat(buildLayerMatrix(0))

                canvas.save()
                canvas.clipPath(coverPath)
                drawLayeredBookContent(
                    context = context,
                    canvas = canvas,
                    bookRect = coverRect,
                    item = item,
                    layerIdx = 0,
                    totalLayers = count,
                    doc = doc,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    lightColor = lightColor,
                    darkColor = darkColor,
                    deepColor = deepColor
                )

                // Physical 3D Book Spine Wrap & French-Joint Hinge Groove overlaid on the front cover
                val hingeX = bw * 0.064f
                // Left spine wrap shading (0..hingeX)
                val spineWrapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, hingeX, 0f,
                        intArrayOf(
                            Color.argb(120, 0, 0, 0),
                            Color.argb(55, 255, 255, 255),
                            Color.argb(25, 255, 255, 255),
                            Color.argb(145, 0, 0, 0)
                        ),
                        floatArrayOf(0f, 0.28f, 0.72f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(RectF(0f, 0f, hingeX, bh), spineWrapPaint)

                // Indented French-joint hinge crease + bright board ridge highlight
                val grooveW = bw * 0.022f
                val groovePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        hingeX, 0f, hingeX + grooveW, 0f,
                        intArrayOf(
                            Color.argb(175, 0, 0, 0),
                            Color.argb(45, 0, 0, 0),
                            Color.argb(140, 255, 255, 255),
                            Color.TRANSPARENT
                        ),
                        floatArrayOf(0f, 0.38f, 0.68f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(RectF(hingeX, 0f, hingeX + grooveW, bh), groovePaint)
                canvas.restore()

                // Crisp hardcover board rim highlight around the front cover
                val coverRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.4f
                    shader = LinearGradient(
                        0f, 0f, bw, bh,
                        intArrayOf(
                            Color.argb(220, 255, 255, 255),
                            Color.argb(70, 255, 255, 255),
                            Color.argb(165, 255, 255, 255)
                        ),
                        floatArrayOf(0f, 0.55f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawPath(coverPath, coverRimPaint)

                canvas.restore()
            } else {
                // ============================================================
                // LAYERS 1..3: FLOATING OFFSET 3D BOOK COVER / PAGE LAYERS
                // ============================================================
                // 1. Soft 3D cast drop shadow onto the book layer below (to the bottom-left)
                canvas.save()
                canvas.concat(buildLayerMatrix(layerIdx, -26f, 18f))
                val wideShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((160 * doc.sceneShadowStrength.coerceIn(0.2f, 1f)).roundToInt(), 0, 0, 0)
                    maskFilter = BlurMaskFilter(30f, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawPath(coverPath, wideShadow)
                canvas.restore()

                canvas.save()
                canvas.concat(buildLayerMatrix(layerIdx, -10f, 7f))
                val tightShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((115 * doc.sceneShadowStrength.coerceIn(0.2f, 1f)).roundToInt(), 0, 0, 0)
                    maskFilter = BlurMaskFilter(11f, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawPath(coverPath, tightShadow)
                canvas.restore()

                // 2. 3D Book Page / Cover Card Thickness on the bottom-left edge
                val cardEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, bw, bh,
                        intArrayOf(
                            Color.rgb(225, 220, 208),
                            Color.rgb(190, 184, 172),
                            Color.rgb(236, 232, 222)
                        ),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                for (s in 3 downTo 1) {
                    val f = s / 3f
                    canvas.save()
                    canvas.concat(buildLayerMatrix(layerIdx, -4.8f * f, 3.2f * f))
                    canvas.drawPath(coverPath, cardEdgePaint)
                    canvas.restore()
                }

                // 3. Floating Book Layer Face
                canvas.save()
                canvas.concat(buildLayerMatrix(layerIdx))

                canvas.save()
                canvas.clipPath(coverPath)
                drawLayeredBookContent(
                    context = context,
                    canvas = canvas,
                    bookRect = coverRect,
                    item = item,
                    layerIdx = layerIdx,
                    totalLayers = count,
                    doc = doc,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    lightColor = lightColor,
                    darkColor = darkColor,
                    deepColor = deepColor
                )

                // Subtle book page/cover binding crease along the left margin of each floating layer
                val pageHingeX = bw * 0.052f
                val pageCreasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, pageHingeX + bw * 0.018f, 0f,
                        intArrayOf(
                            Color.argb(65, 0, 0, 0),
                            Color.argb(25, 255, 255, 255),
                            Color.argb(85, 0, 0, 0),
                            Color.argb(95, 255, 255, 255),
                            Color.TRANSPARENT
                        ),
                        floatArrayOf(0f, 0.55f, 0.76f, 0.88f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(RectF(0f, 0f, pageHingeX + bw * 0.018f, bh), pageCreasePaint)
                canvas.restore()

                // Crisp book page/cover rim border
                val layerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.0f
                    shader = LinearGradient(
                        0f, 0f, bw, bh,
                        intArrayOf(
                            Color.argb(200, 255, 255, 255),
                            Color.argb(85, 255, 255, 255),
                            Color.argb(150, 255, 255, 255)
                        ),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawPath(coverPath, layerBorder)

                canvas.restore()
            }
        }
    }

    private fun drawLayeredBookContent(
        context: Context,
        canvas: Canvas,
        bookRect: RectF,
        item: LayeredPhoneSlot,
        layerIdx: Int,
        totalLayers: Int,
        doc: PostDoc,
        accentColor: Int,
        secondaryColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int
    ) {
        val bmp = item.bitmap
        val adj = doc.slotAdjust(item.slotIndex)
        val bw = bookRect.width()
        val bh = bookRect.height()

        if (bmp != null && !bmp.isRecycled) {
            canvas.drawRect(bookRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(250, 248, 244) })
            drawBitmapCenterCrop(canvas, bmp, bookRect, adj.zoom, adj.focusX, adj.focusY)
        } else {
            val isOverlapped = layerIdx < totalLayers - 1
            if (layerIdx == 0) {
                // Base Layer 0 Placeholder: Rich 3D Hardcover Book Cover
                val coverPrimary = blendColors(Color.rgb(14, 52, 124), accentColor, 0.32f)
                val coverDeep = PostDepth.darken(coverPrimary, 0.42f)
                canvas.drawRect(
                    bookRect,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f, 0f, bw, bh,
                            intArrayOf(coverPrimary, coverDeep, PostDepth.darken(coverDeep, 0.25f)),
                            floatArrayOf(0f, 0.62f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    }
                )

                // Top gold/accent editorial band on book cover
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = blendColors(Color.rgb(245, 185, 66), accentColor, 0.35f)
                }
                canvas.drawRect(RectF(bw * 0.064f, bh * 0.06f, bw, bh * 0.072f), bandPaint)
                canvas.drawRect(RectF(bw * 0.064f, bh * 0.91f, bw, bh * 0.918f), bandPaint)

                // Book cover decorative frame & emblem in visible region
                val contentLeft = bw * 0.12f
                val contentRight = if (isOverlapped) bw * 0.48f else bw * 0.90f
                val centerX = (contentLeft + contentRight) * 0.5f

                // "+ PHOTO 1" pill badge
                val badgeW = (contentRight - contentLeft).coerceAtLeast(bw * 0.34f)
                val badgeH = bh * 0.056f
                val badgeTop = bh * 0.14f
                val badgeRect = RectF(centerX - badgeW * 0.5f, badgeTop, centerX + badgeW * 0.5f, badgeTop + badgeH)
                canvas.drawRoundRect(
                    badgeRect,
                    badgeH * 0.5f,
                    badgeH * 0.5f,
                    bandPaint
                )

                val hintLabel = "+ PHOTO ${item.slotIndex + 1}"
                val hintTf = PostFonts.get(context, PostFont.BOLD, hintLabel, doc)
                val hPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = hintTf
                    color = Color.rgb(12, 18, 30)
                    textSize = (badgeH * 0.42f).coerceIn(15f, 26f)
                }
                val hfm = hPaint.fontMetrics
                canvas.drawText(
                    hintLabel,
                    badgeRect.centerX() - hPaint.measureText(hintLabel) * 0.5f,
                    badgeRect.centerY() - (hfm.ascent + hfm.descent) * 0.5f,
                    hPaint
                )

                // Cover title lines & emblem illustration
                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(230, 255, 255, 255) }
                val subLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(145, 220, 232, 255) }
                canvas.drawRoundRect(RectF(contentLeft, bh * 0.25f, contentRight, bh * 0.282f), 8f, 8f, linePaint)
                canvas.drawRoundRect(RectF(contentLeft, bh * 0.302f, contentLeft + (contentRight - contentLeft) * 0.78f, bh * 0.332f), 8f, 8f, linePaint)
                canvas.drawRoundRect(RectF(contentLeft, bh * 0.352f, contentLeft + (contentRight - contentLeft) * 0.58f, bh * 0.372f), 6f, 6f, subLinePaint)

                // Geometric book cover centerpiece card
                val artRect = RectF(contentLeft, bh * 0.43f, contentRight, bh * 0.78f)
                canvas.drawRoundRect(
                    artRect,
                    20f, 20f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(48, 255, 255, 255) }
                )
                canvas.drawRoundRect(
                    artRect,
                    20f, 20f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 2.2f
                        color = Color.argb(120, 255, 255, 255)
                    }
                )
                val emblemR = min(artRect.width(), artRect.height()) * 0.28f
                canvas.drawCircle(artRect.centerX(), artRect.centerY(), emblemR, bandPaint)
                canvas.drawCircle(
                    artRect.centerX(),
                    artRect.centerY(),
                    emblemR * 0.58f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = coverDeep }
                )
            } else {
                // Floating Book Layers 1..3 Placeholder: Crisp Book Chapter / Textbook Pages
                val pageBg = if (layerIdx % 2 == 1) Color.rgb(250, 248, 242) else Color.rgb(245, 247, 252)
                canvas.drawRect(bookRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pageBg })

                val headerH = bh * 0.13f
                val headerColor = when (layerIdx) {
                    1 -> Color.rgb(16, 44, 96)
                    2 -> blendColors(Color.rgb(20, 88, 198), accentColor, 0.28f)
                    else -> Color.rgb(24, 102, 214)
                }
                canvas.drawRect(
                    RectF(0f, 0f, bw, headerH),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f, 0f, bw, headerH,
                            intArrayOf(headerColor, PostDepth.darken(headerColor, 0.18f)),
                            null, Shader.TileMode.CLAMP
                        )
                    }
                )

                // Chapter header bars
                canvas.drawRoundRect(
                    RectF(bw * 0.10f, headerH * 0.30f, bw * 0.28f, headerH * 0.44f),
                    6f, 6f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(150, 255, 255, 255) }
                )
                canvas.drawRoundRect(
                    RectF(bw * 0.10f, headerH * 0.54f, bw * 0.46f, headerH * 0.74f),
                    8f, 8f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(235, 255, 255, 255) }
                )

                // "+ PHOTO N" badge in visible left column when overlapped, or centered on top layer
                val badgeCenterX = if (isOverlapped) bw * 0.28f else bw * 0.52f
                val badgeW = if (isOverlapped) bw * 0.38f else bw * 0.48f
                val badgeH = bh * 0.052f
                val badgeTop = bh * 0.17f
                val badgeRect = RectF(
                    badgeCenterX - badgeW * 0.5f,
                    badgeTop,
                    badgeCenterX + badgeW * 0.5f,
                    badgeTop + badgeH
                )
                canvas.drawRoundRect(
                    badgeRect,
                    badgeH * 0.5f,
                    badgeH * 0.5f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = headerColor }
                )

                val hintLabel = "+ PHOTO ${item.slotIndex + 1}"
                val hintTf = PostFonts.get(context, PostFont.BOLD, hintLabel, doc)
                val hPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = hintTf
                    color = Color.WHITE
                    textSize = (badgeH * 0.42f).coerceIn(15f, 26f)
                }
                val hfm = hPaint.fontMetrics
                canvas.drawText(
                    hintLabel,
                    badgeRect.centerX() - hPaint.measureText(hintLabel) * 0.5f,
                    badgeRect.centerY() - (hfm.ascent + hfm.descent) * 0.5f,
                    hPaint
                )

                // Structured textbook blocks & lines below badge
                val padL = bw * 0.10f
                val padR = bw * 0.92f
                var curY = badgeRect.bottom + bh * 0.035f
                val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(34, 45, 66) }
                val mutedInkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(148, 160, 180) }

                for (sec in 0 until 3) {
                    val boxH = bh * 0.19f
                    val boxRect = RectF(padL, curY, padR, curY + boxH)
                    canvas.drawRoundRect(
                        boxRect,
                        18f, 18f,
                        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                    )
                    canvas.drawRoundRect(
                        boxRect,
                        18f, 18f,
                        Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            strokeWidth = 1.8f
                            color = Color.argb(32, 15, 23, 42)
                        }
                    )
                    // Left accent callout bar inside textbook card
                    canvas.drawRoundRect(
                        RectF(boxRect.left + bw * 0.025f, boxRect.top + boxH * 0.16f, boxRect.left + bw * 0.042f, boxRect.bottom - boxH * 0.16f),
                        6f, 6f,
                        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(headerColor, 215) }
                    )
                    val textL = boxRect.left + bw * 0.07f
                    canvas.drawRoundRect(
                        RectF(textL, boxRect.top + boxH * 0.22f, boxRect.right - bw * 0.14f, boxRect.top + boxH * 0.34f),
                        6f, 6f,
                        inkPaint
                    )
                    canvas.drawRoundRect(
                        RectF(textL, boxRect.top + boxH * 0.46f, boxRect.right - bw * 0.08f, boxRect.top + boxH * 0.56f),
                        6f, 6f,
                        mutedInkPaint
                    )
                    canvas.drawRoundRect(
                        RectF(textL, boxRect.top + boxH * 0.66f, boxRect.right - bw * 0.22f, boxRect.top + boxH * 0.76f),
                        6f, 6f,
                        mutedInkPaint
                    )
                    curY += boxH + bh * 0.028f
                }

                // Bottom book page rule & folio bar
                canvas.drawRect(
                    RectF(padL, bh * 0.92f, padR, bh * 0.924f),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(45, 15, 23, 42) }
                )
            }
        }

        // Subtle paper/lamination sheen across the book cover/page
        val sheenPath = Path().apply {
            moveTo(bookRect.left, bookRect.top)
            lineTo(bookRect.left + bw * 0.56f, bookRect.top)
            lineTo(bookRect.left + bw * 0.16f, bookRect.bottom)
            lineTo(bookRect.left, bookRect.bottom)
            close()
        }
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                bookRect.left, bookRect.top,
                bookRect.left + bw * 0.56f, bookRect.bottom * 0.56f,
                intArrayOf(Color.argb(32, 255, 255, 255), Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(sheenPath, sheenPaint)
    }

    private fun drawSingle3DDevice(
        context: Context,
        canvas: Canvas,
        rect: RectF,
        rotZ: Float,
        tiltX: Float,
        tiltY: Float,
        screenPhoto: Bitmap?,
        slotIndex: Int,
        accentColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        doc: PostDoc,
        isTablet: Boolean
    ) {
        val w = rect.width()
        val h = rect.height()
        if (w <= 8f || h <= 8f) return

        // Ground contact shadow beneath floating 3D device
        PostDepth.contactShadow(
            canvas = canvas,
            cx = rect.centerX(),
            cy = rect.bottom + min(w, h) * 0.03f,
            rx = w * 0.44f,
            ry = min(w, h) * 0.08f,
            strength = doc.sceneShadowStrength
        )

        canvas.save()
        val cx = rect.centerX()
        val cy = rect.centerY()

        // Apply 3D Camera rotation around device center
        if (tiltX != 0f || tiltY != 0f || rotZ != 0f) {
            val cam = Camera()
            cam.save()
            cam.setLocation(0f, 0f, -24f)
            cam.rotateX(tiltX.coerceIn(-28f, 28f))
            cam.rotateY(tiltY.coerceIn(-28f, 28f))
            val m = Matrix()
            cam.getMatrix(m)
            cam.restore()
            m.preTranslate(-cx, -cy)
            m.postTranslate(cx, cy)
            canvas.concat(m)
            if (rotZ != 0f) {
                canvas.rotate(rotZ, cx, cy)
            }
        }

        val outerR = min(w, h) * (if (isTablet) 0.085f else 0.14f)

        // 1. Ambient & contact floor shadow
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(145, 0, 0, 0)
            maskFilter = BlurMaskFilter(max(8f, min(w, h) * 0.09f), BlurMaskFilter.Blur.NORMAL)
        }
        val shOffX = -tiltY * 0.9f
        val shOffY = max(8f, min(w, h) * 0.055f)
        canvas.drawRoundRect(
            RectF(rect.left + shOffX, rect.top + shOffY, rect.right + shOffX, rect.bottom + shOffY),
            outerR, outerR, shadowPaint
        )

        // 2. 3D Extruded metallic side rail thickness
        val extrudeX = (-tiltY * 0.55f).coerceIn(-w * 0.045f, w * 0.045f)
        val extrudeY = (tiltX * 0.45f).coerceIn(-h * 0.03f, h * 0.03f)
        val railPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(
                    blendColors(accentColor, Color.BLACK, 0.55f),
                    Color.rgb(28, 34, 48),
                    blendColors(accentColor, Color.WHITE, 0.25f)
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        for (step in 6 downTo 1) {
            val f = step / 6f
            val rRail = RectF(
                rect.left + extrudeX * f,
                rect.top + extrudeY * f,
                rect.right + extrudeX * f,
                rect.bottom + extrudeY * f
            )
            canvas.drawRoundRect(rRail, outerR, outerR, railPaint)
        }

        // 3. Chassis body
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(Color.rgb(38, 43, 56), Color.rgb(12, 15, 22), Color.rgb(26, 30, 42)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, outerR, outerR, bodyPaint)

        // Metallic specular bezel rim
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, min(w, h) * 0.009f)
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(withAlpha(lightColor, 220), withAlpha(accentColor, 180), withAlpha(lightColor, 70)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, outerR, outerR, rimPaint)

        // 4. Inner screen
        val bezel = min(w, h) * (if (isTablet) 0.042f else 0.048f)
        val screenRect = RectF(rect.left + bezel, rect.top + bezel, rect.right - bezel, rect.bottom - bezel)
        val screenR = (outerR - bezel * 0.8f).coerceAtLeast(6f)
        val screenPath = Path().apply { addRoundRect(screenRect, screenR, screenR, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(screenPath)

        val adj = doc.slotAdjust(slotIndex)
        if (screenPhoto != null && !screenPhoto.isRecycled) {
            drawBitmapCenterCrop(canvas, screenPhoto, screenRect, adj.zoom, adj.focusX, adj.focusY)
        } else {
            // Branded placeholder screen with "+ Photo N" hint (geometry + hint only; never duplicates slot text)
            val bgGrad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    screenRect.left, screenRect.top, screenRect.right, screenRect.bottom,
                    intArrayOf(deepColor, darkColor, blendColors(deepColor, accentColor, 0.32f)),
                    floatArrayOf(0f, 0.65f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(screenRect, bgGrad)

            val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    screenRect.centerX(), screenRect.top + screenRect.height() * 0.34f,
                    max(12f, screenRect.width() * 0.65f),
                    intArrayOf(withAlpha(accentColor, 135), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(screenRect, orbPaint)

            val cardMargin = screenRect.width() * 0.09f
            val innerCard = RectF(
                screenRect.left + cardMargin,
                screenRect.top + screenRect.height() * 0.18f,
                screenRect.right - cardMargin,
                screenRect.bottom - screenRect.height() * 0.14f
            )
            val cr = screenRect.width() * 0.06f
            canvas.drawRoundRect(innerCard, cr, cr, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(185, 15, 22, 36) })
            canvas.drawRoundRect(
                innerCard, cr, cr,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = max(1.5f, screenRect.width() * 0.006f)
                    color = withAlpha(accentColor, 165)
                }
            )

            // Decorative UI bars + subtle "+ Photo N" pill
            val pillH = (innerCard.height() * 0.14f).coerceIn(14f, 44f)
            val pillRect = RectF(
                innerCard.left + innerCard.width() * 0.14f,
                innerCard.top + innerCard.height() * 0.12f,
                innerCard.right - innerCard.width() * 0.14f,
                innerCard.top + innerCard.height() * 0.12f + pillH
            )
            canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(accentColor, 220) })

            val hintLabel = "+ PHOTO ${slotIndex + 1}"
            val hintTf = PostFonts.get(context, PostFont.BOLD, hintLabel, doc)
            val hPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = hintTf
                color = darkColor
                textSize = (pillH * 0.46f).coerceIn(9f, 22f)
            }
            val hfm = hPaint.fontMetrics
            canvas.drawText(
                hintLabel,
                pillRect.centerX() - hPaint.measureText(hintLabel) / 2f,
                pillRect.centerY() - (hfm.ascent + hfm.descent) / 2f,
                hPaint
            )

            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(lightColor, 195) }
            val mutedBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(lightColor, 85) }
            val barL = innerCard.left + innerCard.width() * 0.12f
            var barY = pillRect.bottom + innerCard.height() * 0.12f
            val barH = max(4f, innerCard.height() * 0.045f)
            canvas.drawRoundRect(RectF(barL, barY, innerCard.right - innerCard.width() * 0.14f, barY + barH), barH / 2f, barH / 2f, barPaint)
            barY += barH * 2.1f
            canvas.drawRoundRect(RectF(barL, barY, innerCard.right - innerCard.width() * 0.26f, barY + barH), barH / 2f, barH / 2f, barPaint)
            barY += barH * 2.3f
            canvas.drawRoundRect(RectF(barL, barY, innerCard.right - innerCard.width() * 0.20f, barY + barH * 0.75f), barH / 2f, barH / 2f, mutedBar)
        }

        // 5. Diagonal glass reflection sheen across screen
        val glassPath = Path().apply {
            moveTo(screenRect.left, screenRect.top)
            lineTo(screenRect.left + screenRect.width() * 0.62f, screenRect.top)
            lineTo(screenRect.left + screenRect.width() * 0.18f, screenRect.bottom)
            lineTo(screenRect.left, screenRect.bottom)
            close()
        }
        val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                screenRect.left, screenRect.top,
                screenRect.left + screenRect.width() * 0.6f, screenRect.bottom * 0.6f,
                intArrayOf(Color.argb(46, 255, 255, 255), Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(glassPath, glassPaint)
        canvas.restore()

        // 6. Dynamic island / camera punch-hole
        if (!isTablet) {
            val islandW = screenRect.width() * 0.24f
            val islandH = max(5f, screenRect.height() * 0.022f)
            val islandRect = RectF(
                screenRect.centerX() - islandW / 2f,
                screenRect.top + islandH * 0.65f,
                screenRect.centerX() + islandW / 2f,
                screenRect.top + islandH * 1.65f
            )
            canvas.drawRoundRect(islandRect, islandH / 2f, islandH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(6, 8, 12) })
        }

        canvas.restore()
    }

    // ========================================================================
    // P3.2 — CUTOUT STACK (Rim Glow, Sticker Edge, Ground Shadow, Default Subject)
    // ========================================================================

    fun drawCutoutSubject(
        canvas: Canvas,
        cutoutBitmap: Bitmap?,
        doc: PostDoc,
        layout: TemplateLayout,
        accentColor: Int,
        lightColor: Int,
        darkColor: Int,
        w: Float,
        h: Float
    ) {
        val style = doc.cutoutStyle
        val defaultCx = when (val c = layout.cutout) {
            is CutoutBox -> c.x + c.w * 0.5f
            is PostPhotoArea -> c.x + c.w * 0.5f
            else -> 0.5f
        }
        val defaultBottomY = when (val c = layout.cutout) {
            is CutoutBox -> c.y + c.h
            is PostPhotoArea -> c.y + c.h
            else -> 0.94f
        }
        val normCx = if (doc.cutoutX == 0.5f && doc.cutoutY == 0.94f) defaultCx else doc.cutoutX
        val normBottomY = if (doc.cutoutX == 0.5f && doc.cutoutY == 0.94f) defaultBottomY else doc.cutoutY

        if (cutoutBitmap == null || cutoutBitmap.isRecycled) {
            if (!layout.cutoutShowDefault && layout.cutout == null) return
            drawDefaultSubjectSilhouette(canvas, doc, normCx, normBottomY, accentColor, lightColor, darkColor, w, h)
            return
        }

        val scale = doc.cutoutScale.coerceIn(0.35f, 2.4f)
        val targetH = h * 0.66f * scale
        val aspect = cutoutBitmap.width.toFloat() / max(1, cutoutBitmap.height).toFloat()
        val targetW = targetH * aspect
        val cx = normCx * w
        val bottomY = normBottomY * h
        val dst = RectF(cx - targetW / 2f, bottomY - targetH, cx + targetW / 2f, bottomY)

        // 1. Ground contact shadow ellipse
        val floorRect = RectF(cx - targetW * 0.42f, bottomY - targetH * 0.06f, cx + targetW * 0.42f, bottomY + targetH * 0.05f)
        val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                floorRect.centerX(), floorRect.centerY(),
                max(10f, floorRect.width() * 0.5f),
                intArrayOf(Color.argb(150, 0, 0, 0), Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(floorRect, floorPaint)

        // 2. Style treatment (Rim glow or White sticker edge)
        when (style) {
            CutoutStyle.RIM_GLOW -> {
                val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = PorterDuffColorFilter(withAlpha(accentColor, 195), PorterDuff.Mode.SRC_IN)
                    maskFilter = BlurMaskFilter(max(8f, min(w, h) * 0.022f), BlurMaskFilter.Blur.NORMAL)
                }
                val expand = min(w, h) * 0.012f
                canvas.drawBitmap(
                    cutoutBitmap,
                    null,
                    RectF(dst.left - expand, dst.top - expand, dst.right + expand, dst.bottom),
                    glowPaint
                )
            }
            CutoutStyle.STICKER_EDGE -> {
                val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN)
                }
                val off = max(4f, min(w, h) * 0.010f)
                for (deg in 0 until 360 step 30) {
                    val rad = Math.toRadians(deg.toDouble())
                    val dx = (cos(rad) * off).toFloat()
                    val dy = (sin(rad) * off).toFloat()
                    canvas.drawBitmap(cutoutBitmap, null, RectF(dst.left + dx, dst.top + dy, dst.right + dx, dst.bottom + dy), stickerPaint)
                }
            }
            CutoutStyle.SILHOUETTE -> {
                val silPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = PorterDuffColorFilter(darkColor, PorterDuff.Mode.SRC_IN)
                }
                val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = PorterDuffColorFilter(accentColor, PorterDuff.Mode.SRC_IN)
                }
                val rimOff = max(3f, min(w, h) * 0.006f)
                canvas.drawBitmap(cutoutBitmap, null, RectF(dst.left - rimOff, dst.top - rimOff, dst.right + rimOff, dst.bottom), rimPaint)
                canvas.drawBitmap(cutoutBitmap, null, dst, silPaint)
                return
            }
            CutoutStyle.CLEAN -> Unit
        }

        // 3. Crisp subject foreground
        val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(cutoutBitmap, null, dst, mainPaint)
    }

    /**
     * Draws a sculpted editorial silhouette bust with rim lighting when a cutout template is previewed before a user picks a cutout PNG.
     */
    private fun drawDefaultSubjectSilhouette(
        canvas: Canvas,
        doc: PostDoc,
        normCx: Float,
        normBottomY: Float,
        accentColor: Int,
        lightColor: Int,
        darkColor: Int,
        w: Float,
        h: Float
    ) {
        val scale = doc.cutoutScale.coerceIn(0.4f, 2.2f)
        val cx = normCx * w
        val bottomY = normBottomY * h
        val figH = h * 0.50f * scale
        val figW = figH * 0.72f

        val path = Path().apply {
            // Shoulders + torso arch
            moveTo(cx - figW * 0.5f, bottomY)
            cubicTo(
                cx - figW * 0.48f, bottomY - figH * 0.42f,
                cx - figW * 0.22f, bottomY - figH * 0.54f,
                cx, bottomY - figH * 0.54f
            )
            cubicTo(
                cx + figW * 0.22f, bottomY - figH * 0.54f,
                cx + figW * 0.48f, bottomY - figH * 0.42f,
                cx + figW * 0.5f, bottomY
            )
            close()
        }
        val headR = figW * 0.22f
        val headCy = bottomY - figH * 0.74f

        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(4f, min(w, h) * 0.008f)
            color = withAlpha(accentColor, 220)
            maskFilter = BlurMaskFilter(max(6f, min(w, h) * 0.015f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawPath(path, rimPaint)
        canvas.drawCircle(cx, headCy, headR, rimPaint)

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx, headCy - headR, cx, bottomY,
                intArrayOf(blendColors(darkColor, accentColor, 0.28f), darkColor),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, bodyPaint)
        canvas.drawCircle(cx, headCy, headR, bodyPaint)

        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, min(w, h) * 0.0035f)
            color = withAlpha(lightColor, 175)
        }
        canvas.drawPath(path, edgePaint)
        canvas.drawCircle(cx, headCy, headR, edgePaint)
    }

    // ========================================================================
    // P3.3 — SPECIAL TEXT FX (GLITCH_SPLIT, CURVE_ARC, VERTICAL, STRIKE_REVEAL, OUTLINE_STACK)
    // ========================================================================

    fun drawSpecialSingleLineFx(
        canvas: Canvas,
        text: String,
        drawX: Float,
        drawY: Float,
        paint: TextPaint,
        rect: RectF,
        color: Int,
        accentColor: Int,
        glowColor: Int,
        darkColor: Int,
        lightColor: Int,
        fx: TextFx,
        w: Int,
        h: Int
    ) {
        val fontSize = paint.textSize
        when (fx) {
            TextFx.GLITCH_SPLIT -> {
                val midY = rect.centerY()
                val shift = max(4f, fontSize * 0.045f)
                val pTop = TextPaint(paint).apply {
                    style = Paint.Style.FILL
                    this.color = color
                }
                val pBot = TextPaint(paint).apply {
                    style = Paint.Style.FILL
                    this.color = accentColor
                }

                // Upper half shifted left
                canvas.save()
                canvas.clipRect(0f, 0f, w.toFloat(), midY)
                canvas.drawText(text, drawX - shift, drawY, pTop)
                canvas.restore()

                // Lower half shifted right
                canvas.save()
                canvas.clipRect(0f, midY, w.toFloat(), h.toFloat())
                canvas.drawText(text, drawX + shift, drawY, pBot)
                canvas.restore()

                // Glowing razor seam line across split
                val seamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = glowColor
                    strokeWidth = max(2.5f, fontSize * 0.018f)
                }
                canvas.drawLine(rect.left - shift, midY, rect.right + shift, midY, seamPaint)
            }

            TextFx.CURVE_ARC -> {
                val arcPath = Path()
                val arcRect = RectF(
                    rect.left + rect.width() * 0.04f,
                    rect.top + rect.height() * 0.12f,
                    rect.right - rect.width() * 0.04f,
                    rect.top + rect.height() * 1.45f
                )
                arcPath.addArc(arcRect, 195f, 150f)
                val p = TextPaint(paint).apply {
                    style = Paint.Style.FILL
                    this.color = color
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawTextOnPath(text, arcPath, 0f, 0f, p)
            }

            TextFx.VERTICAL -> {
                canvas.save()
                canvas.rotate(-90f, rect.centerX(), rect.centerY())
                val p = TextPaint(paint).apply {
                    style = Paint.Style.FILL
                    this.color = color
                }
                val tw = p.measureText(text)
                val fm = p.fontMetrics
                canvas.drawText(text, rect.centerX() - tw / 2f, rect.centerY() - (fm.ascent + fm.descent) / 2f, p)
                canvas.restore()
            }

            TextFx.STRIKE_REVEAL -> {
                val p = TextPaint(paint).apply {
                    style = Paint.Style.FILL
                    this.color = withAlpha(color, 185)
                }
                canvas.drawText(text, drawX, drawY, p)
                val tw = p.measureText(text)
                val strikeY = rect.centerY()
                val slashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = Color.rgb(239, 68, 68)
                    strokeWidth = max(4f, fontSize * 0.09f)
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawLine(
                    drawX - fontSize * 0.08f,
                    strikeY + fontSize * 0.10f,
                    drawX + tw + fontSize * 0.08f,
                    strikeY - fontSize * 0.10f,
                    slashPaint
                )
            }

            TextFx.OUTLINE_STACK -> {
                val outPaint = TextPaint(paint).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = max(2.5f, fontSize * 0.032f)
                    this.color = withAlpha(accentColor, 155)
                }
                val off = fontSize * 0.065f
                canvas.drawText(text, drawX + off, drawY - off, outPaint)
                val fillPaint = TextPaint(paint).apply {
                    style = Paint.Style.FILL
                    this.color = color
                }
                canvas.drawText(text, drawX, drawY, fillPaint)
            }

            else -> {
                val p = TextPaint(paint).apply {
                    style = Paint.Style.FILL
                    this.color = color
                }
                canvas.drawText(text, drawX, drawY, p)
            }
        }
    }

    // ========================================================================
    // P3.4 — ABSTRACT 3D & EDITORIAL SHOWCASE DECOR SHAPES
    // ========================================================================

    fun drawShowcaseDecor(
        context: Context,
        canvas: Canvas,
        box: DecorBox,
        rect: RectF,
        doc: PostDoc,
        primaryColor: Int,
        secondaryColor: Int,
        accentColor: Int,
        glowColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        unit: Float
    ) {
        when (box.shape) {
            DecorShape.PORTAL_ARCH -> drawPortalArch(canvas, rect, primaryColor, accentColor, glowColor, darkColor, unit)
            DecorShape.SPOTLIGHT_CONE -> drawSpotlightCone(canvas, rect, primaryColor, glowColor)
            DecorShape.SPEECH_STAGE -> drawSpeechStage(canvas, rect, primaryColor, accentColor, lightColor, deepColor, unit)
            DecorShape.PEEL_CORNER -> drawPeelCorner(canvas, rect, primaryColor, accentColor, lightColor, darkColor)
            DecorShape.CHECK_CARDS -> drawCheckCards(context, canvas, rect, doc, primaryColor, accentColor, lightColor, darkColor, deepColor, unit)
            DecorShape.CARD_FAN -> drawCardFan(context, canvas, rect, doc, primaryColor, accentColor, secondaryColor, lightColor, darkColor, deepColor, unit)
            DecorShape.RIBBON_PATH -> drawRibbonPath(context, canvas, rect, doc, primaryColor, accentColor, lightColor, darkColor, deepColor, unit)
            DecorShape.DATE_SLAB -> drawDateSlab(canvas, rect, primaryColor, accentColor, lightColor, darkColor, deepColor, unit)
            DecorShape.MONUMENT_SLAB -> drawMonumentSlab(canvas, rect, primaryColor, accentColor, glowColor, lightColor, darkColor, unit)
            DecorShape.TAPE_BAND -> drawTapeBand(canvas, rect, box.rotate, primaryColor, darkColor, unit)
            DecorShape.DOC_STACK -> drawDocStack(canvas, rect, primaryColor, accentColor, lightColor, darkColor, deepColor, unit)
            DecorShape.STARBURST -> drawStarburst(canvas, rect, primaryColor, accentColor, lightColor)
            DecorShape.FLOATING_OBJECT -> drawFloatingObject(canvas, rect, primaryColor, accentColor, glowColor, lightColor, darkColor, unit)
            else -> Unit
        }
    }

    private fun drawPortalArch(
        canvas: Canvas,
        rect: RectF,
        primaryColor: Int,
        accentColor: Int,
        glowColor: Int,
        darkColor: Int,
        unit: Float
    ) {
        val archPath = Path().apply {
            val rx = rect.width() * 0.5f
            moveTo(rect.left, rect.bottom)
            lineTo(rect.left, rect.top + rx)
            arcTo(RectF(rect.left, rect.top, rect.right, rect.top + rx * 2f), 180f, 180f, false)
            lineTo(rect.right, rect.bottom)
            close()
        }

        // Outer neon halo
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(8f, unit * 0.022f)
            color = withAlpha(glowColor, 140)
            maskFilter = BlurMaskFilter(max(10f, unit * 0.028f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawPath(archPath, haloPaint)

        // Inner portal depth gradient
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.centerX(), rect.top, rect.centerX(), rect.bottom,
                intArrayOf(withAlpha(accentColor, 95), withAlpha(primaryColor, 220), darkColor),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(archPath, fillPaint)

        // Crisp double metallic rim
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(3f, unit * 0.0055f)
            color = accentColor
        }
        canvas.drawPath(archPath, rimPaint)
    }

    private fun drawSpotlightCone(
        canvas: Canvas,
        rect: RectF,
        primaryColor: Int,
        glowColor: Int
    ) {
        val cone = Path().apply {
            moveTo(rect.centerX() - rect.width() * 0.08f, rect.top)
            lineTo(rect.centerX() + rect.width() * 0.08f, rect.top)
            lineTo(rect.right, rect.bottom * 0.92f)
            lineTo(rect.left, rect.bottom * 0.92f)
            close()
        }
        val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.centerX(), rect.top, rect.centerX(), rect.bottom,
                intArrayOf(withAlpha(glowColor, 195), withAlpha(primaryColor, 85), Color.TRANSPARENT),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(cone, beamPaint)

        // Glowing stage floor disc
        val floor = RectF(rect.left + rect.width() * 0.06f, rect.bottom - rect.height() * 0.16f, rect.right - rect.width() * 0.06f, rect.bottom)
        val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                floor.centerX(), floor.centerY(),
                max(12f, floor.width() * 0.5f),
                intArrayOf(withAlpha(glowColor, 180), withAlpha(primaryColor, 70), Color.TRANSPARENT),
                floatArrayOf(0f, 0.6f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(floor, floorPaint)
    }

    private fun drawSpeechStage(
        canvas: Canvas,
        rect: RectF,
        primaryColor: Int,
        accentColor: Int,
        lightColor: Int,
        deepColor: Int,
        unit: Float
    ) {
        val r = unit * 0.036f
        // Drop shadow
        val shPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(130, 0, 0, 0)
            maskFilter = BlurMaskFilter(max(8f, unit * 0.022f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawRoundRect(RectF(rect.left, rect.top + unit * 0.014f, rect.right, rect.bottom + unit * 0.014f), r, r, shPaint)

        // Frosted glass card
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(withAlpha(deepColor, 235), withAlpha(primaryColor, 210)),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, r, r, cardPaint)

        // Specular rim
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, unit * 0.0035f)
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(withAlpha(accentColor, 220), withAlpha(lightColor, 80)),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, r, r, rimPaint)

        // 5 rating stars + waveform bars at bottom of stage
        val starY = rect.bottom - rect.height() * 0.14f
        val starR = min(rect.width(), rect.height()) * 0.035f
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        for (i in 0 until 5) {
            val sx = rect.left + rect.width() * 0.10f + i * (starR * 2.6f)
            drawMiniStar(canvas, sx, starY, starR, starPaint)
        }

        // Audio waveform bars on right side
        val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(accentColor, 175)
            strokeCap = Paint.Cap.ROUND
            strokeWidth = max(3f, unit * 0.005f)
        }
        val heights = floatArrayOf(0.35f, 0.75f, 1.0f, 0.55f, 0.85f, 0.45f, 0.90f, 0.60f, 0.30f)
        val maxWaveH = starR * 2.2f
        val startX = rect.right - rect.width() * 0.32f
        val stepX = (rect.width() * 0.22f) / heights.size
        for (i in heights.indices) {
            val wx = startX + i * stepX
            val hh = maxWaveH * heights[i] * 0.5f
            canvas.drawLine(wx, starY - hh, wx, starY + hh, wavePaint)
        }
    }

    private fun drawMiniStar(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val path = Path()
        for (i in 0 until 10) {
            val rad = Math.toRadians((i * 36 - 90).toDouble())
            val d = if (i % 2 == 0) r else r * 0.44f
            val x = cx + (cos(rad) * d).toFloat()
            val y = cy + (sin(rad) * d).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawPeelCorner(
        canvas: Canvas,
        rect: RectF,
        primaryColor: Int,
        accentColor: Int,
        lightColor: Int,
        darkColor: Int
    ) {
        // Under-peel dark revealed triangle
        val revealPath = Path().apply {
            moveTo(rect.right, rect.top)
            lineTo(rect.left, rect.top)
            lineTo(rect.right, rect.bottom)
            close()
        }
        val underPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.bottom, rect.right, rect.top,
                intArrayOf(darkColor, accentColor),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(revealPath, underPaint)

        // Curled flap shadow
        val shadowPath = Path().apply {
            moveTo(rect.left, rect.top)
            quadTo(rect.left + rect.width() * 0.18f, rect.bottom * 0.85f, rect.right, rect.bottom)
            lineTo(rect.left, rect.bottom)
            close()
        }
        val shPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(120, 0, 0, 0)
            maskFilter = BlurMaskFilter(max(8f, rect.width() * 0.08f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawPath(shadowPath, shPaint)

        // Curled 3D paper/foil flap
        val flapPath = Path().apply {
            moveTo(rect.left, rect.top)
            quadTo(rect.left + rect.width() * 0.14f, rect.top + rect.height() * 0.86f, rect.right, rect.bottom)
            quadTo(rect.left + rect.width() * 0.45f, rect.top + rect.height() * 0.55f, rect.left, rect.top)
            close()
        }
        val flapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.bottom, rect.right, rect.top,
                intArrayOf(primaryColor, lightColor, accentColor),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(flapPath, flapPaint)
    }

    data class TextAnchor(
        val cx: Float,
        val cy: Float,
        val w: Float,
        val h: Float,
        val rotateDeg: Float = 0f,
        val tiltSkew: Float = 0f
    )

    fun textAnchors(
        shape: DecorShape,
        rect: RectF,
        lineCount: Int,
        variant: Int = 0
    ): List<TextAnchor> = when (shape) {
        DecorShape.CHECK_CARDS -> {
            val count = lineCount.coerceIn(1, 3)
            val gap = rect.height() * 0.055f
            val cardH = (rect.height() - gap * (count - 1)) / count
            val tilts = floatArrayOf(-2.2f, 1.8f, -1.4f)
            (0 until count).map { idx ->
                val top = rect.top + idx * (cardH + gap)
                val insetX = if (idx % 2 == 1) rect.width() * 0.04f else 0f
                val cr = RectF(rect.left + insetX, top, rect.right - (rect.width() * 0.04f - insetX), top + cardH)
                val orbR = cardH * 0.30f
                val orbCx = cr.left + cardH * 0.52f
                val textLeft = orbCx + orbR + cardH * 0.22f
                val textRight = cr.right - cardH * 0.18f
                val textW = (textRight - textLeft).coerceAtLeast(32f)
                TextAnchor(
                    cx = (textLeft + textRight) * 0.5f,
                    cy = cr.centerY(),
                    w = textW,
                    h = cardH * 0.64f,
                    rotateDeg = tilts[idx % tilts.size]
                )
            }
        }
        DecorShape.RIBBON_PATH -> {
            val count = lineCount.coerceIn(1, 4)
            val nodes = listOf(
                (rect.left + rect.width() * 0.18f) to (rect.top + rect.height() * 0.14f),
                (rect.left + rect.width() * 0.82f) to (rect.top + rect.height() * 0.38f),
                (rect.left + rect.width() * 0.20f) to (rect.top + rect.height() * 0.64f),
                (rect.left + rect.width() * 0.80f) to (rect.top + rect.height() * 0.88f)
            )
            val orbR = min(rect.width(), rect.height()) * 0.068f
            val pillW = rect.width() * 0.52f
            val pillH = orbR * 1.48f
            (0 until count).map { i ->
                val (nx, ny) = nodes[i]
                val pillLeft = if (i % 2 == 0) nx + orbR * 1.35f else nx - orbR * 1.35f - pillW
                val pillRect = RectF(pillLeft, ny - pillH / 2f, pillLeft + pillW, ny + pillH / 2f)
                TextAnchor(
                    cx = pillRect.centerX(),
                    cy = pillRect.centerY(),
                    w = pillRect.width() * 0.86f,
                    h = pillRect.height() * 0.74f,
                    rotateDeg = 0f
                )
            }
        }
        DecorShape.CARD_FAN -> {
            val cardW = rect.width() * 0.78f
            val cardH = rect.height() * 0.84f
            listOf(
                TextAnchor(
                    cx = rect.centerX(),
                    cy = rect.centerY(),
                    w = cardW * 0.84f,
                    h = cardH * 0.72f,
                    rotateDeg = 0f
                )
            )
        }
        else -> {
            val count = lineCount.coerceAtLeast(1)
            val rowH = rect.height() / count
            (0 until count).map { i ->
                TextAnchor(
                    cx = rect.centerX(),
                    cy = rect.top + rowH * (i + 0.5f),
                    w = rect.width() * 0.88f,
                    h = rowH * 0.82f,
                    rotateDeg = 0f
                )
            }
        }
    }

    private fun drawCheckCards(
        context: Context,
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        primaryColor: Int,
        accentColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        unit: Float
    ) {
        val rawItems = doc.texts[PostSlots.LIST].orEmpty()
            .split('\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Active Recall", "Spaced Review", "Full Rest") }
            .take(3)

        val count = rawItems.size.coerceAtLeast(1)
        val gap = rect.height() * 0.055f
        val cardH = (rect.height() - gap * (count - 1)) / count
        val tilts = floatArrayOf(-2.2f, 1.8f, -1.4f)

        for (idx in 0 until count) {
            val top = rect.top + idx * (cardH + gap)
            val insetX = if (idx % 2 == 1) rect.width() * 0.04f else 0f
            val cr = RectF(rect.left + insetX, top, rect.right - (rect.width() * 0.04f - insetX), top + cardH)
            val rad = cardH * 0.28f

            canvas.save()
            canvas.rotate(tilts[idx % tilts.size], cr.centerX(), cr.centerY())

            // Shadow
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(135, 0, 0, 0)
                maskFilter = BlurMaskFilter(max(6f, unit * 0.016f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawRoundRect(RectF(cr.left, cr.top + unit * 0.010f, cr.right, cr.bottom + unit * 0.010f), rad, rad, sp)

            // Card fill
            val cp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cr.left, cr.top, cr.right, cr.bottom,
                    intArrayOf(withAlpha(deepColor, 240), withAlpha(primaryColor, 225)),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(cr, rad, rad, cp)

            // Rim
            val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(2f, unit * 0.003f)
                color = withAlpha(accentColor, 185)
            }
            canvas.drawRoundRect(cr, rad, rad, rp)

            // Glowing check orb (geometry only — text is rendered once by PostRenderer via textAnchors)
            val orbR = cardH * 0.30f
            val orbCx = cr.left + cardH * 0.52f
            val orbCy = cr.centerY()
            canvas.drawCircle(orbCx, orbCy, orbR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor })

            val tickP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(3f, orbR * 0.24f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                color = darkColor
            }
            val tick = Path().apply {
                moveTo(orbCx - orbR * 0.42f, orbCy)
                lineTo(orbCx - orbR * 0.08f, orbCy + orbR * 0.34f)
                lineTo(orbCx + orbR * 0.46f, orbCy - orbR * 0.34f)
            }
            canvas.drawPath(tick, tickP)

            canvas.restore()
        }
    }

    private fun drawCardFan(
        context: Context,
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        primaryColor: Int,
        accentColor: Int,
        secondaryColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        unit: Float
    ) {
        val cardW = rect.width() * 0.78f
        val cardH = rect.height() * 0.84f
        val baseRect = RectF(
            rect.centerX() - cardW / 2f,
            rect.centerY() - cardH / 2f,
            rect.centerX() + cardW / 2f,
            rect.centerY() + cardH / 2f
        )
        val r = min(cardW, cardH) * 0.08f

        // Back left & back right fanned cards
        val fanConfigs = listOf(
            Triple(-11f, -cardW * 0.09f, secondaryColor),
            Triple(11f, cardW * 0.09f, accentColor)
        )
        for ((angle, dx, rimCol) in fanConfigs) {
            canvas.save()
            canvas.translate(dx, cardH * 0.03f)
            canvas.rotate(angle, baseRect.centerX(), baseRect.bottom)
            val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(deepColor, 215) }
            canvas.drawRoundRect(baseRect, r, r, bp)
            val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(2f, unit * 0.003f)
                color = withAlpha(rimCol, 150)
            }
            canvas.drawRoundRect(baseRect, r, r, rp)
            canvas.restore()
        }

        // Front hero card with drop shadow & top accent bar
        val shPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(150, 0, 0, 0)
            maskFilter = BlurMaskFilter(max(10f, unit * 0.025f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawRoundRect(RectF(baseRect.left, baseRect.top + unit * 0.015f, baseRect.right, baseRect.bottom + unit * 0.015f), r, r, shPaint)

        val frontPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                baseRect.left, baseRect.top, baseRect.right, baseRect.bottom,
                intArrayOf(primaryColor, deepColor),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(baseRect, r, r, frontPaint)

        val frontRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.5f, unit * 0.004f)
            color = accentColor
        }
        canvas.drawRoundRect(baseRect, r, r, frontRim)
    }

    private fun drawRibbonPath(
        context: Context,
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        primaryColor: Int,
        accentColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        unit: Float
    ) {
        val rawSteps = doc.texts[PostSlots.LIST].orEmpty()
            .split('\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Read", "Recall", "Practice", "Master") }
            .take(4)

        val nodes = listOf(
            (rect.left + rect.width() * 0.18f) to (rect.top + rect.height() * 0.14f),
            (rect.left + rect.width() * 0.82f) to (rect.top + rect.height() * 0.38f),
            (rect.left + rect.width() * 0.20f) to (rect.top + rect.height() * 0.64f),
            (rect.left + rect.width() * 0.80f) to (rect.top + rect.height() * 0.88f)
        )

        val ribbon = Path().apply {
            moveTo(nodes[0].first, nodes[0].second)
            for (i in 0 until nodes.lastIndex) {
                val (x0, y0) = nodes[i]
                val (x1, y1) = nodes[i + 1]
                val midY = (y0 + y1) * 0.5f
                cubicTo(x0, midY, x1, midY, x1, y1)
            }
        }

        // Glow ribbon trail
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(14f, unit * 0.032f)
            strokeCap = Paint.Cap.ROUND
            color = withAlpha(accentColor, 85)
            maskFilter = BlurMaskFilter(max(8f, unit * 0.02f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawPath(ribbon, glowPaint)

        // Core ribbon path
        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(6f, unit * 0.012f)
            strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(accentColor, lightColor, accentColor),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(ribbon, corePaint)

        val tf = PostFonts.get(context, PostFont.BOLD, "01 02 03 04", doc)
        val orbR = min(rect.width(), rect.height()) * 0.068f
        val pillW = rect.width() * 0.52f
        val pillH = orbR * 1.48f

        for (i in 0 until rawSteps.size.coerceIn(1, nodes.size)) {
            val (nx, ny) = nodes[i]
            // Node disc
            canvas.drawCircle(nx, ny, orbR * 1.2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = deepColor })
            canvas.drawCircle(nx, ny, orbR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor })

            val numStr = "0${i + 1}"
            val np = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tf
                color = darkColor
                textSize = orbR * 0.92f
            }
            val nfm = np.fontMetrics
            canvas.drawText(numStr, nx - np.measureText(numStr) / 2f, ny - (nfm.ascent + nfm.descent) / 2f, np)

            // Step pill frame next to node (geometry only — text is rendered once by PostRenderer via textAnchors)
            val pillLeft = if (i % 2 == 0) nx + orbR * 1.35f else nx - orbR * 1.35f - pillW
            val pillRect = RectF(pillLeft, ny - pillH / 2f, pillLeft + pillW, ny + pillH / 2f)

            canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(deepColor, 230) })
            canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.5f, unit * 0.0025f)
                color = withAlpha(accentColor, 160)
            })
        }
    }

    private fun drawDateSlab(
        canvas: Canvas,
        rect: RectF,
        primaryColor: Int,
        accentColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        unit: Float
    ) {
        val r = unit * 0.038f
        val depth = unit * 0.018f

        // 3D Extruded slab base
        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blendColors(accentColor, Color.BLACK, 0.55f) }
        canvas.drawRoundRect(RectF(rect.left + depth, rect.top + depth, rect.right + depth, rect.bottom + depth), r, r, basePaint)

        // Main calendar slab body
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(deepColor, primaryColor),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, r, r, bodyPaint)

        // Top calendar header band
        val headerH = rect.height() * 0.24f
        val headerPath = Path().apply {
            addRoundRect(
                RectF(rect.left, rect.top, rect.right, rect.top + headerH),
                floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f),
                Path.Direction.CW
            )
        }
        canvas.drawPath(headerPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor })

        // Binder rings at top
        val ringR = headerH * 0.16f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = darkColor }
        canvas.drawCircle(rect.left + rect.width() * 0.25f, rect.top + headerH * 0.35f, ringR, ringPaint)
        canvas.drawCircle(rect.right - rect.width() * 0.25f, rect.top + headerH * 0.35f, ringR, ringPaint)

        // Rim stroke
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.5f, unit * 0.004f)
            color = withAlpha(accentColor, 210)
        }
        canvas.drawRoundRect(rect, r, r, rimPaint)
    }

    private fun drawMonumentSlab(
        canvas: Canvas,
        rect: RectF,
        primaryColor: Int,
        accentColor: Int,
        glowColor: Int,
        lightColor: Int,
        darkColor: Int,
        unit: Float
    ) {
        // Volumetric celebration rays behind pedestal
        val cx = rect.centerX()
        val cy = rect.centerY()
        val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, max(16f, max(rect.width(), rect.height()) * 0.65f),
                intArrayOf(withAlpha(glowColor, 150), withAlpha(accentColor, 55), Color.TRANSPARENT),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(rect, rayPaint)

        // 3D Isometric tiered pedestal at bottom of rect
        val pedTop = rect.bottom - rect.height() * 0.26f
        val tier1 = RectF(rect.left + rect.width() * 0.14f, pedTop, rect.right - rect.width() * 0.14f, pedTop + rect.height() * 0.11f)
        val tier2 = RectF(rect.left + rect.width() * 0.06f, tier1.bottom - 4f, rect.right - rect.width() * 0.06f, rect.bottom)

        val tierPaint1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                tier1.left, tier1.top, tier1.right, tier1.bottom,
                intArrayOf(accentColor, primaryColor, darkColor),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        val tierPaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                tier2.left, tier2.top, tier2.right, tier2.bottom,
                intArrayOf(primaryColor, darkColor),
                null, Shader.TileMode.CLAMP
            )
        }
        val r = unit * 0.022f
        canvas.drawRoundRect(tier2, r, r, tierPaint2)
        canvas.drawRoundRect(tier1, r, r, tierPaint1)

        // Floating celebratory confetti sparks
        val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        val sparkLight = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = lightColor }
        val sparks = arrayOf(
            0.12f to 0.22f, 0.88f to 0.18f, 0.18f to 0.56f, 0.84f to 0.52f,
            0.28f to 0.12f, 0.74f to 0.14f, 0.08f to 0.38f, 0.92f to 0.36f
        )
        val sr = unit * 0.011f
        for ((i, pair) in sparks.withIndex()) {
            val sx = rect.left + rect.width() * pair.first
            val sy = rect.top + rect.height() * pair.second
            drawMiniStar(canvas, sx, sy, if (i % 2 == 0) sr * 1.4f else sr, if (i % 2 == 0) sparkPaint else sparkLight)
        }
    }

    private fun drawTapeBand(
        canvas: Canvas,
        rect: RectF,
        rotate: Float,
        primaryColor: Int,
        darkColor: Int,
        unit: Float
    ) {
        canvas.save()
        if (rotate != 0f) {
            canvas.rotate(rotate, rect.centerX(), rect.centerY())
        }

        // Cast shadow under tape
        val shPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(140, 0, 0, 0)
            maskFilter = BlurMaskFilter(max(6f, unit * 0.015f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawRect(RectF(rect.left, rect.top + unit * 0.010f, rect.right, rect.bottom + unit * 0.010f), shPaint)

        // Caution tape base fill
        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }
        canvas.drawRect(rect, basePaint)

        // Diagonal hazard stripes along edges
        canvas.save()
        canvas.clipRect(rect)
        val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(darkColor, 48)
            style = Paint.Style.FILL
        }
        val step = rect.height() * 1.15f
        var x = rect.left - rect.height()
        while (x < rect.right + rect.height()) {
            val p = Path().apply {
                moveTo(x, rect.bottom)
                lineTo(x + step * 0.42f, rect.bottom)
                lineTo(x + step * 0.82f, rect.top)
                lineTo(x + step * 0.40f, rect.top)
                close()
            }
            canvas.drawPath(p, stripePaint)
            x += step
        }
        canvas.restore()

        canvas.restore()
    }

    private fun drawDocStack(
        canvas: Canvas,
        rect: RectF,
        primaryColor: Int,
        accentColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        unit: Float
    ) {
        val sheetW = rect.width() * 0.74f
        val sheetH = rect.height() * 0.84f
        val base = RectF(
            rect.centerX() - sheetW / 2f,
            rect.centerY() - sheetH / 2f,
            rect.centerX() + sheetW / 2f,
            rect.centerY() + sheetH / 2f
        )
        val r = unit * 0.024f

        // 2 tilted back sheets
        val backSheets = listOf(-9f to (-sheetW * 0.07f), 7f to (sheetW * 0.07f))
        for ((ang, dx) in backSheets) {
            canvas.save()
            canvas.translate(dx, sheetH * 0.02f)
            canvas.rotate(ang, base.centerX(), base.centerY())
            canvas.drawRoundRect(base, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(deepColor, 225) })
            canvas.drawRoundRect(base, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(2f, unit * 0.003f)
                color = withAlpha(accentColor, 130)
            })
            canvas.restore()
        }

        // Front hero document sheet
        val shPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(150, 0, 0, 0)
            maskFilter = BlurMaskFilter(max(10f, unit * 0.024f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawRoundRect(RectF(base.left, base.top + unit * 0.014f, base.right, base.bottom + unit * 0.014f), r, r, shPaint)

        val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                base.left, base.top, base.right, base.bottom,
                intArrayOf(lightColor, blendColors(lightColor, accentColor, 0.12f)),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(base, r, r, paperPaint)

        // Document header ribbon + ruled lines preview
        val headerRect = RectF(base.left + sheetW * 0.08f, base.top + sheetH * 0.08f, base.left + sheetW * 0.44f, base.top + sheetH * 0.16f)
        canvas.drawRoundRect(headerRect, headerRect.height() / 2f, headerRect.height() / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor })

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(darkColor, 45) }
        val lineH = max(4f, sheetH * 0.026f)
        for (i in 0 until 5) {
            val ly = base.top + sheetH * (0.24f + i * 0.08f)
            val rightFrac = if (i % 2 == 0) 0.88f else 0.68f
            canvas.drawRoundRect(
                RectF(base.left + sheetW * 0.08f, ly, base.left + sheetW * rightFrac, ly + lineH),
                lineH / 2f, lineH / 2f, linePaint
            )
        }
    }

    private fun drawStarburst(
        canvas: Canvas,
        rect: RectF,
        primaryColor: Int,
        accentColor: Int,
        lightColor: Int
    ) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val outerR = min(rect.width(), rect.height()) * 0.5f
        val innerR = outerR * 0.78f
        val points = 24
        val path = Path()
        for (i in 0 until points * 2) {
            val rad = Math.toRadians((i * 180.0 / points))
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (cos(rad) * r).toFloat()
            val y = cy + (sin(rad) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, max(8f, outerR),
                intArrayOf(accentColor, primaryColor),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, fill)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, outerR * 0.04f)
            color = withAlpha(lightColor, 180)
        }
        canvas.drawPath(path, stroke)
    }

    private fun drawFloatingObject(
        canvas: Canvas,
        rect: RectF,
        primaryColor: Int,
        accentColor: Int,
        glowColor: Int,
        lightColor: Int,
        darkColor: Int,
        unit: Float
    ) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val r = min(rect.width(), rect.height()) * 0.36f

        // Ground shadow below floating 3D object
        val floor = RectF(cx - r * 0.95f, rect.bottom - r * 0.28f, cx + r * 0.95f, rect.bottom)
        canvas.drawOval(floor, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                floor.centerX(), floor.centerY(), max(10f, floor.width() * 0.5f),
                intArrayOf(Color.argb(150, 0, 0, 0), Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
        })

        // Ambient glow
        canvas.drawCircle(cx, cy, r * 1.35f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, max(12f, r * 1.35f),
                intArrayOf(withAlpha(glowColor, 165), Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
        })

        // 3D Sphere / Gem core
        val spherePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - r * 0.32f, cy - r * 0.32f, max(10f, r * 1.35f),
                intArrayOf(lightColor, accentColor, primaryColor, darkColor),
                floatArrayOf(0f, 0.28f, 0.68f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, r, spherePaint)

        // Tilted orbital ring around sphere
        canvas.save()
        canvas.rotate(-22f, cx, cy)
        val orbitRect = RectF(cx - r * 1.48f, cy - r * 0.38f, cx + r * 1.48f, cy + r * 0.38f)
        val orbitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(4f, unit * 0.009f)
            shader = LinearGradient(
                orbitRect.left, orbitRect.centerY(), orbitRect.right, orbitRect.centerY(),
                intArrayOf(accentColor, lightColor, accentColor),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(orbitRect, orbitPaint)
        canvas.restore()
    }

    private fun drawBitmapCenterCrop(
        canvas: Canvas,
        bmp: Bitmap,
        dest: RectF,
        zoom: Float,
        focusX: Float,
        focusY: Float
    ) {
        val bw = bmp.width.toFloat()
        val bh = bmp.height.toFloat()
        if (bw <= 1f || bh <= 1f) return
        val scale = max(dest.width() / bw, dest.height() / bh) * zoom.coerceIn(0.5f, 4f)
        val sw = bw * scale
        val sh = bh * scale
        val dx = dest.left + (dest.width() - sw) * focusX.coerceIn(0f, 1f)
        val dy = dest.top + (dest.height() - sh) * focusY.coerceIn(0f, 1f)
        val m = Matrix().apply {
            postScale(scale, scale)
            postTranslate(dx, dy)
        }
        canvas.drawBitmap(bmp, m, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    private fun blendColors(c1: Int, c2: Int, ratio: Float): Int {
        val t = ratio.coerceIn(0f, 1f)
        val r = (Color.red(c1) * (1f - t) + Color.red(c2) * t).roundToInt().coerceIn(0, 255)
        val g = (Color.green(c1) * (1f - t) + Color.green(c2) * t).roundToInt().coerceIn(0, 255)
        val b = (Color.blue(c1) * (1f - t) + Color.blue(c2) * t).roundToInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}
