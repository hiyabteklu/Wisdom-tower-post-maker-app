package com.wisdomtower.post

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Out-of-the-Box Pro Graphic Designer Poster Kit — Batch 6 (Templates 11–16):
 * 11. Perspective Accordion Carousel ("3D Vinyl Sleeve Stack") — replaces Card Fan (info-cardfan)
 * 12. Holographic Backstage VIP Pass ("Die-Cut Acrylic Credential") — replaces 3D Scholar ID Lanyard (mkt-ticket)
 * 13. Isometric Spiral-Bound Monograph ("Open Spread & Floating Sheets") — replaces Doc Stack (mkt-docstack)
 * 14. Spatial Glass Orbit ("3D Social Ecosystem Hub") — replaces Follow us (mkt-follow)
 * 15. Split-Flap Airport Solari Board ("Mechanical Flip Countdown") — replaces Countdown alert (mkt-countdown)
 * 16. 3D Collector's Slipcase & Pull-Out Foil Cards ("Collector's Edition Box Set") — replaces 3D Study Kit Box (mkt-floating-hero)
 */
object PostEditorialKitBatch6 {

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

    private fun drawGenerativeCoverArtwork(
        canvas: Canvas,
        dest: RectF,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int,
        variant: Int = 0
    ) {
        val c0 = when (variant % 3) {
            0 -> blend(deepColor, accentColor, 0.34f)
            1 -> blend(darkColor, secondaryColor, 0.38f)
            else -> blend(deepColor, glowColor, 0.28f)
        }
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                dest.left, dest.top, dest.right, dest.bottom,
                intArrayOf(c0, blend(darkColor, accentColor, 0.16f), darkColor),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(dest, bgPaint)

        val cx = dest.centerX()
        val cy = dest.top + dest.height() * 0.44f
        val r = min(dest.width(), dest.height()) * 0.34f

        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, r * 1.45f,
                intArrayOf(withAlpha(glowColor, 225), withAlpha(accentColor, 115), Color.TRANSPARENT),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, r * 1.45f, sunPaint)

        // Sculptural geometric vinyl/edition emblem (no ugly wireframe placeholder lines)
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, dest.width() * 0.006f)
            color = withAlpha(Color.WHITE, 145)
        }
        canvas.drawCircle(cx, cy, r * 0.72f, ringPaint)
        canvas.drawCircle(cx, cy, r * 0.24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = glowColor })
    }

    // ============================================================================================
    // 11. PERSPECTIVE ACCORDION CAROUSEL ("3D Vinyl Sleeve Stack") — replaces Card Fan (info-cardfan)
    // ============================================================================================

    fun drawAccordionVinylStack(
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        photos: List<Bitmap?>,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        isLightBase: Boolean,
        unit: Float
    ) {
        val panelFactor = (doc.panelOpacity.coerceIn(0, 100) / 100f).coerceAtLeast(0.25f)
        val shadowStrength = doc.sceneShadowStrength.coerceIn(0f, 1f)

        val p0 = photos.getOrNull(0)
        val p1 = photos.getOrNull(1) ?: p0
        val p2 = photos.getOrNull(2) ?: p0

        // 1. Emerging 12-Inch Grooved Black/Gold Vinyl Record Disc peeking out from the right of the Hero Sleeve!
        val heroLeft = rect.left + rect.width() * 0.24f
        val heroRight = rect.left + rect.width() * 0.77f
        val heroTop = rect.top + rect.height() * 0.08f
        val heroBot = rect.bottom - rect.height() * 0.08f

        val vinylCx = heroRight + (heroRight - heroLeft) * 0.14f
        val vinylCy = (heroTop + heroBot) * 0.50f
        val vinylR = min(heroRight - heroLeft, heroBot - heroTop) * 0.44f

        if (shadowStrength > 0.04f) {
            val vShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (175 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(14f, unit * 0.025f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawCircle(vinylCx + unit * 0.010f, vinylCy + unit * 0.018f, vinylR, vShadow)
        }

        // Vinyl disc body
        val vinylBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                vinylCx - vinylR, vinylCy - vinylR, vinylCx + vinylR, vinylCy + vinylR,
                intArrayOf(
                    Color.rgb(18, 20, 26),
                    Color.rgb(36, 40, 52),
                    Color.rgb(12, 14, 18),
                    Color.rgb(34, 38, 48),
                    Color.rgb(16, 18, 24)
                ),
                floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(vinylCx, vinylCy, vinylR, vinylBodyPaint)

        // Anisotropic conical sheen & concentric micro-grooves on the vinyl record
        val groovePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1f, unit * 0.0014f)
            color = withAlpha(glowColor, 55)
        }
        for (g in 1..6) {
            val gr = vinylR * (0.42f + g * 0.085f)
            canvas.drawCircle(vinylCx, vinylCy, gr, groovePaint)
        }

        // Center gold record label + spindle hole
        val labelR = vinylR * 0.34f
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                vinylCx - labelR, vinylCy - labelR, vinylCx + labelR, vinylCy + labelR,
                intArrayOf(glowColor, accentColor, secondaryColor),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(vinylCx, vinylCy, labelR, labelPaint)
        canvas.drawCircle(vinylCx, vinylCy, labelR * 0.22f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = darkColor })

        // 2. Render 3 Cascading 3D Perspective Sleeves (Back Sleeve 03 -> Mid Sleeve 02 -> Front Hero Sleeve 01)
        data class SleeveSpec(
            val quad: FloatArray,
            val spineWidth: Float,
            val bmp: Bitmap?,
            val slotIndex: Int,
            val code: String,
            val dimAlpha: Int
        )

        val w = rect.width()
        val h = rect.height()

        val backQuad = floatArrayOf(
            rect.left + w * 0.05f, rect.top + h * 0.21f,
            rect.left + w * 0.52f, rect.top + h * 0.14f,
            rect.left + w * 0.52f, rect.bottom - h * 0.14f,
            rect.left + w * 0.05f, rect.bottom - h * 0.17f
        )
        val midQuad = floatArrayOf(
            rect.left + w * 0.14f, rect.top + h * 0.15f,
            rect.left + w * 0.64f, rect.top + h * 0.09f,
            rect.left + w * 0.64f, rect.bottom - h * 0.10f,
            rect.left + w * 0.14f, rect.bottom - h * 0.13f
        )
        val frontQuad = floatArrayOf(
            heroLeft, heroTop + h * 0.03f,
            heroRight, heroTop - h * 0.01f,
            heroRight, heroBot + h * 0.01f,
            heroLeft, heroBot - h * 0.02f
        )

        val sleeves = listOf(
            SleeveSpec(backQuad, unit * 0.016f, p2, 2, "VOL // 03", 105),
            SleeveSpec(midQuad, unit * 0.019f, p1, 1, "VOL // 02", 55),
            SleeveSpec(frontQuad, unit * 0.024f, p0, 0, "VOL // 01 · HERO", 0)
        )

        val srcW = 520
        val srcH = 560
        val srcCorners = floatArrayOf(
            0f, 0f,
            srcW.toFloat(), 0f,
            srcW.toFloat(), srcH.toFloat(),
            0f, srcH.toFloat()
        )

        for ((idx, spec) in sleeves.withIndex()) {
            val q = spec.quad
            val facePath = Path().apply {
                moveTo(q[0], q[1])
                lineTo(q[2], q[3])
                lineTo(q[4], q[5])
                lineTo(q[6], q[7])
                close()
            }

            // Deep 3D cast shadow onto the sleeve behind it
            if (shadowStrength > 0.04f) {
                val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(Color.BLACK, (185 * shadowStrength * panelFactor).roundToInt())
                    maskFilter = BlurMaskFilter(max(14f, unit * 0.026f), BlurMaskFilter.Blur.NORMAL)
                }
                canvas.save()
                canvas.translate(unit * 0.012f, unit * 0.020f)
                canvas.drawPath(facePath, sp)
                canvas.restore()
            }

            // 3D Cardboard/Acrylic Left Spine Extrusion with printed catalog code
            val spineW = spec.spineWidth
            val spinePath = Path().apply {
                moveTo(q[0] - spineW, q[1] + spineW * 0.25f)
                lineTo(q[0], q[1])
                lineTo(q[6], q[7])
                lineTo(q[6] - spineW, q[7] + spineW * 0.25f)
                close()
            }
            val spinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    q[0] - spineW, q[1], q[0], q[7],
                    intArrayOf(
                        if (idx == 2) glowColor else accentColor,
                        if (idx == 2) accentColor else blend(deepColor, accentColor, 0.45f),
                        blend(darkColor, Color.BLACK, 0.4f)
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(spinePath, spinePaint)

            // Render sleeve cover offscreen and warp via 3D homography
            val sleeveBmp = Bitmap.createBitmap(srcW, srcH, Bitmap.Config.ARGB_8888)
            val sleeveCanvas = Canvas(sleeveBmp)
            val fullRect = RectF(0f, 0f, srcW.toFloat(), srcH.toFloat())

            if (spec.bmp != null && !spec.bmp.isRecycled) {
                val adj = doc.slotAdjust(spec.slotIndex)
                val zoomVar = if (idx < 2 && spec.bmp === p0) (adj.zoom * (1.12f + idx * 0.08f)) else adj.zoom
                drawCrop(
                    canvas = sleeveCanvas,
                    bmp = spec.bmp,
                    dest = fullRect,
                    zoom = zoomVar.coerceIn(1f, 3.5f),
                    focusX = adj.focusX.coerceIn(0f, 1f),
                    focusY = adj.focusY.coerceIn(0f, 1f)
                )
            } else {
                drawGenerativeCoverArtwork(
                    canvas = sleeveCanvas,
                    dest = fullRect,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    glowColor = glowColor,
                    darkColor = darkColor,
                    deepColor = deepColor,
                    variant = idx
                )
            }

            // Top archival obi-strip / catalog header inside each vinyl sleeve
            val headerH = srcH * 0.105f
            sleeveCanvas.drawRect(
                0f, 0f, srcW.toFloat(), headerH,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(195, 10, 13, 20) }
            )
            val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
                textSize = 18f
                color = if (idx == 2) glowColor else Color.WHITE
            }
            sleeveCanvas.drawText(spec.code, 22f, headerH * 0.66f, codePaint)

            // Glossy shrink-wrap diagonal reflection across the record jacket
            val gloss = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, srcW.toFloat(), srcH * 0.65f,
                    intArrayOf(withAlpha(Color.WHITE, 58), withAlpha(Color.WHITE, 12), Color.TRANSPARENT),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            sleeveCanvas.drawRect(fullRect, gloss)

            // Depth atmospheric dimming on the rear 2 sleeves so the front Hero sleeve pops!
            if (spec.dimAlpha > 0) {
                sleeveCanvas.drawRect(
                    fullRect,
                    Paint().apply { color = withAlpha(darkColor, spec.dimAlpha) }
                )
            }

            // Dark lower gradient scrim on the front Hero sleeve so the anchored HEADLINE reads with razor contrast
            if (idx == 2) {
                val scrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, srcH * 0.30f, 0f, srcH.toFloat(),
                        intArrayOf(Color.TRANSPARENT, Color.argb(165, 6, 9, 16), Color.argb(225, 4, 7, 13)),
                        floatArrayOf(0f, 0.55f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                sleeveCanvas.drawRect(fullRect, scrim)
            }

            val matrix = Matrix()
            if (matrix.setPolyToPoly(srcCorners, 0, q, 0, 4)) {
                canvas.save()
                canvas.concat(matrix)
                canvas.drawBitmap(sleeveBmp, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                canvas.restore()
            }
            sleeveBmp.recycle()

            // Crisp specular edge highlight around the sleeve
            val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.8f, unit * 0.0026f)
                color = if (idx == 2) withAlpha(glowColor, 225) else withAlpha(Color.WHITE, 120)
            }
            canvas.drawPath(facePath, rimPaint)
        }
    }

    // ============================================================================================
    // 12. HOLOGRAPHIC BACKSTAGE VIP PASS ("Die-Cut Acrylic Credential") — replaces 3D Scholar ID Lanyard (mkt-ticket)
    // ============================================================================================

    fun drawHolographicVipPass(
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        primaryPhoto: Bitmap?,
        secondaryPhoto: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        isLightBase: Boolean,
        unit: Float
    ) {
        val panelFactor = (doc.panelOpacity.coerceIn(0, 100) / 100f).coerceAtLeast(0.25f)
        val shadowStrength = doc.sceneShadowStrength.coerceIn(0f, 1f)

        val cx = rect.centerX()
        val cy = rect.centerY()

        // 1. Secondary Back Access Credential Card fanned behind at +7.5 deg
        val cardW = min(rect.width() * 0.64f, rect.height() * 0.72f)
        val cardH = (rect.height() * 0.78f).coerceAtMost(cardW * 1.42f)
        val cardCorner = max(14f, unit * 0.024f)

        canvas.save()
        canvas.rotate(7.5f, cx + cardW * 0.08f, cy + cardH * 0.04f)
        val backCardRect = RectF(
            cx - cardW * 0.44f,
            cy - cardH * 0.44f,
            cx + cardW * 0.56f,
            cy + cardH * 0.48f
        )
        if (shadowStrength > 0.04f) {
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (155 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(14f, unit * 0.024f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawRoundRect(backCardRect, cardCorner, cardCorner, sp)
        }
        val backCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                backCardRect.left, backCardRect.top, backCardRect.right, backCardRect.bottom,
                intArrayOf(blend(deepColor, accentColor, 0.35f), darkColor),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(backCardRect, cardCorner, cardCorner, backCardPaint)

        // Optional secondary photo or holographic strip on the back pass
        val backPhotoRect = RectF(backCardRect).apply { inset(cardW * 0.06f, cardH * 0.08f) }
        canvas.save()
        canvas.clipRect(backPhotoRect)
        val backBmp = secondaryPhoto ?: primaryPhoto
        if (backBmp != null && !backBmp.isRecycled) {
            val adj1 = doc.slotAdjust(if (secondaryPhoto != null) 1 else 0)
            drawCrop(canvas, backBmp, backPhotoRect, (adj1.zoom * 1.15f).coerceIn(1f, 3.5f), adj1.focusX, adj1.focusY)
            canvas.drawRect(backPhotoRect, Paint().apply { color = withAlpha(darkColor, 130) })
        }
        canvas.restore()

        val backRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.6f, unit * 0.0024f)
            color = withAlpha(accentColor, 165)
        }
        canvas.drawRoundRect(backCardRect, cardCorner, cardCorner, backRim)
        canvas.restore()

        // 2. Main Foreground Die-Cut Acrylic VIP Pass tilted at -3.5 deg
        canvas.save()
        canvas.rotate(-3.5f, cx, cy)

        val mainRect = RectF(
            cx - cardW * 0.50f,
            cy - cardH * 0.44f,
            cx + cardW * 0.50f,
            cy + cardH * 0.50f
        )

        // Heavy woven satin lanyard strap + machined gunmetal/chrome carabiner clip above the die-cut slot!
        val strapW = cardW * 0.22f
        val strapTop = rect.top - unit * 0.02f
        val clipTop = mainRect.top - cardH * 0.08f

        // Left & right folded V-ribbons of the satin lanyard
        val leftStrap = Path().apply {
            moveTo(cx - strapW * 1.15f, strapTop)
            lineTo(cx - strapW * 0.15f, strapTop)
            lineTo(cx + strapW * 0.38f, clipTop)
            lineTo(cx - strapW * 0.38f, clipTop)
            close()
        }
        val rightStrap = Path().apply {
            moveTo(cx + strapW * 0.15f, strapTop)
            lineTo(cx + strapW * 1.15f, strapTop)
            lineTo(cx + strapW * 0.38f, clipTop)
            lineTo(cx - strapW * 0.38f, clipTop)
            close()
        }
        val rightStrapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx, strapTop, cx, clipTop,
                intArrayOf(blend(darkColor, accentColor, 0.32f), blend(deepColor, Color.BLACK, 0.3f)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        val leftStrapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx - strapW, strapTop, cx + strapW * 0.3f, clipTop,
                intArrayOf(accentColor, blend(accentColor, deepColor, 0.45f)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(rightStrap, rightStrapPaint)
        canvas.drawPath(leftStrap, leftStrapPaint)

        // Deep 3D cast drop shadow beneath the acrylic VIP pass
        if (shadowStrength > 0.04f) {
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (195 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(18f, unit * 0.032f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(unit * 0.014f, unit * 0.024f)
            canvas.drawRoundRect(mainRect, cardCorner, cardCorner, sp)
            canvas.restore()
        }

        // Translucent Dark Smoked Acrylic Card Body
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                mainRect.left, mainRect.top, mainRect.right, mainRect.bottom,
                intArrayOf(
                    Color.rgb(18, 22, 34),
                    blend(Color.rgb(12, 16, 26), deepColor, 0.45f),
                    Color.rgb(8, 11, 18)
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(mainRect, cardCorner, cardCorner, bodyPaint)

        // Die-cut pill lanyard slot near top of acrylic card + chrome carabiner clamp
        val slotW = cardW * 0.24f
        val slotH = max(8f, cardH * 0.028f)
        val slotRect = RectF(cx - slotW * 0.5f, mainRect.top + cardH * 0.042f, cx + slotW * 0.5f, mainRect.top + cardH * 0.042f + slotH)
        canvas.drawRoundRect(slotRect, slotH * 0.5f, slotH * 0.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = darkColor })
        canvas.drawRoundRect(
            slotRect, slotH * 0.5f, slotH * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.5f, unit * 0.002f)
                color = glowColor
            }
        )

        // Metallic carabiner clasp bridging the lanyard to the die-cut slot
        val claspRect = RectF(cx - strapW * 0.42f, clipTop - slotH * 0.4f, cx + strapW * 0.42f, slotRect.centerY() + slotH * 0.3f)
        val claspPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                claspRect.left, claspRect.top, claspRect.right, claspRect.bottom,
                intArrayOf(Color.rgb(235, 240, 248), Color.rgb(90, 98, 115), Color.rgb(210, 218, 230)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(claspRect, 6f, 6f, claspPaint)

        // Iridescent Holographic Rainbow-Foil Security Band across the left edge of the VIP pass
        val holoW = cardW * 0.11f
        val holoRect = RectF(mainRect.left + cardW * 0.055f, mainRect.top + cardH * 0.11f, mainRect.left + cardW * 0.055f + holoW, mainRect.bottom - cardH * 0.06f)
        val holoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                holoRect.left, holoRect.top, holoRect.right, holoRect.bottom,
                intArrayOf(
                    Color.rgb(56, 189, 248),
                    Color.rgb(168, 85, 247),
                    Color.rgb(244, 63, 94),
                    Color.rgb(245, 158, 11),
                    Color.rgb(16, 185, 129),
                    Color.rgb(56, 189, 248)
                ),
                floatArrayOf(0f, 0.2f, 0.42f, 0.64f, 0.84f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(holoRect, 6f, 6f, holoPaint)

        // Vertical "VIP // ACCESS" micro-type inside the holographic foil band
        canvas.save()
        canvas.rotate(-90f, holoRect.centerX(), holoRect.centerY())
        val holoTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = (holoW * 0.52f).coerceIn(9f, 16f)
            color = Color.rgb(10, 14, 22)
        }
        val hLabel = "VIP // ALL ACCESS · 2026"
        val hFm = holoTextPaint.fontMetrics
        canvas.drawText(
            hLabel,
            holoRect.centerX() - holoTextPaint.measureText(hLabel) * 0.5f,
            holoRect.centerY() - (hFm.ascent + hFm.descent) * 0.5f,
            holoTextPaint
        )
        canvas.restore()

        // Hero Portrait / Artwork Window on the VIP Credential
        val photoRect = RectF(
            holoRect.right + cardW * 0.045f,
            mainRect.top + cardH * 0.11f,
            mainRect.right - cardW * 0.055f,
            mainRect.top + cardH * 0.68f
        )
        val photoCorner = max(8f, unit * 0.014f)
        val photoClip = Path().apply { addRoundRect(photoRect, photoCorner, photoCorner, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(photoClip)
        if (primaryPhoto != null && !primaryPhoto.isRecycled) {
            val adj0 = doc.slotAdjust(0)
            drawCrop(canvas, primaryPhoto, photoRect, adj0.zoom.coerceIn(1f, 3.5f), adj0.focusX, adj0.focusY)
        } else {
            drawGenerativeCoverArtwork(
                canvas = canvas,
                dest = photoRect,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                deepColor = deepColor,
                variant = 0
            )
        }
        canvas.restore()
        canvas.drawPath(
            photoClip,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.5f, unit * 0.0022f)
                color = withAlpha(Color.WHITE, 180)
            }
        )

        // Gold Embossed Smart-Chip & Micro-Barcode Strip in the lower credential footer
        val chipW = cardW * 0.16f
        val chipH = cardH * 0.085f
        val chipRect = RectF(
            photoRect.left,
            photoRect.bottom + cardH * 0.045f,
            photoRect.left + chipW,
            photoRect.bottom + cardH * 0.045f + chipH
        )
        val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                chipRect.left, chipRect.top, chipRect.right, chipRect.bottom,
                intArrayOf(Color.rgb(253, 224, 71), Color.rgb(217, 119, 6), Color.rgb(254, 240, 138)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(chipRect, 5f, 5f, chipPaint)

        // Barcode + credential serial number beside the smart-chip
        val serialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = (cardH * 0.034f).coerceIn(9.5f, 16f)
            color = glowColor
        }
        canvas.drawText("PASS // #WT-8842", chipRect.right + cardW * 0.04f, chipRect.top + serialPaint.textSize, serialPaint)

        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(Color.WHITE, 200) }
        var bx = chipRect.right + cardW * 0.04f
        val bTop = chipRect.top + serialPaint.textSize * 1.45f
        val bBot = mainRect.bottom - cardH * 0.065f
        var bIdx = 0
        while (bx < photoRect.right - unit * 0.005f) {
            val bw = if (bIdx % 3 == 0) max(2.4f, unit * 0.0038f) else max(1.2f, unit * 0.0018f)
            canvas.drawRect(bx, bTop, bx + bw, bBot, barPaint)
            bx += bw + max(2f, unit * 0.003f)
            bIdx++
        }

        // Outer Double-Bevel Acrylic Edge Highlight
        val acrylicRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.4f, unit * 0.0035f)
            shader = LinearGradient(
                mainRect.left, mainRect.top, mainRect.right, mainRect.bottom,
                intArrayOf(Color.WHITE, glowColor, accentColor, withAlpha(Color.WHITE, 140)),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(mainRect, cardCorner, cardCorner, acrylicRim)

        canvas.restore()
    }

    // ============================================================================================
    // 13. ISOMETRIC SPIRAL-BOUND MONOGRAPH ("Open Spread & Floating Sheets") — replaces Doc Stack (mkt-docstack)
    // ============================================================================================

    fun drawIsometricSpiralMonograph(
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        primaryPhoto: Bitmap?,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        isLightBase: Boolean,
        unit: Float
    ) {
        val panelFactor = (doc.panelOpacity.coerceIn(0, 100) / 100f).coerceAtLeast(0.25f)
        val shadowStrength = doc.sceneShadowStrength.coerceIn(0f, 1f)

        val spineTopX = rect.left + rect.width() * 0.45f
        val spineTopY = rect.top + rect.height() * 0.17f
        val spineBotX = rect.left + rect.width() * 0.43f
        val spineBotY = rect.top + rect.height() * 0.85f

        val leftOuterTopX = rect.left + rect.width() * 0.05f
        val leftOuterTopY = rect.top + rect.height() * 0.25f
        val leftOuterBotX = rect.left + rect.width() * 0.03f
        val leftOuterBotY = rect.top + rect.height() * 0.91f

        val rightOuterTopX = rect.left + rect.width() * 0.87f
        val rightOuterTopY = rect.top + rect.height() * 0.11f
        val rightOuterBotX = rect.left + rect.width() * 0.85f
        val rightOuterBotY = rect.top + rect.height() * 0.77f

        // 1. Cast drop shadow + 3D stacked page block thickness beneath the open monograph spread
        val spreadOutline = Path().apply {
            moveTo(leftOuterTopX, leftOuterTopY)
            lineTo(spineTopX, spineTopY)
            lineTo(rightOuterTopX, rightOuterTopY)
            lineTo(rightOuterBotX, rightOuterBotY)
            lineTo(spineBotX, spineBotY)
            lineTo(leftOuterBotX, leftOuterBotY)
            close()
        }

        if (shadowStrength > 0.04f) {
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (190 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(18f, unit * 0.032f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(unit * 0.014f, unit * 0.028f)
            canvas.drawPath(spreadOutline, sp)
            canvas.restore()
        }

        // Page-block thickness under the bottom edges of both open pages
        val blockDepth = unit * 0.022f
        val pageBlockPath = Path().apply {
            moveTo(leftOuterBotX, leftOuterBotY)
            lineTo(spineBotX, spineBotY)
            lineTo(rightOuterBotX, rightOuterBotY)
            lineTo(rightOuterBotX, rightOuterBotY + blockDepth)
            lineTo(spineBotX, spineBotY + blockDepth)
            lineTo(leftOuterBotX, leftOuterBotY + blockDepth)
            close()
        }
        val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                leftOuterBotX, spineBotY, rightOuterBotX, spineBotY + blockDepth,
                intArrayOf(Color.rgb(212, 206, 194), accentColor, Color.rgb(185, 178, 166)),
                floatArrayOf(0f, 0.48f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(pageBlockPath, blockPaint)

        // 2. Left Isometric Page (Swiss Typographic Chapter Index & Formula Diagram Sheet)
        val leftQuad = floatArrayOf(
            leftOuterTopX, leftOuterTopY,
            spineTopX, spineTopY,
            spineBotX, spineBotY,
            leftOuterBotX, leftOuterBotY
        )
        val pageW = 420
        val pageH = 540
        val srcCorners = floatArrayOf(0f, 0f, pageW.toFloat(), 0f, pageW.toFloat(), pageH.toFloat(), 0f, pageH.toFloat())

        val leftBmp = Bitmap.createBitmap(pageW, pageH, Bitmap.Config.ARGB_8888)
        val leftCanvas = Canvas(leftBmp)
        leftCanvas.drawColor(Color.rgb(249, 246, 238))

        // Architectural Swiss Monograph layout on Left Page (chapter number, geometric golden-ratio spiral diagram, grid)
        val inkDark = Color.rgb(20, 24, 34)
        val pad = 34f
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 2f
            color = Color.argb(65, 20, 24, 34)
        }
        leftCanvas.drawLine(pad, 72f, pageW - pad, 72f, rulePaint)
        leftCanvas.drawLine(pad, pageH - 68f, pageW - pad, pageH - 68f, rulePaint)

        val chapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = 18f
            color = accentColor
        }
        leftCanvas.drawText("MONOGRAPH // CH. 01", pad, 52f, chapPaint)

        val bigNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("serif", Typeface.BOLD)
            textSize = 112f
            color = inkDark
        }
        leftCanvas.drawText("01", pad, 188f, bigNumPaint)

        // Geometric Bauhaus / Physics Vector Diagram on Left Page
        val diagRect = RectF(pad, 225f, pageW - pad, pageH - 96f)
        leftCanvas.drawRect(diagRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(239, 234, 223) })
        val dCx = diagRect.centerX()
        val dCy = diagRect.centerY()
        val dR = min(diagRect.width(), diagRect.height()) * 0.36f
        val accentStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = accentColor
        }
        leftCanvas.drawCircle(dCx, dCy, dR, accentStroke)
        leftCanvas.drawLine(diagRect.left + 20f, dCy, diagRect.right - 20f, dCy, rulePaint)
        leftCanvas.drawLine(dCx, diagRect.top + 20f, dCx, diagRect.bottom - 20f, rulePaint)
        // Sine wave curve across the diagram
        val wavePath = Path()
        for (s in 0..40) {
            val t = s / 40f
            val wx = diagRect.left + 24f + (diagRect.width() - 48f) * t
            val wy = dCy - sin(t * Math.PI * 2.0).toFloat() * (dR * 0.72f)
            if (s == 0) wavePath.moveTo(wx, wy) else wavePath.lineTo(wx, wy)
        }
        leftCanvas.drawPath(wavePath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4.5f
            color = inkDark
        })

        // Spine gutter shadow on right side of left page
        val leftSpineShade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                pageW * 0.76f, 0f, pageW.toFloat(), 0f,
                intArrayOf(Color.TRANSPARENT, Color.argb(85, 10, 12, 18)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        leftCanvas.drawRect(0f, 0f, pageW.toFloat(), pageH.toFloat(), leftSpineShade)

        val leftMatrix = Matrix()
        if (leftMatrix.setPolyToPoly(srcCorners, 0, leftQuad, 0, 4)) {
            canvas.save()
            canvas.concat(leftMatrix)
            canvas.drawBitmap(leftBmp, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }
        leftBmp.recycle()

        // 3. Right Isometric Page (Full-Bleed Color Plate / User Photo Spread)
        val rightQuad = floatArrayOf(
            spineTopX, spineTopY,
            rightOuterTopX, rightOuterTopY,
            rightOuterBotX, rightOuterBotY,
            spineBotX, spineBotY
        )
        val rightBmp = Bitmap.createBitmap(pageW, pageH, Bitmap.Config.ARGB_8888)
        val rightCanvas = Canvas(rightBmp)
        rightCanvas.drawColor(Color.rgb(252, 249, 242))

        val plateRect = RectF(24f, 24f, pageW - 24f, pageH - 64f)
        if (primaryPhoto != null && !primaryPhoto.isRecycled) {
            val adj = doc.slotAdjust(0)
            drawCrop(rightCanvas, primaryPhoto, plateRect, adj.zoom.coerceIn(1f, 3.5f), adj.focusX, adj.focusY)
        } else {
            drawGenerativeCoverArtwork(
                canvas = rightCanvas,
                dest = plateRect,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                deepColor = deepColor,
                variant = 1
            )
        }
        rightCanvas.drawText("FIG. 02 // FULL COLOR PLATE", 26f, pageH - 26f, chapPaint)

        // Spine gutter shadow on left side of right page
        val rightSpineShade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, pageW * 0.22f, 0f,
                intArrayOf(Color.argb(95, 10, 12, 18), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        rightCanvas.drawRect(0f, 0f, pageW.toFloat(), pageH.toFloat(), rightSpineShade)

        val rightMatrix = Matrix()
        if (rightMatrix.setPolyToPoly(srcCorners, 0, rightQuad, 0, 4)) {
            canvas.save()
            canvas.concat(rightMatrix)
            canvas.drawBitmap(rightBmp, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }
        rightBmp.recycle()

        // 4. Metallic Twin-Loop Wire-O Spiral Binding Rings along the center spine
        val ringCount = 11
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = max(2.6f, unit * 0.0042f)
            color = Color.rgb(220, 226, 236)
        }
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(22, 26, 36) }
        val ringW = unit * 0.018f
        val holeR = max(2.2f, unit * 0.0035f)
        for (i in 0 until ringCount) {
            val t = (i + 0.6f) / (ringCount + 0.2f)
            val sx = spineTopX + (spineBotX - spineTopX) * t
            val sy = spineTopY + (spineBotY - spineTopY) * t
            canvas.drawCircle(sx - ringW, sy + unit * 0.002f, holeR, holePaint)
            canvas.drawCircle(sx + ringW, sy - unit * 0.002f, holeR, holePaint)
            canvas.drawLine(sx - ringW, sy + unit * 0.002f, sx + ringW, sy - unit * 0.002f, ringPaint)
        }

        // 5. Floating Translucent Vellum / Acrylic Callout Sheet hovering above the right page!
        val floatQuad = floatArrayOf(
            rect.left + rect.width() * 0.48f, rect.top + rect.height() * 0.04f,
            rect.left + rect.width() * 0.95f, rect.top + rect.height() * 0.01f,
            rect.left + rect.width() * 0.93f, rect.top + rect.height() * 0.46f,
            rect.left + rect.width() * 0.46f, rect.top + rect.height() * 0.49f
        )
        val floatPath = Path().apply {
            moveTo(floatQuad[0], floatQuad[1])
            lineTo(floatQuad[2], floatQuad[3])
            lineTo(floatQuad[4], floatQuad[5])
            lineTo(floatQuad[6], floatQuad[7])
            close()
        }
        if (shadowStrength > 0.04f) {
            val fShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (145 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(12f, unit * 0.022f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(-unit * 0.012f, unit * 0.026f)
            canvas.drawPath(floatPath, fShadow)
            canvas.restore()
        }
        val vellumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                floatQuad[0], floatQuad[1], floatQuad[4], floatQuad[5],
                intArrayOf(
                    withAlpha(accentColor, 215),
                    withAlpha(blend(deepColor, accentColor, 0.55f), 205)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(floatPath, vellumPaint)
        canvas.drawPath(
            floatPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.8f, unit * 0.0028f)
                color = withAlpha(glowColor, 235)
            }
        )
    }

    // ============================================================================================
    // 14. SPATIAL GLASS ORBIT ("3D Social Ecosystem Hub") — replaces Follow us (mkt-follow)
    // ============================================================================================

    fun drawSpatialGlassOrbit(
        context: Context,
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        brand: PostBrand,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        isLightBase: Boolean,
        unit: Float
    ) {
        val panelFactor = (doc.panelOpacity.coerceIn(0, 100) / 100f).coerceAtLeast(0.25f)
        val shadowStrength = doc.sceneShadowStrength.coerceIn(0f, 1f)

        val cx = rect.centerX()
        val cy = rect.centerY()
        val rx = rect.width() * 0.44f
        val ry = rect.height() * 0.36f

        // 1. Central Volumetric Hub Core & Tilted 3D Orbital Rings
        val coreGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, max(rx, ry) * 0.85f,
                intArrayOf(
                    withAlpha(glowColor, (150 * panelFactor).roundToInt()),
                    withAlpha(accentColor, (65 * panelFactor).roundToInt()),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, max(rx, ry) * 0.85f, coreGlow)

        // Tilted 3D elliptical orbital rings (-14 deg and +18 deg)
        val orbitPaint1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, unit * 0.003f)
            shader = LinearGradient(
                cx - rx, cy - ry, cx + rx, cy + ry,
                intArrayOf(withAlpha(glowColor, 210), withAlpha(accentColor, 55), withAlpha(glowColor, 225)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.save()
        canvas.rotate(-14f, cx, cy)
        canvas.drawOval(RectF(cx - rx, cy - ry * 0.62f, cx + rx, cy + ry * 0.62f), orbitPaint1)
        canvas.restore()

        val orbitPaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.4f, unit * 0.002f)
            color = withAlpha(accentColor, 120)
            pathEffect = DashPathEffect(floatArrayOf(unit * 0.018f, unit * 0.012f), 0f)
        }
        canvas.save()
        canvas.rotate(16f, cx, cy)
        canvas.drawOval(RectF(cx - rx * 0.88f, cy - ry * 0.78f, cx + rx * 0.88f, cy + ry * 0.78f), orbitPaint2)
        canvas.restore()

        // 2. Center Illuminated Brand Emblem Sphere
        val coreR = min(rect.width(), rect.height()) * 0.125f
        if (shadowStrength > 0.04f) {
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (185 * shadowStrength).roundToInt())
                maskFilter = BlurMaskFilter(max(14f, unit * 0.024f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawCircle(cx, cy + unit * 0.016f, coreR * 1.05f, sp)
        }
        val spherePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - coreR * 0.3f, cy - coreR * 0.3f, coreR * 1.35f,
                intArrayOf(Color.WHITE, glowColor, accentColor, deepColor),
                floatArrayOf(0f, 0.25f, 0.68f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, coreR, spherePaint)

        val hubLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = (coreR * 0.38f).coerceIn(11f, 22f)
            color = darkColor
        }
        val hubText = "HUB"
        val hFm = hubLabelPaint.fontMetrics
        canvas.drawText(
            hubText,
            cx - hubLabelPaint.measureText(hubText) * 0.5f,
            cy - (hFm.ascent + hFm.descent) * 0.5f,
            hubLabelPaint
        )

        // 3. 4 Spatial Glassmorphic Social Satellite Capsules Arranged in 3D Orbit around the Hub!
        val rawItems = brand.footerItems.filter { it.label.isNotBlank() }.ifEmpty { PostBrand().footerItems }
        val items = rawItems.take(4)
        val tfBold = PostFonts.get(context, PostFont.BOLD, "Follow", doc, null)
        val tfReg = PostFonts.get(context, PostFont.REGULAR, "Follow", doc, null)

        val pillW = rect.width() * 0.44f
        val pillH = (rect.height() * 0.23f).coerceIn(unit * 0.078f, unit * 0.118f)
        val pillR = pillH * 0.34f

        // 4 orbital quadrant node positions (Top-Left, Top-Right, Bottom-Left, Bottom-Right)
        val nodeCenters = listOf(
            Triple(rect.left + pillW * 0.52f, rect.top + pillH * 0.62f, -3.5f),
            Triple(rect.right - pillW * 0.52f, rect.top + pillH * 0.56f, 3.2f),
            Triple(rect.left + pillW * 0.50f, rect.bottom - pillH * 0.56f, 2.8f),
            Triple(rect.right - pillW * 0.50f, rect.bottom - pillH * 0.62f, -3.0f)
        )

        val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(1.6f, unit * 0.0024f)
            color = withAlpha(glowColor, 135)
        }

        items.forEachIndexed { idx, item ->
            val (nx, ny, tiltDeg) = nodeCenters[idx % nodeCenters.size]

            // Glowing fiber-optic tether connecting central hub sphere to satellite capsule
            canvas.drawLine(cx, cy, nx, ny, beamPaint)

            canvas.save()
            canvas.rotate(tiltDeg, nx, ny)
            val cardRect = RectF(nx - pillW * 0.5f, ny - pillH * 0.5f, nx + pillW * 0.5f, ny + pillH * 0.5f)

            if (shadowStrength > 0.04f) {
                val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(Color.BLACK, (175 * shadowStrength * panelFactor).roundToInt())
                    maskFilter = BlurMaskFilter(max(12f, unit * 0.020f), BlurMaskFilter.Blur.NORMAL)
                }
                canvas.save()
                canvas.translate(0f, unit * 0.014f)
                canvas.drawRoundRect(cardRect, pillR, pillR, sp)
                canvas.restore()
            }

            // Spatial VisionOS Frosted Glass Capsule Fill
            val glassFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
                    intArrayOf(
                        withAlpha(if (isLightBase) Color.WHITE else blend(deepColor, Color.WHITE, 0.18f), (235 * panelFactor).roundToInt()),
                        withAlpha(if (isLightBase) Color.rgb(240, 244, 252) else blend(darkColor, accentColor, 0.22f), (220 * panelFactor).roundToInt())
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(cardRect, pillR, pillR, glassFill)

            // Specular VisionOS Glass Rim
            val glassBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.8f, unit * 0.0025f)
                shader = LinearGradient(
                    cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
                    intArrayOf(withAlpha(Color.WHITE, 210), withAlpha(accentColor, 175)),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(cardRect, pillR, pillR, glassBorder)

            // Official Platform Badge Icon inside left of spatial capsule
            val iconD = pillH * 0.58f
            val iconCx = cardRect.left + pillH * 0.52f
            val iconCy = cardRect.centerY()
            val customCol = runCatching { if (!item.colorHex.isNullOrBlank()) Color.parseColor(item.colorHex) else null }.getOrNull()
            val official = PostIcons.officialColor(item.kind)
            val badgeFill = customCol ?: official ?: accentColor
            PostIcons.drawBadge(
                canvas = canvas,
                kind = item.kind,
                cx = iconCx,
                cy = iconCy,
                d = iconD,
                fill = badgeFill,
                glyph = Color.WHITE,
                ring = lightColor,
                instaGradient = customCol == null && item.kind == "instagram"
            )

            // Platform Title & Handle inside capsule (clipped cleanly to capsule width)
            val textX = cardRect.left + pillH * 0.92f
            val maxTextW = (cardRect.right - textX - unit * 0.016f).coerceAtLeast(24f)

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tfBold
                textSize = (pillH * 0.27f).coerceIn(13f, 26f)
                color = if (isLightBase) darkColor else lightColor
            }
            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tfReg
                textSize = (pillH * 0.21f).coerceIn(11f, 21f)
                color = accentColor
            }

            canvas.save()
            canvas.clipRect(textX, cardRect.top, cardRect.right - unit * 0.012f, cardRect.bottom)
            canvas.drawText(PostIcons.title(item.kind), textX, cardRect.centerY() - titlePaint.textSize * 0.18f, titlePaint)
            val rawHandle = item.label.ifBlank { "@wisdom_tower" }
            val fittedHandle = android.text.TextUtils.ellipsize(rawHandle, subPaint, maxTextW, android.text.TextUtils.TruncateAt.END).toString()
            canvas.drawText(fittedHandle, textX, cardRect.centerY() + subPaint.textSize * 0.95f, subPaint)
            canvas.restore()

            canvas.restore()
        }
    }

    // ============================================================================================
    // 15. SPLIT-FLAP AIRPORT SOLARI BOARD ("Mechanical Flip Countdown") — replaces Countdown alert (mkt-countdown)
    // ============================================================================================

    fun drawSolariSplitFlapBoard(
        context: Context,
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        isLightBase: Boolean,
        unit: Float
    ) {
        val panelFactor = (doc.panelOpacity.coerceIn(0, 100) / 100f).coerceAtLeast(0.25f)
        val shadowStrength = doc.sceneShadowStrength.coerceIn(0f, 1f)

        val housingCorner = max(14f, unit * 0.022f)

        // 1. Cast drop shadow beneath the mechanical Solari Departure Board Housing
        if (shadowStrength > 0.04f) {
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (195 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(18f, unit * 0.032f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(0f, unit * 0.022f)
            canvas.drawRoundRect(rect, housingCorner, housingCorner, sp)
            canvas.restore()
        }

        // 2. Anodized Brushed Steel Outer Solari Board Frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(
                    Color.rgb(28, 33, 45),
                    Color.rgb(14, 17, 24),
                    Color.rgb(22, 26, 36)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, housingCorner, housingCorner, framePaint)

        // Corner hex rivets on the metal Solari chassis
        val rivetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(92, 102, 120) }
        val rOff = unit * 0.020f
        val rRad = max(3f, unit * 0.0045f)
        canvas.drawCircle(rect.left + rOff, rect.top + rOff, rRad, rivetPaint)
        canvas.drawCircle(rect.right - rOff, rect.top + rOff, rRad, rivetPaint)
        canvas.drawCircle(rect.left + rOff, rect.bottom - rOff, rRad, rivetPaint)
        canvas.drawCircle(rect.right - rOff, rect.bottom - rOff, rRad, rivetPaint)

        // Top departure board status LED header strip
        val ledPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            maskFilter = BlurMaskFilter(max(4f, unit * 0.006f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawCircle(rect.left + rOff * 2.2f, rect.top + rOff * 1.05f, rRad * 1.15f, ledPaint)
        canvas.drawCircle(rect.left + rOff * 2.2f, rect.top + rOff * 1.05f, rRad * 0.8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = glowColor })

        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = max(10f, unit * 0.0135f)
            color = withAlpha(glowColor, 210)
        }
        canvas.drawText(
            "SOLARI // DEPARTURE GATE · FINAL CALL",
            rect.left + rOff * 3.1f,
            rect.top + rOff * 1.05f + headerTextPaint.textSize * 0.35f,
            headerTextPaint
        )

        // 3. Split-Flap Mechanical Digit Bays (draws each character of NUMBER in its own 3D split-flap mechanical module!)
        val rawNum = (doc.texts[PostSlots.NUMBER] ?: "03").trim().ifEmpty { "03" }.uppercase()
        val chars = if (rawNum.length == 1) listOf('0', rawNum[0]) else rawNum.take(4).toList()

        val bayTop = rect.top + rect.height() * 0.14f
        val bayBot = rect.top + rect.height() * 0.77f
        val bayPadX = rect.width() * 0.07f
        val gap = rect.width() * 0.035f
        val totalBayW = rect.width() - bayPadX * 2f
        val cardW = (totalBayW - gap * (chars.size - 1)) / chars.size.toFloat()
        val cardH = bayBot - bayTop
        val cardCorner = max(8f, unit * 0.014f)

        val tfCondensed = PostFonts.get(context, PostFont.CONDENSED, rawNum, doc, null)
        val digitPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfCondensed
            textSize = min(cardH * 0.78f, cardW * 1.18f)
            color = accentColor
        }
        val dFm = digitPaint.fontMetrics

        chars.forEachIndexed { idx, ch ->
            val cLeft = rect.left + bayPadX + idx * (cardW + gap)
            val cRight = cLeft + cardW
            val cRect = RectF(cLeft, bayTop, cRight, bayBot)
            val midY = cRect.centerY()

            // Recessed mechanical bay well
            canvas.drawRoundRect(
                RectF(cRect).apply { inset(-unit * 0.005f, -unit * 0.005f) },
                cardCorner * 1.15f, cardCorner * 1.15f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(6, 8, 12) }
            )

            // Top Half Flap (angled slightly in mid-flip with warm overhead highlight)
            val topHalfRect = RectF(cLeft, bayTop, cRight, midY - unit * 0.002f)
            val topFlapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cLeft, bayTop, cLeft, midY,
                    intArrayOf(Color.rgb(34, 40, 54), Color.rgb(20, 24, 34)),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(topHalfRect, cardCorner, cardCorner, topFlapPaint)

            // Bottom Half Flap (angled leaf catching warm rim light)
            val botHalfRect = RectF(cLeft, midY + unit * 0.002f, cRight, bayBot)
            val botFlapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cLeft, midY, cLeft, bayBot,
                    intArrayOf(Color.rgb(16, 19, 28), Color.rgb(28, 33, 46)),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(botHalfRect, cardCorner, cardCorner, botFlapPaint)

            // Draw the Digit split across the Upper and Lower mechanical flaps!
            val chStr = ch.toString()
            val chW = digitPaint.measureText(chStr)
            val textX = cRect.centerX() - chW * 0.5f
            val baseline = cRect.centerY() - (dFm.ascent + dFm.descent) * 0.5f

            // Upper flap digit half
            canvas.save()
            canvas.clipRect(topHalfRect)
            digitPaint.color = glowColor
            canvas.drawText(chStr, textX, baseline, digitPaint)
            canvas.restore()

            // Lower flap digit half (slightly deeper warm amber tone for 3D leaf realism)
            canvas.save()
            canvas.clipRect(botHalfRect)
            digitPaint.color = accentColor
            canvas.drawText(chStr, textX, baseline, digitPaint)
            canvas.restore()

            // Center Mechanical Split-Flap Hinge Rod & Metallic Left/Right Hinge Pins
            val hingeGapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = max(3f, unit * 0.005f)
                color = Color.rgb(5, 7, 11)
            }
            canvas.drawLine(cLeft, midY, cRight, midY, hingeGapPaint)

            val pinW = max(5f, unit * 0.008f)
            val pinH = max(12f, unit * 0.018f)
            val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(175, 184, 200) }
            canvas.drawRoundRect(RectF(cLeft - pinW * 0.3f, midY - pinH * 0.5f, cLeft + pinW, midY + pinH * 0.5f), 2f, 2f, pinPaint)
            canvas.drawRoundRect(RectF(cRight - pinW, midY - pinH * 0.5f, cRight + pinW * 0.3f, midY + pinH * 0.5f), 2f, 2f, pinPaint)

            // Specular border around each flap bay
            canvas.drawRoundRect(
                cRect, cardCorner, cardCorner,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = max(1.5f, unit * 0.0022f)
                    color = withAlpha(accentColor, 140)
                }
            )
        }

        // 4. Lower Mechanical Sub-Flap Strip for the WORD slot ("DAYS LEFT" / "HOURS LEFT")
        val subTop = rect.top + rect.height() * 0.81f
        val subBot = rect.bottom - rect.height() * 0.05f
        val subRect = RectF(rect.left + bayPadX, subTop, rect.right - bayPadX, subBot)
        val subR = (subBot - subTop) * 0.32f
        canvas.drawRoundRect(
            subRect, subR, subR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        )
        // Center horizontal split-flap seam across the sub-flap pill too
        canvas.drawLine(
            subRect.left, subRect.centerY(), subRect.right, subRect.centerY(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = max(1.2f, unit * 0.0018f)
                color = Color.argb(75, 0, 0, 0)
            }
        )

        // Outer metallic bezel around the Solari board
        canvas.drawRoundRect(
            rect, housingCorner, housingCorner,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(2.2f, unit * 0.0032f)
                color = withAlpha(accentColor, 200)
            }
        )
    }

    // ============================================================================================
    // 16. 3D COLLECTOR'S SLIPCASE & PULL-OUT FOIL CARDS — replaces 3D Study Kit Box (mkt-floating-hero)
    // ============================================================================================

    fun drawCollectorSlipcaseFoil(
        canvas: Canvas,
        rect: RectF,
        doc: PostDoc,
        photos: List<Bitmap?>,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        lightColor: Int,
        darkColor: Int,
        deepColor: Int,
        isLightBase: Boolean,
        unit: Float
    ) {
        val panelFactor = (doc.panelOpacity.coerceIn(0, 100) / 100f).coerceAtLeast(0.25f)
        val shadowStrength = doc.sceneShadowStrength.coerceIn(0f, 1f)

        val p0 = photos.getOrNull(0)
        val p1 = photos.getOrNull(1) ?: p0
        val p2 = photos.getOrNull(2) ?: p0

        val w = rect.width()
        val h = rect.height()

        // 1. Floor Spotlight Pool beneath the Collector's Slipcase Monolith
        val poolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                rect.centerX(), rect.bottom - h * 0.12f, w * 0.48f,
                intArrayOf(
                    withAlpha(glowColor, (125 * panelFactor).roundToInt()),
                    withAlpha(accentColor, (45 * panelFactor).roundToInt()),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(
            RectF(rect.left + w * 0.08f, rect.bottom - h * 0.24f, rect.right - w * 0.08f, rect.bottom - h * 0.02f),
            poolPaint
        )

        // 2. Two Gold-Foil-Edged Collector Plates sliding out from the right of the slipcase!
        val cardW = 420
        val cardH = 540
        val cardCorners = floatArrayOf(0f, 0f, cardW.toFloat(), 0f, cardW.toFloat(), cardH.toFloat(), 0f, cardH.toFloat())

        val rearCardQuad = floatArrayOf(
            rect.left + w * 0.54f, rect.top + h * 0.20f,
            rect.left + w * 0.93f, rect.top + h * 0.27f,
            rect.left + w * 0.89f, rect.bottom - h * 0.12f,
            rect.left + w * 0.50f, rect.bottom - h * 0.17f
        )
        val frontCardQuad = floatArrayOf(
            rect.left + w * 0.42f, rect.top + h * 0.14f,
            rect.left + w * 0.82f, rect.top + h * 0.19f,
            rect.left + w * 0.79f, rect.bottom - h * 0.10f,
            rect.left + w * 0.40f, rect.bottom - h * 0.13f
        )

        val pullCards = listOf(
            Triple(rearCardQuad, p2, 2),
            Triple(frontCardQuad, p1, 1)
        )

        for ((cIdx, cardSpec) in pullCards.withIndex()) {
            val (q, bmp, slotIdx) = cardSpec
            val cPath = Path().apply {
                moveTo(q[0], q[1])
                lineTo(q[2], q[3])
                lineTo(q[4], q[5])
                lineTo(q[6], q[7])
                close()
            }

            if (shadowStrength > 0.04f) {
                val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(Color.BLACK, (185 * shadowStrength * panelFactor).roundToInt())
                    maskFilter = BlurMaskFilter(max(14f, unit * 0.024f), BlurMaskFilter.Blur.NORMAL)
                }
                canvas.save()
                canvas.translate(unit * 0.010f, unit * 0.018f)
                canvas.drawPath(cPath, sp)
                canvas.restore()
            }

            val cBmp = Bitmap.createBitmap(cardW, cardH, Bitmap.Config.ARGB_8888)
            val cCanvas = Canvas(cBmp)
            val fullRect = RectF(0f, 0f, cardW.toFloat(), cardH.toFloat())

            // Luxury collector plate frame (obsidian border + gold foil inner rule + full-bleed artwork)
            cCanvas.drawColor(Color.rgb(14, 17, 25))
            val innerArt = RectF(18f, 54f, cardW - 18f, cardH - 22f)
            if (bmp != null && !bmp.isRecycled) {
                val adj = doc.slotAdjust(slotIdx)
                val zoomVar = if (bmp === p0) (adj.zoom * (1.15f + cIdx * 0.1f)) else adj.zoom
                drawCrop(cCanvas, bmp, innerArt, zoomVar.coerceIn(1f, 3.5f), adj.focusX, adj.focusY)
            } else {
                drawGenerativeCoverArtwork(
                    canvas = cCanvas,
                    dest = innerArt,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    glowColor = glowColor,
                    darkColor = darkColor,
                    deepColor = deepColor,
                    variant = cIdx + 1
                )
            }

            // Gold foil header stamp on each pull-out collector card
            val foilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
                textSize = 17f
                color = glowColor
            }
            cCanvas.drawText(if (cIdx == 1) "PLATE // 01 · ARCHIVE" else "PLATE // 02 · BONUS", 20f, 36f, foilPaint)

            val matrix = Matrix()
            if (matrix.setPolyToPoly(cardCorners, 0, q, 0, 4)) {
                canvas.save()
                canvas.concat(matrix)
                canvas.drawBitmap(cBmp, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                canvas.restore()
            }
            cBmp.recycle()

            // Metallic gold-foil edge rim on each pull-out card
            val foilRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(2.2f, unit * 0.0032f)
                shader = LinearGradient(
                    q[0], q[1], q[4], q[5],
                    intArrayOf(Color.WHITE, glowColor, accentColor),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(cPath, foilRim)
        }

        // 3. Rigid Linen-Wrapped 3D Collector's Slipcase Monolith on the Left
        val spineLeftX = rect.left + w * 0.07f
        val spineRightX = rect.left + w * 0.16f
        val coverRightX = rect.left + w * 0.56f

        val spineOuterTopY = rect.top + h * 0.13f
        val spineOuterBotY = rect.bottom - h * 0.11f
        val hingeTopY = rect.top + h * 0.07f
        val hingeBotY = rect.bottom - h * 0.07f
        val coverRightTopY = rect.top + h * 0.12f
        val coverRightBotY = rect.bottom - h * 0.10f

        val coverQuad = floatArrayOf(
            spineRightX, hingeTopY,
            coverRightX, coverRightTopY,
            coverRightX, coverRightBotY,
            spineRightX, hingeBotY
        )
        val coverPath = Path().apply {
            moveTo(coverQuad[0], coverQuad[1])
            lineTo(coverQuad[2], coverQuad[3])
            lineTo(coverQuad[4], coverQuad[5])
            lineTo(coverQuad[6], coverQuad[7])
            close()
        }
        val spinePath = Path().apply {
            moveTo(spineLeftX, spineOuterTopY)
            lineTo(spineRightX, hingeTopY)
            lineTo(spineRightX, hingeBotY)
            lineTo(spineLeftX, spineOuterBotY)
            close()
        }

        // Cast shadow from the rigid slipcase box onto the emerging pull-out cards
        if (shadowStrength > 0.04f) {
            val boxShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (210 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(16f, unit * 0.028f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(unit * 0.016f, unit * 0.022f)
            canvas.drawPath(coverPath, boxShadow)
            canvas.restore()
        }

        // Draw 3D Slipcase Spine with vertical gold-foil stamped title
        val spinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                spineLeftX, hingeTopY, spineRightX, hingeBotY,
                intArrayOf(
                    blend(deepColor, accentColor, 0.38f),
                    blend(darkColor, deepColor, 0.5f),
                    Color.rgb(10, 13, 20)
                ),
                floatArrayOf(0f, 0.6f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(spinePath, spinePaint)

        // Vertical foil text along the 3D slipcase spine
        val spineCx = (spineLeftX + spineRightX) * 0.5f
        val spineCy = (hingeTopY + hingeBotY) * 0.5f
        canvas.save()
        canvas.rotate(-90f, spineCx, spineCy)
        val spineTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = ((spineRightX - spineLeftX) * 0.28f).coerceIn(10f, 18f)
            color = glowColor
        }
        val sText = "COLLECTOR'S EDITION // VOL. I"
        val sFm = spineTextPaint.fontMetrics
        canvas.drawText(
            sText,
            spineCx - spineTextPaint.measureText(sText) * 0.5f,
            spineCy - (sFm.ascent + sFm.descent) * 0.5f,
            spineTextPaint
        )
        canvas.restore()

        // Draw 3D Slipcase Front Cover via Homography
        val boxW = 480
        val boxH = 620
        val boxBmp = Bitmap.createBitmap(boxW, boxH, Bitmap.Config.ARGB_8888)
        val boxCanvas = Canvas(boxBmp)
        val boxRect = RectF(0f, 0f, boxW.toFloat(), boxH.toFloat())

        if (p0 != null && !p0.isRecycled) {
            val adj0 = doc.slotAdjust(0)
            drawCrop(boxCanvas, p0, boxRect, adj0.zoom.coerceIn(1f, 3.5f), adj0.focusX, adj0.focusY)
        } else {
            drawGenerativeCoverArtwork(
                canvas = boxCanvas,
                dest = boxRect,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                deepColor = deepColor,
                variant = 0
            )
        }

        // Embossed gold-foil double border & collector's crest inside the slipcase cover
        val foilBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = withAlpha(glowColor, 220)
        }
        boxCanvas.drawRect(RectF(22f, 22f, boxW - 22f, boxH - 22f), foilBorder)

        // Diagonal studio light reflection on the slipcase cover
        val coverSheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, boxW.toFloat(), boxH * 0.65f,
                intArrayOf(withAlpha(Color.WHITE, 60), withAlpha(Color.WHITE, 12), Color.TRANSPARENT),
                floatArrayOf(0f, 0.48f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        boxCanvas.drawRect(boxRect, coverSheen)

        val boxCorners = floatArrayOf(0f, 0f, boxW.toFloat(), 0f, boxW.toFloat(), boxH.toFloat(), 0f, boxH.toFloat())
        val boxMatrix = Matrix()
        if (boxMatrix.setPolyToPoly(boxCorners, 0, coverQuad, 0, 4)) {
            canvas.save()
            canvas.concat(boxMatrix)
            canvas.drawBitmap(boxBmp, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }
        boxBmp.recycle()

        // Crisp illuminated spine crease & outer slipcase rim
        val creasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.2f, unit * 0.0032f)
            color = withAlpha(glowColor, 230)
        }
        canvas.drawPath(coverPath, creasePaint)
        canvas.drawPath(spinePath, creasePaint)
    }
}
