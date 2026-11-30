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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Out-of-the-Box Pro Graphic Designer Poster Kit — Batch 4 (First 5 Approved Templates):
 * 1. Anamorphic Room Corner ("The 3D Architectural Wall") — replaces 3D Knowledge Cube Card (ltr-alphabet)
 * 2. Split-Reality X-Ray Loupe ("Before & After Lens") — replaces 3D Before & After Study Split (ltr-mirrorsplit)
 * 3. Liquid Chrome & Swiss Grid ("Bauhaus Swiss Grid Poster") — replaces 3D Holographic Mastery Poster (type-auroraword)
 * 4. Isometric Museum Plinths ("Floating Gallery Showcase") — replaces 3D Subject Bento Grid Poster (type-ticker)
 * 5. Analog Contact Sheet & Red Wax ("Magnum Photographer's Desk") — replaces Tilted Polaroid (photo-polaroid)
 */
object PostEditorialKitBatch4 {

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

    private fun drawGenerativeGalleryCanvas(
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
                    blend(deepColor, accentColor, 0.25f),
                    blend(darkColor, secondaryColor, 0.18f),
                    darkColor
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(dest, bgPaint)

        // Sculptural Bauhaus sun/arch geometry inside the artwork canvas (never ugly wireframe bars)
        val cx = dest.centerX()
        val cy = dest.top + dest.height() * 0.46f
        val r = min(dest.width(), dest.height()) * 0.34f

        val sunGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, r * 1.6f,
                intArrayOf(withAlpha(glowColor, 210), withAlpha(accentColor, 110), Color.TRANSPARENT),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, r * 1.6f, sunGlow)

        val archRect = RectF(cx - r * 0.85f, cy - r * 0.25f, cx + r * 0.85f, dest.bottom)
        val archPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                archRect.left, archRect.top, archRect.right, archRect.bottom,
                intArrayOf(withAlpha(Color.WHITE, 55), withAlpha(accentColor, 95)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(archRect, r * 0.85f, r * 0.85f, archPaint)

        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx - r * 0.5f, cy - r * 0.9f, cx + r * 0.5f, cy + r * 0.1f,
                intArrayOf(glowColor, accentColor),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy - r * 0.38f, r * 0.46f, orbPaint)

        // Fine horizon rule lines
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(1.5f, dest.width() * 0.004f)
            color = withAlpha(Color.WHITE, 90)
        }
        canvas.drawLine(dest.left + dest.width() * 0.14f, cy + r * 0.55f, dest.right - dest.width() * 0.14f, cy + r * 0.55f, linePaint)
    }

    // ============================================================================================
    // 1. ANAMORPHIC ROOM CORNER ("The 3D Architectural Wall")
    // ============================================================================================

    fun drawAnamorphicRoomCorner(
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

        val seamX = rect.left + rect.width() * 0.48f
        val cornerTopY = rect.top + rect.height() * 0.09f
        val cornerBotY = rect.top + rect.height() * 0.78f
        val leftTopY = rect.top
        val leftBotY = rect.top + rect.height() * 0.94f
        val rightTopY = rect.top
        val rightBotY = rect.top + rect.height() * 0.94f

        canvas.save()
        canvas.clipRect(rect)

        // 1. Left Architectural Wall Plane (receding from left edge into corner seam)
        val leftWallPath = Path().apply {
            moveTo(rect.left, leftTopY)
            lineTo(seamX, cornerTopY)
            lineTo(seamX, cornerBotY)
            lineTo(rect.left, leftBotY)
            close()
        }
        val leftWallStart = if (isLightBase) Color.rgb(246, 243, 236) else blend(deepColor, accentColor, 0.22f)
        val leftWallEnd = if (isLightBase) blend(Color.rgb(225, 220, 210), accentColor, 0.08f) else blend(darkColor, deepColor, 0.35f)
        val leftWallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.centerY(), seamX, rect.centerY(),
                intArrayOf(
                    withAlpha(leftWallStart, (250 * panelFactor).roundToInt()),
                    withAlpha(leftWallEnd, (255 * panelFactor).roundToInt())
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(leftWallPath, leftWallPaint)

        // Subtle vertical concrete panel seams & perspective architectural ribs on Left Wall
        val seamLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(1f, unit * 0.0014f)
            color = withAlpha(if (isLightBase) darkColor else lightColor, (26 * panelFactor).roundToInt())
        }
        for (i in 1..4) {
            val t = i / 5f
            val x = rect.left + (seamX - rect.left) * t
            val ty = leftTopY + (cornerTopY - leftTopY) * t
            val by = leftBotY + (cornerBotY - leftBotY) * t
            canvas.drawLine(x, ty, x, by, seamLinePaint)
        }
        // Perspective horizontal datum lines on Left Wall
        for (v in listOf(0.22f, 0.78f)) {
            val ly = leftTopY + (leftBotY - leftTopY) * v
            val ry = cornerTopY + (cornerBotY - cornerTopY) * v
            canvas.drawLine(rect.left, ly, seamX, ry, seamLinePaint)
        }

        // Colored bounce-light wash on Left Wall cast by the Right Wall's backlit frame
        val bounceGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                seamX - rect.width() * 0.10f,
                (cornerTopY + cornerBotY) * 0.5f,
                rect.width() * 0.42f,
                intArrayOf(
                    withAlpha(accentColor, ((if (isLightBase) 48f else 85f) * panelFactor).roundToInt()),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(leftWallPath, bounceGlow)

        // 2. Right Architectural Wall Plane (receding from corner seam to right edge)
        val rightWallPath = Path().apply {
            moveTo(seamX, cornerTopY)
            lineTo(rect.right, rightTopY)
            lineTo(rect.right, rightBotY)
            lineTo(seamX, cornerBotY)
            close()
        }
        val rightWallStart = if (isLightBase) Color.rgb(212, 207, 198) else blend(darkColor, Color.BLACK, 0.38f)
        val rightWallEnd = if (isLightBase) Color.rgb(234, 230, 222) else blend(deepColor, darkColor, 0.5f)
        val rightWallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                seamX, rect.centerY(), rect.right, rect.centerY(),
                intArrayOf(
                    withAlpha(rightWallStart, (255 * panelFactor).roundToInt()),
                    withAlpha(rightWallEnd, (252 * panelFactor).roundToInt())
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(rightWallPath, rightWallPaint)

        // 3. Lit Architectural Gallery Floor & Ceiling Planes
        val floorPath = Path().apply {
            moveTo(rect.left, leftBotY)
            lineTo(seamX, cornerBotY)
            lineTo(rect.right, rightBotY)
            lineTo(rect.right, rect.bottom)
            lineTo(rect.left, rect.bottom)
            close()
        }
        val floorTopCol = if (isLightBase) Color.rgb(236, 232, 224) else blend(deepColor, accentColor, 0.16f)
        val floorBotCol = if (isLightBase) Color.rgb(248, 245, 239) else darkColor
        val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, cornerBotY, 0f, rect.bottom,
                intArrayOf(
                    withAlpha(floorTopCol, (255 * panelFactor).roundToInt()),
                    withAlpha(floorBotCol, (255 * panelFactor).roundToInt())
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(floorPath, floorPaint)

        // Floor perspective reflection pool & radiating joint lines from corner seam
        val floorGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                seamX + rect.width() * 0.18f,
                cornerBotY + (rect.bottom - cornerBotY) * 0.45f,
                rect.width() * 0.38f,
                intArrayOf(
                    withAlpha(glowColor, ((if (isLightBase) 65f else 95f) * panelFactor).roundToInt()),
                    withAlpha(accentColor, ((if (isLightBase) 25f else 40f) * panelFactor).roundToInt()),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(floorPath, floorGlow)

        // Baseboard architectural trim lines along both walls
        val baseboardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(2f, unit * 0.0028f)
            color = withAlpha(accentColor, (165 * panelFactor).roundToInt())
        }
        canvas.drawLine(rect.left, leftBotY, seamX, cornerBotY, baseboardPaint)
        canvas.drawLine(seamX, cornerBotY, rect.right, rightBotY, baseboardPaint)

        // Ambient occlusion corner seam shadow + crisp architectural corner crease
        val aoW = rect.width() * 0.055f
        val aoLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                seamX - aoW, 0f, seamX, 0f,
                intArrayOf(Color.TRANSPARENT, withAlpha(Color.BLACK, (110 * shadowStrength).roundToInt())),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(seamX - aoW, cornerTopY, seamX, cornerBotY, aoLeft)

        val seamHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(1.4f, unit * 0.0018f)
            color = withAlpha(if (isLightBase) darkColor else glowColor, 130)
        }
        canvas.drawLine(seamX, cornerTopY, seamX, cornerBotY, seamHighlight)

        // 4. 3D Perspective-Mounted Museum Lightbox Frame on the Right Wall
        // Define the 4 corners of the frame on the receding right wall
        val fLeft = seamX + (rect.right - seamX) * 0.13f
        val fRight = seamX + (rect.right - seamX) * 0.88f
        val tL = 0.13f
        val tR = 0.88f

        fun rightWallY(tHoriz: Float, vFrac: Float): Float {
            val topY = cornerTopY + (rightTopY - cornerTopY) * tHoriz
            val botY = cornerBotY + (rightBotY - cornerBotY) * tHoriz
            return topY + (botY - topY) * vFrac
        }

        val frameQuad = floatArrayOf(
            fLeft, rightWallY(tL, 0.15f),   // top-left (near corner seam)
            fRight, rightWallY(tR, 0.13f),  // top-right (near outer right edge, taller in perspective!)
            fRight, rightWallY(tR, 0.85f),  // bottom-right
            fLeft, rightWallY(tL, 0.83f)    // bottom-left
        )

        // Extruded 3D thickness side-wall of the lightbox frame (facing the corner seam)
        val depthShiftX = -unit * 0.024f
        val depthShiftY = unit * 0.006f
        val framePath = Path().apply {
            moveTo(frameQuad[0], frameQuad[1])
            lineTo(frameQuad[2], frameQuad[3])
            lineTo(frameQuad[4], frameQuad[5])
            lineTo(frameQuad[6], frameQuad[7])
            close()
        }

        // Backlit LED halo spilling onto the right wall behind the frame
        if (shadowStrength > 0.04f) {
            val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(accentColor, (145 * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(18f, unit * 0.035f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawPath(framePath, haloPaint)

            val castShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (175 * shadowStrength).roundToInt())
                maskFilter = BlurMaskFilter(max(14f, unit * 0.025f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(unit * 0.012f, unit * 0.024f)
            canvas.drawPath(framePath, castShadow)
            canvas.restore()
        }

        // 3D left extrusion thickness strip of the frame box
        val leftSideExtrusion = Path().apply {
            moveTo(frameQuad[0] + depthShiftX, frameQuad[1] + depthShiftY)
            lineTo(frameQuad[0], frameQuad[1])
            lineTo(frameQuad[6], frameQuad[7])
            lineTo(frameQuad[6] + depthShiftX, frameQuad[7] + depthShiftY)
            close()
        }
        val extrusionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                frameQuad[0] + depthShiftX, frameQuad[1], frameQuad[0], frameQuad[7],
                intArrayOf(glowColor, accentColor, blend(accentColor, Color.BLACK, 0.45f)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(leftSideExtrusion, extrusionPaint)

        // Render the lightbox photo (or generative museum canvas) into an offscreen bitmap and warp via homography!
        val srcW = 520
        val srcH = 660
        val artBmp = Bitmap.createBitmap(srcW, srcH, Bitmap.Config.ARGB_8888)
        val artCanvas = Canvas(artBmp)
        val fullRect = RectF(0f, 0f, srcW.toFloat(), srcH.toFloat())

        // Outer museum frame mat
        val matPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isLightBase) Color.rgb(252, 250, 245) else Color.rgb(16, 19, 27)
        }
        artCanvas.drawRect(fullRect, matPaint)

        val pad = srcW * 0.055f
        val innerArtRect = RectF(pad, pad, srcW - pad, srcH - pad * 1.35f)
        if (primaryPhoto != null && !primaryPhoto.isRecycled) {
            val adj = doc.slotAdjust(0)
            drawCrop(
                canvas = artCanvas,
                bmp = primaryPhoto,
                dest = innerArtRect,
                zoom = adj.zoom.coerceIn(1f, 3.5f),
                focusX = adj.focusX.coerceIn(0f, 1f),
                focusY = adj.focusY.coerceIn(0f, 1f)
            )
        } else {
            drawGenerativeGalleryCanvas(
                canvas = artCanvas,
                dest = innerArtRect,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                deepColor = deepColor
            )
        }

        // Inner mat bevel border + museum placard caption strip at bottom of frame
        val bevelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = withAlpha(accentColor, 190)
        }
        artCanvas.drawRect(innerArtRect, bevelPaint)

        val placardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            textSize = 15f
            color = if (isLightBase) Color.rgb(60, 64, 72) else withAlpha(Color.WHITE, 185)
        }
        artCanvas.drawText("EXHIBITION // PLATE 01", pad, srcH - pad * 0.42f, placardPaint)

        // Diagonal glass reflection across the lightbox
        val glassPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(srcW * 0.58f, 0f)
            lineTo(srcW * 0.22f, srcH.toFloat())
            lineTo(0f, srcH.toFloat())
            close()
        }
        val glassSheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, srcW * 0.58f, srcH * 0.5f,
                intArrayOf(withAlpha(Color.WHITE, 42), withAlpha(Color.WHITE, 10), Color.TRANSPARENT),
                floatArrayOf(0f, 0.6f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        artCanvas.drawPath(glassPath, glassSheen)

        // Homography warp onto the right wall
        val srcCorners = floatArrayOf(
            0f, 0f,
            srcW.toFloat(), 0f,
            srcW.toFloat(), srcH.toFloat(),
            0f, srcH.toFloat()
        )
        val matrix = Matrix()
        if (matrix.setPolyToPoly(srcCorners, 0, frameQuad, 0, 4)) {
            canvas.save()
            canvas.concat(matrix)
            canvas.drawBitmap(artBmp, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }
        artBmp.recycle()

        // Outer metallic frame rim on the right wall
        val outerRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.2f, unit * 0.0032f)
            shader = LinearGradient(
                frameQuad[0], frameQuad[1], frameQuad[4], frameQuad[5],
                intArrayOf(glowColor, accentColor, withAlpha(Color.WHITE, 180)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(framePath, outerRimPaint)

        canvas.restore()
    }

    // ============================================================================================
    // 2. SPLIT-REALITY X-RAY LOUPE ("Before & After Optical Lens")
    // ============================================================================================

    fun drawSplitXrayLoupe(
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
        val cornerR = max(14f, unit * 0.022f)
        val stageClip = Path().apply { addRoundRect(rect, cornerR, cornerR, Path.Direction.CW) }

        // 1. Outer Background ("BEFORE / RAW BLUEPRINT" state)
        canvas.save()
        canvas.clipPath(stageClip)

        if (primaryPhoto != null && !primaryPhoto.isRecycled) {
            val adj0 = doc.slotAdjust(0)
            // Desaturated monochrome / dark blueprint tint for the outer "Before" field
            val cm = ColorMatrix().apply { setSaturation(0.12f) }
            val rawPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(cm)
            }
            drawCrop(
                canvas = canvas,
                bmp = primaryPhoto,
                dest = rect,
                zoom = adj0.zoom.coerceIn(1f, 3.5f),
                focusX = adj0.focusX.coerceIn(0f, 1f),
                focusY = adj0.focusY.coerceIn(0f, 1f),
                paint = rawPaint
            )
            // Deep blueprint colour wash over the raw state so the optical lens pops dramatically
            val washPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(blend(darkColor, deepColor, 0.45f), 148)
            }
            canvas.drawRect(rect, washPaint)
        } else {
            // Moody architectural darkroom blueprint background when no photo is loaded
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(
                        blend(darkColor, deepColor, 0.4f),
                        darkColor
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(rect, bgPaint)
        }

        // Fine X-ray millimeter drafting grid + contour rings across the "Before" field
        val step = max(22f, unit * 0.032f)
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(1f, unit * 0.0012f)
            color = withAlpha(if (isLightBase) darkColor else glowColor, (36 * panelFactor).roundToInt())
        }
        var gx = rect.left
        while (gx <= rect.right) {
            canvas.drawLine(gx, rect.top, gx, rect.bottom, gridPaint)
            gx += step
        }
        var gy = rect.top
        while (gy <= rect.bottom) {
            canvas.drawLine(rect.left, gy, rect.right, gy, gridPaint)
            gy += step
        }

        // Subtle diagonal X-ray scan divider line across the stage
        val diagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(1.5f, unit * 0.002f)
            color = withAlpha(accentColor, 110)
            pathEffect = DashPathEffect(floatArrayOf(unit * 0.015f, unit * 0.010f), 0f)
        }
        canvas.drawLine(rect.left, rect.bottom * 0.88f, rect.right, rect.top + rect.height() * 0.16f, diagPaint)

        // Technical stamp in top-left of raw field
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            textSize = max(11f, unit * 0.016f)
            color = withAlpha(Color.WHITE, 180)
        }
        val tagPad = unit * 0.025f
        canvas.drawText("01 // RAW FIELD · BEFORE", rect.left + tagPad, rect.top + tagPad * 1.4f, monoPaint)

        canvas.restore()

        // Outer subtle stage border
        val stageBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, unit * 0.002f)
            color = withAlpha(accentColor, 95)
        }
        canvas.drawPath(stageClip, stageBorder)

        // 2. Oversized Tilted Optical X-Ray Loupe Assembly
        val lensCx = rect.left + rect.width() * 0.54f
        val lensCy = rect.top + rect.height() * 0.50f
        val lensR = min(rect.width(), rect.height()) * 0.36f

        // Anodized optical loupe handle extending to bottom-right at 38°
        val handleAngleRad = Math.toRadians(38.0)
        val cosA = cos(handleAngleRad).toFloat()
        val sinA = sin(handleAngleRad).toFloat()
        val hStartR = lensR * 1.02f
        val hEndR = lensR * 1.58f
        val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = max(14f, unit * 0.028f)
            shader = LinearGradient(
                lensCx + cosA * hStartR, lensCy + sinA * hStartR,
                lensCx + cosA * hEndR, lensCy + sinA * hEndR,
                intArrayOf(accentColor, blend(darkColor, accentColor, 0.35f), Color.rgb(18, 22, 30)),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(
            lensCx + cosA * hStartR,
            lensCy + sinA * hStartR,
            lensCx + cosA * hEndR,
            lensCy + sinA * hEndR,
            handlePaint
        )

        // Deep 3D cast drop shadow beneath the optical loupe ring
        if (shadowStrength > 0.04f) {
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (190 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(18f, unit * 0.034f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawCircle(lensCx + unit * 0.016f, lensCy + unit * 0.026f, lensR * 1.04f, shadowPaint)
        }

        // 3. Inside the Optical X-Ray Lens (Full-color 1.22x magnified clarity!)
        val lensClip = Path().apply { addCircle(lensCx, lensCy, lensR, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(lensClip)

        val lensPhoto = secondaryPhoto ?: primaryPhoto
        val adjIdx = if (secondaryPhoto != null) 1 else 0
        val adjLens = doc.slotAdjust(adjIdx)
        if (lensPhoto != null && !lensPhoto.isRecycled) {
            // Magnified 1.22x relative to outer field so it genuinely refracts like an optical glass lens!
            val zoomFactor = (adjLens.zoom * 1.22f).coerceIn(1.1f, 4f)
            drawCrop(
                canvas = canvas,
                bmp = lensPhoto,
                dest = rect,
                zoom = zoomFactor,
                focusX = adjLens.focusX.coerceIn(0f, 1f),
                focusY = adjLens.focusY.coerceIn(0f, 1f)
            )
        } else {
            drawGenerativeGalleryCanvas(
                canvas = canvas,
                dest = RectF(lensCx - lensR, lensCy - lensR, lensCx + lensR, lensCy + lensR),
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                deepColor = deepColor
            )
        }

        // Chromatic dispersion optical refraction edge inside the lens perimeter (cyan + amber rings)
        val cyanRefract = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(4f, unit * 0.007f)
            color = withAlpha(Color.rgb(34, 211, 238), 115)
            maskFilter = BlurMaskFilter(max(4f, unit * 0.008f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawCircle(lensCx - unit * 0.004f, lensCy - unit * 0.003f, lensR * 0.98f, cyanRefract)

        val amberRefract = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(4f, unit * 0.007f)
            color = withAlpha(accentColor, 135)
            maskFilter = BlurMaskFilter(max(4f, unit * 0.008f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawCircle(lensCx + unit * 0.004f, lensCy + unit * 0.003f, lensR * 0.98f, amberRefract)

        // Curved optical glass dome reflection highlight across the upper-left crescent
        val glossOval = RectF(
            lensCx - lensR * 0.82f,
            lensCy - lensR * 0.86f,
            lensCx + lensR * 0.65f,
            lensCy + lensR * 0.15f
        )
        val glossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                glossOval.left, glossOval.top, glossOval.right, glossOval.bottom,
                intArrayOf(withAlpha(Color.WHITE, 78), withAlpha(Color.WHITE, 14), Color.TRANSPARENT),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.save()
        canvas.rotate(-22f, lensCx, lensCy)
        canvas.drawOval(glossOval, glossPaint)
        canvas.restore()

        // Precision optical focus crosshair ticks inside the lens
        val reticlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(1.4f, unit * 0.002f)
            color = withAlpha(Color.WHITE, 175)
        }
        val tick = lensR * 0.10f
        canvas.drawLine(lensCx - tick, lensCy, lensCx - tick * 0.35f, lensCy, reticlePaint)
        canvas.drawLine(lensCx + tick * 0.35f, lensCy, lensCx + tick, lensCy, reticlePaint)
        canvas.drawLine(lensCx, lensCy - tick, lensCx, lensCy - tick * 0.35f, reticlePaint)
        canvas.drawLine(lensCx, lensCy + tick * 0.35f, lensCx, lensCy + tick, reticlePaint)

        canvas.restore()

        // 4. Machined Anodized Metal Outer Bezel & Calibration Degree Ticks
        val outerBezelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(7f, unit * 0.013f)
            shader = LinearGradient(
                lensCx - lensR, lensCy - lensR, lensCx + lensR, lensCy + lensR,
                intArrayOf(
                    Color.rgb(245, 247, 250),
                    accentColor,
                    Color.rgb(24, 28, 38),
                    glowColor
                ),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(lensCx, lensCy, lensR, outerBezelPaint)

        val innerGoldRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, unit * 0.003f)
            color = withAlpha(glowColor, 230)
        }
        canvas.drawCircle(lensCx, lensCy, lensR * 0.955f, innerGoldRing)

        // Calibrated degree ticks around the outer optical ring
        val degTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = max(1.3f, unit * 0.0018f)
            color = withAlpha(glowColor, 195)
        }
        for (deg in 0 until 360 step 15) {
            val rad = Math.toRadians(deg.toDouble())
            val isMajor = deg % 45 == 0
            val r0 = lensR * 1.035f
            val r1 = lensR * (if (isMajor) 1.115f else 1.075f)
            canvas.drawLine(
                lensCx + cos(rad).toFloat() * r0,
                lensCy + sin(rad).toFloat() * r0,
                lensCx + cos(rad).toFloat() * r1,
                lensCy + sin(rad).toFloat() * r1,
                degTickPaint
            )
        }

        // Pill badge anchored on the upper-right rim of the optical lens ("02 // X-RAY CLARITY 1.25X")
        val badgeText = "02 // CLARITY 1.25X"
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = max(11f, unit * 0.0155f)
            color = Color.rgb(10, 14, 22)
        }
        val bw = badgePaint.measureText(badgeText) + unit * 0.032f
        val bh = badgePaint.textSize * 1.75f
        val bx = (lensCx + lensR * 0.25f).coerceAtMost(rect.right - bw - unit * 0.015f)
        val by = (lensCy - lensR * 0.92f).coerceAtLeast(rect.top + unit * 0.015f)
        val badgeRect = RectF(bx, by, bx + bw, by + bh)
        canvas.drawRoundRect(
            badgeRect, bh * 0.5f, bh * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        )
        val fm = badgePaint.fontMetrics
        canvas.drawText(
            badgeText,
            badgeRect.centerX() - badgePaint.measureText(badgeText) * 0.5f,
            badgeRect.centerY() - (fm.ascent + fm.descent) * 0.5f,
            badgePaint
        )
    }

    // ============================================================================================
    // 3. LIQUID CHROME & SWISS GRID ("Bauhaus / Pentagram Swiss Grid Poster")
    // ============================================================================================

    private fun drawLiquidChromeTube(
        canvas: Canvas,
        path: Path,
        tubeWidth: Float,
        accentColor: Int,
        secondaryColor: Int,
        glowColor: Int,
        darkColor: Int,
        shadowStrength: Float,
        bounds: RectF
    ) {
        // 1. Soft 3D cast drop shadow beneath the floating chrome tube
        if (shadowStrength > 0.04f) {
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                strokeWidth = tubeWidth * 1.05f
                color = withAlpha(Color.BLACK, (175 * shadowStrength).roundToInt())
                maskFilter = BlurMaskFilter(max(12f, tubeWidth * 0.45f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(tubeWidth * 0.18f, tubeWidth * 0.34f)
            canvas.drawPath(path, shadowPaint)
            canvas.restore()
        }

        // 2. Outer metallic dark chrome base body
        val baseChrome = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = tubeWidth
            shader = LinearGradient(
                bounds.left, bounds.top, bounds.right, bounds.bottom,
                intArrayOf(
                    Color.rgb(18, 22, 32),
                    blend(darkColor, accentColor, 0.45f),
                    Color.rgb(12, 15, 22),
                    blend(darkColor, secondaryColor, 0.50f),
                    Color.rgb(24, 28, 40)
                ),
                floatArrayOf(0f, 0.28f, 0.52f, 0.78f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, baseChrome)

        // 3. Mid liquid-silver & colored environment reflection core
        val midReflection = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = tubeWidth * 0.64f
            shader = LinearGradient(
                bounds.left, bounds.bottom, bounds.right, bounds.top,
                intArrayOf(
                    accentColor,
                    Color.rgb(225, 232, 244),
                    glowColor,
                    Color.rgb(42, 48, 66),
                    Color.rgb(244, 247, 252)
                ),
                floatArrayOf(0f, 0.25f, 0.50f, 0.74f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.save()
        canvas.translate(-tubeWidth * 0.05f, -tubeWidth * 0.06f)
        canvas.drawPath(path, midReflection)
        canvas.restore()

        // 4. Lower colored bounce-light rim along the underside of the chrome curve
        val rimGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = tubeWidth * 0.22f
            color = withAlpha(accentColor, 220)
        }
        canvas.save()
        canvas.translate(tubeWidth * 0.18f, tubeWidth * 0.20f)
        canvas.drawPath(path, rimGlow)
        canvas.restore()

        // 5. Razor-sharp white specular studio light streak along the upper ridge
        val specularStreak = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = tubeWidth * 0.18f
            shader = LinearGradient(
                bounds.left, bounds.top, bounds.right, bounds.bottom,
                intArrayOf(
                    withAlpha(Color.WHITE, 245),
                    withAlpha(glowColor, 200),
                    withAlpha(Color.WHITE, 255),
                    withAlpha(Color.WHITE, 140)
                ),
                floatArrayOf(0f, 0.4f, 0.75f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.save()
        canvas.translate(-tubeWidth * 0.16f, -tubeWidth * 0.18f)
        canvas.drawPath(path, specularStreak)
        canvas.restore()
    }

    fun drawLiquidChromeSwiss(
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
        val tubeW = max(24f, unit * 0.048f)

        if (!isFrontPass) {
            // BACK PASS: Pentagram / Swiss International Architectural Grid + Offset Photo Window + Back Chrome Loop
            val ruleColor = if (isLightBase) withAlpha(darkColor, 55) else withAlpha(lightColor, 48)
            val accentRuleColor = withAlpha(accentColor, 155)
            val hairline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = max(1.1f, unit * 0.0015f)
                color = ruleColor
            }
            val accentHairline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = max(1.4f, unit * 0.002f)
                color = accentRuleColor
            }

            // Swiss modular grid divisions across the canvas
            val m = unit * 0.055f
            val col1 = w * 0.34f
            val col2 = w * 0.68f
            val row1 = h * 0.24f
            val row2 = h * 0.78f

            canvas.drawLine(m, row1, w - m, row1, hairline)
            canvas.drawLine(m, row2, w - m, row2, hairline)
            canvas.drawLine(col1, m, col1, h - m * 1.6f, hairline)
            canvas.drawLine(col2, row1, col2, row2, hairline)

            // Precision Swiss registration crosshairs (+) at grid intersections
            val crossR = unit * 0.012f
            val intersections = listOf(
                col1 to row1,
                col2 to row1,
                col1 to row2,
                col2 to row2
            )
            for ((ix, iy) in intersections) {
                canvas.drawLine(ix - crossR, iy, ix + crossR, iy, accentHairline)
                canvas.drawLine(ix, iy - crossR, ix, iy + crossR, accentHairline)
            }

            // Micro-monospace Swiss exhibition metadata stamps along the grid lines
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
                textSize = max(10.5f, unit * 0.0145f)
                color = withAlpha(if (isLightBase) darkColor else glowColor, (185 * panelFactor).roundToInt())
            }
            canvas.drawText("SWISS GRID // 03", m + unit * 0.008f, row1 - unit * 0.010f, metaPaint)
            canvas.drawText("FIG. 2026 // SPECULAR", col1 + unit * 0.012f, row1 - unit * 0.010f, metaPaint)

            // Back Loop of the 3D Liquid Chrome S-Curve (passes BEHIND the photo frame!)
            val backLoop = Path().apply {
                moveTo(rect.left - unit * 0.04f, rect.top + rect.height() * 0.72f)
                cubicTo(
                    rect.left + rect.width() * 0.18f, rect.top + rect.height() * 0.20f,
                    rect.left + rect.width() * 0.55f, rect.top + rect.height() * 0.92f,
                    rect.right + unit * 0.03f, rect.top + rect.height() * 0.28f
                )
            }
            drawLiquidChromeTube(
                canvas = canvas,
                path = backLoop,
                tubeWidth = tubeW * 0.85f,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                shadowStrength = shadowStrength,
                bounds = rect
            )

            // Offset Geometric Photo Aperture inside `rect`
            val photoBox = RectF(
                rect.left + rect.width() * 0.10f,
                rect.top + rect.height() * 0.06f,
                rect.right - rect.width() * 0.08f,
                rect.bottom - rect.height() * 0.06f
            )
            val cornerR = max(6f, unit * 0.010f)
            val photoClip = Path().apply { addRoundRect(photoBox, cornerR, cornerR, Path.Direction.CW) }

            if (shadowStrength > 0.04f) {
                val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(Color.BLACK, (165 * shadowStrength * panelFactor).roundToInt())
                    maskFilter = BlurMaskFilter(max(16f, unit * 0.028f), BlurMaskFilter.Blur.NORMAL)
                }
                canvas.save()
                canvas.translate(unit * 0.012f, unit * 0.020f)
                canvas.drawPath(photoClip, sp)
                canvas.restore()
            }

            canvas.save()
            canvas.clipPath(photoClip)
            if (primaryPhoto != null && !primaryPhoto.isRecycled) {
                val adj = doc.slotAdjust(0)
                drawCrop(
                    canvas = canvas,
                    bmp = primaryPhoto,
                    dest = photoBox,
                    zoom = adj.zoom.coerceIn(1f, 3.5f),
                    focusX = adj.focusX.coerceIn(0f, 1f),
                    focusY = adj.focusY.coerceIn(0f, 1f)
                )
            } else {
                drawGenerativeGalleryCanvas(
                    canvas = canvas,
                    dest = photoBox,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    glowColor = glowColor,
                    darkColor = darkColor,
                    deepColor = deepColor
                )
            }
            canvas.restore()

            // Crisp double-rule Swiss exhibition frame around the photo window
            val outerFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(2f, unit * 0.0028f)
                color = withAlpha(if (isLightBase) darkColor else Color.WHITE, 215)
            }
            canvas.drawPath(photoClip, outerFramePaint)

            val offsetFrame = RectF(photoBox).apply { inset(-unit * 0.012f, -unit * 0.012f) }
            canvas.drawRoundRect(offsetFrame, cornerR * 1.4f, cornerR * 1.4f, accentHairline)
        } else {
            // FRONT PASS: The 3D Specular Liquid-Chrome Ribbon Crest sweeping OVER the photo frame & weaving with type!
            val frontWave = Path().apply {
                moveTo(rect.left + rect.width() * 0.02f, rect.top + rect.height() * 0.18f)
                cubicTo(
                    rect.left + rect.width() * 0.38f, rect.top - rect.height() * 0.14f,
                    rect.left + rect.width() * 0.56f, rect.top + rect.height() * 1.08f,
                    rect.right - rect.width() * 0.02f, rect.top + rect.height() * 0.64f
                )
            }
            drawLiquidChromeTube(
                canvas = canvas,
                path = frontWave,
                tubeWidth = tubeW,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                shadowStrength = shadowStrength,
                bounds = rect
            )

            // Floating specular liquid-chrome spheres near the ribbon inflexion points
            val orbs = listOf(
                Triple(rect.left + rect.width() * 0.16f, rect.top + rect.height() * 0.82f, tubeW * 0.38f),
                Triple(rect.right - rect.width() * 0.14f, rect.top + rect.height() * 0.18f, tubeW * 0.30f)
            )
            for ((ox, oy, orad) in orbs) {
                val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        ox - orad * 0.32f, oy - orad * 0.32f, orad * 1.35f,
                        intArrayOf(Color.WHITE, glowColor, accentColor, Color.rgb(16, 20, 30)),
                        floatArrayOf(0f, 0.28f, 0.65f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(ox, oy, orad, orbPaint)
            }
        }
    }

    // ============================================================================================
    // 4. ISOMETRIC MUSEUM PLINTHS ("Floating Gallery Showcase")
    // ============================================================================================

    private fun drawIsometricPedestal(
        canvas: Canvas,
        topCx: Float,
        topCy: Float,
        rx: Float,
        ry: Float,
        pillarH: Float,
        topColor: Int,
        leftColor: Int,
        rightColor: Int,
        accentColor: Int,
        glowColor: Int,
        label: String,
        unit: Float,
        shadowStrength: Float
    ) {
        val botCy = topCy + pillarH

        // Contact floor shadow ellipse beneath the pedestal base
        if (shadowStrength > 0.04f) {
            val floorShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (165 * shadowStrength).roundToInt())
                maskFilter = BlurMaskFilter(max(12f, unit * 0.024f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawOval(
                RectF(topCx - rx * 1.15f, botCy - ry * 0.25f, topCx + rx * 1.15f, botCy + ry * 1.35f),
                floorShadow
            )
        }

        // 1. Left Front Isometric Face
        val leftFace = Path().apply {
            moveTo(topCx - rx, topCy)
            lineTo(topCx, topCy + ry)
            lineTo(topCx, botCy + ry)
            lineTo(topCx - rx, botCy)
            close()
        }
        val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                topCx - rx, topCy, topCx, botCy + ry,
                intArrayOf(leftColor, blend(leftColor, Color.BLACK, 0.32f)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(leftFace, leftPaint)

        // 2. Right Side Isometric Face (deeper chiaroscuro shadow)
        val rightFace = Path().apply {
            moveTo(topCx, topCy + ry)
            lineTo(topCx + rx, topCy)
            lineTo(topCx + rx, botCy)
            lineTo(topCx, botCy + ry)
            close()
        }
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                topCx, topCy + ry, topCx + rx, botCy,
                intArrayOf(rightColor, blend(rightColor, Color.BLACK, 0.45f)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(rightFace, rightPaint)

        // 3. Top Diamond Isometric Face (brightest studio overhead illumination)
        val topFace = Path().apply {
            moveTo(topCx, topCy - ry)
            lineTo(topCx + rx, topCy)
            lineTo(topCx, topCy + ry)
            lineTo(topCx - rx, topCy)
            close()
        }
        val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                topCx - rx, topCy - ry, topCx + rx, topCy + ry,
                intArrayOf(blend(topColor, Color.WHITE, 0.22f), topColor),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(topFace, topPaint)

        // 4. Specular Bevel Edges on the 3 visible top/vertical ridges
        val bevelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.4f, unit * 0.002f)
            color = withAlpha(glowColor, 185)
        }
        canvas.drawPath(topFace, bevelPaint)
        canvas.drawLine(topCx, topCy + ry, topCx, botCy + ry, bevelPaint)

        // 5. Engraved Isometric Module Index Numeral on the Left Front Face
        if (label.isNotEmpty() && pillarH > ry * 1.4f) {
            val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
                textSize = (rx * 0.32f).coerceIn(13f, 32f)
                color = withAlpha(glowColor, 215)
            }
            val nx = topCx - rx * 0.72f
            val ny = topCy + ry * 0.65f + numPaint.textSize
            canvas.drawText(label, nx, ny, numPaint)

            // Glowing accent LED strip below the engraved number
            val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = max(2.2f, unit * 0.003f)
                color = accentColor
            }
            canvas.drawLine(
                nx,
                ny + unit * 0.010f,
                nx + rx * 0.42f,
                ny + unit * 0.010f + ry * 0.42f,
                stripPaint
            )
        }
    }

    fun drawIsometricMuseumPlinths(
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

        val cx = rect.centerX()
        val floorY = rect.top + rect.height() * 0.86f

        // 1. Overhead Volumetric Museum Spotlight Cones illuminating the 3 plinths
        val conePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, rect.top + rect.height() * 0.35f, max(rect.width(), rect.height()) * 0.58f,
                intArrayOf(
                    withAlpha(glowColor, ((if (isLightBase) 68f else 115f) * panelFactor).roundToInt()),
                    withAlpha(accentColor, ((if (isLightBase) 28f else 48f) * panelFactor).roundToInt()),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, conePaint)

        // Stone/Acrylic Plinth Palette
        val pTop = if (isLightBase) Color.rgb(248, 245, 238) else blend(deepColor, accentColor, 0.32f)
        val pLeft = if (isLightBase) Color.rgb(224, 219, 210) else blend(deepColor, darkColor, 0.35f)
        val pRight = if (isLightBase) Color.rgb(196, 190, 180) else blend(darkColor, Color.BLACK, 0.38f)

        val rxSide = rect.width() * 0.16f
        val rySide = rxSide * 0.44f
        val rxHero = rect.width() * 0.21f
        val ryHero = rxHero * 0.44f

        // 2. Left Stepped Plinth (01)
        val leftCx = cx - rect.width() * 0.27f
        val leftTopY = floorY - rect.height() * 0.24f
        drawIsometricPedestal(
            canvas = canvas,
            topCx = leftCx,
            topCy = leftTopY,
            rx = rxSide,
            ry = rySide,
            pillarH = floorY - leftTopY,
            topColor = pTop,
            leftColor = pLeft,
            rightColor = pRight,
            accentColor = accentColor,
            glowColor = glowColor,
            label = "01",
            unit = unit,
            shadowStrength = shadowStrength
        )

        // Small glowing geometric crystal orb resting atop Left Plinth 01
        val orb1R = rxSide * 0.26f
        val orb1Cy = leftTopY - orb1R * 0.85f
        val orb1Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                leftCx - orb1R * 0.3f, orb1Cy - orb1R * 0.3f, orb1R * 1.3f,
                intArrayOf(Color.WHITE, glowColor, accentColor, darkColor),
                floatArrayOf(0f, 0.3f, 0.7f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(leftCx, orb1Cy, orb1R, orb1Paint)

        // 3. Right Stepped Plinth (03)
        val rightCx = cx + rect.width() * 0.27f
        val rightTopY = floorY - rect.height() * 0.19f
        drawIsometricPedestal(
            canvas = canvas,
            topCx = rightCx,
            topCy = rightTopY,
            rx = rxSide,
            ry = rySide,
            pillarH = floorY - rightTopY,
            topColor = pTop,
            leftColor = pLeft,
            rightColor = pRight,
            accentColor = accentColor,
            glowColor = glowColor,
            label = "03",
            unit = unit,
            shadowStrength = shadowStrength
        )

        // Floating isometric ring sculpture resting atop Right Plinth 03
        val ringR = rxSide * 0.28f
        val ringCy = rightTopY - ringR * 0.95f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(4f, unit * 0.008f)
            shader = LinearGradient(
                rightCx - ringR, ringCy - ringR, rightCx + ringR, ringCy + ringR,
                intArrayOf(Color.WHITE, accentColor, secondaryColor),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(rightCx, ringCy, ringR, ringPaint)

        // 4. Center Hero Plinth (02 — Tallest Showcase Pedestal)
        val heroTopY = floorY - rect.height() * 0.33f
        drawIsometricPedestal(
            canvas = canvas,
            topCx = cx,
            topCy = heroTopY,
            rx = rxHero,
            ry = ryHero,
            pillarH = floorY - heroTopY,
            topColor = blend(pTop, accentColor, 0.18f),
            leftColor = blend(pLeft, accentColor, 0.14f),
            rightColor = pRight,
            accentColor = accentColor,
            glowColor = glowColor,
            label = "02",
            unit = unit,
            shadowStrength = shadowStrength
        )

        // 5. 3D Isometric Monolithic Art Slab / Display Screen rising above the Center Hero Plinth
        val slabW = rxHero * 1.48f
        val slabH = rect.height() * 0.40f
        val tiltDrop = ryHero * 0.58f
        val slabCenterX = cx
        val slabBotY = heroTopY - ryHero * 0.15f
        val slabTopY = slabBotY - slabH

        val slabQuad = floatArrayOf(
            slabCenterX - slabW * 0.5f, slabTopY - tiltDrop * 0.5f,
            slabCenterX + slabW * 0.5f, slabTopY + tiltDrop * 0.5f,
            slabCenterX + slabW * 0.5f, slabBotY + tiltDrop * 0.5f,
            slabCenterX - slabW * 0.5f, slabBotY - tiltDrop * 0.5f
        )

        // Contact shadow cast by the floating monolith onto the top face of Hero Plinth 02
        val plinthTopShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(Color.BLACK, 130)
            maskFilter = BlurMaskFilter(max(8f, unit * 0.014f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawOval(
            RectF(cx - rxHero * 0.55f, heroTopY - ryHero * 0.35f, cx + rxHero * 0.55f, heroTopY + ryHero * 0.35f),
            plinthTopShadow
        )

        // 3D acrylic thickness side edge on the right & top of the isometric monolith
        val thickDx = unit * 0.018f
        val thickDy = -unit * 0.010f
        val rightEdgePath = Path().apply {
            moveTo(slabQuad[2], slabQuad[3])
            lineTo(slabQuad[2] + thickDx, slabQuad[3] + thickDy)
            lineTo(slabQuad[4] + thickDx, slabQuad[5] + thickDy)
            lineTo(slabQuad[4], slabQuad[5])
            close()
        }
        val topEdgePath = Path().apply {
            moveTo(slabQuad[0], slabQuad[1])
            lineTo(slabQuad[0] + thickDx, slabQuad[1] + thickDy)
            lineTo(slabQuad[2] + thickDx, slabQuad[3] + thickDy)
            lineTo(slabQuad[2], slabQuad[3])
            close()
        }
        val sideAcrylicPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                slabQuad[2], slabQuad[3], slabQuad[4] + thickDx, slabQuad[5],
                intArrayOf(glowColor, accentColor, blend(accentColor, Color.BLACK, 0.5f)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(rightEdgePath, sideAcrylicPaint)
        canvas.drawPath(topEdgePath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = glowColor })

        // Render the monolith artwork / photo offscreen and warp via 3D homography
        val srcW = 440
        val srcH = 540
        val slabBmp = Bitmap.createBitmap(srcW, srcH, Bitmap.Config.ARGB_8888)
        val slabCanvas = Canvas(slabBmp)
        val slabRect = RectF(0f, 0f, srcW.toFloat(), srcH.toFloat())

        if (primaryPhoto != null && !primaryPhoto.isRecycled) {
            val adj = doc.slotAdjust(0)
            drawCrop(
                canvas = slabCanvas,
                bmp = primaryPhoto,
                dest = slabRect,
                zoom = adj.zoom.coerceIn(1f, 3.5f),
                focusX = adj.focusX.coerceIn(0f, 1f),
                focusY = adj.focusY.coerceIn(0f, 1f)
            )
        } else {
            drawGenerativeGalleryCanvas(
                canvas = slabCanvas,
                dest = slabRect,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                deepColor = deepColor
            )
        }

        // Glass sheen & museum border inside the monolith
        val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, srcW.toFloat(), srcH * 0.6f,
                intArrayOf(withAlpha(Color.WHITE, 55), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        slabCanvas.drawRect(slabRect, sheen)

        val srcCorners = floatArrayOf(
            0f, 0f,
            srcW.toFloat(), 0f,
            srcW.toFloat(), srcH.toFloat(),
            0f, srcH.toFloat()
        )
        val matrix = Matrix()
        if (matrix.setPolyToPoly(srcCorners, 0, slabQuad, 0, 4)) {
            canvas.save()
            canvas.concat(matrix)
            canvas.drawBitmap(slabBmp, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }
        slabBmp.recycle()

        // Crisp illuminated front bezel around the isometric monolith
        val slabOutline = Path().apply {
            moveTo(slabQuad[0], slabQuad[1])
            lineTo(slabQuad[2], slabQuad[3])
            lineTo(slabQuad[4], slabQuad[5])
            lineTo(slabQuad[6], slabQuad[7])
            close()
        }
        val bezelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, unit * 0.003f)
            color = withAlpha(Color.WHITE, 210)
        }
        canvas.drawPath(slabOutline, bezelPaint)
    }

    // ============================================================================================
    // 5. ANALOG CONTACT SHEET & RED WAX MARKER ("Magnum Photographer's Proof Desk")
    // ============================================================================================

    fun drawAnalogContactWax(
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

        canvas.save()
        canvas.rotate(-2.4f, rect.centerX(), rect.centerY())

        val sheetCorner = max(6f, unit * 0.009f)

        // 1. Cast drop shadow beneath the silver-gelatin contact proof sheet
        if (shadowStrength > 0.04f) {
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.BLACK, (175 * shadowStrength * panelFactor).roundToInt())
                maskFilter = BlurMaskFilter(max(16f, unit * 0.028f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.save()
            canvas.translate(unit * 0.012f, unit * 0.022f)
            canvas.drawRoundRect(rect, sheetCorner, sheetCorner, sp)
            canvas.restore()
        }

        // 2. Archival darkroom contact-sheet base stock (warm cream border + deep celluloid bed)
        val paperBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(246, 241, 231)
        }
        canvas.drawRoundRect(rect, sheetCorner, sheetCorner, paperBorderPaint)

        val borderInset = max(8f, unit * 0.014f)
        val bedRect = RectF(
            rect.left + borderInset,
            rect.top + borderInset,
            rect.right - borderInset,
            rect.bottom - borderInset * 2.1f
        )
        val bedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(12, 13, 17)
        }
        canvas.drawRect(bedRect, bedPaint)

        // 3. Top and Bottom 35mm Sprocket Hole Rails + Authentic Amber Kodak Film Rebate Codes
        val railH = bedRect.height() * 0.085f
        val holeW = railH * 0.56f
        val holeH = railH * 0.44f
        val holeStep = holeW * 1.85f
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(236, 231, 220)
        }
        var hx = bedRect.left + holeStep * 0.6f
        while (hx < bedRect.right - holeW) {
            val topHole = RectF(hx, bedRect.top + (railH - holeH) * 0.5f, hx + holeW, bedRect.top + (railH + holeH) * 0.5f)
            val botHole = RectF(hx, bedRect.bottom - railH + (railH - holeH) * 0.5f, hx + holeW, bedRect.bottom - railH + (railH + holeH) * 0.5f)
            canvas.drawRoundRect(topHole, 2.5f, 2.5f, holePaint)
            canvas.drawRoundRect(botHole, 2.5f, 2.5f, holePaint)
            hx += holeStep
        }

        // Amber Kodak/Ilford darkroom rebate markings strip
        val rebatePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = max(9f, unit * 0.012f)
            color = Color.rgb(245, 166, 35)
        }
        val rebateYTop = bedRect.top + railH + rebatePaint.textSize * 1.05f
        val rebateYBot = bedRect.bottom - railH - rebatePaint.textSize * 0.35f
        canvas.drawText("KODAK TRI-X 400 // SAFETY FILM 5063", bedRect.left + borderInset * 0.8f, rebateYTop, rebatePaint)
        canvas.drawText("→ 35A              → 36A (HERO SELECT)              → 37", bedRect.left + borderInset * 0.8f, rebateYBot, rebatePaint)

        // 4. Contact Sheet Frames: Two Left B&W Proof Strips (35, 35A) + Large Right Hero Color Frame (36A)
        val contentTop = rebateYTop + unit * 0.012f
        val contentBot = rebateYBot - rebatePaint.textSize - unit * 0.012f
        val contentPad = borderInset * 0.8f
        val gap = max(8f, unit * 0.012f)

        val leftColW = (bedRect.width() - contentPad * 2f - gap) * 0.34f
        val rightColW = (bedRect.width() - contentPad * 2f - gap) - leftColW
        val totalH = (contentBot - contentTop).coerceAtLeast(40f)
        val halfH = (totalH - gap) * 0.5f

        val frame35 = RectF(bedRect.left + contentPad, contentTop, bedRect.left + contentPad + leftColW, contentTop + halfH)
        val frame35A = RectF(bedRect.left + contentPad, contentTop + halfH + gap, bedRect.left + contentPad + leftColW, contentBot)
        val heroFrame36A = RectF(frame35.right + gap, contentTop, frame35.right + gap + rightColW, contentBot)

        val p0 = photos.getOrNull(0)
        val p1 = photos.getOrNull(1) ?: p0
        val p2 = photos.getOrNull(2) ?: p0

        val bwMatrix = ColorMatrix().apply { setSaturation(0f) }
        val bwPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(bwMatrix)
        }

        // Draw B&W contact frames 35 & 35A
        val sideFrames = listOf(
            Triple(frame35, p1, 1),
            Triple(frame35A, p2, 2)
        )
        for ((fr, bmp, slotIdx) in sideFrames) {
            canvas.save()
            canvas.clipRect(fr)
            if (bmp != null && !bmp.isRecycled) {
                val adj = doc.slotAdjust(slotIdx)
                val zoomVar = if (p1 === p0 && slotIdx == 1) (adj.zoom * 1.25f) else if (p2 === p0 && slotIdx == 2) (adj.zoom * 1.15f) else adj.zoom
                val fxVar = if (p1 === p0 && slotIdx == 1) (adj.focusX * 0.7f) else adj.focusX
                drawCrop(canvas, bmp, fr, zoomVar.coerceIn(1f, 3.5f), fxVar.coerceIn(0f, 1f), adj.focusY.coerceIn(0f, 1f), bwPaint)
            } else {
                drawGenerativeGalleryCanvas(canvas, fr, Color.GRAY, Color.DKGRAY, Color.LTGRAY, Color.BLACK, Color.DKGRAY)
            }
            // Subtle darkroom silver dimmer on non-selected frames
            canvas.drawRect(fr, Paint().apply { color = Color.argb(65, 0, 0, 0) })
            canvas.restore()

            // Diagonal grease-pencil "reject / alternate" slash across frame 35
            if (slotIdx == 1) {
                val rejectPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                    strokeWidth = max(2.5f, unit * 0.004f)
                    color = Color.argb(150, 239, 68, 68)
                }
                canvas.drawLine(fr.left + fr.width() * 0.18f, fr.bottom - fr.height() * 0.18f, fr.right - fr.width() * 0.18f, fr.top + fr.height() * 0.18f, rejectPaint)
            }
        }

        // Draw Hero Selected Frame 36A in full rich color!
        canvas.save()
        canvas.clipRect(heroFrame36A)
        if (p0 != null && !p0.isRecycled) {
            val adj0 = doc.slotAdjust(0)
            drawCrop(
                canvas = canvas,
                bmp = p0,
                dest = heroFrame36A,
                zoom = adj0.zoom.coerceIn(1f, 3.5f),
                focusX = adj0.focusX.coerceIn(0f, 1f),
                focusY = adj0.focusY.coerceIn(0f, 1f)
            )
        } else {
            drawGenerativeGalleryCanvas(
                canvas = canvas,
                dest = heroFrame36A,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                glowColor = glowColor,
                darkColor = darkColor,
                deepColor = deepColor
            )
        }
        canvas.restore()

        // 5. Hand-Drawn Red/Crimson China-Marker (Wax Grease Pencil) Proof Circle around Hero Frame 36A!
        val waxColor = Color.rgb(239, 35, 60) // Magnum classic red grease pencil
        val cx = heroFrame36A.centerX()
        val cy = heroFrame36A.centerY()
        val rx = heroFrame36A.width() * 0.48f
        val ry = heroFrame36A.height() * 0.47f

        // Multi-pass organic hand-drawn wax loop (2.15 revolutions with slight hand tremor & crayon texture)
        for (pass in 0..2) {
            val waxPath = Path()
            val steps = 76
            val startDeg = -28f + pass * 7f
            val sweepDeg = 395f
            for (i in 0..steps) {
                val t = i.toFloat() / steps.toFloat()
                val deg = startDeg + sweepDeg * t
                val rad = Math.toRadians(deg.toDouble())
                // Organic hand-sketched radial drift
                val driftX = sin(t * 9.0 + pass * 1.4).toFloat() * unit * 0.008f + (t - 0.5f) * unit * 0.014f
                val driftY = cos(t * 11.0 - pass * 1.1).toFloat() * unit * 0.008f
                val px = cx + cos(rad).toFloat() * (rx + driftX)
                val py = cy + sin(rad).toFloat() * (ry + driftY)
                if (i == 0) waxPath.moveTo(px, py) else waxPath.lineTo(px, py)
            }
            val waxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                strokeWidth = when (pass) {
                    0 -> max(5.5f, unit * 0.0095f)
                    1 -> max(3.2f, unit * 0.0055f)
                    else -> max(2.0f, unit * 0.0032f)
                }
                color = when (pass) {
                    0 -> withAlpha(waxColor, 225)
                    1 -> withAlpha(Color.rgb(255, 90, 105), 185)
                    else -> withAlpha(Color.rgb(165, 16, 34), 175)
                }
            }
            canvas.drawPath(waxPath, waxPaint)
        }

        // Wax grease-pencil corner crop L-marks on Hero Frame 36A
        val cropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = max(3.5f, unit * 0.006f)
            color = withAlpha(waxColor, 235)
        }
        val cl = unit * 0.024f
        canvas.drawLine(heroFrame36A.left - cl * 0.3f, heroFrame36A.top, heroFrame36A.left + cl, heroFrame36A.top, cropPaint)
        canvas.drawLine(heroFrame36A.left, heroFrame36A.top - cl * 0.3f, heroFrame36A.left, heroFrame36A.top + cl, cropPaint)
        canvas.drawLine(heroFrame36A.right - cl, heroFrame36A.bottom, heroFrame36A.right + cl * 0.3f, heroFrame36A.bottom, cropPaint)
        canvas.drawLine(heroFrame36A.right, heroFrame36A.bottom - cl, heroFrame36A.right, heroFrame36A.bottom + cl * 0.3f, cropPaint)

        // 6. Bottom Curator Proof Margin Notes on the white paper border
        val marginNotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = max(11f, unit * 0.015f)
            color = Color.rgb(24, 26, 32)
        }
        val marginY = rect.bottom - borderInset * 0.55f
        canvas.drawText("MAGNUM PROOF // ROLL #04 · FRAME 36A", rect.left + borderInset * 1.1f, marginY, marginNotePaint)

        // Red stamped "SELECT ★" tag in the bottom-right paper margin
        val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = max(11.5f, unit * 0.016f)
            color = waxColor
        }
        val stampText = "[★ PRINT SELECT]"
        canvas.drawText(
            stampText,
            rect.right - borderInset * 1.1f - stampPaint.measureText(stampText),
            marginY,
            stampPaint
        )

        canvas.restore()
    }
}
