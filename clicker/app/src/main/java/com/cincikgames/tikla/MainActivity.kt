package com.cincikgames.tikla

import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** Kurulum ve kontrol: erişilebilirlik izni, paneli gösterme, kullanım. */
class MainActivity : AppCompatActivity() {

    private val d get() = resources.displayMetrics.density
    private fun dp(v: Int) = (v * d).toInt()
    private lateinit var state: TextView
    private lateinit var mainBtn: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(28))
        }
        col.addView(text(getString(R.string.app_name), 28f, bold = true))
        col.addView(text("3 hedef · saniyede 1 tıklama · 3 saniyede tam tur · sonsuz döngü", 14f, 0xFF9AA3B5.toInt()).apply {
            setPadding(0, dp(4), 0, dp(20))
        })

        state = text("", 15f, bold = true).apply { setPadding(dp(14), dp(12), dp(14), dp(12)) }
        col.addView(state, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))

        mainBtn = button("") { onMain() }
        col.addView(mainBtn, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(12) })

        col.addView(section("Nasıl kullanılır?"))
        col.addView(text(
            "1. Paneli göster: ekrana 1, 2, 3 numaralı hedefler ve küçük bir panel gelir.\n" +
                "2. Hedefleri tıklanacak yerlerin üstüne sürükleyip bırak (ortadaki nokta tam tıklama yeridir).\n" +
                "3. Paneldeki ▶ ile başlat: 1 → 2 → 3 → 1 … saniyede bir tıklar, sen durdurana kadar devam eder.\n" +
                "4. ⏸ ile durdur. Durunca hedefleri yeniden sürükleyebilirsin.\n" +
                "5. 👁 çalışırken hedefleri gizler, ✕ paneli kapatır. Panel ≡ tutamağından taşınır.",
            14f, 0xFFD0D5DF.toInt(),
        ))

        col.addView(section("İzin açılmıyorsa (Android 13 ve üstü)"))
        col.addView(text(
            "Play Store dışından kurulan uygulamalarda erişilebilirlik anahtarı gri görünebilir. " +
                "Aşağıdaki düğmeyle uygulama bilgisine git → sağ üstteki ⋮ → \"Kısıtlanmış ayarlara izin ver\", " +
                "sonra izni tekrar aç.",
            14f, 0xFFD0D5DF.toInt(),
        ))
        col.addView(button("Uygulama bilgisini aç", primary = false) {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(10) })

        col.addView(section("Xiaomi / Redmi / POCO"))
        col.addView(text(
            "Erişilebilirlik servisi arka planda kapanırsa: Ayarlar → Uygulamalar → Cincik Tıkla → Pil tasarrufu → " +
                "\"Kısıtlama yok\" seç ve otomatik başlatmayı aç.",
            14f, 0xFFD0D5DF.toInt(),
        ))

        col.addView(section("Gizlilik"))
        col.addView(text(getString(R.string.a11y_desc), 13f, 0xFF9AA3B5.toInt()))

        setContentView(ScrollView(this).apply { addView(col) })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun serviceEnabled(): Boolean {
        if (ClickService.instance != null) return true
        val list = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        val me = ComponentName(this, ClickService::class.java).flattenToString()
        return list.split(':').any { it.equals(me, ignoreCase = true) }
    }

    private fun refresh() {
        val on = serviceEnabled()
        state.text = if (on) "✅ İzin açık — hazır" else "⚠️ Erişilebilirlik izni kapalı"
        state.background = rounded(if (on) 0xFF173A28.toInt() else 0xFF3A2A17.toInt())
        mainBtn.text = when {
            !on -> "Erişilebilirlik iznini aç"
            ClickService.instance?.isShowing() == true -> "Panel ekranda ✓ (gizle)"
            else -> "Paneli göster"
        }
    }

    private fun onMain() {
        val svc = ClickService.instance
        when {
            !serviceEnabled() || svc == null -> {
                val i = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // Doğrudan bu servisin ayarına gitmeyi dene
                    i.putExtra(":settings:fragment_args_key", ComponentName(this, ClickService::class.java).flattenToString())
                }
                startActivity(i)
            }
            svc.isShowing() -> { svc.hideOverlay(); refresh() }
            else -> {
                svc.showOverlay()
                moveTaskToBack(true)   // ana ekrana/öteki uygulamaya dönüp hedefleri yerleştir
            }
        }
    }

    // ------------------------------------------------------------ küçük parçalar

    private fun text(s: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setLineSpacing(0f, 1.15f)
    }

    private fun text(s: String, size: Float, bold: Boolean) = text(s, size, Color.WHITE, bold)

    private fun section(s: String) = text(s, 17f, bold = true).apply { setPadding(0, dp(24), 0, dp(8)) }

    private fun button(label: String, primary: Boolean = true, onClick: () -> Unit) = text(label, 16f, bold = true).apply {
        gravity = Gravity.CENTER
        setPadding(dp(16), dp(14), dp(16), dp(14))
        background = rounded(if (primary) 0xFF3D7DFF.toInt() else 0xFF262A35.toInt())
        setOnClickListener { onClick() }
    }

    private fun rounded(c: Int) = GradientDrawable().apply { cornerRadius = 14 * d; setColor(c) }
}
