package com.blankspaces.android

import com.blankspaces.android.data.repository.ScreenTimeCalculator
import com.blankspaces.android.data.repository.UsageEventSample
import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenTimeCalculatorTest {

    @Test
    fun calculatesClosedAndOngoingSessionsAccurately() {
        val events = listOf(
            UsageEventSample("com.app.a", ScreenTimeCalculator.TYPE_RESUMED, 1_000L),
            UsageEventSample("com.app.a", ScreenTimeCalculator.TYPE_PAUSED, 61_000L), // 60s
            UsageEventSample("com.app.b", ScreenTimeCalculator.TYPE_RESUMED, 100_000L) // ongoing until 220_000L = 120s
        )
        val total = ScreenTimeCalculator.calculateTotalMillis(events, nowMillis = 220_000L)
        assertEquals(180_000L, total)
    }

    @Test
    fun formatsArabicAndEnglishDurations() {
        val twoHoursFifteen = (2 * 60 + 15) * 60_000L
        assertEquals("2 س 15 د", ScreenTimeCalculator.formatDuration(twoHoursFifteen, isArabic = true))
        assertEquals("2h 15m", ScreenTimeCalculator.formatDuration(twoHoursFifteen, isArabic = false))

        val fortyMinutes = 40 * 60_000L
        assertEquals("40 د", ScreenTimeCalculator.formatDuration(fortyMinutes, isArabic = true))
        assertEquals("40m", ScreenTimeCalculator.formatDuration(fortyMinutes, isArabic = false))
    }
}
