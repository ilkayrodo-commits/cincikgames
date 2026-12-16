package com.cincikgames.tikla

/**
 * Tıklama takvimi: hedefler sırayla, her biri [intervalMs] arayla tıklanır.
 * 3 hedef ve 1000 ms ile tam tur 3 saniyedir: 0 sn → 1, 1 sn → 2, 2 sn → 3, 3 sn → 1 ...
 * Zaman başlangıca göre hesaplandığı için gecikmeler birikmez.
 */
class ClickPlan(val targets: Int = 3, val intervalMs: Long = 1000L) {
    /** n. tıklamanın hedefi (0 tabanlı). */
    fun targetOf(n: Long): Int = (n % targets).toInt()

    /** n. tıklamanın başlangıca göre zamanı. */
    fun timeOf(n: Long): Long = n * intervalMs

    /** Tam bir turun süresi. */
    val periodMs: Long get() = targets * intervalMs
}
