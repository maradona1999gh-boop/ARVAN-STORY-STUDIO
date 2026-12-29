package com.arvan.storystudio

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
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
        fontStyle: String,
        alignment: String,
        shadow: Boolean,
        outline: Boolean,
        backgroundImage: Bitmap? = null
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        backgroundPaint.shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            startColor, endColor, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

        backgroundImage?.let { image ->
            val scale = maxOf(width.toFloat() / image.width, height.toFloat() / image.height)
            val scaledWidth = image.width * scale
            val scaledHeight = image.height * scale
            val left = (width - scaledWidth) / 2f
            val top = (height - scaledHeight) / 2f
            val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(image, null, RectF(left, top, left + scaledWidth, top + scaledHeight), imagePaint)
        }

        if (text.isNotBlank()) {
            val typeface = when (fontStyle) {
                "Serif" -> Typeface.create("serif", Typeface.NORMAL)
                "Monospace" -> Typeface.create("monospace", Typeface.NORMAL)
                "Bold" -> Typeface.create("sans-serif", Typeface.BOLD)
                else -> Typeface.create("sans-serif", Typeface.NORMAL)
            }
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                this.textSize = textSize
                typeface = typeface
                if (shadow) setShadowLayer(12f, 0f, 5f, 0x99000000.toInt())
            }
            val layoutAlignment = when (alignment) {
                "چپ" -> Layout.Alignment.ALIGN_OPPOSITE
                "وسط" -> Layout.Alignment.ALIGN_CENTER
                else -> Layout.Alignment.ALIGN_NORMAL
            }
            val maxTextWidth = (width * 0.82f).toInt()
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxTextWidth)
                .setAlignment(layoutAlignment)
                .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
                .setLineSpacing(10f, 1.12f)
                .setIncludePad(true)
                .build()
            val top = (height - layout.height) / 2f
            canvas.save()
            canvas.translate((width - maxTextWidth) / 2f, top)
            if (outline) {
                val strokePaint = TextPaint(paint).apply {
                    color = 0xDD101020.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = 5f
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
}
