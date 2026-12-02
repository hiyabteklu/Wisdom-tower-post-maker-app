package com.wisdomtower.post

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.DashPathEffect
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
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Batch 7 (Round 1 of the 15 High-Concept Photo/Cutout + Words Replacements):
 * 1. KNOCKOUT_PORTRAIT_TYPE ("Knockout Portrait Type") — replaces 3/70 ltr-number
 * 2. TYPOGRAPHIC_FLOOR_SHADOW ("Typographic Floor Shadow") — replaces 4/70 ltr-alphabet
 * 3. TYPOGRAPHIC_TWIN_SHADOW ("Typographic Twin Shadow") — replaces 11/70 type-grid
 * 4. STROBE_ECHO_TRAIL ("Strobe Echo Trail") — replaces 12/70 type-auroraword
 * 5. ACCORDION_PLEAT_FOLD ("3D Accordion Pleat") — replaces 13/70 type-ticker
 */
object PostEditorialKitBatch7 {

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    private fun blend(a: Int, b: Int, t: Float): Int {
        val f = t.coerceIn(0f, 1f)
        return Color.argb(
            (Color.alpha(a) + (Color.alpha(b) - Color.alpha(a)) * f).roundToInt().coerceIn(0, 255),
            (Color.red(a) + (Color.red(b) - Color.red(a)) * f).roundToInt().coerceIn(0, 255),
            (Color.green(a) + (Color.green(b) - Color.green(a)) * f).roundToInt().coerceIn(0, 255),
            (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f).roundToInt().coerceIn(0, 255)
        )
    }

    private fun drawCrop(
        canvas: Canvas,
        bmp: Bitmap,
        dest: RectF,
        zoom: Float = 1f,
        focusX: Float = 0.5f,
        focusY: Float = 0.5f,
        paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    ) {
        if (bmp.isRecycled || bmp.width <= 0 || bmp.height <= 0 || dest.width() <= 1f || dest.height() <= 1f) return
        val bw = bmp.width.toFloat()
        val bh = bmp.height.toFloat()
        val targetAspect = dest.width() / dest.height()
        val srcAspect = bw / bh

        var cropW = bw
        var cropH = bh
        if (srcAspect > targetAspect) {
            cropW = bh * targetAspect
        } else {
            cropH = bw / targetAspect
        }
        val z = zoom.coerceIn(1f, 4f)
        cropW /= z
        cropH /= z

        val maxLeft = max(0f, bw - cropW)
        val maxTop = max(0f, bh - cropH)
        val left = (maxLeft * focusX.coerceIn(0f, 1f)).coerceIn(0f, maxLeft)
        val top = (maxTop * focusY.coerceIn(0f, 1f)).coerceIn(0f, maxTop)

        val src = Rect(
            left.roundToInt(),
            top.roundToInt(),
            (left + cropW).roundToInt().coerceAtMost(bmp.width),
            (top + cropH).roundToInt().coerceAtMost(bmp.height)
        )
        canvas.drawBitmap(bmp, src, dest, paint)
    }

    /**
     * Rich editorial photo fallback when the user hasn't picked a frame photo yet,
     * so photo-masked letterforms and 3D accordion pleats look striking immediately.
     */
    private fun drawRichEditorialVisual(
        canvas: Canvas,
        dest: RectF,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        lightColor: Int,
        variant: Int = 0
    ) {
        val cTop = when (variant % 3) {
            0 -> blend(darkColor, accentColor, 0.42f)
            1 -> blend(darkColor, secondaryColor, 0.46f)
            else -> blend(darkColor, glowColor, 0.38f)
        }
        val cMid = blend(accentColor, secondaryColor, 0.45f)
        val cBot = blend(darkColor, Color.BLACK, 0.45f)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                dest.left, dest.top, dest.right, dest.bottom,
                intArrayOf(cTop, cMid, cBot),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(dest, bgPaint)

        // Glowing sun / studio key-light orb + architectural ribs + portrait silhouette inside photo
        val cx = dest.centerX()
        val cy = dest.top + dest.height() * 0.42f
        val r = min(dest.width(), dest.height()) * 0.44f
        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, max(12f, r),
                intArrayOf(
                    withAlpha(lightColor, 220),
                    withAlpha(accentColor, 165),
                    withAlpha(secondaryColor, 70),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.36f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, r, orbPaint)

        // Diagonal architectural light fins
        val finPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, dest.width() * 0.012f)
            color = withAlpha(lightColor, 48)
        }
        val step = max(18f, dest.width() * 0.085f)
        var x = dest.left - dest.height() * 0.4f
        while (x < dest.right + dest.height() * 0.4f) {
            canvas.drawLine(x, dest.bottom, x + dest.height() * 0.45f, dest.top, finPaint)
            x += step
        }

        // High-contrast editorial bust silhouette inside the photo texture
        val headR = min(dest.width(), dest.height()) * 0.14f
        val headCy = dest.top + dest.height() * 0.38f
        val figPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx, headCy - headR, cx, dest.bottom,
                intArrayOf(
                    blend(darkColor, accentColor, 0.22f),
                    blend(darkColor, Color.BLACK, 0.65f)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        val shoulders = Path().apply {
            moveTo(cx - headR * 2.5f, dest.bottom)
            cubicTo(
                cx - headR * 2.3f, headCy + headR * 1.35f,
                cx - headR * 0.95f, headCy + headR * 1.05f,
                cx, headCy + headR * 1.05f
            )
            cubicTo(
                cx + headR * 0.95f, headCy + headR * 1.05f,
                cx + headR * 2.3f, headCy + headR * 1.35f,
                cx + headR * 2.5f, dest.bottom
            )
            close()
        }
        canvas.drawPath(shoulders, figPaint)
        canvas.drawCircle(cx, headCy, headR, figPaint)

        // Rim highlight on the internal portrait
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, headR * 0.09f)
            color = withAlpha(lightColor, 150)
        }
        canvas.drawCircle(cx, headCy, headR, rimPaint)
        canvas.drawPath(shoulders, rimPaint)
    }

    /**
     * Produces a crisp alpha-channel cutout subject bitmap if the user hasn't selected a cutout PNG yet,
     * so PorterDuff.Mode.SRC_IN silhouette word-packing and 4x strobe motion-echo cloning work 100%
     * functionally in live preview and seamlessly switch to the user's cutoutBitmap when uploaded.
     */
    private fun obtainSubjectCutoutBitmap(
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        darkColor: Int,
        lightColor: Int,
        targetW: Int,
        targetH: Int
    ): Bitmap {
        if (cutoutBitmap != null && !cutoutBitmap.isRecycled && cutoutBitmap.width > 4 && cutoutBitmap.height > 4) {
            return cutoutBitmap
        }
        val bw = targetW.coerceIn(220, 640)
        val bh = targetH.coerceIn(280, 820)
        val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val cx = bw * 0.5f
        val headR = bw * 0.175f
        val headCy = bh * 0.22f
        val neckTop = headCy + headR * 0.82f
        val neckBot = headCy + headR * 1.36f
        val neckW = headR * 0.48f

        val bodyPath = Path().apply {
            // Sculpted editorial hoodie/jacket silhouette with dynamic shoulders & torso
            moveTo(cx - bw * 0.44f, bh.toFloat())
            cubicTo(
                cx - bw * 0.43f, bh * 0.56f,
                cx - bw * 0.34f, neckBot + headR * 0.12f,
                cx - neckW * 1.45f, neckBot
            )
            lineTo(cx - neckW, neckTop)
            lineTo(cx + neckW, neckTop)
            lineTo(cx + neckW * 1.45f, neckBot)
            cubicTo(
                cx + bw * 0.34f, neckBot + headR * 0.12f,
                cx + bw * 0.43f, bh * 0.56f,
                cx + bw * 0.44f, bh.toFloat()
            )
            close()
        }

        val suitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, bw.toFloat(), bh.toFloat(),
                intArrayOf(
                    blend(lightColor, accentColor, 0.25f),
                    blend(darkColor, secondaryColor, 0.38f),
                    blend(darkColor, Color.BLACK, 0.55f)
                ),
                floatArrayOf(0f, 0.48f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawPath(bodyPath, suitPaint)
        c.drawCircle(cx, headCy, headR, suitPaint)

        // Studio dual-rim lighting on the default subject
        val leftRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(3f, bw * 0.016f)
            shader = LinearGradient(
                0f, 0f, bw * 0.6f, bh.toFloat(),
                intArrayOf(withAlpha(lightColor, 230), withAlpha(accentColor, 180), Color.TRANSPARENT),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawCircle(cx, headCy, headR - leftRim.strokeWidth * 0.5f, leftRim)
        c.drawPath(bodyPath, leftRim)

        // Subtle visor / collar geometric detail so clones look like a real editorial portrait
        val visorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx - headR * 0.75f, headCy, cx + headR * 0.75f, headCy,
                intArrayOf(withAlpha(accentColor, 210), withAlpha(lightColor, 240), withAlpha(secondaryColor, 200)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        val visorRect = RectF(cx - headR * 0.68f, headCy - headR * 0.18f, cx + headR * 0.68f, headCy + headR * 0.14f)
        c.drawRoundRect(visorRect, headR * 0.16f, headR * 0.16f, visorPaint)

        return bmp
    }

    // =========================================================================
    // 1. IDEA 1: KNOCKOUT PORTRAIT TYPE ("Knockout Portrait Type")
    //    Replaces 3/70 `ltr-number`.
    //    - Giant wall-to-wall display glyph outlines filled with the user's photo
    //      via `Path` clipping (`textPaint.getTextPath` + `canvas.clipPath`).
    //    - 3D extruded bevel depth behind the letters + metallic rim highlight.
    //    - The Cutout bursts out of the top of the photo-filled letters and casts
    //      a realistic drop shadow projected onto the face of the letters!
    // =========================================================================

    private fun buildKnockoutGlyphPath(
        context: Context,
        doc: PostDoc,
        rect: RectF,
        w: Float,
        h: Float
    ): Path {
        val raw = (doc.texts[PostSlots.NUMBER]
            ?.takeIf { it.isNotBlank() }
            ?: doc.texts[PostSlots.WORD]?.takeIf { it.isNotBlank() }
            ?: "01").trim()
        val display = if (raw.length > 5) raw.take(5).uppercase(Locale.getDefault()) else raw.uppercase(Locale.getDefault())
        val tf = PostFonts.get(context, PostFont.DISPLAY, display, doc, doc.slotStyles[PostSlots.NUMBER])

        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = 200f
            letterSpacing = -0.04f
        }

        val bounds = Rect()
        tp.getTextBounds(display, 0, display.length, bounds)
        val rawW = max(1f, bounds.width().toFloat())
        val rawH = max(1f, bounds.height().toFloat())

        val targetW = rect.width() * 0.92f
        val targetH = rect.height() * 0.80f
        val scale = min(targetW / rawW, targetH / rawH).coerceIn(0.4f, 18f)

        tp.textSize = 200f * scale
        tp.getTextBounds(display, 0, display.length, bounds)

        val originX = rect.centerX() - bounds.exactCenterX()
        val originY = rect.centerY() - bounds.exactCenterY()

        val glyphPath = Path()
        tp.getTextPath(display, 0, display.length, originX, originY, glyphPath)
        return glyphPath
    }

    fun drawKnockoutPortraitType(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        isFrontPass: Boolean,
        w: Float,
        h: Float
    ) {
        val glyphPath = buildKnockoutGlyphPath(context, doc, rect, w, h)
        val glyphBounds = RectF()
        glyphPath.computeBounds(glyphBounds, true)
        if (glyphBounds.width() <= 2f || glyphBounds.height() <= 2f) return

        if (!isFrontPass) {
            // 1. Subtle architectural pedestal grid & ambient glow behind the giant letters
            val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    glyphBounds.centerX(),
                    glyphBounds.centerY(),
                    max(glyphBounds.width(), glyphBounds.height()) * 0.72f,
                    intArrayOf(
                        withAlpha(accentColor, 85),
                        withAlpha(secondaryColor, 38),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(rect, auraPaint)

            // 2. 3D Extruded Depth Stack behind the giant photo-filled letters
            val extrudeSteps = 10
            val dxStep = -w * 0.0022f
            val dyStep = h * 0.0026f
            val extrudePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
            }
            for (i in extrudeSteps downTo 1) {
                val t = i.toFloat() / extrudeSteps
                extrudePaint.color = blend(
                    blend(darkColor, accentColor, 0.28f),
                    Color.BLACK,
                    0.35f + 0.55f * t
                )
                canvas.save()
                canvas.translate(dxStep * i, dyStep * i)
                canvas.drawPath(glyphPath, extrudePaint)
                canvas.restore()
            }

            // 3. Drop shadow under the 3D letter block
            val dropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = withAlpha(Color.BLACK, 155)
                maskFilter = BlurMaskFilter(max(12f, min(w, h) * 0.028f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(dxStep * (extrudeSteps + 2), dyStep * (extrudeSteps + 3))
            canvas.drawPath(glyphPath, dropPaint)
            canvas.restore()

            // 4. PHOTO MASKED INSIDE THE GIANT LETTERFORMS
            val photoRect = RectF(glyphBounds).apply {
                inset(-width() * 0.06f, -height() * 0.06f)
            }
            canvas.save()
            canvas.clipPath(glyphPath)
            if (primaryPhoto != null && !primaryPhoto.isRecycled) {
                drawCrop(
                    canvas = canvas,
                    bmp = primaryPhoto,
                    dest = photoRect,
                    zoom = max(1.06f, doc.photoZoom),
                    focusX = doc.photoFocusX,
                    focusY = doc.photoFocusY
                )
            } else if (cutoutBitmap != null && !cutoutBitmap.isRecycled) {
                // If user uploaded only a cutout, render a zoomed high-contrast duotone crop of it inside the letters
                drawRichEditorialVisual(canvas, photoRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
                val cm = ColorMatrix().apply { setSaturation(0.25f) }
                val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = ColorMatrixColorFilter(cm)
                    alpha = 210
                }
                drawCrop(canvas, cutoutBitmap, photoRect, zoom = 1.35f, focusX = 0.5f, focusY = 0.35f, paint = p)
            } else {
                drawRichEditorialVisual(canvas, photoRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
            }

            // Inner editorial color-grade vignette & top/bottom depth sheen inside the letters
            val innerGrade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    glyphBounds.left, glyphBounds.top,
                    glyphBounds.left, glyphBounds.bottom,
                    intArrayOf(
                        withAlpha(accentColor, 48),
                        Color.TRANSPARENT,
                        withAlpha(darkColor, 135)
                    ),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(glyphBounds, innerGrade)
            canvas.restore()

            // 5. Outer & inner bevel strokes around the photo-filled glyphs
            val outerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(3f, min(w, h) * 0.0065f)
                strokeJoin = Paint.Join.ROUND
                shader = LinearGradient(
                    glyphBounds.left, glyphBounds.top,
                    glyphBounds.right, glyphBounds.bottom,
                    intArrayOf(
                        withAlpha(lightColor, 240),
                        withAlpha(accentColor, 220),
                        withAlpha(secondaryColor, 195)
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(glyphPath, outerStroke)

            // Precision registration ticks around the knockout frame
            val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.5f, min(w, h) * 0.0022f)
                color = withAlpha(accentColor, 150)
            }
            val tk = min(w, h) * 0.022f
            // Top-left & top-right corner ticks
            canvas.drawLine(rect.left, rect.top, rect.left + tk, rect.top, tickPaint)
            canvas.drawLine(rect.left, rect.top, rect.left, rect.top + tk, tickPaint)
            canvas.drawLine(rect.right - tk, rect.top, rect.right, rect.top, tickPaint)
            canvas.drawLine(rect.right, rect.top, rect.right, rect.top + tk, tickPaint)
        } else {
            // FRONT PASS (drawn around/with the cutout bursting out of the giant letters):
            // Project a subtle rim-light lip along the bottom half of the letters so the cutout
            // looks anchored inside the letter cavities while its upper torso/head bursts out the top!
            canvas.save()
            val lowerClip = RectF(
                glyphBounds.left - 20f,
                glyphBounds.top + glyphBounds.height() * 0.58f,
                glyphBounds.right + 20f,
                glyphBounds.bottom + 20f
            )
            canvas.clipRect(lowerClip)
            val frontRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(3.5f, min(w, h) * 0.007f)
                color = withAlpha(accentColor, 225)
            }
            canvas.drawPath(glyphPath, frontRim)
            canvas.restore()
        }
    }

    // =========================================================================
    // 2. IDEA 2: CUTOUT'S CAST SHADOW IS MADE OF WORDS ("Typographic Floor Shadow")
    //    Replaces 4/70 `ltr-alphabet`.
    //    - Studio cyclorama backdrop with horizon floor line at the cutout's feet.
    //    - Uses `Matrix.setPolyToPoly` 3D homography to project the user's WORD
    //      and HEADLINE onto the perspective floor flaring out from the cutout's
    //      feet toward the viewer at the bottom edge of the frame!
    // =========================================================================

    private data class CutoutPlacement(val cx: Float, val bottomY: Float, val heightPx: Float)

    private fun resolveCutoutPlacement(
        doc: PostDoc,
        layout: TemplateLayout,
        w: Float,
        h: Float,
        fallbackCx: Float = 0.5f,
        fallbackBottomY: Float = 0.86f,
        fallbackHeightFrac: Float = 0.62f
    ): CutoutPlacement {
        val defaultCx = when (val c = layout.cutout) {
            is CutoutBox -> c.x + c.w * 0.5f
            is PostPhotoArea -> c.x + c.w * 0.5f
            else -> fallbackCx
        }
        val defaultBottomY = when (val c = layout.cutout) {
            is CutoutBox -> c.y + c.h
            is PostPhotoArea -> c.y + c.h
            else -> fallbackBottomY
        }
        val defaultH = when (val c = layout.cutout) {
            is CutoutBox -> c.h
            is PostPhotoArea -> c.h
            else -> fallbackHeightFrac
        }
        val normCx = if (doc.cutoutX == 0.5f && doc.cutoutY == 0.94f) defaultCx else doc.cutoutX
        val normBottomY = if (doc.cutoutX == 0.5f && doc.cutoutY == 0.94f) defaultBottomY else doc.cutoutY
        val scale = doc.cutoutScale.coerceIn(0.35f, 2.2f)
        return CutoutPlacement(
            cx = normCx * w,
            bottomY = normBottomY * h,
            heightPx = defaultH * h * scale
        )
    }

    fun drawTypographicFloorShadow(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        layout: TemplateLayout,
        rect: RectF,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val placement = resolveCutoutPlacement(doc, layout, w, h, fallbackCx = 0.5f, fallbackBottomY = 0.55f, fallbackHeightFrac = 0.46f)
        val anchorCx = placement.cx
        val horizonY = placement.bottomY
            .coerceIn(rect.top + rect.height() * 0.25f, rect.bottom - rect.height() * 0.28f)

        // 1. Studio Cyclorama Wall & Floor Perspective Split
        val wallRect = RectF(0f, 0f, w, horizonY)
        val floorRect = RectF(0f, horizonY, w, h)

        // Key-light spotlight behind the standing cutout on the back wall
        val wallSpot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                anchorCx,
                horizonY - rect.height() * 0.22f,
                max(w, h) * 0.48f,
                intArrayOf(
                    withAlpha(accentColor, 110),
                    withAlpha(secondaryColor, 45),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(wallRect, wallSpot)

        // Floor surface sheen gradient
        val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, horizonY, 0f, h,
                intArrayOf(
                    withAlpha(blend(darkColor, accentColor, 0.18f), 190),
                    withAlpha(deepColor, 225),
                    withAlpha(Color.BLACK, 245)
                ),
                floatArrayOf(0f, 0.35f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(floorRect, floorPaint)

        // Subtle perspective studio floor rays converging to the backlight behind the cutout
        val vanishY = horizonY - h * 0.06f
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1f, min(w, h) * 0.0016f)
            color = withAlpha(accentColor, 38)
        }
        for (i in -5..5) {
            val bx = anchorCx + i * (w * 0.16f)
            canvas.drawLine(anchorCx, vanishY, bx, h, gridPaint)
        }

        // Crisp studio horizon seam line
        val seamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, min(w, h) * 0.0024f)
            shader = LinearGradient(
                0f, horizonY, w, horizonY,
                intArrayOf(
                    Color.TRANSPARENT,
                    withAlpha(accentColor, 185),
                    withAlpha(lightColor, 220),
                    withAlpha(accentColor, 185),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(0f, horizonY, w, horizonY, seamPaint)

        // 2. Soft ambient shadow pool directly under the cutout's feet
        val poolRx = w * 0.24f
        val poolRy = h * 0.032f
        val poolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                anchorCx, horizonY + poolRy * 0.3f, max(12f, poolRx),
                intArrayOf(
                    withAlpha(Color.BLACK, 220),
                    withAlpha(accentColor, 95),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.save()
        canvas.scale(1f, poolRy / max(1f, poolRx), anchorCx, horizonY)
        canvas.drawCircle(anchorCx, horizonY, poolRx, poolPaint)
        canvas.restore()

        // 3. BUILD THE OFF-SCREEN TYPOGRAPHIC SHADOW TEXTURE (WORD + HEADLINE)
        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: doc.texts[PostSlots.NUMBER]?.takeIf { it.isNotBlank() }
            ?: "UNSTOPPABLE").trim().uppercase(Locale.getDefault())
        val rawHeadline = (doc.texts[PostSlots.HEADLINE]
            ?.takeIf { it.isNotBlank() }
            ?: "YOUR SHADOW SPEAKS LOUDER THAN DOUBT.").trim().uppercase(Locale.getDefault())

        val texW = 900
        val texH = 1100
        val shadowTex = Bitmap.createBitmap(texW, texH, Bitmap.Config.ARGB_8888)
        val tc = Canvas(shadowTex)

        // Silhouette shadow body tapered from top (ankles) to bottom (head/shoulders of shadow)
        val shadowBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, texH.toFloat(),
                intArrayOf(
                    withAlpha(Color.BLACK, 235),
                    withAlpha(blend(Color.BLACK, darkColor, 0.35f), 210),
                    withAlpha(Color.BLACK, 145)
                ),
                floatArrayOf(0f, 0.65f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        val shadowContour = Path().apply {
            moveTo(texW * 0.20f, 0f)
            lineTo(texW * 0.80f, 0f)
            lineTo(texW * 0.98f, texH * 0.78f)
            quadTo(texW * 0.50f, texH * 1.02f, texW * 0.02f, texH * 0.78f)
            close()
        }
        tc.drawPath(shadowContour, shadowBodyPaint)

        // Glowing rim along the cast shadow silhouette edge
        val shadowRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            shader = LinearGradient(
                0f, 0f, 0f, texH.toFloat(),
                intArrayOf(
                    withAlpha(accentColor, 220),
                    withAlpha(secondaryColor, 155),
                    withAlpha(accentColor, 40)
                ),
                floatArrayOf(0f, 0.6f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        tc.drawPath(shadowContour, shadowRimPaint)

        // Draw stacked rows of WORD + HEADLINE filling the cast shadow plane
        val wordTf = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val headTf = PostFonts.get(context, PostFont.SERIF, rawHeadline, doc, doc.slotStyles[PostSlots.HEADLINE])

        val wordPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(wordTf, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        // Fit giant WORD across the width of the shadow plane
        fun drawStretchedWordBand(text: String, yTop: Float, bandH: Float, fillColor: Int, strokeOnly: Boolean = false) {
            if (text.isEmpty()) return
            wordPaint.style = if (strokeOnly) Paint.Style.STROKE else Paint.Style.FILL
            wordPaint.strokeWidth = if (strokeOnly) 5f else 0f
            wordPaint.color = fillColor
            wordPaint.textSize = 160f
            val b = Rect()
            wordPaint.getTextBounds(text, 0, text.length, b)
            val rw = max(1f, b.width().toFloat())
            val rh = max(1f, b.height().toFloat())
            val sx = (texW * 0.88f) / rw
            val sy = (bandH * 0.82f) / rh
            tc.save()
            tc.translate(texW * 0.5f, yTop + bandH * 0.5f)
            tc.scale(sx, sy)
            tc.drawText(text, 0f, -b.exactCenterY(), wordPaint)
            tc.restore()
        }

        // Row 1 (near feet): Crisp accent word
        drawStretchedWordBand(rawWord, texH * 0.03f, texH * 0.16f, withAlpha(accentColor, 240), strokeOnly = false)
        // Row 2: High-contrast light word
        drawStretchedWordBand(rawWord, texH * 0.20f, texH * 0.21f, withAlpha(lightColor, 250), strokeOnly = false)
        // Row 3: Outlined echo word
        drawStretchedWordBand(rawWord, texH * 0.42f, texH * 0.16f, withAlpha(accentColor, 215), strokeOnly = true)

        // Divider rule inside the floor shadow
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = withAlpha(accentColor, 190)
        }
        tc.drawLine(texW * 0.08f, texH * 0.60f, texW * 0.92f, texH * 0.60f, rulePaint)

        // Row 4 (foreground end of the shadow closest to the viewer): Multi-line HEADLINE
        val headPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(headTf, Typeface.BOLD)
            color = withAlpha(lightColor, 245)
            textSize = 62f
        }
        val availW = (texW * 0.84f).roundToInt()
        val sl = StaticLayout.Builder.obtain(rawHeadline, 0, rawHeadline.length, headPaint, availW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .setLineSpacing(0f, 0.96f)
            .setMaxLines(3)
            .build()
        tc.save()
        tc.translate(texW * 0.08f, texH * 0.64f)
        sl.draw(tc)
        tc.restore()

        // 4. PROJECT THE TYPOGRAPHIC SHADOW ONTO THE 3D FLOOR VIA `Matrix.setPolyToPoly`
        val topHalfW = w * 0.165f
        val botHalfW = w * 0.475f
        val shadowTopY = horizonY + h * 0.004f
        val shadowBotY = min(h * 0.92f, rect.bottom)

        val srcPoly = floatArrayOf(
            0f, 0f,
            texW.toFloat(), 0f,
            texW.toFloat(), texH.toFloat(),
            0f, texH.toFloat()
        )
        // Slight dramatic directional lean based on variant
        val skewX = when (variant % 3) {
            1 -> -w * 0.035f
            2 -> w * 0.035f
            else -> 0f
        }
        val dstPoly = floatArrayOf(
            anchorCx - topHalfW, shadowTopY,
            anchorCx + topHalfW, shadowTopY,
            (anchorCx + botHalfW + skewX).coerceAtMost(w * 0.98f), shadowBotY,
            (anchorCx - botHalfW + skewX).coerceAtLeast(w * 0.02f), shadowBotY
        )

        val polyMatrix = Matrix()
        if (polyMatrix.setPolyToPoly(srcPoly, 0, dstPoly, 0, 4)) {
            // Soft outer floor shadow penumbra first
            val blurPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = 115
                colorFilter = PorterDuffColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN)
                maskFilter = BlurMaskFilter(max(10f, min(w, h) * 0.018f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.concat(polyMatrix)
            canvas.drawBitmap(shadowTex, 0f, 0f, blurPaint)
            canvas.restore()

            // Crisp projected typographic shadow on top
            val projPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.save()
            canvas.concat(polyMatrix)
            canvas.drawBitmap(shadowTex, 0f, 0f, projPaint)
            canvas.restore()
        }
        shadowTex.recycle()
    }

    // =========================================================================
    // 3. IDEA 3: CUTOUT SILHOUETTE FILLED WITH REPEATING WORDS ("Typographic Twin Shadow")
    //    Replaces 11/70 `type-grid`.
    //    - Behind the cutout, duplicates the exact cutout bitmap into an offset
    //      larger Twin Silhouette.
    //    - Masks the Twin's alpha channel (`PorterDuff.Mode.SRC_IN`) and fills it
    //      edge-to-edge with tightly stacked rows of the user's WORD & HEADLINE!
    // =========================================================================

    fun drawTypographicTwinShadow(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        layout: TemplateLayout,
        rect: RectF,
        cutoutBitmap: Bitmap?,
        primaryPhoto: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val subjectBmp = obtainSubjectCutoutBitmap(
            cutoutBitmap = cutoutBitmap ?: primaryPhoto,
            accentColor = accentColor,
            secondaryColor = secondaryColor,
            darkColor = darkColor,
            lightColor = lightColor,
            targetW = (w * 0.55f).roundToInt(),
            targetH = (h * 0.68f).roundToInt()
        )

        val placement = resolveCutoutPlacement(doc, layout, w, h, fallbackCx = 0.36f, fallbackBottomY = 0.86f, fallbackHeightFrac = 0.62f)
        val baseCx = placement.cx
        val baseBottomY = placement.bottomY
        val baseHeight = placement.heightPx

        // Offset the Typographic Twin Silhouette to the right (or left on variant 2) and slightly taller
        val twinScale = 1.12f
        val twinH = baseHeight * twinScale
        val aspect = subjectBmp.width.toFloat() / max(1f, subjectBmp.height.toFloat())
        val twinW = twinH * aspect

        val dir = if (variant % 3 == 2) -1f else 1f
        val twinCx = (baseCx + dir * w * 0.24f).coerceIn(w * 0.24f, w * 0.76f)
        val twinBottomY = (baseBottomY - h * 0.02f).coerceIn(twinH * 0.65f, h * 0.94f)
        val twinRect = RectF(
            twinCx - twinW * 0.5f,
            twinBottomY - twinH,
            twinCx + twinW * 0.5f,
            twinBottomY
        )

        // 1. Studio aura & connecting motion vectors between the Subject and their Word-Filled Twin
        val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                twinRect.centerX(),
                twinRect.centerY(),
                max(twinRect.width(), twinRect.height()) * 0.72f,
                intArrayOf(
                    withAlpha(accentColor, 95),
                    withAlpha(secondaryColor, 40),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.58f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, auraPaint)

        // 2. Glowing outer silhouette halo behind the Twin
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(withAlpha(accentColor, 145), PorterDuff.Mode.SRC_IN)
            maskFilter = BlurMaskFilter(max(12f, min(w, h) * 0.024f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawBitmap(subjectBmp, null, twinRect, haloPaint)

        // 3. PIXEL-ACCURATE `SRC_IN` SILHOUETTE MASK FILLED WITH REPEATING KINETIC WORDS
        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: "DISCIPLINE").trim().uppercase(Locale.getDefault())
        val rawHead = (doc.texts[PostSlots.HEADLINE]
            ?.takeIf { it.isNotBlank() }
            ?: "SILENCE THE NOISE").trim().uppercase(Locale.getDefault())

        val layerBounds = RectF(twinRect).apply { inset(-24f, -24f) }
        val saveCount = canvas.saveLayer(layerBounds, null)

        // Step A: Draw the cutout alpha mask as DST
        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(subjectBmp, null, twinRect, maskPaint)

        // Step B: Switch to SRC_IN and fill the exact silhouette contour with dense typographic rows
        val srcInPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        }
        val texSave = canvas.saveLayer(layerBounds, srcInPaint)

        // Rich dark interior base inside the twin silhouette
        val twinBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                twinRect.left, twinRect.top,
                twinRect.right, twinRect.bottom,
                intArrayOf(
                    blend(darkColor, accentColor, 0.24f),
                    blend(deepColor, Color.BLACK, 0.45f),
                    blend(darkColor, secondaryColor, 0.28f)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(layerBounds, twinBasePaint)

        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
        }

        val rowCount = 13
        val rowH = twinRect.height() / rowCount
        val stripBgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val tBounds = Rect()

        for (r in 0 until rowCount) {
            val yTop = twinRect.top + r * rowH
            val yCenter = yTop + rowH * 0.5f
            val isAccentBand = (r % 3 == 1)
            val isHeadlineBand = (r % 4 == 3)

            if (isAccentBand) {
                stripBgPaint.color = withAlpha(accentColor, 235)
                canvas.drawRect(twinRect.left - 20f, yTop, twinRect.right + 20f, yTop + rowH * 0.94f, stripBgPaint)
            }

            val phrase = if (isHeadlineBand) "$rawHead • $rawHead • $rawHead" else "$rawWord $rawWord $rawWord"
            tp.textSize = rowH * 0.78f
            tp.style = if (r % 5 == 2 && !isAccentBand) Paint.Style.STROKE else Paint.Style.FILL
            tp.strokeWidth = max(2f, rowH * 0.055f)
            tp.color = when {
                isAccentBand -> darkColor
                r % 2 == 0 -> lightColor
                else -> accentColor
            }
            tp.getTextBounds(phrase, 0, phrase.length, tBounds)
            val shift = ((r % 3) - 1) * (twinRect.width() * 0.08f)
            canvas.drawText(
                phrase,
                twinRect.centerX() - tBounds.exactCenterX() + shift,
                yCenter - tBounds.exactCenterY(),
                tp
            )
        }

        canvas.restoreToCount(texSave)
        canvas.restoreToCount(saveCount)

        // 4. Crisp Rim Outline around the Word-Filled Twin Silhouette (4-direction offset contour)
        val rimOffset = max(2.2f, min(w, h) * 0.0032f)
        val rimSave = canvas.saveLayer(layerBounds, null)
        val rimColorPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(withAlpha(accentColor, 230), PorterDuff.Mode.SRC_IN)
        }
        val dirs = arrayOf(-rimOffset to 0f, rimOffset to 0f, 0f to -rimOffset, 0f to rimOffset)
        for ((dx, dy) in dirs) {
            val rRect = RectF(twinRect).apply { offset(dx, dy) }
            canvas.drawBitmap(subjectBmp, null, rRect, rimColorPaint)
        }
        // Punch out the interior so only the crisp outer contour line remains
        val dstOutPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
        }
        canvas.drawBitmap(subjectBmp, null, twinRect, dstOutPaint)
        canvas.restoreToCount(rimSave)

        if (subjectBmp !== cutoutBitmap && subjectBmp !== primaryPhoto) {
            subjectBmp.recycle()
        }
    }

    // =========================================================================
    // 4. IDEA 4: STROBE MOTION-ECHO CLONE TRAIL ("Strobe Echo Trail")
    //    Replaces 12/70 `type-auroraword`.
    //    - Renders 4 receding motion-freeze clones of the user's cutout bitmap:
    //      - Clones #4 and #3 sit BEHIND the giant condensed kinetic WORD.
    //      - The giant condensed WORD sits in the middle depth layer.
    //      - Clones #2 and #1 slice IN FRONT of the giant WORD, leading up to
    //        the full-color Hero Cutout (#0) at the front of the trail!
    // =========================================================================

    private fun drawTintedCutoutClone(
        canvas: Canvas,
        bmp: Bitmap,
        dest: RectF,
        tintColor: Int,
        rimColor: Int,
        alpha: Int,
        rimPx: Float
    ) {
        val layerBounds = RectF(dest).apply { inset(-rimPx * 2f, -rimPx * 2f) }

        // 1. Colored contour rim around the clone
        val rimSave = canvas.saveLayer(layerBounds, null)
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(withAlpha(rimColor, (alpha * 0.95f).roundToInt()), PorterDuff.Mode.SRC_IN)
        }
        val offsets = arrayOf(-rimPx to 0f, rimPx to 0f, 0f to -rimPx, 0f to rimPx)
        for ((dx, dy) in offsets) {
            val r = RectF(dest).apply { offset(dx, dy) }
            canvas.drawBitmap(bmp, null, r, rimPaint)
        }
        val punchPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
        }
        canvas.drawBitmap(bmp, null, dest, punchPaint)
        canvas.restoreToCount(rimSave)

        // 2. Duotone tinted clone body
        val tr = Color.red(tintColor) / 255f
        val tg = Color.green(tintColor) / 255f
        val tb = Color.blue(tintColor) / 255f
        val cm = ColorMatrix(
            floatArrayOf(
                0.299f * tr, 0.587f * tr, 0.114f * tr, 0f, tr * 28f,
                0.299f * tg, 0.587f * tg, 0.114f * tg, 0f, tg * 28f,
                0.299f * tb, 0.587f * tb, 0.114f * tb, 0f, tb * 28f,
                0f, 0f, 0f, alpha / 255f, 0f
            )
        )
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(cm)
        }
        canvas.drawBitmap(bmp, null, dest, bodyPaint)
    }

    fun drawStrobeEchoTrail(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        layout: TemplateLayout,
        rect: RectF,
        cutoutBitmap: Bitmap?,
        primaryPhoto: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val subjectBmp = obtainSubjectCutoutBitmap(
            cutoutBitmap = cutoutBitmap ?: primaryPhoto,
            accentColor = accentColor,
            secondaryColor = secondaryColor,
            darkColor = darkColor,
            lightColor = lightColor,
            targetW = (w * 0.52f).roundToInt(),
            targetH = (h * 0.65f).roundToInt()
        )

        val placement = resolveCutoutPlacement(doc, layout, w, h, fallbackCx = 0.68f, fallbackBottomY = 0.86f, fallbackHeightFrac = 0.62f)
        val heroCx = placement.cx
        val heroBottomY = placement.bottomY
        val heroH = placement.heightPx
        val aspect = subjectBmp.width.toFloat() / max(1f, subjectBmp.height.toFloat())
        val heroW = heroH * aspect

        // Trail step vector from Hero (#0) back to Clone #4
        val dir = if (heroCx >= w * 0.5f) -1f else 1f
        val totalSpanX = w * 0.44f * dir
        val totalSpanY = -h * 0.11f

        fun cloneRect(stepIdx: Int): RectF {
            val t = stepIdx / 4f
            val scale = 1f - t * 0.28f
            val cw = heroW * scale
            val ch = heroH * scale
            val cx = heroCx + totalSpanX * t
            val botY = heroBottomY + totalSpanY * t
            return RectF(cx - cw * 0.5f, botY - ch, cx + cw * 0.5f, botY)
        }

        // 1. High-velocity strobe light streaks across the stage
        val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, min(w, h) * 0.0028f)
            pathEffect = DashPathEffect(floatArrayOf(w * 0.08f, w * 0.03f), 0f)
            shader = LinearGradient(
                rect.left, rect.centerY(),
                rect.right, rect.centerY(),
                intArrayOf(
                    withAlpha(secondaryColor, 40),
                    withAlpha(accentColor, 165),
                    withAlpha(lightColor, 210)
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        for (i in 0..3) {
            val sy = rect.top + rect.height() * (0.24f + i * 0.18f)
            canvas.drawLine(rect.left, sy - totalSpanY * 0.35f, rect.right, sy, streakPaint)
        }

        val rimBase = max(2.2f, min(w, h) * 0.0034f)

        // 2. FAR ECHO CLONES (#4 and #3) — drawn BEHIND the giant kinetic WORD
        val r4 = cloneRect(4)
        drawTintedCutoutClone(
            canvas = canvas,
            bmp = subjectBmp,
            dest = r4,
            tintColor = blend(secondaryColor, darkColor, 0.25f),
            rimColor = secondaryColor,
            alpha = 105,
            rimPx = rimBase * 0.85f
        )

        val r3 = cloneRect(3)
        drawTintedCutoutClone(
            canvas = canvas,
            bmp = subjectBmp,
            dest = r3,
            tintColor = blend(accentColor, secondaryColor, 0.5f),
            rimColor = accentColor,
            alpha = 145,
            rimPx = rimBase * 0.95f
        )

        // 3. MIDDLE DEPTH PLANE: GIANT CONDENSED KINETIC WORD SLICING BETWEEN CLONES #3 AND #2!
        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: "VELOCITY").trim().uppercase(Locale.getDefault())
        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val wordPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
            textSize = 200f
            textAlign = Paint.Align.CENTER
        }
        val wb = Rect()
        wordPaint.getTextBounds(rawWord, 0, rawWord.length, wb)
        val rw = max(1f, wb.width().toFloat())
        val rh = max(1f, wb.height().toFloat())
        val wordBandTop = rect.top + rect.height() * 0.22f
        val wordBandH = rect.height() * 0.42f
        val sx = (rect.width() * 0.94f) / rw
        val sy = wordBandH / rh

        // Drop shadow behind the middle word so it separates from Clones #4 and #3
        canvas.save()
        canvas.translate(rect.centerX(), wordBandTop + wordBandH * 0.5f)
        canvas.scale(sx, sy)
        wordPaint.style = Paint.Style.FILL
        wordPaint.color = withAlpha(Color.BLACK, 170)
        canvas.drawText(rawWord, 4f / max(0.1f, sx), -wb.exactCenterY() + 6f / max(0.1f, sy), wordPaint)

        // Solid glowing word fill
        wordPaint.shader = LinearGradient(
            0f, -rh * 0.5f, 0f, rh * 0.5f,
            intArrayOf(lightColor, blend(lightColor, accentColor, 0.35f)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawText(rawWord, 0f, -wb.exactCenterY(), wordPaint)
        wordPaint.shader = null
        canvas.restore()

        // 4. NEAR ECHO CLONES (#2 and #1) — drawn IN FRONT OF the giant kinetic WORD, behind Hero Cutout (#0)
        val r2 = cloneRect(2)
        drawTintedCutoutClone(
            canvas = canvas,
            bmp = subjectBmp,
            dest = r2,
            tintColor = accentColor,
            rimColor = lightColor,
            alpha = 185,
            rimPx = rimBase * 1.05f
        )

        val r1 = cloneRect(1)
        drawTintedCutoutClone(
            canvas = canvas,
            bmp = subjectBmp,
            dest = r1,
            tintColor = blend(lightColor, accentColor, 0.55f),
            rimColor = accentColor,
            alpha = 220,
            rimPx = rimBase * 1.15f
        )

        // 5. Ghost wireframe outline of the giant WORD over Clones #2 & #1 so the depth weave is unmistakable
        canvas.save()
        canvas.translate(rect.centerX(), wordBandTop + wordBandH * 0.5f)
        canvas.scale(sx, sy)
        wordPaint.style = Paint.Style.STROKE
        wordPaint.strokeWidth = max(2.2f, min(w, h) * 0.003f) / max(0.25f, min(sx, sy))
        wordPaint.color = withAlpha(accentColor, 180)
        canvas.drawText(rawWord, 0f, -wb.exactCenterY(), wordPaint)
        canvas.restore()

        if (subjectBmp !== cutoutBitmap && subjectBmp !== primaryPhoto) {
            subjectBmp.recycle()
        }
    }

    // =========================================================================
    // 5. IDEA 5: ACCORDION 3D ZIG-ZAG FOLD ("3D Accordion Pleat")
    //    Replaces 13/70 `type-ticker`.
    //    - 6-facet 3D zig-zag folded poster wall (`/\ /\ /\` sawtooth profile).
    //    - Left-facing facets (0, 2, 4) show continuous perspective-warped strips
    //      of the user's PHOTO (`Matrix.setPolyToPoly`).
    //    - Right-facing facets (1, 3, 5) show continuous perspective-warped strips
    //      of the user's giant stacked WORD + HEADLINE (`Matrix.setPolyToPoly`).
    // =========================================================================

    fun drawAccordionPleatFold(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val texW = 900
        val texH = 900

        // 1. Build Left-Facing Source Bitmap (User's Photo or Rich Editorial Visual)
        val photoSurface = Bitmap.createBitmap(texW, texH, Bitmap.Config.ARGB_8888)
        val pc = Canvas(photoSurface)
        val fullTexRect = RectF(0f, 0f, texW.toFloat(), texH.toFloat())
        val activePhoto = primaryPhoto?.takeIf { !it.isRecycled } ?: cutoutBitmap?.takeIf { !it.isRecycled }
        if (activePhoto != null) {
            drawRichEditorialVisual(pc, fullTexRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
            drawCrop(
                canvas = pc,
                bmp = activePhoto,
                dest = fullTexRect,
                zoom = max(1.04f, doc.photoZoom),
                focusX = doc.photoFocusX,
                focusY = doc.photoFocusY
            )
        } else {
            drawRichEditorialVisual(pc, fullTexRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
        }
        // Subtle editorial frame border on the photo face
        val photoBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            color = withAlpha(lightColor, 180)
        }
        pc.drawRect(14f, 14f, texW - 14f, texH - 14f, photoBorder)

        // 2. Build Right-Facing Source Bitmap (High-Impact Stacked WORD + HEADLINE Poster)
        val wordSurface = Bitmap.createBitmap(texW, texH, Bitmap.Config.ARGB_8888)
        val wc = Canvas(wordSurface)

        val wordBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, texW.toFloat(), texH.toFloat(),
                intArrayOf(
                    accentColor,
                    blend(accentColor, secondaryColor, 0.38f),
                    blend(darkColor, accentColor, 0.55f)
                ),
                floatArrayOf(0f, 0.58f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        wc.drawRect(fullTexRect, wordBgPaint)

        val accentLum = (0.299f * Color.red(accentColor) + 0.587f * Color.green(accentColor) + 0.114f * Color.blue(accentColor)) / 255f
        val inkMain = if (accentLum > 0.48f) darkColor else lightColor
        val inkSub = if (accentLum > 0.48f) blend(darkColor, Color.BLACK, 0.35f) else withAlpha(lightColor, 225)

        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: "PERSPECTIVE").trim().uppercase(Locale.getDefault())
        val rawHeadline = (doc.texts[PostSlots.HEADLINE]
            ?.takeIf { it.isNotBlank() }
            ?: "CHANGE THE ANGLE. OWN THE FRAME.").trim().uppercase(Locale.getDefault())

        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val tpWord = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        fun drawPosterWordRow(label: String, topFrac: Float, heightFrac: Float, color: Int, outlined: Boolean) {
            tpWord.style = if (outlined) Paint.Style.STROKE else Paint.Style.FILL
            tpWord.strokeWidth = if (outlined) 6f else 0f
            tpWord.color = color
            tpWord.textSize = 180f
            val b = Rect()
            tpWord.getTextBounds(label, 0, label.length, b)
            val rw = max(1f, b.width().toFloat())
            val rh = max(1f, b.height().toFloat())
            val bandTop = texH * topFrac
            val bandH = texH * heightFrac
            val sx = (texW * 0.88f) / rw
            val sy = (bandH * 0.82f) / rh
            wc.save()
            wc.translate(texW * 0.5f, bandTop + bandH * 0.5f)
            wc.scale(sx, sy)
            wc.drawText(label, 0f, -b.exactCenterY(), tpWord)
            wc.restore()
        }

        drawPosterWordRow(rawWord, 0.05f, 0.24f, inkMain, outlined = false)
        drawPosterWordRow(rawWord, 0.30f, 0.24f, inkSub, outlined = true)
        drawPosterWordRow(rawWord, 0.55f, 0.22f, inkMain, outlined = false)

        // Bottom headline bar on the right-facing pleats
        val barRect = RectF(texW * 0.05f, texH * 0.80f, texW * 0.95f, texH * 0.95f)
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (accentLum > 0.48f) darkColor else withAlpha(Color.BLACK, 200)
        }
        wc.drawRoundRect(barRect, 18f, 18f, barPaint)

        val tpHead = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
            color = if (accentLum > 0.48f) lightColor else accentColor
            textSize = 44f
        }
        val sl = StaticLayout.Builder.obtain(rawHeadline, 0, rawHeadline.length, tpHead, (barRect.width() * 0.90f).roundToInt())
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .setMaxLines(2)
            .build()
        wc.save()
        wc.translate(barRect.left + barRect.width() * 0.05f, barRect.centerY() - sl.height * 0.5f)
        sl.draw(wc)
        wc.restore()

        // 3. 6-FACET 3D ACCORDION GEOMETRY (`/\ /\ /\` Sawtooth Pleats)
        val facetCount = 6
        val stageLeft = rect.left + rect.width() * 0.03f
        val stageRight = rect.right - rect.width() * 0.03f
        val stageW = stageRight - stageLeft
        val pleatDepthY = rect.height() * when (variant % 3) {
            1 -> 0.115f
            2 -> 0.085f
            else -> 0.10f
        }
        val topRidgeY = rect.top + rect.height() * 0.04f
        val topValleyY = topRidgeY + pleatDepthY
        val botRidgeY = rect.bottom - rect.height() * 0.09f
        val botValleyY = botRidgeY + pleatDepthY

        // 4. Cast 3D Zig-Zag Sawtooth Drop Shadow on the Floor Below the Accordion Wall
        val floorShadowPath = Path().apply {
            for (i in 0..facetCount) {
                val x = stageLeft + stageW * (i.toFloat() / facetCount)
                val isRidge = (i % 2 == 1)
                val y = if (isRidge) botRidgeY + pleatDepthY * 0.45f else botValleyY + pleatDepthY * 0.55f
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            for (i in facetCount downTo 0) {
                val x = stageLeft + stageW * (i.toFloat() / facetCount)
                val isRidge = (i % 2 == 1)
                val y = if (isRidge) botRidgeY else botValleyY
                lineTo(x, y)
            }
            close()
        }
        val floorShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(Color.BLACK, 165)
            maskFilter = BlurMaskFilter(max(12f, min(w, h) * 0.024f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawPath(floorShadowPath, floorShadowPaint)

        // 5. Render Each of the 6 Facets via `Matrix.setPolyToPoly`
        val stripThirdW = texW / 3f
        val polyMatrix = Matrix()
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val shadePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.6f, min(w, h) * 0.0024f)
        }

        for (i in 0 until facetCount) {
            val xL = stageLeft + stageW * (i.toFloat() / facetCount)
            val xR = stageLeft + stageW * ((i + 1).toFloat() / facetCount)
            val isLeftFacing = (i % 2 == 0) // Facets 0, 2, 4 face left (Photo); 1, 3, 5 face right (Words)

            val yTL = if (isLeftFacing) topValleyY else topRidgeY
            val yTR = if (isLeftFacing) topRidgeY else topValleyY
            val yBR = if (isLeftFacing) botRidgeY else botValleyY
            val yBL = if (isLeftFacing) botValleyY else botRidgeY

            val stripIdx = i / 2 // 0, 1, or 2
            val sx0 = stripIdx * stripThirdW
            val sx1 = (stripIdx + 1) * stripThirdW

            val srcPoly = floatArrayOf(
                sx0, 0f,
                sx1, 0f,
                sx1, texH.toFloat(),
                sx0, texH.toFloat()
            )
            val dstPoly = floatArrayOf(
                xL, yTL,
                xR, yTR,
                xR, yBR,
                xL, yBL
            )

            val facetPath = Path().apply {
                moveTo(xL, yTL)
                lineTo(xR, yTR)
                lineTo(xR, yBR)
                lineTo(xL, yBL)
                close()
            }

            if (polyMatrix.setPolyToPoly(srcPoly, 0, dstPoly, 0, 4)) {
                canvas.save()
                canvas.clipPath(facetPath)
                canvas.save()
                canvas.concat(polyMatrix)
                canvas.drawBitmap(if (isLeftFacing) photoSurface else wordSurface, 0f, 0f, bmpPaint)
                canvas.restore()

                // Realistic 3D directional lighting & crease ambient occlusion across each facet
                shadePaint.shader = if (isLeftFacing) {
                    // Key-lit left-facing facet: bright near the front ridge (xR), soft AO near the valley (xL)
                    LinearGradient(
                        xL, 0f, xR, 0f,
                        intArrayOf(
                            withAlpha(Color.BLACK, 110),
                            Color.TRANSPARENT,
                            withAlpha(lightColor, 48)
                        ),
                        floatArrayOf(0f, 0.45f, 1f),
                        Shader.TileMode.CLAMP
                    )
                } else {
                    // Shadowed right-facing facet: warm specular near the ridge (xL), deeper shadow into the valley (xR)
                    LinearGradient(
                        xL, 0f, xR, 0f,
                        intArrayOf(
                            withAlpha(lightColor, 32),
                            withAlpha(Color.BLACK, 45),
                            withAlpha(Color.BLACK, 145)
                        ),
                        floatArrayOf(0f, 0.35f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawPath(facetPath, shadePaint)
                canvas.restore()
            }

            // Facet perimeter edge & fold crease lines
            borderPaint.color = if (isLeftFacing) withAlpha(lightColor, 130) else withAlpha(accentColor, 155)
            canvas.drawPath(facetPath, borderPaint)

            // Specular highlight along the outward-protruding ridges (between 0-1, 2-3, 4-5)
            if (isLeftFacing) {
                val ridgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = max(2.4f, min(w, h) * 0.0038f)
                    shader = LinearGradient(
                        xR, yTR, xR, yBR,
                        intArrayOf(
                            withAlpha(lightColor, 245),
                            withAlpha(accentColor, 195),
                            withAlpha(lightColor, 220)
                        ),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawLine(xR, yTR, xR, yBR, ridgePaint)
            }
        }

        photoSurface.recycle()
        wordSurface.recycle()
    }

    // =========================================================================
    // 6. IDEA 6: HALF-SUBJECT / HALF-WORD SPLIT SILHOUETTE ("Cybernetic Split Mask")
    //    Replaces 17/70 `photo-behind`.
    //    - Left half of the cutout/portrait renders in crisp full-color detail.
    //    - Right half of the exact same subject silhouette (`PorterDuff.Mode.SRC_IN`)
    //      transforms into tightly stacked rows of the user's WORD & HEADLINE
    //      bounded by the exact contour of their head, shoulders, and torso!
    //    - A glowing vertical/angled laser seam divides the two halves.
    // =========================================================================

    fun drawCyberneticSplitMask(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        layout: TemplateLayout,
        rect: RectF,
        cutoutBitmap: Bitmap?,
        primaryPhoto: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val subjectBmp = obtainSubjectCutoutBitmap(
            cutoutBitmap = cutoutBitmap ?: primaryPhoto,
            accentColor = accentColor,
            secondaryColor = secondaryColor,
            darkColor = darkColor,
            lightColor = lightColor,
            targetW = (w * 0.62f).roundToInt(),
            targetH = (h * 0.72f).roundToInt()
        )

        val placement = resolveCutoutPlacement(
            doc = doc,
            layout = layout,
            w = w,
            h = h,
            fallbackCx = rect.centerX() / w,
            fallbackBottomY = (rect.bottom - rect.height() * 0.02f) / h,
            fallbackHeightFrac = (rect.height() * 0.90f) / h
        )
        val cx = placement.cx
        val bottomY = placement.bottomY
        val targetH = placement.heightPx
        val aspect = subjectBmp.width.toFloat() / max(1f, subjectBmp.height.toFloat())
        val targetW = targetH * aspect
        val dst = RectF(cx - targetW * 0.5f, bottomY - targetH, cx + targetW * 0.5f, bottomY)

        // Split seam X coordinates (slight dynamic tilt on variants 1 & 2)
        val tiltPx = when (variant % 3) {
            1 -> targetW * 0.055f
            2 -> -targetW * 0.055f
            else -> 0f
        }
        val splitTopX = cx + tiltPx
        val splitBotX = cx - tiltPx

        // 1. Dual-hemisphere studio backdrop glow behind the split subject
        val leftAura = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - targetW * 0.22f,
                dst.centerY(),
                max(targetW, targetH) * 0.62f,
                intArrayOf(
                    withAlpha(secondaryColor, 85),
                    Color.TRANSPARENT
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, leftAura)

        val rightAura = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx + targetW * 0.22f,
                dst.centerY(),
                max(targetW, targetH) * 0.65f,
                intArrayOf(
                    withAlpha(accentColor, 110),
                    Color.TRANSPARENT
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, rightAura)

        // 2. Ground contact shadow ellipse under the split figure
        val floorRect = RectF(cx - targetW * 0.44f, bottomY - targetH * 0.05f, cx + targetW * 0.44f, bottomY + targetH * 0.05f)
        val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                floorRect.centerX(),
                floorRect.centerY(),
                max(10f, floorRect.width() * 0.5f),
                intArrayOf(withAlpha(Color.BLACK, 185), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(floorRect, floorPaint)

        // Left & Right clip polygons
        val leftClipPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(splitTopX, 0f)
            lineTo(splitBotX, h)
            lineTo(0f, h)
            close()
        }
        val rightClipPath = Path().apply {
            moveTo(splitTopX, 0f)
            lineTo(w, 0f)
            lineTo(w, h)
            lineTo(splitBotX, h)
            close()
        }

        // 3. LEFT HALF: Crisp Full-Color Subject + Studio Rim Glow
        canvas.save()
        canvas.clipPath(leftClipPath)

        // Subtle rim glow behind left half
        val leftGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(withAlpha(lightColor, 170), PorterDuff.Mode.SRC_IN)
            maskFilter = BlurMaskFilter(max(8f, min(w, h) * 0.018f), BlurMaskFilter.Blur.NORMAL)
        }
        val expand = min(w, h) * 0.010f
        canvas.drawBitmap(
            subjectBmp,
            null,
            RectF(dst.left - expand, dst.top - expand, dst.right + expand, dst.bottom),
            leftGlowPaint
        )

        // Crisp full-color bitmap on left half
        val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(subjectBmp, null, dst, photoPaint)
        canvas.restore()

        // 4. RIGHT HALF: Exact Same Silhouette Transformed into Packed Repeating Words (`SRC_IN`)
        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: "VISION").trim().uppercase(Locale.getDefault())
        val rawHead = (doc.texts[PostSlots.HEADLINE]
            ?.takeIf { it.isNotBlank() }
            ?: "HALF HUMAN. HALF PURE IDEA.").trim().uppercase(Locale.getDefault())

        canvas.save()
        canvas.clipPath(rightClipPath)

        val layerBounds = RectF(dst).apply { inset(-24f, -24f) }

        // Outer accent glow on the right word-silhouette half
        val rightHalo = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(withAlpha(accentColor, 160), PorterDuff.Mode.SRC_IN)
            maskFilter = BlurMaskFilter(max(10f, min(w, h) * 0.022f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawBitmap(subjectBmp, null, dst, rightHalo)

        // Offscreen SRC_IN silhouette masking pass
        val maskSave = canvas.saveLayer(layerBounds, null)
        canvas.drawBitmap(subjectBmp, null, dst, photoPaint)

        val srcInPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        }
        val fillSave = canvas.saveLayer(layerBounds, srcInPaint)

        // High-contrast dark cybernetic base inside the right silhouette
        val innerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx, dst.top, dst.right, dst.bottom,
                intArrayOf(
                    blend(darkColor, accentColor, 0.28f),
                    blend(deepColor, Color.BLACK, 0.55f),
                    blend(darkColor, secondaryColor, 0.30f)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(layerBounds, innerBg)

        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
        }
        val rowCount = 14
        val rowH = dst.height() / rowCount
        val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val tb = Rect()

        for (r in 0 until rowCount) {
            val yTop = dst.top + r * rowH
            val yMid = yTop + rowH * 0.5f
            val isAccentBand = (r % 3 == 0)
            val isHeadRow = (r % 4 == 2)

            if (isAccentBand) {
                bandPaint.color = withAlpha(accentColor, 240)
                canvas.drawRect(cx - 40f, yTop, dst.right + 20f, yTop + rowH * 0.93f, bandPaint)
            }

            val lineStr = if (isHeadRow) "$rawHead • $rawHead" else "$rawWord $rawWord $rawWord"
            tp.textSize = rowH * 0.78f
            tp.style = if (r % 5 == 3 && !isAccentBand) Paint.Style.STROKE else Paint.Style.FILL
            tp.strokeWidth = max(2f, rowH * 0.055f)
            tp.color = when {
                isAccentBand -> darkColor
                r % 2 == 1 -> lightColor
                else -> accentColor
            }
            tp.getTextBounds(lineStr, 0, lineStr.length, tb)
            // Left-align near the split seam so each row reads outward from the laser cut!
            val seamXAtRow = splitTopX + (splitBotX - splitTopX) * ((yMid) / max(1f, h))
            canvas.drawText(
                lineStr,
                seamXAtRow + dst.width() * 0.02f,
                yMid - tb.exactCenterY(),
                tp
            )
        }

        canvas.restoreToCount(fillSave)
        canvas.restoreToCount(maskSave)

        // Crisp neon contour outline around the right word-filled half
        val rimOff = max(2.4f, min(w, h) * 0.0035f)
        val rimSave = canvas.saveLayer(layerBounds, null)
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(withAlpha(accentColor, 240), PorterDuff.Mode.SRC_IN)
        }
        for ((dx, dy) in arrayOf(-rimOff to 0f, rimOff to 0f, 0f to -rimOff, 0f to rimOff)) {
            val rr = RectF(dst).apply { offset(dx, dy) }
            canvas.drawBitmap(subjectBmp, null, rr, rimPaint)
        }
        val punchOut = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
        }
        canvas.drawBitmap(subjectBmp, null, dst, punchOut)
        canvas.restoreToCount(rimSave)

        canvas.restore()

        // 5. Electric Split Laser Seam & Optical Registration Nodes along the division line
        val seamStartY = max(rect.top, dst.top - targetH * 0.05f)
        val seamEndY = min(rect.bottom, dst.bottom + targetH * 0.03f)
        val xStart = splitTopX + (splitBotX - splitTopX) * (seamStartY / max(1f, h))
        val xEnd = splitTopX + (splitBotX - splitTopX) * (seamEndY / max(1f, h))

        val laserGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(8f, min(w, h) * 0.014f)
            color = withAlpha(accentColor, 145)
            maskFilter = BlurMaskFilter(max(8f, min(w, h) * 0.015f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawLine(xStart, seamStartY, xEnd, seamEndY, laserGlow)

        val laserCore = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.5f, min(w, h) * 0.0042f)
            shader = LinearGradient(
                xStart, seamStartY, xEnd, seamEndY,
                intArrayOf(
                    Color.TRANSPARENT,
                    accentColor,
                    lightColor,
                    accentColor,
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.15f, 0.5f, 0.85f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(xStart, seamStartY, xEnd, seamEndY, laserCore)

        if (subjectBmp !== cutoutBitmap && subjectBmp !== primaryPhoto) {
            subjectBmp.recycle()
        }
    }

    // =========================================================================
    // 7. IDEA 7: 4-WALL PERSPECTIVE WORD TUNNEL ("Infinite Corridor")
    //    Replaces 21/70 `photo-cornerpeel`.
    //    - 4 perspective walls (Left Wall, Right Wall, Ceiling, Floor) projected
    //      via `Matrix.setPolyToPoly` homography from giant receding rows of the
    //      user's WORD & HEADLINE converging into a central portal.
    //    - Inside the central portal sits the user's photo, while the Cutout
    //      stands at the center bursting forward into the typographic corridor!
    // =========================================================================

    fun drawInfiniteWordCorridor(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val outerL = rect.left
        val outerT = rect.top
        val outerR = rect.right
        val outerB = rect.bottom

        // Central vanishing portal rectangle
        val portalW = rect.width() * 0.36f
        val portalH = rect.height() * 0.42f
        val shiftX = when (variant % 3) {
            1 -> -rect.width() * 0.04f
            2 -> rect.width() * 0.04f
            else -> 0f
        }
        val portalCx = rect.centerX() + shiftX
        val portalCy = rect.centerY() - rect.height() * 0.02f
        val innerRect = RectF(
            portalCx - portalW * 0.5f,
            portalCy - portalH * 0.5f,
            portalCx + portalW * 0.5f,
            portalCy + portalH * 0.5f
        )

        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: doc.texts[PostSlots.HEADLINE]?.takeIf { it.isNotBlank() }
            ?: "ENTER THE FUTURE").trim().uppercase(Locale.getDefault())
        val rawHeadline = (doc.texts[PostSlots.HEADLINE]
            ?.takeIf { it.isNotBlank() }
            ?: "STEP OUT OF THE SHADOWS.").trim().uppercase(Locale.getDefault())

        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])

        // Helper to build a high-contrast typographic wall bitmap (mapped from outer edge -> inner portal edge)
        fun buildCorridorWallTexture(texW: Int, texH: Int, isSideWall: Boolean): Bitmap {
            val bmp = Bitmap.createBitmap(texW, texH, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, texW.toFloat(), 0f,
                    intArrayOf(
                        blend(darkColor, accentColor, if (isSideWall) 0.22f else 0.14f),
                        blend(deepColor, Color.BLACK, 0.35f),
                        blend(Color.BLACK, darkColor, 0.75f)
                    ),
                    floatArrayOf(0f, 0.65f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            c.drawRect(0f, 0f, texW.toFloat(), texH.toFloat(), bgPaint)

            // Architectural depth ribs parallel to the portal opening
            val ribPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = withAlpha(accentColor, 70)
            }
            for (i in 1..5) {
                val rx = texW * (i / 6f)
                c.drawLine(rx, 0f, rx, texH.toFloat(), ribPaint)
            }

            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(tfWord, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val rowCount = if (isSideWall) 7 else 5
            val rowH = texH.toFloat() / rowCount
            val b = Rect()
            val bandBg = Paint(Paint.ANTI_ALIAS_FLAG)

            for (r in 0 until rowCount) {
                val yTop = r * rowH
                val isAccent = (r % 2 == 0)
                if (isAccent && isSideWall) {
                    bandBg.color = withAlpha(accentColor, 225)
                    c.drawRect(0f, yTop + rowH * 0.06f, texW.toFloat(), yTop + rowH * 0.92f, bandBg)
                }
                val text = if (r % 2 == 0) rawWord else rawHeadline
                tp.style = if (!isSideWall && r % 2 == 1) Paint.Style.STROKE else Paint.Style.FILL
                tp.strokeWidth = 5f
                tp.color = when {
                    isAccent && isSideWall -> darkColor
                    isAccent -> accentColor
                    else -> lightColor
                }
                tp.textSize = 140f
                tp.getTextBounds(text, 0, text.length, b)
                val rw = max(1f, b.width().toFloat())
                val rh = max(1f, b.height().toFloat())
                val sx = (texW * 0.90f) / rw
                val sy = (rowH * 0.74f) / rh

                c.save()
                c.translate(texW * 0.5f, yTop + rowH * 0.5f)
                c.scale(sx, sy)
                c.drawText(text, 0f, -b.exactCenterY(), tp)
                c.restore()
            }

            // Depth fog darkening toward the right edge (x = texW, which maps to the inner portal rim)
            val depthShade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, texW.toFloat(), 0f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        withAlpha(Color.BLACK, 65),
                        withAlpha(Color.BLACK, 185)
                    ),
                    floatArrayOf(0f, 0.62f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            c.drawRect(0f, 0f, texW.toFloat(), texH.toFloat(), depthShade)
            return bmp
        }

        val sideWallTex = buildCorridorWallTexture(720, 900, isSideWall = true)
        val capWallTex = buildCorridorWallTexture(720, 620, isSideWall = false)

        val polyMatrix = Matrix()
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        fun projectWall(tex: Bitmap, dstQuad: FloatArray) {
            val srcQuad = floatArrayOf(
                0f, 0f,
                tex.width.toFloat(), 0f,
                tex.width.toFloat(), tex.height.toFloat(),
                0f, tex.height.toFloat()
            )
            val clip = Path().apply {
                moveTo(dstQuad[0], dstQuad[1])
                lineTo(dstQuad[2], dstQuad[3])
                lineTo(dstQuad[4], dstQuad[5])
                lineTo(dstQuad[6], dstQuad[7])
                close()
            }
            if (polyMatrix.setPolyToPoly(srcQuad, 0, dstQuad, 0, 4)) {
                canvas.save()
                canvas.clipPath(clip)
                canvas.concat(polyMatrix)
                canvas.drawBitmap(tex, 0f, 0f, bmpPaint)
                canvas.restore()
            }
        }

        // 1. Project LEFT WALL (outer left edge -> inner portal left edge)
        projectWall(
            sideWallTex,
            floatArrayOf(
                outerL, outerT,
                innerRect.left, innerRect.top,
                innerRect.left, innerRect.bottom,
                outerL, outerB
            )
        )

        // 2. Project RIGHT WALL (outer right edge -> inner portal right edge)
        projectWall(
            sideWallTex,
            floatArrayOf(
                outerR, outerT,
                innerRect.right, innerRect.top,
                innerRect.right, innerRect.bottom,
                outerR, outerB
            )
        )

        // 3. Project CEILING (outer top edge -> inner portal top edge)
        projectWall(
            capWallTex,
            floatArrayOf(
                outerL, outerT,
                outerR, outerT,
                innerRect.right, innerRect.top,
                innerRect.left, innerRect.top
            )
        )

        // 4. Project FLOOR (outer bottom edge -> inner portal bottom edge)
        projectWall(
            capWallTex,
            floatArrayOf(
                outerL, outerB,
                outerR, outerB,
                innerRect.right, innerRect.bottom,
                innerRect.left, innerRect.bottom
            )
        )

        sideWallTex.recycle()
        capWallTex.recycle()

        // 5. CENTRAL VANISHING PORTAL (User's Photo or Glowing Portal Core inside `innerRect`)
        canvas.save()
        canvas.clipRect(innerRect)
        val activePhoto = primaryPhoto?.takeIf { !it.isRecycled }
        if (activePhoto != null) {
            drawCrop(
                canvas = canvas,
                bmp = activePhoto,
                dest = innerRect,
                zoom = max(1.05f, doc.photoZoom),
                focusX = doc.photoFocusX,
                focusY = doc.photoFocusY
            )
        } else {
            drawRichEditorialVisual(canvas, innerRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
        }
        canvas.restore()

        // 6. Glowing 3D Corner Seams & Portal Rim
        val seamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.2f, min(w, h) * 0.0035f)
            color = withAlpha(accentColor, 210)
        }
        canvas.drawLine(outerL, outerT, innerRect.left, innerRect.top, seamPaint)
        canvas.drawLine(outerR, outerT, innerRect.right, innerRect.top, seamPaint)
        canvas.drawLine(outerR, outerB, innerRect.right, innerRect.bottom, seamPaint)
        canvas.drawLine(outerL, outerB, innerRect.left, innerRect.bottom, seamPaint)

        val portalGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(6f, min(w, h) * 0.012f)
            color = withAlpha(accentColor, 145)
            maskFilter = BlurMaskFilter(max(8f, min(w, h) * 0.015f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawRect(innerRect, portalGlow)

        val portalRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.6f, min(w, h) * 0.0042f)
            color = lightColor
        }
        canvas.drawRect(innerRect, portalRim)
        canvas.drawRect(rect, seamPaint)
    }

    // =========================================================================
    // 8. IDEA 8: SHATTERED FLOATING GLASS SHARDS ("Zero-Gravity Refracted Photo")
    //    Replaces 22/70 `photo-voiceframe`.
    //    - Fractures the user's photo into 7 sharp polygonal glass shards with
    //      3D glass thickness bevels, zoomed refraction shifts, and cast shadows.
    //    - Back shards (0, 1, 2) sit BEHIND the giant middle WORD, while front
    //      shards (3, 4, 5, 6) float IN FRONT OF the giant WORD!
    // =========================================================================

    private data class GlassShardSpec(
        val pointsNorm: FloatArray, // Normalized (0..1) polygon vertices inside rect
        val displaceX: Float,       // Outward zero-gravity drift X (fraction of rect.width)
        val displaceY: Float,       // Outward zero-gravity drift Y (fraction of rect.height)
        val refractZoom: Float,     // Optical magnification inside this glass shard
        val refractShiftX: Float,   // Optical UV shift X
        val refractShiftY: Float,   // Optical UV shift Y
        val isFrontLayer: Boolean   // True = floats in front of the giant WORD; False = behind the WORD
    )

    fun drawZeroGravityGlassShards(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        // Prepare a composite source photo bitmap so every shard refracts a crisp continuous image
        val srcW = 840
        val srcH = 840
        val photoBmp = Bitmap.createBitmap(srcW, srcH, Bitmap.Config.ARGB_8888)
        val pc = Canvas(photoBmp)
        val srcRect = RectF(0f, 0f, srcW.toFloat(), srcH.toFloat())
        val activePhoto = primaryPhoto?.takeIf { !it.isRecycled } ?: cutoutBitmap?.takeIf { !it.isRecycled }
        drawRichEditorialVisual(pc, srcRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
        if (activePhoto != null) {
            drawCrop(
                canvas = pc,
                bmp = activePhoto,
                dest = srcRect,
                zoom = max(1.04f, doc.photoZoom),
                focusX = doc.photoFocusX,
                focusY = doc.photoFocusY
            )
        }

        // Ambient backlight behind the fracture field
        val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                rect.centerX(),
                rect.centerY(),
                max(rect.width(), rect.height()) * 0.65f,
                intArrayOf(
                    withAlpha(accentColor, 105),
                    withAlpha(secondaryColor, 48),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, auraPaint)

        // 7 interlocking Voronoi-style polygonal shards covering the stage
        val shards = listOf(
            // Back Shards (drawn behind the giant middle WORD)
            GlassShardSpec(
                pointsNorm = floatArrayOf(0.04f, 0.06f, 0.46f, 0.04f, 0.38f, 0.42f, 0.06f, 0.36f),
                displaceX = -0.025f, displaceY = -0.022f,
                refractZoom = 1.12f, refractShiftX = -0.03f, refractShiftY = -0.02f,
                isFrontLayer = false
            ),
            GlassShardSpec(
                pointsNorm = floatArrayOf(0.50f, 0.05f, 0.95f, 0.08f, 0.88f, 0.44f, 0.56f, 0.36f),
                displaceX = 0.028f, displaceY = -0.020f,
                refractZoom = 1.15f, refractShiftX = 0.04f, refractShiftY = -0.02f,
                isFrontLayer = false
            ),
            GlassShardSpec(
                pointsNorm = floatArrayOf(0.06f, 0.62f, 0.42f, 0.58f, 0.48f, 0.94f, 0.08f, 0.92f),
                displaceX = -0.024f, displaceY = 0.024f,
                refractZoom = 1.10f, refractShiftX = -0.02f, refractShiftY = 0.03f,
                isFrontLayer = false
            ),
            // Front Shards (drawn IN FRONT OF the giant middle WORD!)
            GlassShardSpec(
                pointsNorm = floatArrayOf(0.32f, 0.20f, 0.68f, 0.16f, 0.62f, 0.56f, 0.26f, 0.50f),
                displaceX = -0.010f, displaceY = -0.012f,
                refractZoom = 1.22f, refractShiftX = 0.015f, refractShiftY = -0.015f,
                isFrontLayer = true
            ),
            GlassShardSpec(
                pointsNorm = floatArrayOf(0.04f, 0.38f, 0.34f, 0.42f, 0.28f, 0.66f, 0.03f, 0.58f),
                displaceX = -0.032f, displaceY = 0.008f,
                refractZoom = 1.18f, refractShiftX = -0.04f, refractShiftY = 0.01f,
                isFrontLayer = true
            ),
            GlassShardSpec(
                pointsNorm = floatArrayOf(0.64f, 0.36f, 0.96f, 0.42f, 0.92f, 0.72f, 0.58f, 0.64f),
                displaceX = 0.032f, displaceY = 0.010f,
                refractZoom = 1.20f, refractShiftX = 0.035f, refractShiftY = 0.015f,
                isFrontLayer = true
            ),
            GlassShardSpec(
                pointsNorm = floatArrayOf(0.46f, 0.54f, 0.86f, 0.66f, 0.90f, 0.95f, 0.50f, 0.92f),
                displaceX = 0.020f, displaceY = 0.026f,
                refractZoom = 1.16f, refractShiftX = 0.025f, refractShiftY = 0.035f,
                isFrontLayer = true
            )
        )

        val bevelDx = -min(w, h) * 0.007f
        val bevelDy = min(w, h) * 0.009f
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(Color.BLACK, 175)
            maskFilter = BlurMaskFilter(max(10f, min(w, h) * 0.022f), BlurMaskFilter.Blur.NORMAL)
        }
        val sideWallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = withAlpha(blend(accentColor, lightColor, 0.45f), 165)
        }
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
        }

        fun drawShard(spec: GlassShardSpec) {
            val dx = spec.displaceX * rect.width()
            val dy = spec.displaceY * rect.height()
            val pts = spec.pointsNorm
            val shardPath = Path()
            val bevelPath = Path()
            var minX = Float.POSITIVE_INFINITY
            var minY = Float.POSITIVE_INFINITY
            var maxX = Float.NEGATIVE_INFINITY
            var maxY = Float.NEGATIVE_INFINITY

            for (i in pts.indices step 2) {
                val px = rect.left + pts[i] * rect.width() + dx
                val py = rect.top + pts[i + 1] * rect.height() + dy
                if (i == 0) {
                    shardPath.moveTo(px, py)
                    bevelPath.moveTo(px + bevelDx, py + bevelDy)
                } else {
                    shardPath.lineTo(px, py)
                    bevelPath.lineTo(px + bevelDx, py + bevelDy)
                }
                if (px < minX) minX = px
                if (px > maxX) maxX = px
                if (py < minY) minY = py
                if (py > maxY) maxY = py
            }
            shardPath.close()
            bevelPath.close()

            // 1. Cast drop shadow behind the floating glass shard
            canvas.save()
            canvas.translate(bevelDx * 1.9f, bevelDy * 2.2f)
            canvas.drawPath(shardPath, shadowPaint)
            canvas.restore()

            // 2. 3D Glass Thickness Bevel Extrusion
            canvas.drawPath(bevelPath, sideWallPaint)

            // 3. Refracted Photo Inside the Glass Shard
            canvas.save()
            canvas.clipPath(shardPath)
            val refractRect = RectF(rect).apply {
                val zw = width() * spec.refractZoom
                val zh = height() * spec.refractZoom
                val cx = centerX() + spec.refractShiftX * width()
                val cy = centerY() + spec.refractShiftY * height()
                set(cx - zw * 0.5f, cy - zh * 0.5f, cx + zw * 0.5f, cy + zh * 0.5f)
            }
            canvas.drawBitmap(photoBmp, null, refractRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))

            // Prismatic diagonal glass specular sheen across the shard face
            val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    minX, minY, maxX, maxY,
                    intArrayOf(
                        withAlpha(lightColor, if (spec.isFrontLayer) 85 else 45),
                        Color.TRANSPARENT,
                        withAlpha(accentColor, 48)
                    ),
                    floatArrayOf(0f, 0.52f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(minX, minY, maxX, maxY, sheenPaint)
            canvas.restore()

            // 4. Diamond-cut glass rim highlight
            rimPaint.strokeWidth = max(2f, min(w, h) * (if (spec.isFrontLayer) 0.0042f else 0.0028f))
            rimPaint.shader = LinearGradient(
                minX, minY, maxX, maxY,
                intArrayOf(
                    withAlpha(lightColor, 245),
                    withAlpha(accentColor, 210),
                    withAlpha(secondaryColor, 175)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(shardPath, rimPaint)
        }

        // PASS 1: Draw Back Shards (behind the giant middle typography)
        for (s in shards) {
            if (!s.isFrontLayer) drawShard(s)
        }

        // PASS 2: Draw Giant Middle Typography Weaving Through the Shattered Shards!
        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: doc.texts[PostSlots.HEADLINE]?.takeIf { it.isNotBlank() }
            ?: "SHATTER").trim().uppercase(Locale.getDefault())
        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            textSize = 200f
        }
        val wb = Rect()
        tp.getTextBounds(rawWord, 0, rawWord.length, wb)
        val rw = max(1f, wb.width().toFloat())
        val rh = max(1f, wb.height().toFloat())
        val wordBandH = rect.height() * 0.36f
        val sx = (rect.width() * 0.94f) / rw
        val sy = wordBandH / rh

        canvas.save()
        canvas.translate(rect.centerX(), rect.centerY())
        canvas.rotate(-4f)
        canvas.scale(sx, sy)

        // Deep shadow behind the middle word
        tp.style = Paint.Style.FILL
        tp.color = withAlpha(Color.BLACK, 200)
        canvas.drawText(rawWord, 5f / max(0.1f, sx), -wb.exactCenterY() + 7f / max(0.1f, sy), tp)

        // High-voltage fill on the middle word
        tp.shader = LinearGradient(
            0f, -rh * 0.5f, 0f, rh * 0.5f,
            intArrayOf(lightColor, accentColor),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawText(rawWord, 0f, -wb.exactCenterY(), tp)
        tp.shader = null
        canvas.restore()

        // PASS 3: Draw Front Shards (floating IN FRONT OF the giant middle typography!)
        for (s in shards) {
            if (s.isFrontLayer) drawShard(s)
        }

        // PASS 4: Subtle hairline ghost outline of the giant WORD over the front shards so every letter remains 100% legible while submerged behind the glass!
        canvas.save()
        canvas.translate(rect.centerX(), rect.centerY())
        canvas.rotate(-4f)
        canvas.scale(sx, sy)
        tp.style = Paint.Style.STROKE
        tp.strokeWidth = max(2f, min(w, h) * 0.0028f) / max(0.25f, min(sx, sy))
        tp.color = withAlpha(lightColor, 175)
        canvas.drawText(rawWord, 0f, -wb.exactCenterY(), tp)
        canvas.restore()

        photoBmp.recycle()
    }

    // =========================================================================
    // 9. IDEA 9: X-RAY NEGATIVE INVERSION BAND ("Thermal Reality Strip")
    //    Replaces 24/70 `photo-duo`.
    //    - Renders the full portrait/cutout in crisp natural color outside the
    //      band, then slices a bold X-Ray Negative Inversion Band across the
    //      subject where the exact same photo/cutout is inverted in real time
    //      via a true negative/thermal `ColorMatrixColorFilter` + knockout WORD!
    // =========================================================================

    fun drawThermalRealityStrip(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        layout: TemplateLayout,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val subjectBmp = obtainSubjectCutoutBitmap(
            cutoutBitmap = cutoutBitmap,
            accentColor = accentColor,
            secondaryColor = secondaryColor,
            darkColor = darkColor,
            lightColor = lightColor,
            targetW = (w * 0.58f).roundToInt(),
            targetH = (h * 0.70f).roundToInt()
        )

        val placement = resolveCutoutPlacement(
            doc = doc,
            layout = layout,
            w = w,
            h = h,
            fallbackCx = rect.centerX() / w,
            fallbackBottomY = (rect.bottom - rect.height() * 0.02f) / h,
            fallbackHeightFrac = (rect.height() * 0.88f) / h
        )
        val cx = placement.cx
        val bottomY = placement.bottomY
        val targetH = placement.heightPx
        val aspect = subjectBmp.width.toFloat() / max(1f, subjectBmp.height.toFloat())
        val targetW = targetH * aspect
        val subjectDst = RectF(cx - targetW * 0.5f, bottomY - targetH, cx + targetW * 0.5f, bottomY)

        // Helper that draws the complete scene (backdrop photo + cutout subject) with an optional ColorMatrix filter
        fun drawFullPortraitStage(cmFilter: ColorMatrixColorFilter?, isXrayPass: Boolean) {
            val stagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = cmFilter
            }
            if (primaryPhoto != null && !primaryPhoto.isRecycled) {
                drawCrop(
                    canvas = canvas,
                    bmp = primaryPhoto,
                    dest = rect,
                    zoom = max(1.02f, doc.photoZoom),
                    focusX = doc.photoFocusX,
                    focusY = doc.photoFocusY,
                    paint = stagePaint
                )
            } else {
                if (isXrayPass) {
                    val invBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            rect.left, rect.top, rect.right, rect.bottom,
                            intArrayOf(
                                blend(lightColor, accentColor, 0.25f),
                                blend(accentColor, secondaryColor, 0.45f),
                                blend(lightColor, secondaryColor, 0.35f)
                            ),
                            floatArrayOf(0f, 0.5f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(rect, invBg)
                } else {
                    drawRichEditorialVisual(canvas, rect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
                }
            }

            // Rim glow behind cutout
            if (!isXrayPass) {
                val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = PorterDuffColorFilter(withAlpha(accentColor, 175), PorterDuff.Mode.SRC_IN)
                    maskFilter = BlurMaskFilter(max(8f, min(w, h) * 0.018f), BlurMaskFilter.Blur.NORMAL)
                }
                val exp = min(w, h) * 0.010f
                canvas.drawBitmap(
                    subjectBmp,
                    null,
                    RectF(subjectDst.left - exp, subjectDst.top - exp, subjectDst.right + exp, subjectDst.bottom),
                    glowPaint
                )
            }
            canvas.drawBitmap(subjectBmp, null, subjectDst, stagePaint)
        }

        // 1. Draw the natural full-color portrait stage clipped to `rect`
        val frameRadius = min(w, h) * 0.028f
        val framePath = Path().apply {
            addRoundRect(rect, frameRadius, frameRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(framePath)
        drawFullPortraitStage(cmFilter = null, isXrayPass = false)

        // 2. Define the X-Ray Thermal Negative Band slicing across the subject's eyes/upper torso
        val bandCenterY = subjectDst.top + subjectDst.height() * 0.34f
        val bandHalfH = rect.height() * 0.145f
        val tiltY = when (variant % 3) {
            1 -> -rect.height() * 0.045f
            2 -> rect.height() * 0.045f
            else -> -rect.height() * 0.025f
        }
        val xrayBandPath = Path().apply {
            moveTo(rect.left, bandCenterY - bandHalfH - tiltY)
            lineTo(rect.right, bandCenterY - bandHalfH + tiltY)
            lineTo(rect.right, bandCenterY + bandHalfH + tiltY)
            lineTo(rect.left, bandCenterY + bandHalfH - tiltY)
            close()
        }

        // True Negative / Thermal X-Ray ColorMatrix: inverts RGB (-1f) and tints into high-voltage thermal cyan/accent
        val ar = Color.red(accentColor) / 255f
        val ag = Color.green(accentColor) / 255f
        val ab = Color.blue(accentColor) / 255f
        val xrayMatrix = ColorMatrix(
            floatArrayOf(
                -0.85f * (0.45f + 0.55f * ar), -0.35f, -0.15f, 0f, 255f * (0.78f + 0.22f * ar),
                -0.20f, -0.90f * (0.45f + 0.55f * ag), -0.20f, 0f, 255f * (0.78f + 0.22f * ag),
                -0.15f, -0.30f, -0.95f * (0.50f + 0.50f * ab), 0f, 255f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val xrayFilter = ColorMatrixColorFilter(xrayMatrix)

        // 3. Render the X-Ray Negative Inverted Pass inside `xrayBandPath`
        canvas.save()
        canvas.clipPath(xrayBandPath)
        drawFullPortraitStage(cmFilter = xrayFilter, isXrayPass = true)

        // Subtle scanlines inside the X-Ray strip
        val scanPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1f, min(w, h) * 0.0016f)
            color = withAlpha(darkColor, 55)
        }
        val stepY = max(5f, min(w, h) * 0.007f)
        var sy = bandCenterY - bandHalfH - abs(tiltY)
        while (sy <= bandCenterY + bandHalfH + abs(tiltY)) {
            canvas.drawLine(rect.left, sy, rect.right, sy, scanPaint)
            sy += stepY
        }

        // 4. Knockout Giant WORD inside the X-Ray Negative Band
        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: doc.texts[PostSlots.HEADLINE]?.takeIf { it.isNotBlank() }
            ?: "X-RAY VISION").trim().uppercase(Locale.getDefault())
        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            textSize = 180f
        }
        val wb = Rect()
        tp.getTextBounds(rawWord, 0, rawWord.length, wb)
        val rw = max(1f, wb.width().toFloat())
        val rh = max(1f, wb.height().toFloat())
        val sx = (rect.width() * 0.90f) / rw
        val syWord = (bandHalfH * 1.18f) / rh
        val angleDeg = Math.toDegrees( kotlin.math.atan2((2f * tiltY).toDouble(), rect.width().toDouble()) ).toFloat()

        canvas.save()
        canvas.translate(rect.centerX(), bandCenterY)
        canvas.rotate(angleDeg)
        canvas.scale(sx, syWord)

        // Crisp high-contrast outline + fill inside the thermal strip
        tp.style = Paint.Style.STROKE
        tp.strokeWidth = max(4f, min(w, h) * 0.006f) / max(0.25f, min(sx, syWord))
        tp.color = withAlpha(darkColor, 235)
        canvas.drawText(rawWord, 0f, -wb.exactCenterY(), tp)

        tp.style = Paint.Style.FILL
        tp.color = withAlpha(lightColor, 240)
        canvas.drawText(rawWord, 0f, -wb.exactCenterY(), tp)
        canvas.restore()

        canvas.restore() // end xrayBandPath clip

        // 5. Glowing Laser Borders & Telemetry Ticks along the top and bottom edges of the X-Ray Band
        val borderGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(6f, min(w, h) * 0.011f)
            color = withAlpha(accentColor, 155)
            maskFilter = BlurMaskFilter(max(6f, min(w, h) * 0.012f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawPath(xrayBandPath, borderGlow)

        val borderCore = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.2f, min(w, h) * 0.0038f)
            color = lightColor
        }
        canvas.drawPath(xrayBandPath, borderCore)

        canvas.restore() // end framePath clip

        // Outer frame border
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, min(w, h) * 0.0032f)
            color = withAlpha(accentColor, 185)
        }
        canvas.drawPath(framePath, outerBorder)

        if (subjectBmp !== cutoutBitmap && subjectBmp !== primaryPhoto) {
            subjectBmp.recycle()
        }
    }

    // =========================================================================
    // 10. IDEA 10: INTERLACED PHOTO & WORD VENETIAN SLICES ("Alternating Strip Weave")
    //     Replaces 26/70 `photo-magazine`.
    //     - Slices the hero stage into 9 vertical/angled Venetian louvers where
    //       even strips (0, 2, 4, 6, 8) reveal the user's PHOTO with staggered
    //       vertical rhythm and 3D cast shadows, and odd strips (1, 3, 5, 7)
    //       reveal a giant stacked WORD + HEADLINE poster wall weaving through!
    // =========================================================================

    fun drawAlternatingStripWeave(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val texW = 900
        val texH = 900
        val fullTexRect = RectF(0f, 0f, texW.toFloat(), texH.toFloat())

        // 1. Build Full-Stage PHOTO Surface
        val photoSurface = Bitmap.createBitmap(texW, texH, Bitmap.Config.ARGB_8888)
        val pc = Canvas(photoSurface)
        val activePhoto = primaryPhoto?.takeIf { !it.isRecycled } ?: cutoutBitmap?.takeIf { !it.isRecycled }
        drawRichEditorialVisual(pc, fullTexRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
        if (activePhoto != null) {
            drawCrop(
                canvas = pc,
                bmp = activePhoto,
                dest = fullTexRect,
                zoom = max(1.04f, doc.photoZoom),
                focusX = doc.photoFocusX,
                focusY = doc.photoFocusY
            )
        }

        // 2. Build Full-Stage TYPOGRAPHY WEAVE Surface
        val wordSurface = Bitmap.createBitmap(texW, texH, Bitmap.Config.ARGB_8888)
        val wc = Canvas(wordSurface)

        val wordBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, texH.toFloat(),
                intArrayOf(
                    blend(darkColor, accentColor, 0.32f),
                    accentColor,
                    blend(darkColor, secondaryColor, 0.42f)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        wc.drawRect(fullTexRect, wordBg)

        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: "INTERLACE").trim().uppercase(Locale.getDefault())
        val rawHeadline = (doc.texts[PostSlots.HEADLINE]
            ?.takeIf { it.isNotBlank() }
            ?: "REFRACTED LIGHT. CRYSTAL FOCUS.").trim().uppercase(Locale.getDefault())

        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val b = Rect()
        val rowCount = 6
        val rowH = texH.toFloat() / rowCount

        for (r in 0 until rowCount) {
            val yTop = r * rowH
            val isStripe = (r % 2 == 0)
            if (isStripe) {
                wc.drawRect(
                    0f, yTop, texW.toFloat(), yTop + rowH,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(darkColor, 215) }
                )
            }
            val phrase = if (r % 3 == 2) rawHeadline else "$rawWord • $rawWord"
            tp.textSize = 150f
            tp.style = Paint.Style.FILL
            tp.color = if (isStripe) lightColor else darkColor
            tp.getTextBounds(phrase, 0, phrase.length, b)
            val rw = max(1f, b.width().toFloat())
            val rh = max(1f, b.height().toFloat())
            val sx = (texW * 0.94f) / rw
            val sy = (rowH * 0.76f) / rh

            wc.save()
            wc.translate(texW * 0.5f, yTop + rowH * 0.5f)
            wc.scale(sx, sy)
            wc.drawText(phrase, 0f, -b.exactCenterY(), tp)
            wc.restore()
        }

        // 3. Render the 9 Interlocking Vertical / Diagonal Venetian Strips
        val stripCount = 9
        val padX = rect.width() * 0.02f
        val stageL = rect.left + padX
        val stageR = rect.right - padX
        val stageW = stageR - stageL
        val stripW = stageW / stripCount
        val gap = stripW * 0.06f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(Color.BLACK, 175)
            maskFilter = BlurMaskFilter(max(8f, min(w, h) * 0.018f), BlurMaskFilter.Blur.NORMAL)
        }
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.8f, min(w, h) * 0.0028f)
        }
        val cornerR = min(w, h) * 0.014f

        // PASS A: Recessed Odd Strips (1, 3, 5, 7) — Typography Wall Slices
        for (i in 0 until stripCount) {
            if (i % 2 == 1) {
                val x0 = stageL + i * stripW + gap * 0.5f
                val x1 = stageL + (i + 1) * stripW - gap * 0.5f
                val staggerY = ((i % 4) - 1.5f) * (rect.height() * 0.018f)
                val stripRect = RectF(
                    x0,
                    rect.top + rect.height() * 0.05f + staggerY,
                    x1,
                    rect.bottom - rect.height() * 0.05f + staggerY
                )
                val clipPath = Path().apply {
                    addRoundRect(stripRect, cornerR, cornerR, Path.Direction.CW)
                }
                canvas.save()
                canvas.clipPath(clipPath)
                canvas.drawBitmap(wordSurface, null, rect, bmpPaint)
                // Inner valley shadow from adjacent elevated photo strips
                val valleyShade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        x0, 0f, x1, 0f,
                        intArrayOf(
                            withAlpha(Color.BLACK, 120),
                            Color.TRANSPARENT,
                            withAlpha(Color.BLACK, 120)
                        ),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(stripRect, valleyShade)
                canvas.restore()

                rimPaint.color = withAlpha(accentColor, 175)
                canvas.drawPath(clipPath, rimPaint)
            }
        }

        // PASS B: Horizontal Interlaced Word Band weaving OVER Strips 2 and 6 and UNDER Strips 0, 4, 8!
        val crossBandRect = RectF(
            stageL,
            rect.centerY() - rect.height() * 0.11f,
            stageR,
            rect.centerY() + rect.height() * 0.11f
        )
        val crossClip = Path().apply {
            addRoundRect(crossBandRect, cornerR, cornerR, Path.Direction.CW)
        }
        canvas.drawPath(crossClip, shadowPaint)
        canvas.save()
        canvas.clipPath(crossClip)
        canvas.drawBitmap(wordSurface, null, rect, bmpPaint)
        canvas.restore()
        rimPaint.color = withAlpha(lightColor, 190)
        canvas.drawPath(crossClip, rimPaint)

        // PASS C: Elevated Even Strips (0, 2, 4, 6, 8) — Continuous Photo Slices
        // Note: Strips 0, 4, 8 cross OVER the horizontal word band; Strips 2, 6 pass UNDER the horizontal word band!
        for (i in 0 until stripCount step 2) {
            val x0 = stageL + i * stripW + gap * 0.5f
            val x1 = stageL + (i + 1) * stripW - gap * 0.5f
            val archWave = sin((i.toFloat() / (stripCount - 1)) * Math.PI).toFloat()
            val insetY = (1f - archWave) * rect.height() * 0.045f
            val stripRect = RectF(
                x0,
                rect.top + insetY,
                x1,
                rect.bottom - insetY
            )
            val clipPath = Path().apply {
                addRoundRect(stripRect, cornerR, cornerR, Path.Direction.CW)
            }

            // Cast 3D shadow onto adjacent word strips
            canvas.save()
            canvas.translate(min(w, h) * 0.008f, min(w, h) * 0.010f)
            canvas.drawPath(clipPath, shadowPaint)
            canvas.restore()

            canvas.save()
            canvas.clipPath(clipPath)
            // If strip 2 or 6, exclude the horizontal cross-band so the cross-band weaves OVER strips 2 & 6!
            if (i == 2 || i == 6) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    canvas.clipOutPath(crossClip)
                }
            }
            canvas.drawBitmap(photoSurface, null, rect, bmpPaint)

            // Cylindrical glass louver highlight across the photo strip
            val louverHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    x0, 0f, x1, 0f,
                    intArrayOf(
                        withAlpha(lightColor, 65),
                        Color.TRANSPARENT,
                        withAlpha(Color.BLACK, 75)
                    ),
                    floatArrayOf(0f, 0.35f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(stripRect, louverHighlight)
            canvas.restore()

            rimPaint.color = withAlpha(lightColor, 215)
            if (i == 2 || i == 6) {
                canvas.save()
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    canvas.clipOutPath(crossClip)
                }
                canvas.drawPath(clipPath, rimPaint)
                canvas.restore()
            } else {
                canvas.drawPath(clipPath, rimPaint)
            }
        }

        photoSurface.recycle()
        wordSurface.recycle()
    }

    // =========================================================================
    // 11. IDEA 11: PROJECTOR LIGHT-BEAM MADE OF WORDS ("Flashlight Text Cone")
    //     Replaces 32/70 `info-pullquote`.
    //     - Renders the entire photo/cutout stage in moody dimmed nocturnal
    //       twilight outside the beam.
    //     - A diagonal conical projector beam flares from an optical lens in the
    //       upper-left across the subject to the lower-right.
    //     - Inside the conical beam clip path:
    //       1. The user's photo & cutout are revealed in full high-contrast color!
    //       2. A perspective-flaring typographic stream of the user's WORD &
    //          HEADLINE (`Matrix.setPolyToPoly`) projects along the beam cone!
    // =========================================================================

    fun drawFlashlightTextCone(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        layout: TemplateLayout,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val stageW = max(1, rect.width().roundToInt())
        val stageH = max(1, rect.height().roundToInt())

        // 1. Build Full-Color Lit Stage Bitmap (Photo + Cutout in full vibrant lighting)
        val litSurface = Bitmap.createBitmap(stageW, stageH, Bitmap.Config.ARGB_8888)
        val lc = Canvas(litSurface)
        val localRect = RectF(0f, 0f, stageW.toFloat(), stageH.toFloat())

        val activePhoto = primaryPhoto?.takeIf { !it.isRecycled }
        if (activePhoto != null) {
            drawRichEditorialVisual(lc, localRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
            drawCrop(
                canvas = lc,
                bmp = activePhoto,
                dest = localRect,
                zoom = max(1.03f, doc.photoZoom),
                focusX = doc.photoFocusX,
                focusY = doc.photoFocusY
            )
        } else {
            drawRichEditorialVisual(lc, localRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
        }

        val subjectBmp = obtainSubjectCutoutBitmap(
            cutoutBitmap = cutoutBitmap ?: primaryPhoto,
            accentColor = accentColor,
            secondaryColor = secondaryColor,
            darkColor = darkColor,
            lightColor = lightColor,
            targetW = (stageW * 0.62f).roundToInt(),
            targetH = (stageH * 0.84f).roundToInt()
        )
        val placement = resolveCutoutPlacement(doc, layout, w, h, fallbackCx = 0.54f, fallbackBottomY = 0.62f, fallbackHeightFrac = 0.48f)
        val cutH = placement.heightPx.coerceIn(stageH * 0.55f, stageH * 0.96f)
        val aspect = subjectBmp.width.toFloat() / max(1f, subjectBmp.height.toFloat())
        val cutW = cutH * aspect
        val cutCx = (placement.cx - rect.left).coerceIn(stageW * 0.25f, stageW * 0.78f)
        val cutBot = (placement.bottomY - rect.top).coerceIn(stageH * 0.68f, stageH * 1.02f)
        val cutRect = RectF(cutCx - cutW * 0.5f, cutBot - cutH, cutCx + cutW * 0.5f, cutBot)

        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        lc.drawBitmap(subjectBmp, null, cutRect, bmpPaint)

        // 2. Render Moody Dimmed Nocturnal Stage across the full rect (Outside the beam)
        val cornerR = min(w, h) * 0.028f
        val stageClip = Path().apply {
            addRoundRect(rect, cornerR, cornerR, Path.Direction.CW)
        }

        canvas.save()
        canvas.clipPath(stageClip)

        val nocturnalMatrix = ColorMatrix(
            floatArrayOf(
                0.14f, 0.18f, 0.08f, 0f, 4f,
                0.12f, 0.20f, 0.14f, 0f, 8f,
                0.18f, 0.26f, 0.24f, 0f, 18f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(nocturnalMatrix)
        }
        canvas.drawBitmap(litSurface, null, rect, dimPaint)

        // Deep vignette outside the cone
        val darkVeilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(deepColor, 130)
        }
        canvas.drawRect(rect, darkVeilPaint)

        // 3. Define the Conical Projector Beam Geometry
        val fromRight = (variant % 3 == 2)
        val apexX = if (fromRight) rect.right - rect.width() * 0.07f else rect.left + rect.width() * 0.07f
        val apexY = rect.top + rect.height() * 0.11f
        val nozzleHalf = rect.height() * 0.038f

        val farX = if (fromRight) rect.left - rect.width() * 0.06f else rect.right + rect.width() * 0.06f
        val farTopY = rect.top + rect.height() * 0.14f
        val farBotY = rect.bottom + rect.height() * 0.12f

        val pTLx = apexX
        val pTLy = apexY - nozzleHalf
        val pBLx = apexX
        val pBLy = apexY + nozzleHalf
        val pTRx = farX
        val pTRy = farTopY
        val pBRx = farX
        val pBRy = farBotY

        val conePath = Path().apply {
            moveTo(pTLx, pTLy)
            lineTo(pTRx, pTRy)
            lineTo(pBRx, pBRy)
            lineTo(pBLx, pBLy)
            close()
        }

        // 4. Inside the Conical Beam: Full-Color Photo/Cutout Reveal + Perspective-Flaring Word Rays!
        canvas.save()
        canvas.clipPath(conePath)

        // 4a. Full-color illuminated photo & cutout subject inside the flashlight beam
        canvas.drawBitmap(litSurface, null, rect, bmpPaint)

        // 4b. Volumetric light beam haze gradient from projector lens apex outward
        val beamGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                apexX, apexY, farX, (farTopY + farBotY) * 0.5f,
                intArrayOf(
                    withAlpha(lightColor, 145),
                    withAlpha(accentColor, 82),
                    withAlpha(secondaryColor, 28)
                ),
                floatArrayOf(0f, 0.42f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, beamGlowPaint)

        // 4c. Build Off-Screen Typographic Light-Ray Texture & Project via `Matrix.setPolyToPoly`
        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: "ILLUMINATE").trim().uppercase(Locale.getDefault())
        val rawHeadline = (doc.texts[PostSlots.HEADLINE]
            ?.takeIf { it.isNotBlank() }
            ?: "LIGHT A FIRE IN THE DARK.").trim().uppercase(Locale.getDefault())

        val rayTexW = 1000
        val rayTexH = 540
        val rayTex = Bitmap.createBitmap(rayTexW, rayTexH, Bitmap.Config.ARGB_8888)
        val rc = Canvas(rayTex)

        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val tpBeam = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        fun drawBeamRow(text: String, yTopFrac: Float, hFrac: Float, color: Int, strokeOnly: Boolean) {
            if (text.isEmpty()) return
            tpBeam.style = if (strokeOnly) Paint.Style.STROKE else Paint.Style.FILL
            tpBeam.strokeWidth = if (strokeOnly) 5.5f else 0f
            tpBeam.color = color
            tpBeam.textSize = 150f
            val b = Rect()
            tpBeam.getTextBounds(text, 0, text.length, b)
            val rw = max(1f, b.width().toFloat())
            val rh = max(1f, b.height().toFloat())
            val yTop = rayTexH * yTopFrac
            val bandH = rayTexH * hFrac
            val sx = (rayTexW * 0.90f) / rw
            val sy = (bandH * 0.80f) / rh
            rc.save()
            rc.translate(rayTexW * 0.5f, yTop + bandH * 0.5f)
            rc.scale(sx, sy)
            rc.drawText(text, 0f, -b.exactCenterY(), tpBeam)
            rc.restore()
        }

        // Top beam ray: Outlined high-voltage word
        drawBeamRow("$rawWord • $rawWord", 0.04f, 0.26f, withAlpha(lightColor, 215), strokeOnly = true)
        // Center core beam ray: Solid glowing hero WORD
        drawBeamRow(rawWord, 0.31f, 0.38f, withAlpha(accentColor, 235), strokeOnly = false)
        // Lower beam ray: Headline light-stream
        drawBeamRow(rawHeadline.take(28), 0.71f, 0.23f, withAlpha(lightColor, 225), strokeOnly = false)

        val srcPoly = floatArrayOf(
            0f, 0f,
            rayTexW.toFloat(), 0f,
            rayTexW.toFloat(), rayTexH.toFloat(),
            0f, rayTexH.toFloat()
        )
        val dstPoly = if (!fromRight) {
            floatArrayOf(
                pTLx, pTLy,
                pTRx, pTRy,
                pBRx, pBRy,
                pBLx, pBLy
            )
        } else {
            floatArrayOf(
                pTRx, pTRy,
                pTLx, pTLy,
                pBLx, pBLy,
                pBRx, pBRy
            )
        }
        val polyMatrix = Matrix()
        if (polyMatrix.setPolyToPoly(srcPoly, 0, dstPoly, 0, 4)) {
            canvas.save()
            canvas.concat(polyMatrix)
            canvas.drawBitmap(rayTex, 0f, 0f, bmpPaint)
            canvas.restore()
        }
        rayTex.recycle()
        canvas.restore() // end conePath clip

        // 5. Crisp Volumetric Cone Edge Rays & Optical Projector Lens Flare at Apex
        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.2f, min(w, h) * 0.0035f)
            shader = LinearGradient(
                apexX, apexY, farX, (farTopY + farBotY) * 0.5f,
                intArrayOf(
                    withAlpha(lightColor, 250),
                    withAlpha(accentColor, 200),
                    withAlpha(accentColor, 40)
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(pTLx, pTLy, pTRx, pTRy, edgePaint)
        canvas.drawLine(pBLx, pBLy, pBRx, pBRy, edgePaint)

        // Glowing optical projector emitter housing at (apexX, apexY)
        val flareRadius = min(w, h) * 0.085f
        val flarePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                apexX, apexY, flareRadius,
                intArrayOf(
                    Color.WHITE,
                    withAlpha(accentColor, 230),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.38f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(apexX, apexY, flareRadius, flarePaint)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, min(w, h) * 0.003f)
            color = withAlpha(lightColor, 235)
        }
        canvas.drawCircle(apexX, apexY, nozzleHalf * 1.05f, ringPaint)

        canvas.restore() // end stageClip

        // Outer frame border
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.8f, min(w, h) * 0.0026f)
            color = withAlpha(accentColor, 165)
        }
        canvas.drawPath(stageClip, framePaint)

        litSurface.recycle()
        if (subjectBmp !== cutoutBitmap && subjectBmp !== primaryPhoto) {
            subjectBmp.recycle()
        }
    }

    // =========================================================================
    // 12. IDEA 12: 3D CROSSWALK STRIPES WHERE EACH STRIPE IS A GIANT WORD ("Asphalt Perspective")
    //     Replaces 42/70 `mkt-docstack`.
    //     - High-angle perspective asphalt street/runway floor (`Matrix.setPolyToPoly`).
    //     - 5 bold 3D zebra crosswalk stripes where each stripe is a giant
    //       stretched typographic slab of the user's WORD & HEADLINE with 3D
    //       concrete thickness bevels and road-paint texture.
    //     - The user's photo/cutout subject stands/strides across the 3D word
    //       crosswalk with a cast ground shadow across the stripes!
    // =========================================================================

    fun drawAsphaltPerspectiveCrosswalk(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        layout: TemplateLayout,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val cornerR = min(w, h) * 0.028f
        val stageClip = Path().apply {
            addRoundRect(rect, cornerR, cornerR, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(stageClip)

        val horizonY = rect.top + rect.height() * 0.32f

        // 1. Upper Horizon Backdrop (User's Photo or Urban Night Skyline Glow)
        val skyRect = RectF(rect.left, rect.top, rect.right, horizonY + rect.height() * 0.04f)
        val activePhoto = primaryPhoto?.takeIf { !it.isRecycled }
        if (activePhoto != null) {
            drawCrop(
                canvas = canvas,
                bmp = activePhoto,
                dest = skyRect,
                zoom = max(1.04f, doc.photoZoom),
                focusX = doc.photoFocusX,
                focusY = doc.photoFocusY
            )
            val skyVeil = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, skyRect.top, 0f, skyRect.bottom,
                    intArrayOf(
                        withAlpha(deepColor, 110),
                        withAlpha(darkColor, 225)
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(skyRect, skyVeil)
        } else {
            drawRichEditorialVisual(canvas, skyRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
        }

        // 2. 3D Asphalt Street Ground Plane (Horizon to Bottom)
        val roadRect = RectF(rect.left, horizonY, rect.right, rect.bottom)
        val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, horizonY, 0f, rect.bottom,
                intArrayOf(
                    blend(darkColor, Color.BLACK, 0.35f),
                    blend(deepColor, Color.BLACK, 0.55f),
                    Color.BLACK
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(roadRect, roadPaint)

        // Glowing horizon curb line
        val curbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, min(w, h) * 0.003f)
            color = withAlpha(accentColor, 195)
        }
        canvas.drawLine(rect.left, horizonY, rect.right, horizonY, curbPaint)

        // 3. Build Off-Screen 5-Stripe Typographic Crosswalk Texture (1000 x 1050)
        val texW = 1000
        val texH = 1050
        val crosswalkTex = Bitmap.createBitmap(texW, texH, Bitmap.Config.ARGB_8888)
        val cc = Canvas(crosswalkTex)

        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: "MOMENTUM").trim().uppercase(Locale.getDefault())
        val rawHeadline = (doc.texts[PostSlots.HEADLINE]
            ?.takeIf { it.isNotBlank() }
            ?: "OWN EVERY STEP FORWARD").trim().uppercase(Locale.getDefault())

        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val tpStripe = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        // Dashed highway lane guide lines on left & right shoulders of the texture
        val lanePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            pathEffect = DashPathEffect(floatArrayOf(46f, 28f), 0f)
            color = withAlpha(accentColor, 200)
        }
        cc.drawLine(36f, 0f, 36f, texH.toFloat(), lanePaint)
        cc.drawLine(texW - 36f, 0f, texW - 36f, texH.toFloat(), lanePaint)

        val stripeCount = 5
        val slotH = texH.toFloat() / stripeCount
        val slabPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val bevelPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val tBounds = Rect()

        for (i in 0 until stripeCount) {
            val sTop = i * slotH + slotH * 0.10f
            val sH = slotH * 0.72f
            val sBot = sTop + sH
            val isAccentStripe = (i % 2 == 1)

            val padX = 76f
            val slabRect = RectF(padX, sTop, texW - padX, sBot)

            // 3D front thickness bevel under each crosswalk stripe slab
            val bevelH = slotH * 0.085f
            val bevelRect = RectF(padX, sBot - 4f, texW - padX, sBot + bevelH)
            bevelPaint.color = if (isAccentStripe) {
                blend(accentColor, Color.BLACK, 0.52f)
            } else {
                blend(lightColor, Color.BLACK, 0.45f)
            }
            cc.drawRoundRect(bevelRect, 12f, 12f, bevelPaint)

            if (!isAccentStripe) {
                // Stripes 0, 2, 4: Giant Solid Typographic Crosswalk Bars where the letters themselves form the stripe!
                // Subtle road-paint backing plate so the word bar reads as a physical crosswalk stripe
                slabPaint.color = withAlpha(lightColor, 34)
                cc.drawRoundRect(slabRect, 12f, 12f, slabPaint)

                // Giant stretched WORD filling the entire crosswalk stripe width & height
                tpStripe.style = Paint.Style.FILL
                tpStripe.textSize = 180f
                tpStripe.getTextBounds(rawWord, 0, rawWord.length, tBounds)
                val rw = max(1f, tBounds.width().toFloat())
                val rh = max(1f, tBounds.height().toFloat())
                val sx = (slabRect.width() * 0.96f) / rw
                val sy = (slabRect.height() * 0.88f) / rh

                // 3D extruded letter shadow on the asphalt
                cc.save()
                cc.translate(slabRect.centerX(), slabRect.centerY() + 10f)
                cc.scale(sx, sy)
                tpStripe.color = blend(lightColor, Color.BLACK, 0.55f)
                cc.drawText(rawWord, 0f, -tBounds.exactCenterY(), tpStripe)
                cc.restore()

                // Crisp road-white letter face
                cc.save()
                cc.translate(slabRect.centerX(), slabRect.centerY())
                cc.scale(sx, sy)
                tpStripe.color = lightColor
                cc.drawText(rawWord, 0f, -tBounds.exactCenterY(), tpStripe)
                cc.restore()
            } else {
                // Stripes 1, 3: Solid Accent Road-Paint Slabs with Knockout Inverse Typography!
                slabPaint.color = accentColor
                cc.drawRoundRect(slabRect, 14f, 14f, slabPaint)

                val label = if (i == 1) rawWord else rawHeadline.take(26)
                tpStripe.style = Paint.Style.FILL
                tpStripe.textSize = 160f
                tpStripe.getTextBounds(label, 0, label.length, tBounds)
                val rw = max(1f, tBounds.width().toFloat())
                val rh = max(1f, tBounds.height().toFloat())
                val sx = (slabRect.width() * 0.90f) / rw
                val sy = (slabRect.height() * 0.72f) / rh

                val accentLum = (0.299f * Color.red(accentColor) + 0.587f * Color.green(accentColor) + 0.114f * Color.blue(accentColor)) / 255f
                tpStripe.color = if (accentLum > 0.45f) darkColor else lightColor

                cc.save()
                cc.translate(slabRect.centerX(), slabRect.centerY())
                cc.scale(sx, sy)
                cc.drawText(label, 0f, -tBounds.exactCenterY(), tpStripe)
                cc.restore()
            }
        }

        // 4. Project the 5-Stripe Typographic Crosswalk onto the 3D Asphalt Plane via `Matrix.setPolyToPoly`
        val srcPoly = floatArrayOf(
            0f, 0f,
            texW.toFloat(), 0f,
            texW.toFloat(), texH.toFloat(),
            0f, texH.toFloat()
        )
        val topHalfW = rect.width() * 0.24f
        val botHalfW = rect.width() * 0.56f
        val cx = rect.centerX()
        val dstPoly = floatArrayOf(
            cx - topHalfW, horizonY + rect.height() * 0.02f,
            cx + topHalfW, horizonY + rect.height() * 0.02f,
            cx + botHalfW, rect.bottom - rect.height() * 0.01f,
            cx - botHalfW, rect.bottom - rect.height() * 0.01f
        )

        val polyMatrix = Matrix()
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        if (polyMatrix.setPolyToPoly(srcPoly, 0, dstPoly, 0, 4)) {
            canvas.save()
            canvas.concat(polyMatrix)
            canvas.drawBitmap(crosswalkTex, 0f, 0f, bmpPaint)
            canvas.restore()
        }
        crosswalkTex.recycle()

        // 5. Ground Contact Shadow under the Standing Cutout Subject on top of the Crosswalk Stripes
        val placement = resolveCutoutPlacement(doc, layout, w, h, fallbackCx = 0.5f, fallbackBottomY = 0.56f, fallbackHeightFrac = 0.44f)
        val footX = placement.cx.coerceIn(rect.left + rect.width() * 0.2f, rect.right - rect.width() * 0.2f)
        val footY = placement.bottomY.coerceIn(horizonY + rect.height() * 0.15f, rect.bottom - rect.height() * 0.06f)
        val shadowRx = rect.width() * 0.22f
        val shadowRy = rect.height() * 0.045f
        val contactPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                footX, footY, max(10f, shadowRx),
                intArrayOf(
                    withAlpha(Color.BLACK, 230),
                    withAlpha(Color.BLACK, 120),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.save()
        canvas.scale(1f, shadowRy / max(1f, shadowRx), footX, footY)
        canvas.drawCircle(footX, footY, shadowRx, contactPaint)
        canvas.restore()

        canvas.restore() // end stageClip

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.8f, min(w, h) * 0.0026f)
            color = withAlpha(accentColor, 165)
        }
        canvas.drawPath(stageClip, borderPaint)
    }

    // =========================================================================
    // 13. IDEA 13: ACOUSTIC SHOCKWAVE RINGS MADE OF CURVED WORDS ("Sonic Boom Cutout")
    //     Replaces 47/70 `mkt-seal`.
    //     - Concentric expanding acoustic pressure-wave rings radiating outward
    //       from behind the user's cutout/photo focal point.
    //     - Inside each annular shockwave ring, the user's photo is radially
    //       refracted/magnified (1.16x / 1.09x zoom) like an optical pressure wave.
    //     - Continuous 360° curved typography (`canvas.drawTextOnPath`) of the
    //       user's WORD & HEADLINE orbits along the 3 concentric shockwave rings!
    // =========================================================================

    fun drawSonicBoomShockwave(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        layout: TemplateLayout,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val cornerR = min(w, h) * 0.028f
        val stageClip = Path().apply {
            addRoundRect(rect, cornerR, cornerR, Path.Direction.CW)
        }

        val stageW = max(1, rect.width().roundToInt())
        val stageH = max(1, rect.height().roundToInt())
        val basePhotoSurface = Bitmap.createBitmap(stageW, stageH, Bitmap.Config.ARGB_8888)
        val bc = Canvas(basePhotoSurface)
        val localRect = RectF(0f, 0f, stageW.toFloat(), stageH.toFloat())

        val activePhoto = primaryPhoto?.takeIf { !it.isRecycled } ?: cutoutBitmap?.takeIf { !it.isRecycled }
        if (activePhoto != null) {
            drawRichEditorialVisual(bc, localRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
            drawCrop(
                canvas = bc,
                bmp = activePhoto,
                dest = localRect,
                zoom = max(1.02f, doc.photoZoom),
                focusX = doc.photoFocusX,
                focusY = doc.photoFocusY
            )
        } else {
            drawRichEditorialVisual(bc, localRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
        }

        canvas.save()
        canvas.clipPath(stageClip)

        // 1. Base Stage Photo with Moody Studio Contrast
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(basePhotoSurface, null, rect, bmpPaint)
        val dimOverlay = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(deepColor, 135)
        }
        canvas.drawRect(rect, dimOverlay)

        val cx = rect.centerX()
        val cy = rect.centerY()
        val maxR = min(rect.width(), rect.height()) * 0.46f

        // 2. Three Concentric Acoustic Shockwave Refracted Annular Rings
        val radii = floatArrayOf(maxR * 0.96f, maxR * 0.70f, maxR * 0.44f)
        val ringThickness = maxR * 0.145f
        val zooms = floatArrayOf(1.10f, 1.18f, 1.26f)

        val ringBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }

        for (i in radii.indices) {
            val rOuter = radii[i]
            val rInner = max(8f, rOuter - ringThickness)
            val ringPath = Path().apply {
                val outerP = Path().apply { addCircle(cx, cy, rOuter, Path.Direction.CW) }
                val innerP = Path().apply { addCircle(cx, cy, rInner, Path.Direction.CW) }
                op(outerP, innerP, Path.Op.DIFFERENCE)
            }

            // Refracted magnified photo inside the pressure-wave ring
            canvas.save()
            canvas.clipPath(ringPath)
            val z = zooms[i]
            val zoomedRect = RectF(
                cx - (cx - rect.left) * z,
                cy - (cy - rect.top) * z,
                cx + (rect.right - cx) * z,
                cy + (rect.bottom - cy) * z
            )
            canvas.drawBitmap(basePhotoSurface, null, zoomedRect, bmpPaint)

            // Subtle chromatic pressure tint inside the ring
            val tintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (i % 2 == 0) withAlpha(accentColor, 42) else withAlpha(secondaryColor, 38)
            }
            canvas.drawRect(rect, tintPaint)
            canvas.restore()

            // Glowing shockwave front & rear edges
            ringBorderPaint.strokeWidth = max(2.2f, min(w, h) * 0.0036f)
            ringBorderPaint.color = if (i == 1) withAlpha(accentColor, 235) else withAlpha(lightColor, 200)
            canvas.drawCircle(cx, cy, rOuter, ringBorderPaint)

            ringBorderPaint.strokeWidth = max(1.2f, min(w, h) * 0.0018f)
            ringBorderPaint.color = withAlpha(accentColor, 130)
            canvas.drawCircle(cx, cy, rInner, ringBorderPaint)
        }

        // 3. Curved 360° Shockwave Typography (`canvas.drawTextOnPath`) along Each Ring!
        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: "RESONANCE").trim().uppercase(Locale.getDefault())
        val rawHeadline = (doc.texts[PostSlots.HEADLINE]
            ?.takeIf { it.isNotBlank() }
            ?: "MAKE YOUR IMPACT FELT").trim().uppercase(Locale.getDefault())

        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val tpRing = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
            letterSpacing = 0.08f
        }

        for (i in radii.indices) {
            val rMid = radii[i] - ringThickness * 0.50f
            val textSize = (ringThickness * 0.56f).coerceIn(18f, 64f)
            tpRing.textSize = textSize
            tpRing.style = if (i == 0) Paint.Style.STROKE else Paint.Style.FILL
            tpRing.strokeWidth = if (i == 0) max(1.8f, textSize * 0.06f) else 0f
            tpRing.color = when (i) {
                0 -> withAlpha(lightColor, 225)
                1 -> withAlpha(accentColor, 250)
                else -> withAlpha(lightColor, 245)
            }

            val unitPhrase = if (i == 1) "$rawWord • $rawHeadline • " else "$rawWord • "
            val circumference = (2.0 * Math.PI * rMid).toFloat()
            val singleW = max(10f, tpRing.measureText(unitPhrase))
            val repeatCount = max(2, (circumference / singleW).toInt() + 1)
            val fullRingText = buildString {
                repeat(repeatCount) { append(unitPhrase) }
            }

            val circlePath = Path().apply {
                val oval = RectF(cx - rMid, cy - rMid, cx + rMid, cy + rMid)
                val startAngle = -90f + i * 38f + variant * 25f
                addArc(oval, startAngle, 359.9f)
            }

            // Soft drop shadow under the curved shockwave words
            val shadowTp = TextPaint(tpRing).apply {
                style = Paint.Style.FILL
                color = withAlpha(Color.BLACK, 185)
            }
            canvas.drawTextOnPath(fullRingText, circlePath, 2f, textSize * 0.34f + 2f, shadowTp)
            canvas.drawTextOnPath(fullRingText, circlePath, 0f, textSize * 0.34f, tpRing)
        }

        // 4. Radial Acoustic Frequency Ticks & Mach Vectors around the Core
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, min(w, h) * 0.0022f)
            color = withAlpha(accentColor, 165)
        }
        val numTicks = 36
        for (t in 0 until numTicks) {
            val ang = Math.toRadians((t * (360.0 / numTicks)))
            val r0 = radii[0] + maxR * 0.02f
            val r1 = r0 + if (t % 3 == 0) maxR * 0.065f else maxR * 0.032f
            val x0 = cx + (cos(ang) * r0).toFloat()
            val y0 = cy + (sin(ang) * r0).toFloat()
            val x1 = cx + (cos(ang) * r1).toFloat()
            val y1 = cy + (sin(ang) * r1).toFloat()
            canvas.drawLine(x0, y0, x1, y1, tickPaint)
        }

        canvas.restore() // end stageClip

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.8f, min(w, h) * 0.0026f)
            color = withAlpha(accentColor, 175)
        }
        canvas.drawPath(stageClip, borderPaint)

        basePhotoSurface.recycle()
    }

    // =========================================================================
    // 14. IDEA 14: MOODY B&W BASE + 3 FLOATING FULL-COLOR ZOOM LOUPES WITH MICRO-LABELS
    //     ("Forensic Callout Satellites")
    //     Replaces 51/70 `study-define`.
    //     - Full-stage high-contrast silver-halide Black & White render of the
    //       user's photo/cutout.
    //     - 3 floating circular optical zoom loupes hover over strategic focal
    //       points, each rendering a 1.48x magnified FULL-COLOR crop of that exact
    //       region of the user's photo/cutout!
    //     - Connected by precision leader lines & reticles to live micro-label
    //       callout tags driven by the user's WORD, EYEBROW, and BUTTON/LIST!
    // =========================================================================

    fun drawForensicCalloutSatellites(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        layout: TemplateLayout,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val stageW = max(1, rect.width().roundToInt())
        val stageH = max(1, rect.height().roundToInt())

        // 1. Build Full-Color Composite Source Bitmap (Photo + Optional Cutout)
        val colorSource = Bitmap.createBitmap(stageW, stageH, Bitmap.Config.ARGB_8888)
        val sc = Canvas(colorSource)
        val localRect = RectF(0f, 0f, stageW.toFloat(), stageH.toFloat())

        val activePhoto = primaryPhoto?.takeIf { !it.isRecycled }
        if (activePhoto != null) {
            drawRichEditorialVisual(sc, localRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
            drawCrop(
                canvas = sc,
                bmp = activePhoto,
                dest = localRect,
                zoom = max(1.03f, doc.photoZoom),
                focusX = doc.photoFocusX,
                focusY = doc.photoFocusY
            )
        } else {
            drawRichEditorialVisual(sc, localRect, accentColor, secondaryColor, glowColor, darkColor, lightColor, variant)
            // If user provided a cutout or default cutout silhouette, composite it into the center so the loupes zoom into it!
            val subjectBmp = obtainSubjectCutoutBitmap(
                cutoutBitmap = cutoutBitmap,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                darkColor = darkColor,
                lightColor = lightColor,
                targetW = (stageW * 0.58f).roundToInt(),
                targetH = (stageH * 0.82f).roundToInt()
            )
            val aspect = subjectBmp.width.toFloat() / max(1f, subjectBmp.height.toFloat())
            val ch = stageH * 0.82f
            val cw = ch * aspect
            val cRect = RectF(stageW * 0.5f - cw * 0.5f, stageH * 0.96f - ch, stageW * 0.5f + cw * 0.5f, stageH * 0.96f)
            sc.drawBitmap(subjectBmp, null, cRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            if (subjectBmp !== cutoutBitmap) {
                subjectBmp.recycle()
            }
        }

        val cornerR = min(w, h) * 0.028f
        val stageClip = Path().apply {
            addRoundRect(rect, cornerR, cornerR, Path.Direction.CW)
        }

        canvas.save()
        canvas.clipPath(stageClip)

        // 2. Render the Full Base Stage in High-Contrast Silver-Halide Black & White Monochrome
        val bwMatrix = ColorMatrix(
            floatArrayOf(
                0.38f, 0.72f, 0.14f, 0f, -22f,
                0.38f, 0.72f, 0.14f, 0f, -22f,
                0.38f, 0.72f, 0.14f, 0f, -22f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val bwPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(bwMatrix)
        }
        canvas.drawBitmap(colorSource, null, rect, bwPaint)

        // Subtle forensic coordinate calibration grid over the B&W base
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
            color = withAlpha(lightColor, 26)
        }
        val cols = 8
        val rows = 6
        for (c in 1 until cols) {
            val gx = rect.left + rect.width() * (c.toFloat() / cols)
            canvas.drawLine(gx, rect.top, gx, rect.bottom, gridPaint)
        }
        for (r in 1 until rows) {
            val gy = rect.top + rect.height() * (r.toFloat() / rows)
            canvas.drawLine(rect.left, gy, rect.right, gy, gridPaint)
        }

        // 3. Extract 3 Micro-Labels from User Slots (`WORD`, `EYEBROW`, `BUTTON` / `LIST`)
        val label1 = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: "01 · CORE FOCUS").trim().uppercase(Locale.getDefault()).take(18)
        val label2 = (doc.texts[PostSlots.EYEBROW]
            ?.takeIf { it.isNotBlank() }
            ?: "02 · PRECISION").trim().uppercase(Locale.getDefault()).take(18)
        val label3 = (doc.texts[PostSlots.BUTTON]
            ?.takeIf { it.isNotBlank() }
            ?: doc.texts[PostSlots.LIST]?.lineSequence()?.firstOrNull()?.takeIf { it.isNotBlank() }
            ?: "03 · VERIFIED").trim().uppercase(Locale.getDefault()).take(18)

        data class LoupeSatellite(
            val fx: Float,
            val fy: Float,
            val radiusFrac: Float,
            val zoom: Float,
            val label: String,
            val tagAlignRight: Boolean,
            val ringColor: Int
        )

        val satellites = listOf(
            LoupeSatellite(0.32f, 0.30f, 0.175f, 1.50f, label1, tagAlignRight = false, ringColor = accentColor),
            LoupeSatellite(0.70f, 0.44f, 0.195f, 1.58f, label2, tagAlignRight = true, ringColor = lightColor),
            LoupeSatellite(0.38f, 0.72f, 0.165f, 1.45f, label3, tagAlignRight = false, ringColor = accentColor)
        )

        val colorPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(Color.BLACK, 195)
            maskFilter = BlurMaskFilter(max(12f, min(w, h) * 0.022f), BlurMaskFilter.Blur.NORMAL)
        }
        val bezelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        val tfTag = PostFonts.get(context, PostFont.BOLD, label1, doc, doc.slotStyles[PostSlots.EYEBROW])
        val tpTag = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfTag, Typeface.BOLD)
            textSize = max(15f, min(w, h) * 0.022f)
        }

        // 4. Render Each of the 3 Floating Full-Color Optical Zoom Loupes + Micro-Callout Badges
        for ((idx, sat) in satellites.withIndex()) {
            val lcx = rect.left + rect.width() * sat.fx
            val lcy = rect.top + rect.height() * sat.fy
            val lr = min(rect.width(), rect.height()) * sat.radiusFrac

            // 4a. Deep floating drop shadow under the glass loupe
            canvas.drawCircle(lcx + lr * 0.06f, lcy + lr * 0.10f, lr, shadowPaint)

            // 4b. Clip to circular loupe and render 1.5x magnified FULL-COLOR crop of the exact underlying region!
            val loupePath = Path().apply {
                addCircle(lcx, lcy, lr, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(loupePath)

            val z = sat.zoom
            val magnifiedDest = RectF(
                lcx - (lcx - rect.left) * z,
                lcy - (lcy - rect.top) * z,
                lcx + (rect.right - lcx) * z,
                lcy + (rect.bottom - lcy) * z
            )
            canvas.drawBitmap(colorSource, null, magnifiedDest, colorPaint)

            // Optical convex glass lens specular highlight inside upper-left arc
            val lensSheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    lcx - lr * 0.32f,
                    lcy - lr * 0.35f,
                    lr * 1.15f,
                    intArrayOf(
                        withAlpha(Color.WHITE, 80),
                        withAlpha(sat.ringColor, 20),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(lcx, lcy, lr, lensSheen)

            // Center target crosshair inside the loupe
            val crossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.2f, min(w, h) * 0.0018f)
                color = withAlpha(sat.ringColor, 175)
            }
            val chLen = lr * 0.22f
            canvas.drawLine(lcx - chLen, lcy, lcx + chLen, lcy, crossPaint)
            canvas.drawLine(lcx, lcy - chLen, lcx, lcy + chLen, crossPaint)
            canvas.restore()

            // 4c. Dual-ring anodized optical loupe bezel
            bezelPaint.strokeWidth = max(3.2f, min(w, h) * 0.0052f)
            bezelPaint.color = sat.ringColor
            canvas.drawCircle(lcx, lcy, lr, bezelPaint)

            bezelPaint.strokeWidth = max(1.4f, min(w, h) * 0.0022f)
            bezelPaint.color = withAlpha(darkColor, 220)
            canvas.drawCircle(lcx, lcy, lr - bezelPaint.strokeWidth * 1.6f, bezelPaint)

            // 4d. Angled Callout Leader Line + Micro-Label Pill Badge
            val dirX = if (sat.tagAlignRight) -1f else 1f
            val anchorX = lcx + dirX * lr * 0.72f
            val anchorY = lcy - lr * 0.68f
            val elbowX = anchorX + dirX * (rect.width() * 0.045f)
            val elbowY = (anchorY - rect.height() * 0.035f).coerceIn(rect.top + rect.height() * 0.06f, rect.bottom - rect.height() * 0.08f)

            val tagText = "0${idx + 1} // ${sat.label}"
            val textW = tpTag.measureText(tagText)
            val pillPadX = min(w, h) * 0.018f
            val pillH = tpTag.textSize * 1.62f
            val pillW = textW + pillPadX * 2f

            val pillLeft = if (sat.tagAlignRight) {
                (elbowX - pillW).coerceAtLeast(rect.left + rect.width() * 0.03f)
            } else {
                elbowX.coerceAtMost(rect.right - rect.width() * 0.03f - pillW)
            }
            val pillRect = RectF(pillLeft, elbowY - pillH * 0.5f, pillLeft + pillW, elbowY + pillH * 0.5f)

            // Leader line from loupe rim to callout badge
            val leaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.8f, min(w, h) * 0.0028f)
                color = sat.ringColor
            }
            canvas.drawLine(anchorX, anchorY, elbowX, elbowY, leaderPaint)
            canvas.drawCircle(anchorX, anchorY, max(3.5f, min(w, h) * 0.005f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = sat.ringColor })

            // Pill background & border
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(darkColor, 238)
            }
            canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, pillBg)
            canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, leaderPaint)

            val tb = Rect()
            tpTag.getTextBounds(tagText, 0, tagText.length, tb)
            tpTag.color = lightColor
            canvas.drawText(
                tagText,
                pillRect.centerX() - tb.exactCenterX(),
                pillRect.centerY() - tb.exactCenterY(),
                tpTag
            )
        }

        canvas.restore() // end stageClip

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.8f, min(w, h) * 0.0026f)
            color = withAlpha(accentColor, 175)
        }
        canvas.drawPath(stageClip, borderPaint)

        colorSource.recycle()
    }

    // =========================================================================
    // 15. IDEA 15: WARPED WAVE-STACK TYPOGRAPHY WRAPPING AROUND CUTOUT
    //     ("Contour-Bending Words")
    //     Replaces 69/70 `scn-capufo`.
    //     - Builds an 8-row stacked kinetic typography wall of the user's WORD
    //       and HEADLINE.
    //     - Uses a 28-column vertical strip displacement mesh (`Matrix.setPolyToPoly`)
    //       that physically bends the typographic rows upward over the cutout's
    //       head/shoulders and downward beneath the torso like a magnetic force-field
    //       wave parting around the cutout subject!
    // =========================================================================

    fun drawContourBendingWaveWords(
        context: Context,
        canvas: Canvas,
        doc: PostDoc,
        layout: TemplateLayout,
        rect: RectF,
        primaryPhoto: Bitmap?,
        cutoutBitmap: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        lightColor: Int,
        variant: Int,
        w: Float,
        h: Float
    ) {
        val cornerR = min(w, h) * 0.028f
        val stageClip = Path().apply {
            addRoundRect(rect, cornerR, cornerR, Path.Direction.CW)
        }

        canvas.save()
        canvas.clipPath(stageClip)

        // 1. Ambient Studio Background (Optional user background photo or deep radial aura)
        val activePhoto = primaryPhoto?.takeIf { !it.isRecycled }
        if (activePhoto != null) {
            drawCrop(
                canvas = canvas,
                bmp = activePhoto,
                dest = rect,
                zoom = max(1.04f, doc.photoZoom),
                focusX = doc.photoFocusX,
                focusY = doc.photoFocusY
            )
            canvas.drawRect(rect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(deepColor, 185) })
        } else {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    rect.centerX(),
                    rect.centerY(),
                    max(rect.width(), rect.height()) * 0.65f,
                    intArrayOf(
                        blend(darkColor, accentColor, 0.22f),
                        deepColor,
                        Color.BLACK
                    ),
                    floatArrayOf(0f, 0.62f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(rect, bgPaint)
        }

        // 2. Build Off-Screen 8-Row Stacked Kinetic Typography Wall (1000 x 960)
        val texW = 1000
        val texH = 960
        val wordWall = Bitmap.createBitmap(texW, texH, Bitmap.Config.ARGB_8888)
        val wc = Canvas(wordWall)

        val rawWord = (doc.texts[PostSlots.WORD]
            ?.takeIf { it.isNotBlank() }
            ?: "RADIANCE").trim().uppercase(Locale.getDefault())
        val rawHeadline = (doc.texts[PostSlots.HEADLINE]
            ?.takeIf { it.isNotBlank() }
            ?: "BEND REALITY TO YOUR WILL").trim().uppercase(Locale.getDefault())

        val tfWord = PostFonts.get(context, PostFont.DISPLAY, rawWord, doc, doc.slotStyles[PostSlots.WORD])
        val tpRow = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tfWord, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val rowCount = 7
        val rowH = texH.toFloat() / rowCount
        val tBounds = Rect()
        val bandBgPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        for (r in 0 until rowCount) {
            val yTop = r * rowH
            val isAccentRibbon = (r == 1 || r == 5)
            val isStrokeRow = (r == 0 || r == 3 || r == 6)

            if (isAccentRibbon) {
                val ribbonRect = RectF(16f, yTop + rowH * 0.08f, texW - 16f, yTop + rowH * 0.92f)
                bandBgPaint.color = withAlpha(accentColor, 235)
                wc.drawRoundRect(ribbonRect, 18f, 18f, bandBgPaint)
            }

            val label = if (r == 3) "$rawHeadline • $rawWord" else "$rawWord • $rawWord"
            tpRow.style = if (isStrokeRow && !isAccentRibbon) Paint.Style.STROKE else Paint.Style.FILL
            tpRow.strokeWidth = if (isStrokeRow && !isAccentRibbon) 5.5f else 0f
            val accentLum = (0.299f * Color.red(accentColor) + 0.587f * Color.green(accentColor) + 0.114f * Color.blue(accentColor)) / 255f
            tpRow.color = when {
                isAccentRibbon -> if (accentLum > 0.45f) darkColor else lightColor
                isStrokeRow -> withAlpha(accentColor, 230)
                else -> lightColor
            }
            tpRow.textSize = 150f
            tpRow.getTextBounds(label, 0, label.length, tBounds)
            val rw = max(1f, tBounds.width().toFloat())
            val rh = max(1f, tBounds.height().toFloat())
            val sx = (texW * 0.94f) / rw
            val sy = (rowH * 0.74f) / rh

            wc.save()
            wc.translate(texW * 0.5f, yTop + rowH * 0.5f)
            wc.scale(sx, sy)
            wc.drawText(label, 0f, -tBounds.exactCenterY(), tpRow)
            wc.restore()
        }

        // 3. Warp Each Row Through a 24-Column Contour-Bending Magnetic Force-Field Mesh around the Cutout!
        val placement = resolveCutoutPlacement(doc, layout, w, h, fallbackCx = 0.5f, fallbackBottomY = 0.68f, fallbackHeightFrac = 0.48f)
        val focusX = placement.cx.coerceIn(rect.left + rect.width() * 0.25f, rect.right - rect.width() * 0.25f)
        val focusY = (placement.bottomY - placement.heightPx * 0.52f)
            .coerceIn(rect.top + rect.height() * 0.30f, rect.bottom - rect.height() * 0.30f)

        val cols = 24
        val dstRowH = rect.height() / rowCount
        val srcColW = texW.toFloat() / cols
        val dstColW = rect.width() / cols
        val maxAmpY = rect.height() * 0.145f

        fun waveDisplacementY(worldX: Float, baseY: Float): Float {
            val dxNorm = (worldX - focusX) / (rect.width() * 0.34f)
            val dyNorm = (baseY - focusY) / (rect.height() * 0.48f)
            // Gaussian bell envelope centered on the cutout's X position, with secondary harmonic ripple
            val bellX = kotlin.math.exp((-dxNorm * dxNorm * 1.45).toDouble()).toFloat()
            val ripple = cos((dxNorm * 2.1f + variant * 0.6f).toDouble()).toFloat() * 0.22f
            // Push rows above focusY upward (-Y) and rows below focusY downward (+Y) so rows part around the cutout!
            val dirY = if (dyNorm < 0f) -1f else 1f
            val falloffY = (1f - min(1f, kotlin.math.abs(dyNorm) * 0.72f)).coerceAtLeast(0.18f)
            return dirY * maxAmpY * (bellX + ripple * bellX) * falloffY
        }

        val polyMatrix = Matrix()
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val shadePaint = Paint(Paint.ANTI_ALIAS_FLAG)

        for (r in 0 until rowCount) {
            val sy0 = r * rowH
            val sy1 = (r + 1) * rowH
            val baseY0 = rect.top + r * dstRowH
            val baseY1 = rect.top + (r + 1) * dstRowH

            for (c in 0 until cols) {
                val sx0 = c * srcColW
                val sx1 = (c + 1) * srcColW
                val dx0 = rect.left + c * dstColW
                val dx1 = rect.left + (c + 1) * dstColW

                val dyTL = baseY0 + waveDisplacementY(dx0, baseY0)
                val dyTR = baseY0 + waveDisplacementY(dx1, baseY0)
                val dyBR = baseY1 + waveDisplacementY(dx1, baseY1)
                val dyBL = baseY1 + waveDisplacementY(dx0, baseY1)

                val srcPoly = floatArrayOf(
                    sx0, sy0,
                    sx1, sy0,
                    sx1, sy1,
                    sx0, sy1
                )
                val dstPoly = floatArrayOf(
                    dx0, dyTL,
                    dx1, dyTR,
                    dx1, dyBR,
                    dx0, dyBL
                )

                val cellPath = Path().apply {
                    moveTo(dx0, dyTL)
                    lineTo(dx1, dyTR)
                    lineTo(dx1, dyBR)
                    lineTo(dx0, dyBL)
                    close()
                }

                if (polyMatrix.setPolyToPoly(srcPoly, 0, dstPoly, 0, 4)) {
                    canvas.save()
                    canvas.clipPath(cellPath)
                    canvas.save()
                    canvas.concat(polyMatrix)
                    canvas.drawBitmap(wordWall, 0f, 0f, bmpPaint)
                    canvas.restore()

                    // 3D wave slope shading (bright on upward crests, shadowed on steep flanks)
                    val slope = (dyTR - dyTL) / max(1f, dstColW)
                    val shadeAlpha = (kotlin.math.abs(slope) * 140f).roundToInt().coerceIn(0, 115)
                    if (shadeAlpha > 6) {
                        shadePaint.color = if (slope < 0f) {
                            withAlpha(lightColor, (shadeAlpha * 0.45f).roundToInt())
                        } else {
                            withAlpha(Color.BLACK, shadeAlpha)
                        }
                        canvas.drawPath(cellPath, shadePaint)
                    }
                    canvas.restore()
                }
            }
        }

        // 4. Central Magnetic Force-Field Halo behind the Cutout Subject
        val haloR = min(rect.width(), rect.height()) * 0.34f
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                focusX, focusY, haloR,
                intArrayOf(
                    withAlpha(accentColor, 115),
                    withAlpha(secondaryColor, 45),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.58f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(focusX, focusY, haloR, haloPaint)

        canvas.restore() // end stageClip

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.8f, min(w, h) * 0.0026f)
            color = withAlpha(accentColor, 175)
        }
        canvas.drawPath(stageClip, borderPaint)

        wordWall.recycle()
    }
}


