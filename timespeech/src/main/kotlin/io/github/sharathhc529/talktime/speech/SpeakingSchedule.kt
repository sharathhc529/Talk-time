package io.github.sharathhc529.talktime.speech

import java.time.LocalDateTime
import java.time.LocalTime

/** A user-configured daily time window in minutes after midnight. */
data class CustomTimer(
    val startMinute: Int,
    val endMinute: Int,
    val enabled: Boolean = true,
) {
    fun toWindow(): SpeakingWindow? =
        if (enabled) SpeakingWindow.ofMinutes(startMinute, endMinute) else null

    companion object {
        fun encode(timers: List<CustomTimer>): String = timers.joinToString(";") {
            val start = it.startMinute.mod(SpeakingWindow.MINUTES_PER_DAY)
            val end = it.endMinute.mod(SpeakingWindow.MINUTES_PER_DAY)
            "$start-$end-${if (it.enabled) 1 else 0}"
        }

        fun decode(raw: String): List<CustomTimer> {
            if (raw.isBlank()) return emptyList()
            return raw.split(';').mapNotNull { entry ->
                val parts = entry.split('-')
                if (parts.size < 2) return@mapNotNull null
                val start = parts[0].toIntOrNull()?.takeIf { it in 0 until SpeakingWindow.MINUTES_PER_DAY } ?: return@mapNotNull null
                val end = parts[1].toIntOrNull()?.takeIf { it in 0 until SpeakingWindow.MINUTES_PER_DAY } ?: return@mapNotNull null
                val enabled = parts.getOrNull(2)?.let { it != "0" } ?: true
                CustomTimer(start, end, enabled)
            }
        }
    }
}

/**
 * Combined daily schedule across one or more [SpeakingWindow]s.
 *
 * The speaking clock is active whenever [now] falls inside any window, and stops once an interval
 * leaves all windows.
 */
data class SpeakingSchedule(val windows: List<SpeakingWindow>) {

    val isEmpty: Boolean get() = windows.isEmpty()

    operator fun contains(time: LocalTime): Boolean = windows.any { time in it }

    operator fun contains(time: LocalDateTime): Boolean = windows.any { time in it }

    /** Whether [time] is the last announcement of [interval] before leaving all active windows. */
    fun isLastAnnouncement(interval: SpeakingInterval, time: LocalDateTime): Boolean =
        time in this && interval.nextAfter(time) !in this

    /**
     * The next start or stop strictly after [now], or null when the schedule is empty or covers
     * the entire 24-hour day without gaps.
     */
    fun nextChangeAfter(now: LocalDateTime): SpeakingWindow.Change? {
        if (windows.isEmpty()) return null
        if (windows.size == 1) return windows.first().nextChangeAfter(now)

        val nextStop = windows
            .map { nextOccurrence(it.end.plusMinutes(1), now) }
            .filter { it !in this }
            .minOrNull()

        if (now in this) {
            return nextStop?.let { SpeakingWindow.Change(it, starts = false) }
        }

        val nextStart = windows.minOf { nextOccurrence(it.start, now) }
        return if (nextStop != null && nextStop < nextStart) {
            SpeakingWindow.Change(nextStop, starts = false)
        } else {
            SpeakingWindow.Change(nextStart, starts = true)
        }
    }

    private fun nextOccurrence(time: LocalTime, now: LocalDateTime): LocalDateTime {
        val today = now.toLocalDate().atTime(time)
        return if (today > now) today else today.plusDays(1)
    }

    companion object {
        fun fromTimers(timers: List<CustomTimer>): SpeakingSchedule =
            SpeakingSchedule(timers.mapNotNull { it.toWindow() })
    }
}
