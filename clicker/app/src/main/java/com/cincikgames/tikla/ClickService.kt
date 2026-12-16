package com.cincikgames.tikla

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

/**
 * Erişilebilirlik servisi: 3 sürüklenebilir hedef + kontrol paneli gösterir,
 * çalışırken hedeflere sırayla, saniyede bir dokunur (tam tur 3 sn), durdurulana kadar.
 */
class ClickService : AccessibilityService() {

    private lateinit var wm: WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private val plan = ClickPlan(targets = 3, intervalMs = 1000L)
    private val colors = intArrayOf(Color.parseColor("#E5484D"), Color.parseColor("#2FBF71"), Color.parseColor("#3D7DFF"))

    private val targets = ArrayList<TargetView>()
    private val targetLps = ArrayList<WindowManager.LayoutParams>()
    private var panel: View? = null
    private var panelLp: WindowManager.LayoutParams? = null
    private lateinit var playBtn: TextView
    private lateinit var eyeBtn: TextView
    private lateinit var status: TextView

    private var running = false
    private var targetsVisible = true
    private var startAt = 0L
    private var count = 0L

    private var d = 1f
    private var screenW = 1
    private var screenH = 1

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        d = resources.displayMetrics.density
        showOverlay()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { stop() }

    override fun onDestroy() {
        stop()
        hideOverlay()
        instance = null
        super.onDestroy()
    }

    // ------------------------------------------------------------ katmanlar

    private fun overlayParams(w: Int, h: Int, x: Int, y: Int) = WindowManager.LayoutParams(
        w, h, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        this.x = x
        this.y = y
    }

    fun isShowing() = panel != null

    fun showOverlay() {
        if (panel != null) return
        readScreen()
        // hedefler
        for (i in 0 until 3) {
            val v = TargetView(this, i + 1, colors[i])
            val (cx, cy) = Prefs.target(this, i, screenW / 2, (screenH * (0.35f + i * 0.15f)).toInt())
            val lp = overlayParams(v.sizePx, v.sizePx, cx - v.sizePx / 2, cy - v.sizePx / 2)
            makeDraggable(v, lp) { nx, ny -> Prefs.setTarget(this, i, nx + v.sizePx / 2, ny + v.sizePx / 2) }
            wm.addView(v, lp)
            targets.add(v)
            targetLps.add(lp)
        }
        // panel
        val p = buildPanel()
        val (px, py) = Prefs.panel(this, (12 * d).toInt(), (screenH * 0.15f).toInt())
        val lp = overlayParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, px, py)
        panel = p
        panelLp = lp
        wm.addView(p, lp)
        updateUi()
    }

    fun hideOverlay() {
        stop()
        for (v in targets) try { wm.removeView(v) } catch (_: Exception) {}
        targets.clear()
        targetLps.clear()
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
        panelLp = null
    }

    private fun buildPanel(): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((8 * d).toInt(), (6 * d).toInt(), (8 * d).toInt(), (8 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 16 * d
                setColor(Color.argb(235, 22, 24, 31))
                setStroke((1 * d).toInt(), Color.argb(60, 255, 255, 255))
            }
        }
        val handle = TextView(this).apply {
            text = "≡ Tıkla"
            textSize = 12f
            setTextColor(Color.argb(200, 255, 255, 255))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, (4 * d).toInt())
        }
        box.addView(handle)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        playBtn = button("▶") { if (running) stop() else start() }
        eyeBtn = button("👁") { targetsVisible = !targetsVisible; updateUi() }
        val close = button("✕") { hideOverlay() }
        row.addView(playBtn)
        row.addView(eyeBtn)
        row.addView(close)
        box.addView(row)
        status = TextView(this).apply {
            textSize = 11f
            setTextColor(Color.argb(210, 255, 255, 255))
            gravity = Gravity.CENTER
            setPadding(0, (4 * d).toInt(), 0, 0)
        }
        box.addView(status)
        // paneli tutamaktan (ve boş alanından) sürükle
        makeDraggable(box, null) { nx, ny -> Prefs.setPanel(this, nx, ny) }
        return box
    }

    private fun button(label: String, onClick: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 18f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        background = GradientDrawable().apply { cornerRadius = 12 * d; setColor(Color.argb(255, 44, 48, 60)) }
        layoutParams = LinearLayout.LayoutParams((44 * d).toInt(), (40 * d).toInt()).apply {
            marginStart = (3 * d).toInt(); marginEnd = (3 * d).toInt()
        }
        setOnClickListener { onClick() }
    }

    private fun updateUi() {
        if (panel == null) return
        playBtn.text = if (running) "⏸" else "▶"
        (playBtn.background as GradientDrawable).setColor(if (running) Color.parseColor("#E5484D") else Color.parseColor("#2FBF71"))
        eyeBtn.alpha = if (targetsVisible) 1f else 0.5f
        status.text = if (running) "Tur ${count / 3 + 1} · hedef ${plan.targetOf(count) + 1}" else "Hazır · 1→2→3"
        for ((i, v) in targets.withIndex()) {
            v.running = running
            v.visibility = if (targetsVisible || !running) View.VISIBLE else View.INVISIBLE
            val lp = targetLps[i]
            // Çalışırken hedefler dokunmayı alttaki uygulamaya geçirir (tıklama oraya gitsin).
            lp.flags = if (running) lp.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            else lp.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            try { wm.updateViewLayout(v, lp) } catch (_: Exception) {}
        }
    }

    /** Sürükle-bırak; kısa dokunuşlar (tıklamalar) çocuk görünümlere kalır. */
    @SuppressLint("ClickableViewAccessibility")
    private fun makeDraggable(v: View, fixedLp: WindowManager.LayoutParams?, onMoved: (Int, Int) -> Unit) {
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var dragging = false
        val slop = 6 * d
        val listener = View.OnTouchListener { _, e ->
            val lp = fixedLp ?: panelLp ?: return@OnTouchListener false
            val root = if (fixedLp != null) v else panel ?: return@OnTouchListener false
            if (running && fixedLp != null) return@OnTouchListener false
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY; startX = lp.x; startY = lp.y; dragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.rawX - downX
                    val dy = e.rawY - downY
                    if (!dragging && (abs(dx) > slop || abs(dy) > slop)) dragging = true
                    if (dragging) {
                        lp.x = startX + dx.toInt()
                        lp.y = startY + dy.toInt()
                        try { wm.updateViewLayout(root, lp) } catch (_: Exception) {}
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (dragging) onMoved(lp.x, lp.y)
                    true
                }
                else -> false
            }
        }
        v.setOnTouchListener(listener)
        // panelde: düğmeler kendi tıklamalarını alır, panelin geri kalanı sürükler
        if (v is LinearLayout) for (i in 0 until v.childCount) {
            val c = v.getChildAt(i)
            if (c !is LinearLayout) c.setOnTouchListener(listener)
        }
    }

    // ------------------------------------------------------------ tıklama döngüsü

    fun start() {
        if (running || targets.size < 3) return
        running = true
        count = 0
        startAt = SystemClock.uptimeMillis() + 300   // dokunmalar geçirgen olsun diye kısa bekleme
        updateUi()
        handler.postAtTime(tick, startAt)
    }

    fun stop() {
        running = false
        handler.removeCallbacks(tick)
        updateUi()
    }

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            val i = plan.targetOf(count)
            val lp = targetLps[i]
            val v = targets[i]
            tap(lp.x + v.sizePx / 2f, lp.y + v.sizePx / 2f)
            if (targetsVisible) v.flash()
            count++
            updateStatus()
            handler.postAtTime(this, startAt + plan.timeOf(count))
        }
    }

    private fun updateStatus() {
        if (panel != null) status.text = "Tur ${count / 3 + 1} · sıradaki ${plan.targetOf(count) + 1}"
    }

    private fun tap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x.coerceAtLeast(0f), y.coerceAtLeast(0f)) }
        val g = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 40))
            .build()
        dispatchGesture(g, null, null)
    }

    @Suppress("DEPRECATION")
    private fun readScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val b = wm.currentWindowMetrics.bounds
            screenW = b.width(); screenH = b.height()
        } else {
            val m = DisplayMetrics()
            wm.defaultDisplay.getRealMetrics(m)
            screenW = m.widthPixels; screenH = m.heightPixels
        }
    }

    companion object {
        @Volatile var instance: ClickService? = null
    }
}
