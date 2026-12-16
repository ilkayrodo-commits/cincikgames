package com.cincikgames.tikla

import android.content.Context

/** Hedeflerin ekran konumları (merkez, piksel). */
object Prefs {
    private fun p(c: Context) = c.getSharedPreferences("tikla", Context.MODE_PRIVATE)

    fun target(c: Context, i: Int, defX: Int, defY: Int): Pair<Int, Int> =
        p(c).getInt("t${i}x", defX) to p(c).getInt("t${i}y", defY)

    fun setTarget(c: Context, i: Int, x: Int, y: Int) {
        p(c).edit().putInt("t${i}x", x).putInt("t${i}y", y).apply()
    }

    fun panel(c: Context, defX: Int, defY: Int): Pair<Int, Int> =
        p(c).getInt("px", defX) to p(c).getInt("py", defY)

    fun setPanel(c: Context, x: Int, y: Int) {
        p(c).edit().putInt("px", x).putInt("py", y).apply()
    }
}
