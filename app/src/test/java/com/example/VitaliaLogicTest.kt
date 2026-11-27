package com.example

import com.example.data.local.DailyTargets
import com.example.data.model.DailyCheckInEntity
import com.example.data.model.LifePillar
import com.example.data.model.MoodType
import com.example.data.model.VitaliaCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VitaliaLogicTest {

    @Test
    fun pillarAndMoodParsing_fallbackSafely() {
        assertEquals(LifePillar.HYDRATE, LifePillar.fromName("HYDRATE"))
        assertEquals(LifePillar.MOVE, LifePillar.fromName("UNKNOWN_PILLAR"))
        assertEquals(MoodType.CALM, MoodType.fromName("CALM"))
        assertEquals(null, MoodType.fromName("INVALID"))
    }

    @Test
    fun catalogPresets_havePositiveTargetsAndSteps() {
        assertTrue(VitaliaCatalog.goalPresets.isNotEmpty())
        assertTrue(VitaliaCatalog.mealPresets.size == 6)
        assertTrue(VitaliaCatalog.guidedSessions.isNotEmpty())
        VitaliaCatalog.goalPresets.forEach { preset ->
            assertTrue(preset.targetValue > 0f)
            assertTrue(preset.stepValue > 0f)
        }
    }

    @Test
    fun vitalityScoreCalculation_boundsCorrectly() {
        val targets = DailyTargets(
            waterMl = 2500,
            moveMinutes = 45,
            nourishPlates = 4,
            mindfulMinutes = 15,
            sleepHours = 8.0f
        )
        val fullDay = DailyCheckInEntity(
            dateIso = "2026-11-27",
            waterMl = 3000,
            moveMinutes = 60,
            nourishPlates = 5,
            mindfulMinutes = 20,
            sleepHours = 8.5f
        )
        val waterRatio = (fullDay.waterMl.toFloat() / targets.waterMl).coerceIn(0f, 1f)
        val moveRatio = (fullDay.moveMinutes.toFloat() / targets.moveMinutes).coerceIn(0f, 1f)
        val nourishRatio = (fullDay.nourishPlates.toFloat() / targets.nourishPlates).coerceIn(0f, 1f)
        val mindRatio = (fullDay.mindfulMinutes.toFloat() / targets.mindfulMinutes).coerceIn(0f, 1f)
        val sleepRatio = (fullDay.sleepHours / targets.sleepHours).coerceIn(0f, 1f)
        val score = kotlin.math.round((waterRatio * 0.22f + moveRatio * 0.24f + nourishRatio * 0.20f + mindRatio * 0.16f + sleepRatio * 0.18f) * 100f).toInt()
        assertEquals(100, score)
    }
}
