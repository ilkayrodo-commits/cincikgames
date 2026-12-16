package com.cincikgames.tikla

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

/** Numaralı hedef: dış halka, artı işareti, numara; tıklanınca kısa bir dalga. */
class TargetView(context: Context, private val number: Int, private val color: Int) : View(context) {

    private val d = resources.displayMetrics.density
    val sizePx = (64 * d).toInt()

    var running = false
        set(v) { field = v; invalidate() }
    private var pulse = 0f

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) = setMeasuredDimension(sizePx, sizePx)

    /** Tıklama anında halka dalgası. */
    fun flash() {
        pulse = 1f
        val start = System.nanoTime()
        postOnAnimation(object : Runnable {
            override fun run() {
                pulse = 1f - ((System.nanoTime() - start) / 4e8f)
                invalidate()
                if (pulse > 0f) postOnAnimation(this) else pulse = 0f
            }
        })
    }

    override fun onDraw(canvas: Canvas) {
        val c = width / 2f
        val r = width * 0.30f
        val a = if (running) 150 else 235
        // dalga
        if (pulse > 0f) {
            ring.color = Color.argb((200 * pulse).toInt(), 255, 255, 255)
            ring.strokeWidth = 3 * d
            canvas.drawCircle(c, c, r + (1f - pulse) * width * 0.18f, ring)
        }
        fill.color = Color.argb(a / 2, Color.red(color), Color.green(color), Color.blue(color))
        canvas.drawCircle(c, c, r, fill)
        ring.color = Color.argb(a, 255, 255, 255)
        ring.strokeWidth = 2.5f * d
        canvas.drawCircle(c, c, r, ring)
        // tam tıklama noktası
        fill.color = Color.argb(a, 255, 255, 255)
        canvas.drawCircle(c, c, 2.5f * d, fill)
        ring.strokeWidth = 1.5f * d
        canvas.drawLine(c - r * 0.6f, c, c - r * 0.25f, c, ring)
        canvas.drawLine(c + r * 0.25f, c, c + r * 0.6f, c, ring)
        canvas.drawLine(c, c - r * 0.6f, c, c - r * 0.25f, ring)
        canvas.drawLine(c, c + r * 0.25f, c, c + r * 0.6f, ring)
        // numara rozeti
        fill.color = Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
        val bx = c + r * 0.85f
        val by = c - r * 0.85f
        canvas.drawCircle(bx, by, 9 * d, fill)
        text.textSize = 12 * d
        text.alpha = a
        canvas.drawText(number.toString(), bx, by + 4.2f * d, text)
    }
}
