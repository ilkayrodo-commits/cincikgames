package com.cincikgames.tikla

import org.junit.Assert.assertEquals
import org.junit.Test

class ClickPlanTest {
    private val plan = ClickPlan(3, 1000L)

    @Test
    fun cyclesThroughThreeTargetsEverySecond() {
        // 0,1,2 sn: hedef 1,2,3 — 3 sn: tekrar hedef 1
        assertEquals(listOf(0, 1, 2, 0, 1, 2, 0), (0L..6L).map { plan.targetOf(it) })
        assertEquals(listOf(0L, 1000L, 2000L, 3000L), (0L..3L).map { plan.timeOf(it) })
        assertEquals(3000L, plan.periodMs)
    }

    @Test
    fun keepsGoingForever() {
        // çok uzun süre sonra bile sıra ve zaman kaymaz
        val n = 1_000_000L
        assertEquals((n % 3).toInt(), plan.targetOf(n))
        assertEquals(n * 1000L, plan.timeOf(n))
    }
}
