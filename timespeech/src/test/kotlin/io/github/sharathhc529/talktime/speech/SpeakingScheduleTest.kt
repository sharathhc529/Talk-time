package io.github.sharathhc529.talktime.speech

import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SpeakingScheduleTest {

    private fun at(hour: Int, minute: Int, second: Int = 0, day: Int = 15) =
        LocalDateTime.of(2024, 1, day, hour, minute, second)

    private val morning = SpeakingWindow.ofMinutes(5 * 60, 7 * 60)!!
    private val evening = SpeakingWindow.ofMinutes(18 * 60, 20 * 60)!!
    private val every5 = SpeakingInterval.EVERY_5_MINUTES

    @Test
    fun `multiple disjoint timers alternate start and stop`() {
        val schedule = SpeakingSchedule(listOf(morning, evening))

        assertTrue(at(5, 30) in schedule)
        assertTrue(at(19, 0) in schedule)
        assertFalse(at(12, 0) in schedule)

        assertEquals(SpeakingWindow.Change(at(5, 0), starts = true), schedule.nextChangeAfter(at(3, 0)))
        assertEquals(SpeakingWindow.Change(at(7, 1), starts = false), schedule.nextChangeAfter(at(6, 0)))
        assertEquals(SpeakingWindow.Change(at(18, 0), starts = true), schedule.nextChangeAfter(at(7, 1)))
        assertEquals(SpeakingWindow.Change(at(20, 1), starts = false), schedule.nextChangeAfter(at(19, 0)))
        assertEquals(SpeakingWindow.Change(at(5, 0, day = 16), starts = true), schedule.nextChangeAfter(at(20, 1)))

        assertTrue(schedule.isLastAnnouncement(every5, at(7, 0)))
        assertTrue(schedule.isLastAnnouncement(every5, at(20, 0)))
        assertFalse(schedule.isLastAnnouncement(every5, at(6, 55)))
    }

    @Test
    fun `overlapping timers stay active until the final end`() {
        val first = SpeakingWindow.ofMinutes(5 * 60, 7 * 60)!!
        val second = SpeakingWindow.ofMinutes(6 * 60, 8 * 60)!!
        val schedule = SpeakingSchedule(listOf(first, second))

        // Inside first window: stop at 07:01 is skipped because second window is active until 08:00.
        assertEquals(SpeakingWindow.Change(at(8, 1), starts = false), schedule.nextChangeAfter(at(5, 30)))
        assertFalse(schedule.isLastAnnouncement(every5, at(7, 0)))
        assertTrue(schedule.isLastAnnouncement(every5, at(8, 0)))
    }

    @Test
    fun `disabled or empty timers produce no schedule`() {
        val timers = listOf(
            CustomTimer(5 * 60, 7 * 60, enabled = false),
            CustomTimer(8 * 60, 8 * 60, enabled = true),
        )
        val schedule = SpeakingSchedule.fromTimers(timers)
        assertTrue(schedule.isEmpty)
        assertNull(schedule.nextChangeAfter(at(6, 0)))
    }

    @Test
    fun `timer serialization round trip`() {
        val timers = listOf(
            CustomTimer(5 * 60, 7 * 60, enabled = true),
            CustomTimer(22 * 60, 6 * 60, enabled = false),
        )
        val encoded = CustomTimer.encode(timers)
        assertEquals(timers, CustomTimer.decode(encoded))
        assertEquals(emptyList(), CustomTimer.decode(""))
    }
}
