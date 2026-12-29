package com.arvan.storystudio

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathEffect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint

object StoryRenderer {
    fun render(
        width: Int,
        height: Int,
        text: String,
        startColor: Int,
        endColor: Int,
        textColor: Int,
        textSize: Float,
        typeface: Typeface?,
        alignment: String,
        shadow: Boolean,
        outline: Boolean,
        frameStyle: String,
        frameColor: Int,
        framePadding: Float
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), startColor, endColor, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

        if (text.isNotBlank()) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                this.textSize = textSize
                this.typeface = typeface ?: Typeface.DEFAULT
                if (shadow) setShadowLayer(12f, 0f, 5f, 0x99000000.toInt())
            }
            val layoutAlignment = when (alignment) {
                "چپ" -> Layout.Alignment.ALIGN_OPPOSITE
                "وسط" -> Layout.Alignment.ALIGN_CENTER
                else -> Layout.Alignment.ALIGN_NORMAL
            }
            val maxTextWidth = (width * 0.78f).toInt()
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxTextWidth)
                .setAlignment(layoutAlignment)
                .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
                .setLineSpacing(10f, 1.12f)
                .setIncludePad(true)
                .build()
            val frameRect = RectF(
                (width - maxTextWidth) / 2f - framePadding,
                (height - layout.height) / 2f - framePadding,
                (width + maxTextWidth) / 2f + framePadding,
                (height + layout.height) / 2f + framePadding
            )
            drawFrame(canvas, frameRect, frameStyle, frameColor)
            canvas.save()
            canvas.translate((width - maxTextWidth) / 2f, (height - layout.height) / 2f)
            if (outline) {
                val strokePaint = TextPaint(paint).apply {
                    color = 0xDD101020.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = maxOf(2f, textSize * 0.045f)
                    clearShadowLayer()
                }
                val strokeLayout = StaticLayout.Builder.obtain(text, 0, text.length, strokePaint, maxTextWidth)
                    .setAlignment(layoutAlignment)
                    .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
                    .setLineSpacing(10f, 1.12f)
                    .setIncludePad(true)
                    .build()
                strokeLayout.draw(canvas)
            }
            layout.draw(canvas)
            canvas.restore()
        }
        return bitmap
    }

    private fun drawFrame(canvas: Canvas, rect: RectF, style: String, color: Int) {
        if (style == "none") return
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.style = Paint.Style.STROKE
            strokeWidth = if (style == "neon") 7f else 4f
            if (style == "dashed") pathEffect = android.graphics.DashPathEffect(floatArrayOf(18f, 10f), 0f)
            if (style == "neon") setShadowLayer(18f, 0f, 0f, color)
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            alpha = 32
            this.style = Paint.Style.FILL
        }
        when (style) {
            "underline" -> canvas.drawLine(rect.left + rect.width() * 0.2f, rect.bottom + 12f, rect.right - rect.width() * 0.2f, rect.bottom + 12f, paint)
            "bracket" -> {
                val p = Path().apply {
                    val s = rect.width() * 0.12f
                    moveTo(rect.left, rect.top + s); lineTo(rect.left, rect.top); lineTo(rect.left + s, rect.top)
                    moveTo(rect.right - s, rect.top); lineTo(rect.right, rect.top); lineTo(rect.right, rect.top + s)
                    moveTo(rect.left, rect.bottom - s); lineTo(rect.left, rect.bottom); lineTo(rect.left + s, rect.bottom)
                    moveTo(rect.right - s, rect.bottom); lineTo(rect.right, rect.bottom); lineTo(rect.right, rect.bottom - s)
                }
                canvas.drawPath(p, paint)
            }
            "double" -> {
                canvas.drawRoundRect(rect, 24f, 24f, paint)
                val inner = RectF(rect).apply { inset(9f, 9f) }
                canvas.drawRoundRect(inner, 18f, 18f, paint)
            }
            "pill" -> canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f, paint)
            "cut" -> {
                val p = Path().apply {
                    val c = 28f
                    moveTo(rect.left + c, rect.top); lineTo(rect.right - c, rect.top); lineTo(rect.right, rect.top + c)
                    lineTo(rect.right, rect.bottom - c); lineTo(rect.right - c, rect.bottom); lineTo(rect.left + c, rect.bottom)
                    lineTo(rect.left, rect.bottom - c); lineTo(rect.left, rect.top + c); close()
                }
                canvas.drawPath(p, paint)
            }
            "ribbon", "soft" -> {
                canvas.drawRoundRect(rect, 24f, 24f, fill)
                canvas.drawRoundRect(rect, 24f, 24f, paint)
            }
            "tag" -> {
                val p = Path().apply {
                    moveTo(rect.left + 24f, rect.top); lineTo(rect.right - 24f, rect.top)
                    lineTo(rect.right, rect.centerY()); lineTo(rect.right - 24f, rect.bottom)
                    lineTo(rect.left + 24f, rect.bottom); lineTo(rect.left, rect.centerY()); close()
                }
                canvas.drawPath(p, paint)
            }
            else -> canvas.drawRoundRect(rect, 24f, 24f, paint)
        }
        paint.clearShadowLayer()
    }
}
