package com.wisdomtower.post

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
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Out-of-the-Box Pro Graphic Designer Poster Kit — Batch 5 (Templates 6–10):
 * 6. Offset Slice Displacement ("Kinetic Shutter Cut") — replaces Three-strip photo (photo-triptych)
 * 7. Chiaroscuro Rim-Light Reveal ("Submerged Silhouette") — replaces Rising Mist (photo-cornerpeel)
 * 8. Chromatic Lenticular Louvers ("Refracted Glass Typography") — replaces Glass Prism Slice (photo-magazine)
 * 9. Brutalist Risograph Cut-and-Paste ("Underground Street Poster") — replaces Torn-Edge Zine Collage (info-definition)
 * 10. Censored Redaction Tape & UV Ink ("Classified Truth Reveal") — replaces Strike and Reveal (info-strikereveal)
 */
object PostEditorialKitBatch5 {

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

    private fun drawGenerativePortraitPoster(
        canvas: Canvas,
        dest: RectF,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        deepColor: Int
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                dest.left, dest.top, dest.right, dest.bottom,
                intArrayOf(
                    blend(deepColor, accentColor, 0.30f),
                    blend(darkColor, secondaryColor, 0.22f),
                    darkColor
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(dest, bgPaint)

        val cx = dest.centerX()
        val cy = dest.top + dest.height() * 0.44f
        val r = min(dest.width(), dest.height()) * 0.36f

        // Warm studio halo behind subject silhouette
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, r * 1.55f,
                intArrayOf(withAlpha(glowColor, 225), withAlpha(accentColor, 120), Color.TRANSPARENT),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, r * 1.55f, haloPaint)

        // Sculptural editorial bust & architectural monolith rings
        val bustPath = Path().apply {
            val shW = r * 1.15f
            moveTo(cx - shW, dest.bottom)
            cubicTo(
                cx - shW * 0.95f, cy + r * 0.35f,
                cx + shW * 0.95f, cy + r * 0.35f,
                cx + shW, dest.bottom
            )
            close()
        }
        val bustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx - r, cy, cx + r, dest.bottom,
                intArrayOf(blend(darkColor, glowColor, 0.28f), darkColor),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(bustPath, bustPaint)

        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx - r * 0.45f, cy - r * 0.65f, cx + r * 0.45f, cy + r * 0.25f,
                intArrayOf(glowColor, accentColor, deepColor),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy - r * 0.22f, r * 0.46f, headPaint)

        // Precision diagonal studio light beam across the generative canvas
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, dest.width() * 0.005f)
            color = withAlpha(Color.WHITE, 125)
        }
        canvas.drawCircle(cx, cy - r * 0.22f, r * 0.72f, ringPaint)
    }

    // ============================================================================================
    // 6. OFFSET SLICE DISPLACEMENT ("Kinetic Shutter Cut") — replaces Three-strip photo (photo-triptych)
    // ============================================================================================

    fun drawOffsetSliceShutter(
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

        // 1. Prepare a unified master source canvas so all 5 diagonal shutter slices share one continuous photograph!
        val srcW = 680
        val srcH = (680f * (rect.height() / rect.width().coerceAtLeast(1f))).roundToInt().coerceIn(380, 960)
        val masterBmp = Bitmap.createBitmap(srcW, srcH, Bitmap.Config.ARGB_8888)
        val masterCanvas = Canvas(masterBmp)
        val masterRect = RectF(0f, 0f, srcW.toFloat(), srcH.toFloat())

        if (primaryPhoto != null && !primaryPhoto.isRecycled) {
            val adj = doc.slotAdjust(0)
            drawCrop(
                canvas = masterCanvas,
                bmp = primaryPhoto,
                dest = masterRect,
                zoom = adj.zoom.coerceIn(1f, 3.5f),
                focusX = adj.focusX.coerceIn(0f, 1f),
                focusY = adj.focusY.coerceIn(0f, 1f)
            )
        } else {
            drawGenerativePortraitPoster(
                canvas = masterCanvas,
                dest = masterRect,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                deepColor = deepColor
            )
        }

        // Architectural background registration grid behind the displaced shutter blades
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(1f, unit * 0.0014f)
            color = withAlpha(if (isLightBase) darkColor else glowColor, (42 * panelFactor).roundToInt())
        }
        val pad = unit * 0.015f
        canvas.drawLine(rect.left, rect.centerY(), rect.right, rect.centerY(), gridPaint)
        canvas.drawLine(rect.centerX(), rect.top, rect.centerX(), rect.bottom, gridPaint)

        // 2. Define 5 Diagonal Mechanical Camera-Shutter Slices (-14 deg shear) with kinetic displacement offsets
        val sliceCount = 5
        val slantX = rect.height() * 0.17f
        val innerW = rect.width() - slantX * 0.65f
        val baseLeft = rect.left + slantX * 0.32f
        val sliceStep = innerW / sliceCount.toFloat()
        val gap = max(3f, unit * 0.0045f)

        // Staggered kinetic displacement along the diagonal cut axis (dx, dy) + exposure/chromatic treatment
        val sliceOffsets = listOf(
            Triple(-unit * 0.012f, unit * 0.026f, 0),  // Slice 0: down-left + duotone cyan/ink shadow
            Triple(unit * 0.008f, -unit * 0.018f, 1),  // Slice 1: up-right + crisp full color
            Triple(0f, 0f, 2),                         // Slice 2: center anchor hero slice (1.06x scale)
            Triple(-unit * 0.009f, unit * 0.022f, 1),  // Slice 3: down-left + full color
            Triple(unit * 0.014f, -unit * 0.028f, 3)   // Slice 4: up-right + warm amber highlight grade
        )

        val scaleX = rect.width() / srcW.toFloat()
        val scaleY = rect.height() / srcH.toFloat()

        for (i in 0 until sliceCount) {
            val (offX, offY, gradeMode) = sliceOffsets[i]
            val topX0 = baseLeft + i * sliceStep + gap * 0.5f
            val topX1 = baseLeft + (i + 1) * sliceStep - gap * 0.5f
            val botX0 = topX0 - slantX
            val botX1 = topX1 - slantX

            val sliceTop = rect.top + rect.height() * 0.05f + offY
            val sliceBot = rect.bottom - rect.height() * 0.05f + offY

            val slicePath = Path().apply {
                moveTo(topX0 + offX, sliceTop)
                lineTo(topX1 + offX, sliceTop)
                lineTo(botX1 + offX, sliceBot)
                lineTo(botX0 + offX, sliceBot)
                close()
            }

            // Deep 3D cast drop shadow so each displaced slice floats above its neighbor like cut acrylic!
            if (shadowStrength > 0.04f) {
                val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(Color.BLACK, (185 * shadowStrength * panelFactor).roundToInt())
                    maskFilter = BlurMaskFilter(max(12f, unit * 0.022f), BlurMaskFilter.Blur.NORMAL)
                }
                canvas.save()
                canvas.translate(unit * 0.010f, unit * 0.018f)
                canvas.drawPath(slicePath, sp)
                canvas.restore()
            }

            // Clip to the diagonal shutter blade and draw the displaced slice of the master photograph
            canvas.save()
            canvas.clipPath(slicePath)

            // Subtle physical slice offset in image-space (creates the authentic editorial "kinetic shutter" jump)
            val imgShiftX = offX * 1.45f
            val imgShiftY = offY * 1.45f
            val bmpMatrix = Matrix().apply {
                postScale(scaleX, scaleY)
                postTranslate(rect.left + imgShiftX, rect.top + imgShiftY)
            }

            val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            if (gradeMode == 0) {
                // High-contrast monochrome silver slice on outer-left blade
                val cm = ColorMatrix().apply { setSaturation(0.15f) }
                bmpPaint.colorFilter = ColorMatrixColorFilter(cm)
            }
            canvas.drawBitmap(masterBmp, bmpMatrix, bmpPaint)

            // Chromatic prism edge tint & glass specular sheen per slice
            if (gradeMode == 0) {
                canvas.drawRect(rect, Paint().apply { color = withAlpha(deepColor, 75) })
            } else if (gradeMode == 3) {
                canvas.drawRect(rect, Paint().apply { color = withAlpha(accentColor, 42) })
            }

            // Internal cast shadow from the left edge of each shutter cut
            val seamShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    topX0 + offX, sliceTop, topX0 + offX + sliceStep * 0.35f, sliceTop,
                    intArrayOf(withAlpha(Color.BLACK, 130), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(slicePath, seamShadow)

            // Diagonal glass highlight across the blade
            val bladeSheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    topX0 + offX, sliceTop, botX1 + offX, sliceBot,
                    intArrayOf(withAlpha(Color.WHITE, 52), Color.TRANSPARENT, withAlpha(glowColor, 28)),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(slicePath, bladeSheen)
            canvas.restore()

            // Crisp razor-cut glowing bevel along the diagonal slice edge
            val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.6f, unit * 0.0024f)
                shader = LinearGradient(
                    topX0 + offX, sliceTop, botX1 + offX, sliceBot,
                    intArrayOf(
                        if (i == 2) glowColor else withAlpha(Color.WHITE, 195),
                        withAlpha(accentColor, if (i == 2) 240 else 140),
                        withAlpha(Color.WHITE, 120)
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(slicePath, edgePaint)

            // Micro-monospace shutter index stamp on each blade ("S/01" .. "S/05")
            val indexPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
                textSize = max(9.5f, unit * 0.013f)
                color = if (i == 2) accentColor else withAlpha(if (isLightBase) darkColor else Color.WHITE, 175)
            }
            val labelX = topX0 + offX + unit * 0.008f
            val labelY = sliceTop - unit * 0.008f
            canvas.drawText("0${i + 1}", labelX, labelY, indexPaint)
        }

        // 3. Laser-cut diagonal kinetic vector line slicing across the entire shutter array
        val laserPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(2f, unit * 0.0028f)
            color = withAlpha(accentColor, 210)
            pathEffect = DashPathEffect(floatArrayOf(unit * 0.022f, unit * 0.010f), 0f)
        }
        canvas.drawLine(
            rect.left + pad,
            rect.top + rect.height() * 0.72f,
            rect.right - pad,
            rect.top + rect.height() * 0.28f,
            laserPaint
        )

        masterBmp.recycle()
    }

    // ============================================================================================
    // 7. CHIAROSCURO RIM-LIGHT REVEAL ("Submerged Silhouette / A24 Keyhole") — replaces Rising Mist (photo-cornerpeel)
    // ============================================================================================

    fun drawChiaroscuroRimReveal(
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
        isFrontPass: Boolean,
        w: Float,
        h: Float,
        unit: Float
    ) {
        val panelFactor = (doc.panelOpacity.coerceIn(0, 100) / 100f).coerceAtLeast(0.25f)
        val shadowStrength = doc.sceneShadowStrength.coerceIn(0f, 1f)

        val archCx = rect.centerX()
        val archTop = rect.top + rect.height() * 0.04f
        val archBot = rect.bottom
        val archW = rect.width() * 0.76f
        val archRect = RectF(archCx - archW * 0.5f, archTop, archCx + archW * 0.5f, archBot)
        val archRadius = archW * 0.5f

        val archPath = Path().apply {
            addRoundRect(
                archRect,
                floatArrayOf(archRadius, archRadius, archRadius, archRadius, 0f, 0f, 0f, 0f),
                Path.Direction.CW
            )
        }

        if (!isFrontPass) {
            // BACK PASS: Tenebrism / A24 Chiaroscuro Keyhole Arch + Volumetric God-Rays + Rim-Lit Subject Stage
            // 1. Intense rim-light eclipse corona spilling behind the monolithic arch doorway
            val coronaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    archCx, archTop + archW * 0.45f, archW * 0.82f,
                    intArrayOf(
                        withAlpha(glowColor, (240 * panelFactor).roundToInt()),
                        withAlpha(accentColor, (175 * panelFactor).roundToInt()),
                        withAlpha(secondaryColor, (65 * panelFactor).roundToInt()),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.42f, 0.74f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(archCx, archTop + archW * 0.45f, archW * 0.82f, coronaPaint)

            // 2. Inside the Chiaroscuro Arch Portal
            canvas.save()
            canvas.clipPath(archPath)

            // Deep obsidian theatre backdrop inside the portal
            val portalBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    archCx, archTop, archCx, archBot,
                    intArrayOf(
                        blend(accentColor, glowColor, 0.38f),
                        blend(deepColor, accentColor, 0.28f),
                        darkColor
                    ),
                    floatArrayOf(0f, 0.48f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(archRect, portalBg)

            if (primaryPhoto != null && !primaryPhoto.isRecycled) {
                val adj = doc.slotAdjust(0)
                // High-contrast chiaroscuro cinema grade on the photo inside the rim-lit arch
                val cm = ColorMatrix(
                    floatArrayOf(
                        1.18f, 0f, 0f, 0f, -18f,
                        0f, 1.14f, 0f, 0f, -18f,
                        0f, 0f, 1.10f, 0f, -14f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = ColorMatrixColorFilter(cm)
                }
                drawCrop(
                    canvas = canvas,
                    bmp = primaryPhoto,
                    dest = archRect,
                    zoom = adj.zoom.coerceIn(1f, 3.5f),
                    focusX = adj.focusX.coerceIn(0f, 1f),
                    focusY = adj.focusY.coerceIn(0f, 1f),
                    paint = photoPaint
                )
            } else {
                // Dramatic Caravaggio rim-lit silhouette bust when no photo is loaded
                drawGenerativePortraitPoster(
                    canvas = canvas,
                    dest = archRect,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    glowColor = glowColor,
                    darkColor = darkColor,
                    deepColor = deepColor
                )
            }

            // Volumetric diagonal god-ray light shafts pouring from the top of the arch
            val rayPath = Path().apply {
                moveTo(archCx - archW * 0.22f, archTop)
                lineTo(archCx + archW * 0.22f, archTop)
                lineTo(archRect.right + archW * 0.15f, archBot)
                lineTo(archRect.left - archW * 0.15f, archBot)
                close()
            }
            val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    archCx, archTop, archCx, archBot,
                    intArrayOf(
                        withAlpha(glowColor, 115),
                        withAlpha(accentColor, 42),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(rayPath, rayPaint)

            // Deep chiaroscuro side vignette shadows hugging the left & right interior walls of the arch
            val leftWallShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    archRect.left, 0f, archRect.left + archW * 0.34f, 0f,
                    intArrayOf(withAlpha(darkColor, (225 * shadowStrength).roundToInt()), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(archRect, leftWallShadow)

            val rightWallShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    archRect.right, 0f, archRect.right - archW * 0.34f, 0f,
                    intArrayOf(withAlpha(darkColor, (225 * shadowStrength).roundToInt()), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(archRect, rightWallShadow)

            canvas.restore()

            // 3. Razor-Sharp Burning Rim-Light Halo outlining the Chiaroscuro Arch
            val rimGlowBlur = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(8f, unit * 0.015f)
                color = withAlpha(accentColor, (195 * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(10f, unit * 0.018f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawPath(archPath, rimGlowBlur)

            val rimCore = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(2.4f, unit * 0.0038f)
                shader = LinearGradient(
                    archCx, archTop, archCx, archBot,
                    intArrayOf(Color.WHITE, glowColor, accentColor, Color.TRANSPARENT),
                    floatArrayOf(0f, 0.28f, 0.72f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(archPath, rimCore)

            // Fine cinema aspect registration ticks flanking the arch
            val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = max(1.2f, unit * 0.0018f)
                color = withAlpha(glowColor, 155)
            }
            val midY = (archTop + archBot) * 0.45f
            canvas.drawLine(rect.left, midY, archRect.left - unit * 0.018f, midY, tickPaint)
            canvas.drawLine(archRect.right + unit * 0.018f, midY, rect.right, midY, tickPaint)
        } else {
            // FRONT PASS: Deep Tenebrism Emergent Shadow Veil + Amber Rim-Light Horizon Line
            // Emerges smoothly over the lower 42% of the photo/cutout so the subject rises out of pure obsidian shadow!
            val veilTop = h * 0.46f
            val veilRect = RectF(0f, veilTop, w, h)
            val veilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, veilTop, 0f, h,
                    intArrayOf(
                        Color.TRANSPARENT,
                        withAlpha(darkColor, (155 * panelFactor).roundToInt()),
                        withAlpha(darkColor, (238 * panelFactor).roundToInt()),
                        darkColor
                    ),
                    floatArrayOf(0f, 0.28f, 0.56f, 0.85f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(veilRect, veilPaint)

            // Warm horizontal anamorphic lens flare streak at the chiaroscuro shadow boundary
            val flareY = rect.bottom - rect.height() * 0.04f
            val flarePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    archCx, flareY, archW * 0.65f,
                    intArrayOf(
                        withAlpha(Color.WHITE, 210),
                        withAlpha(glowColor, 165),
                        withAlpha(accentColor, 70),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.22f, 0.60f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.save()
            canvas.scale(1f, 0.07f, archCx, flareY)
            canvas.drawCircle(archCx, flareY, archW * 0.65f, flarePaint)
            canvas.restore()
        }
    }

    // ============================================================================================
    // 8. CHROMATIC LENTICULAR LOUVERS ("Refracted Glass Typography") — replaces Glass Prism Slice (photo-magazine)
    // ============================================================================================

    fun drawChromaticLenticularLouvers(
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
        val cornerR = max(14f, unit * 0.022f)

        // 1. Prepare master image offscreen so lenticular refraction louvers can sample progressive horizontal phase shifts
        val srcW = 680
        val srcH = (680f * (rect.height() / rect.width().coerceAtLeast(1f))).roundToInt().coerceIn(380, 960)
        val masterBmp = Bitmap.createBitmap(srcW, srcH, Bitmap.Config.ARGB_8888)
        val masterCanvas = Canvas(masterBmp)
        val masterRect = RectF(0f, 0f, srcW.toFloat(), srcH.toFloat())

        if (primaryPhoto != null && !primaryPhoto.isRecycled) {
            val adj = doc.slotAdjust(0)
            drawCrop(
                canvas = masterCanvas,
                bmp = primaryPhoto,
                dest = masterRect,
                zoom = adj.zoom.coerceIn(1f, 3.5f),
                focusX = adj.focusX.coerceIn(0f, 1f),
                focusY = adj.focusY.coerceIn(0f, 1f)
            )
        } else {
            drawGenerativePortraitPoster(
                canvas = masterCanvas,
                dest = masterRect,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                deepColor = deepColor
            )
        }

        // Cast shadow beneath the entire lenticular optical glass block
        if (shadowStrength > 0.04f) {
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (175 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(16f, unit * 0.030f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(0f, unit * 0.020f)
            canvas.drawRoundRect(rect, cornerR, cornerR, sp)
            canvas.restore()
        }

        val blockClip = Path().apply { addRoundRect(rect, cornerR, cornerR, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(blockClip)

        val scaleX = rect.width() / srcW.toFloat()
        val scaleY = rect.height() / srcH.toFloat()

        // 2. Center Optical Crystal Clear Aperture (middle 34% is sharp un-refracted optical clarity, flanked by fluted lenticular fins)
        val louverCount = 18
        val finW = rect.width() / louverCount.toFloat()
        val clearStartIdx = 6
        val clearEndIdx = 11

        for (i in 0 until louverCount) {
            val finLeft = rect.left + i * finW
            val finRight = finLeft + finW
            val finRect = RectF(finLeft, rect.top, finRight + 0.5f, rect.bottom)

            val isClearWindow = i in clearStartIdx..clearEndIdx
            canvas.save()
            canvas.clipRect(finRect)

            // Lenticular refraction horizontal wave displacement (outer fins refract and repeat the image ridge!)
            val distFromCenter = if (i < clearStartIdx) {
                (clearStartIdx - i).toFloat()
            } else if (i > clearEndIdx) {
                (i - clearEndIdx).toFloat()
            } else {
                0f
            }
            val refractShiftPx = if (isClearWindow) {
                0f
            } else {
                val sign = if (i < clearStartIdx) 1f else -1f
                sign * (distFromCenter * finW * 0.42f)
            }

            val matrix = Matrix().apply {
                postScale(scaleX, scaleY)
                postTranslate(rect.left + refractShiftPx, rect.top)
            }
            canvas.drawBitmap(masterBmp, matrix, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))

            if (!isClearWindow) {
                // Cylindrical 3D fluted glass cylinder shading + RGB prismatic dispersion fringe on every louver fin!
                val cyanEdge = Color.argb((85 * panelFactor).roundToInt(), 34, 211, 238)
                val magentaEdge = Color.argb((75 * panelFactor).roundToInt(), 244, 63, 94)
                val highlightWhite = Color.argb((125 * panelFactor).roundToInt(), 255, 255, 255)
                val grooveShadow = Color.argb((150 * panelFactor).roundToInt(), 4, 8, 16)

                val cylinderShader = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        finLeft, rect.top, finRight, rect.top,
                        intArrayOf(
                            cyanEdge,
                            highlightWhite,
                            Color.TRANSPARENT,
                            magentaEdge,
                            grooveShadow
                        ),
                        floatArrayOf(0f, 0.18f, 0.52f, 0.82f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(finRect, cylinderShader)
            }
            canvas.restore()
        }

        // 3. Center Clear Optical Portal Bevel & Calibration Brackets
        val clearLeft = rect.left + clearStartIdx * finW
        val clearRight = rect.left + (clearEndIdx + 1) * finW
        val seamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(2f, unit * 0.0028f)
            shader = LinearGradient(
                clearLeft, rect.top, clearLeft, rect.bottom,
                intArrayOf(Color.WHITE, glowColor, accentColor),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(clearLeft, rect.top, clearLeft, rect.bottom, seamPaint)
        canvas.drawLine(clearRight, rect.top, clearRight, rect.bottom, seamPaint)

        // Diagonal optical prism reflection sweeping across the entire fluted block
        val diagonalGloss = Path().apply {
            moveTo(rect.left, rect.top + rect.height() * 0.15f)
            lineTo(rect.right, rect.top - rect.height() * 0.05f)
            lineTo(rect.right, rect.top + rect.height() * 0.32f)
            lineTo(rect.left, rect.top + rect.height() * 0.52f)
            close()
        }
        val glossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom * 0.5f,
                intArrayOf(withAlpha(Color.WHITE, 45), withAlpha(glowColor, 18), Color.TRANSPARENT),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(diagonalGloss, glossPaint)

        canvas.restore()

        // Outer polished glass border around the lenticular block
        val outerRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, unit * 0.003f)
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(Color.WHITE, accentColor, withAlpha(glowColor, 180)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(blockClip, outerRim)

        masterBmp.recycle()
    }

    // ============================================================================================
    // 9. BRUTALIST RISOGRAPH CUT-AND-PASTE ("Underground Street Poster") — replaces Torn-Edge Zine Collage (info-definition)
    // ============================================================================================

    private fun buildJaggedTearPath(
        rect: RectF,
        unit: Float,
        seed: Int
    ): Path {
        val path = Path()
        val stepsX = 28
        val stepsY = 22
        val amp = max(3f, unit * 0.0055f)

        // Top torn edge
        for (i in 0..stepsX) {
            val t = i.toFloat() / stepsX
            val x = rect.left + rect.width() * t
            val jitter = if (i == 0 || i == stepsX) 0f else (sin(i * 2.7 + seed) * 0.65 + cos(i * 5.3 - seed) * 0.35).toFloat() * amp
            val y = rect.top + jitter
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        // Right torn edge
        for (i in 1..stepsY) {
            val t = i.toFloat() / stepsY
            val y = rect.top + rect.height() * t
            val jitter = if (i == stepsY) 0f else (cos(i * 3.1 + seed) * 0.6 + sin(i * 4.7) * 0.4).toFloat() * amp
            path.lineTo(rect.right + jitter, y)
        }
        // Bottom torn edge
        for (i in (stepsX - 1) downTo 0) {
            val t = i.toFloat() / stepsX
            val x = rect.left + rect.width() * t
            val jitter = if (i == 0) 0f else (sin(i * 3.9 - seed) * 0.7 + cos(i * 2.1) * 0.3).toFloat() * amp
            path.lineTo(x, rect.bottom + jitter)
        }
        // Left torn edge
        for (i in (stepsY - 1) downTo 1) {
            val t = i.toFloat() / stepsY
            val y = rect.top + rect.height() * t
            val jitter = (cos(i * 2.9 + seed * 2) * 0.65).toFloat() * amp
            path.lineTo(rect.left + jitter, y)
        }
        path.close()
        return path
    }

    private fun drawMaskingTapeStrip(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        angleDeg: Float,
        tapeColor: Int,
        unit: Float
    ) {
        canvas.save()
        canvas.rotate(angleDeg, cx, cy)
        val r = RectF(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
        val tapePath = buildJaggedTearPath(r, unit * 0.45f, (cx + cy).roundToInt())

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, 0, 0, 0)
            maskFilter = BlurMaskFilter(max(3f, unit * 0.005f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.save()
        canvas.translate(unit * 0.003f, unit * 0.005f)
        canvas.drawPath(tapePath, shadowPaint)
        canvas.restore()

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tapeColor
        }
        canvas.drawPath(tapePath, paint)

        // Crepe paper fibers across the masking tape
        val fiberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(1f, unit * 0.0012f)
            color = Color.argb(38, 255, 255, 255)
        }
        var fx = r.left + w * 0.12f
        while (fx < r.right - w * 0.08f) {
            canvas.drawLine(fx, r.top, fx + h * 0.15f, r.bottom, fiberPaint)
            fx += w * 0.14f
        }
        canvas.restore()
    }

    fun drawBrutalistRisoZine(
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
        paperColor: Int,
        isLightBase: Boolean,
        unit: Float
    ) {
        val panelFactor = (doc.panelOpacity.coerceIn(0, 100) / 100f).coerceAtLeast(0.25f)
        val shadowStrength = doc.sceneShadowStrength.coerceIn(0f, 1f)

        // 1. Offset CMYK / Fluorescent Risograph Ink Registration Back Sheet (tilted +3.2 deg)
        val backRect = RectF(
            rect.left + rect.width() * 0.05f,
            rect.top + rect.height() * 0.05f,
            rect.right - rect.width() * 0.03f,
            rect.bottom - rect.height() * 0.04f
        )
        canvas.save()
        canvas.rotate(3.2f, backRect.centerX(), backRect.centerY())
        val backTear = buildJaggedTearPath(backRect, unit, 17)
        val risoBackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(accentColor, (235 * panelFactor).roundToInt())
        }
        canvas.drawPath(backTear, risoBackPaint)

        // Risograph halftone dot matrix pattern across the fluorescent backing sheet
        val dotStep = max(12f, unit * 0.018f)
        val dotR = dotStep * 0.24f
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(darkColor, 75)
        }
        canvas.save()
        canvas.clipPath(backTear)
        var dy = backRect.top
        var row = 0
        while (dy <= backRect.bottom) {
            var dx = backRect.left + (if (row % 2 == 1) dotStep * 0.5f else 0f)
            while (dx <= backRect.right) {
                canvas.drawCircle(dx, dy, dotR, dotPaint)
                dx += dotStep
            }
            dy += dotStep * 0.86f
            row++
        }
        canvas.restore()
        canvas.restore()

        // 2. Main Ripped Archival Newsprint Zine Cutout Sheet (tilted -2.2 deg)
        val mainRect = RectF(
            rect.left + rect.width() * 0.04f,
            rect.top + rect.height() * 0.05f,
            rect.right - rect.width() * 0.05f,
            rect.bottom - rect.height() * 0.06f
        )
        canvas.save()
        canvas.rotate(-2.2f, mainRect.centerX(), mainRect.centerY())

        val outerTear = buildJaggedTearPath(mainRect, unit * 1.15f, 42)
        if (shadowStrength > 0.04f) {
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (175 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(14f, unit * 0.024f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(unit * 0.010f, unit * 0.018f)
            canvas.drawPath(outerTear, sp)
            canvas.restore()
        }

        // White torn paper pulp deckle edge
        val pulpPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(248, 244, 234)
        }
        canvas.drawPath(outerTear, pulpPaint)

        // Inner Risograph duotone print area inset slightly inside the white torn paper fiber rim
        val printInset = max(6f, unit * 0.011f)
        val printRect = RectF(mainRect).apply { inset(printInset, printInset) }
        val innerTear = buildJaggedTearPath(printRect, unit * 0.85f, 73)

        canvas.save()
        canvas.clipPath(innerTear)

        if (primaryPhoto != null && !primaryPhoto.isRecycled) {
            val adj = doc.slotAdjust(0)
            // High-contrast Risograph Soy-Ink Duotone filter (maps darks to deep ink and lights to warm newsprint/glow)
            val dr = Color.red(darkColor) / 255f
            val dg = Color.green(darkColor) / 255f
            val db = Color.blue(darkColor) / 255f
            val lr = 0.97f
            val lg = 0.95f
            val lb = 0.90f
            val rDiff = lr - dr
            val gDiff = lg - dg
            val bDiff = lb - db
            val risoMatrix = ColorMatrix(
                floatArrayOf(
                    0.35f * rDiff, 0.55f * rDiff, 0.10f * rDiff, 0f, dr * 255f,
                    0.35f * gDiff, 0.55f * gDiff, 0.10f * gDiff, 0f, dg * 255f,
                    0.35f * bDiff, 0.55f * bDiff, 0.10f * bDiff, 0f, db * 255f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            val risoPhotoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(risoMatrix)
            }
            drawCrop(
                canvas = canvas,
                bmp = primaryPhoto,
                dest = printRect,
                zoom = adj.zoom.coerceIn(1f, 3.5f),
                focusX = adj.focusX.coerceIn(0f, 1f),
                focusY = adj.focusY.coerceIn(0f, 1f),
                paint = risoPhotoPaint
            )
        } else {
            drawGenerativePortraitPoster(
                canvas = canvas,
                dest = printRect,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                deepColor = deepColor
            )
        }

        // Offset Risograph misregistration halftone dots over the print corner
        val misregPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.2f, unit * 0.0035f)
            color = withAlpha(accentColor, 185)
        }
        canvas.drawRect(
            printRect.left + unit * 0.015f,
            printRect.top + unit * 0.015f,
            printRect.right - unit * 0.006f,
            printRect.bottom - unit * 0.006f,
            misregPaint
        )
        canvas.restore()

        // 3. Brutalist Street-Poster Barcode + "RISO PRESS // 300 DPI" Stamp Tag on bottom-right of print
        val tagW = mainRect.width() * 0.44f
        val tagH = max(26f, unit * 0.042f)
        val tagRect = RectF(
            mainRect.right - tagW - unit * 0.02f,
            mainRect.bottom - tagH - unit * 0.018f,
            mainRect.right - unit * 0.02f,
            mainRect.bottom - unit * 0.018f
        )
        canvas.drawRect(tagRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(16, 18, 22) })

        // Vertical barcode bars inside left side of street stamp
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(246, 242, 232) }
        var bx = tagRect.left + unit * 0.010f
        val barEnd = tagRect.left + tagW * 0.34f
        var bIdx = 0
        while (bx < barEnd) {
            val bw = if (bIdx % 3 == 0) max(2.5f, unit * 0.004f) else max(1.2f, unit * 0.0018f)
            canvas.drawRect(bx, tagRect.top + tagH * 0.18f, bx + bw, tagRect.bottom - tagH * 0.18f, barPaint)
            bx += bw + max(2f, unit * 0.003f)
            bIdx++
        }

        val stampTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = (tagH * 0.38f).coerceIn(9.5f, 18f)
            color = accentColor
        }
        val fm = stampTextPaint.fontMetrics
        canvas.drawText(
            "RISO // ED.09",
            barEnd + unit * 0.010f,
            tagRect.centerY() - (fm.ascent + fm.descent) * 0.5f,
            stampTextPaint
        )

        canvas.restore()

        // 4. Translucent Masking Tape & Acid-Neon Gaffer Tape Strips holding the torn zine collage to the wall
        val tapeW = rect.width() * 0.28f
        val tapeH = max(18f, unit * 0.032f)
        drawMaskingTapeStrip(
            canvas = canvas,
            cx = mainRect.left + mainRect.width() * 0.18f,
            cy = mainRect.top + unit * 0.008f,
            w = tapeW,
            h = tapeH,
            angleDeg = -16f,
            tapeColor = Color.argb(215, 242, 232, 205),
            unit = unit
        )
        drawMaskingTapeStrip(
            canvas = canvas,
            cx = mainRect.right - mainRect.width() * 0.16f,
            cy = mainRect.top + mainRect.height() * 0.88f,
            w = tapeW * 0.92f,
            h = tapeH,
            angleDeg = 19f,
            tapeColor = withAlpha(accentColor, 225),
            unit = unit
        )
    }

    // ============================================================================================
    // 10. CENSORED REDACTION TAPE & UV INK ("Classified Truth Reveal") — replaces Strike and Reveal (info-strikereveal)
    // ============================================================================================

    fun drawCensoredRedactionUv(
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
        isFrontPass: Boolean,
        unit: Float
    ) {
        val panelFactor = (doc.panelOpacity.coerceIn(0, 100) / 100f).coerceAtLeast(0.25f)
        val shadowStrength = doc.sceneShadowStrength.coerceIn(0f, 1f)

        if (!isFrontPass) {
            // BACK PASS: Classified Intelligence Dossier Sheet + Top-Half Redacted File Block + Bottom-Half UV Blacklight Zone
            val dossierCorner = max(8f, unit * 0.012f)

            // 1. Cast drop shadow beneath the classified dossier board
            if (shadowStrength > 0.04f) {
                val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(Color.BLACK, (180 * shadowStrength * panelFactor).roundToInt())
                    maskFilter = BlurMaskFilter(max(16f, unit * 0.028f), BlurMaskFilter.Blur.NORMAL)
                }
                canvas.save()
                canvas.translate(unit * 0.010f, unit * 0.020f)
                canvas.drawRoundRect(rect, dossierCorner, dossierCorner, sp)
                canvas.restore()
            }

            // 2. Top Classified Paper Dossier Zone ("MYTH / CENSORED CLAIM" zone: upper 44% of rect)
            val splitY = rect.top + rect.height() * 0.45f
            val topDocRect = RectF(rect.left, rect.top, rect.right, splitY - unit * 0.012f)
            val paperBg = if (isLightBase) Color.rgb(245, 241, 232) else blend(deepColor, Color.rgb(28, 32, 44), 0.55f)
            val topDocPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(paperBg, (245 * panelFactor).roundToInt())
            }
            canvas.drawRoundRect(topDocRect, dossierCorner, dossierCorner, topDocPaint)

            // Classified document header rule & faux redacted background text bars inside top dossier
            val headerRuleY = topDocRect.top + topDocRect.height() * 0.24f
            val docLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = max(1.2f, unit * 0.0018f)
                color = withAlpha(if (isLightBase) darkColor else lightColor, 55)
            }
            canvas.drawLine(topDocRect.left + unit * 0.03f, headerRuleY, topDocRect.right - unit * 0.03f, headerRuleY, docLinePaint)

            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
                textSize = max(10f, unit * 0.014f)
                color = withAlpha(if (isLightBase) darkColor else lightColor, 155)
            }
            canvas.drawText("DOC.REF // 904-B · CLASSIFIED MYTH", topDocRect.left + unit * 0.032f, headerRuleY - unit * 0.010f, metaPaint)

            // Faux secondary redacted censor blocks in the dossier margin
            val censorBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(if (isLightBase) Color.rgb(20, 22, 28) else Color.rgb(8, 10, 14), 95)
            }
            val barH = max(8f, unit * 0.012f)
            val barY = topDocRect.bottom - unit * 0.026f
            canvas.drawRect(topDocRect.left + unit * 0.032f, barY - barH, topDocRect.left + topDocRect.width() * 0.28f, barY, censorBarPaint)
            canvas.drawRect(topDocRect.left + topDocRect.width() * 0.32f, barY - barH, topDocRect.left + topDocRect.width() * 0.52f, barY, censorBarPaint)

            // Angled Crimson "[REDACTED // MYTH]" rubber ink stamp in top-right of the top dossier
            canvas.save()
            val stampCx = topDocRect.right - topDocRect.width() * 0.20f
            val stampCy = topDocRect.top + topDocRect.height() * 0.28f
            canvas.rotate(-8.5f, stampCx, stampCy)
            val crimson = Color.rgb(239, 68, 68)
            val stampW = topDocRect.width() * 0.30f
            val stampH = max(20f, unit * 0.032f)
            val stampRect = RectF(stampCx - stampW * 0.5f, stampCy - stampH * 0.5f, stampCx + stampW * 0.5f, stampCy + stampH * 0.5f)
            val stampStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(2f, unit * 0.003f)
                color = withAlpha(crimson, 215)
            }
            canvas.drawRoundRect(stampRect, 4f, 4f, stampStroke)
            val stampTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
                textSize = (stampH * 0.50f).coerceIn(9.5f, 18f)
                color = withAlpha(crimson, 225)
            }
            val sText = "CENSORED"
            val sFm = stampTextPaint.fontMetrics
            canvas.drawText(
                sText,
                stampRect.centerX() - stampTextPaint.measureText(sText) * 0.5f,
                stampRect.centerY() - (sFm.ascent + sFm.descent) * 0.5f,
                stampTextPaint
            )
            canvas.restore()

            // 3. Bottom UV Blacklight Declassified Truth Stage (lower 53% of rect)
            val uvRect = RectF(rect.left, splitY + unit * 0.006f, rect.right, rect.bottom)
            val uvBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    uvRect.left, uvRect.top, uvRect.right, uvRect.bottom,
                    intArrayOf(
                        Color.rgb(9, 12, 20),
                        blend(Color.rgb(6, 9, 16), accentColor, 0.18f),
                        Color.rgb(5, 7, 12)
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(uvRect, dossierCorner, dossierCorner, uvBgPaint)

            // UV Blacklight Phosphor Glow Pool behind the revealed truth headline
            val uvPool = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    uvRect.centerX(), uvRect.centerY() - uvRect.height() * 0.08f, uvRect.width() * 0.55f,
                    intArrayOf(
                        withAlpha(glowColor, (135 * panelFactor).roundToInt()),
                        withAlpha(accentColor, (65 * panelFactor).roundToInt()),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(uvRect, dossierCorner, dossierCorner, uvPool)

            // UV calibration grid & corner brackets inside the blacklight chamber
            val uvBracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(2f, unit * 0.003f)
                color = withAlpha(accentColor, 220)
            }
            canvas.drawRoundRect(uvRect, dossierCorner, dossierCorner, uvBracketPaint)

            val uvTagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
                textSize = max(10f, unit * 0.014f)
                color = glowColor
            }
            canvas.drawText(
                "UV-365nm // DECLASSIFIED TRUTH REVEAL",
                uvRect.left + unit * 0.032f,
                uvRect.top + unit * 0.034f,
                uvTagPaint
            )
        } else {
            // FRONT PASS: Physical Torn Black Gaffer Redaction Tape Strip peeling across the top "Myth" word!
            val splitY = rect.top + rect.height() * 0.45f
            val topDocRect = RectF(rect.left, rect.top, rect.right, splitY - unit * 0.012f)
            val tapeCy = topDocRect.top + topDocRect.height() * 0.56f
            val tapeW = topDocRect.width() * 0.84f
            val tapeH = topDocRect.height() * 0.24f

            canvas.save()
            canvas.rotate(-2.4f, topDocRect.centerX(), tapeCy)
            val tapeRect = RectF(
                topDocRect.centerX() - tapeW * 0.5f,
                tapeCy - tapeH * 0.5f,
                topDocRect.centerX() + tapeW * 0.5f,
                tapeCy + tapeH * 0.5f
            )
            val tapeTear = buildJaggedTearPath(tapeRect, unit * 0.55f, 99)

            // Cast shadow under peeling black redaction gaffer tape
            if (shadowStrength > 0.04f) {
                val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((170 * shadowStrength).roundToInt(), 0, 0, 0)
                    maskFilter = BlurMaskFilter(max(8f, unit * 0.014f), BlurMaskFilter.Blur.NORMAL)
                }
                canvas.save()
                canvas.translate(unit * 0.006f, unit * 0.012f)
                canvas.drawPath(tapeTear, sp)
                canvas.restore()
            }

            // Matte charcoal gaffer tape body (semi-translucent so the redacted word remains legible underneath!)
            val gafferPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    tapeRect.left, tapeRect.top, tapeRect.right, tapeRect.bottom,
                    intArrayOf(
                        Color.argb(175, 14, 16, 22),
                        Color.argb(195, 28, 32, 42),
                        Color.argb(175, 12, 14, 18)
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(tapeTear, gafferPaint)

            // Crimson hazard strike line + stencil label printed across the black redaction tape
            val strikeLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = max(2.5f, unit * 0.0038f)
                color = Color.rgb(239, 68, 68)
            }
            canvas.drawLine(tapeRect.left + unit * 0.02f, tapeCy, tapeRect.right - unit * 0.02f, tapeCy, strikeLine)
            canvas.restore()
        }
    }
}
