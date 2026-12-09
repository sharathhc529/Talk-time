package io.github.sharathhc529.talktime.speech.lang

import io.github.sharathhc529.talktime.speech.ClockTime
import io.github.sharathhc529.talktime.speech.PhraseOptions
import io.github.sharathhc529.talktime.speech.SpeakingInterval
import io.github.sharathhc529.talktime.speech.TimePhraseGenerator
import io.github.sharathhc529.talktime.speech.TimeStyle

object Kannada : TimePhraseGenerator {

    private val numbers = listOf(
        "ಸೊನ್ನೆ", "ಒಂದು", "ಎರಡು", "ಮೂರು", "ನಾಲ್ಕು", "ಐದು", "ಆರು", "ಏಳು", "ಎಂಟು", "ಒಂಬತ್ತು",
        "ಹತ್ತು", "ಹನ್ನೊಂದು", "ಹನ್ನೆರಡು", "ಹದಿಮೂರು", "ಹದಿನಾಲ್ಕು", "ಹದಿನೈದು", "ಹದಿನಾರು", "ಹದಿನೇಳು", "ಹದಿನೆಂಟು", "ಹತ್ತೊಂಬತ್ತು",
        "ಇಪ್ಪತ್ತು", "ಇಪ್ಪತ್ತೊಂದು", "ಇಪ್ಪತ್ತೆರಡು", "ಇಪ್ಪತ್ತಮೂರು", "ಇಪ್ಪತ್ತನಾಲ್ಕು", "ಇಪ್ಪತ್ತೈದು", "ಇಪ್ಪತ್ತಾರು", "ಇಪ್ಪತ್ತೇಳು", "ಇಪ್ಪತ್ತೆಂಟು", "ಇಪ್ಪತ್ತೊಂಬತ್ತು",
        "ಮೂವತ್ತು", "ಮೂವತ್ತೊಂದು", "ಮೂವತ್ತೆರಡು", "ಮೂವತ್ತಮೂರು", "ಮೂವತ್ತನಾಲ್ಕು", "ಮೂವತ್ತೈದು", "ಮೂವತ್ತಾರು", "ಮೂವತ್ತೇಳು", "ಮೂವತ್ತೆಂಟು", "ಮೂವತ್ತೊಂಬತ್ತು",
        "ನಲವತ್ತು", "ನಲವತ್ತೊಂದು", "ನಲವತ್ತೆರಡು", "ನಲವತ್ತಮೂರು", "ನಲವತ್ತನಾಲ್ಕು", "ನಲವತ್ತೈದು", "ನಲವತ್ತಾರು", "ನಲವತ್ತೇಳು", "ನಲವತ್ತೆಂಟು", "ನಲವತ್ತೊಂಬತ್ತು",
        "ಐವತ್ತು", "ಐವತ್ತೊಂದು", "ಐವತ್ತೆರಡು", "ಐವತ್ತಮೂರು", "ಐವತ್ತನಾಲ್ಕು", "ಐವತ್ತೈದು", "ಐವತ್ತಾರು", "ಐವತ್ತೇಳು", "ಐವತ್ತೆಂಟು", "ಐವತ್ತೊಂಬತ್ತು",
    )

    fun number(n: Int) = numbers[n]

    override fun phrase(time: ClockTime, options: PhraseOptions): String {
        val text = if (options.style == TimeStyle.COMMON) {
            val base = common(time)
            if (options.timeOfDay) dayPart(time) + " " + base else base
        } else {
            val base = formal(time, options.is24Hour, options.seconds)
            if (options.timeOfDay && !options.is24Hour) dayPart(time) + " " + base else base
        }
        val withIntro = if (options.introText) "ಸಮಯ ಈಗ $text" else text
        return withIntro.trim()
    }

    private fun dayPart(time: ClockTime): String {
        val hour = time.hour
        val minute = time.minute
        return when {
            hour == 0 && minute == 0 -> "ಮಧ್ಯರಾತ್ರಿ"
            hour <= 4 -> "ಮುಂಜಾನೆ"
            hour <= 11 -> "ಬೆಳಗ್ಗೆ"
            hour == 12 && minute == 0 -> "ಮಧ್ಯಾಹ್ನ"
            hour <= 16 -> "ಮಧ್ಯಾಹ್ನ"
            hour <= 19 -> "ಸಂಜೆ"
            else -> "ರಾತ್ರಿ"
        }
    }

    private fun hourCommonQuarterPast(hour: Int): String = when (hour) {
        1 -> "ಒಂದೂ ಕಾಲು"
        2 -> "ಎರಡೂ ಕಾಲು"
        3 -> "ಮೂರು ಕಾಲು"
        4 -> "ನಾಲ್ಕೂ ಕಾಲು"
        5 -> "ಐದೂ ಕಾಲು"
        6 -> "ಆರೂ ಕಾಲು"
        7 -> "ಏಳೂ ಕಾಲು"
        8 -> "ಎಂಟೂ ಕಾಲು"
        9 -> "ಒಂಬತ್ತೂ ಕಾಲು"
        10 -> "ಹತ್ತೂ ಕಾಲು"
        11 -> "ಹನ್ನೊಂದೂ ಕಾಲು"
        12 -> "ಹನ್ನೆರಡೂ ಕಾಲು"
        else -> number(hour) + " ಗಂಟೆ ಹದಿನೈದು ನಿಮಿಷ"
    }

    private fun hourCommonHalfPast(hour: Int): String = when (hour) {
        1 -> "ಒಂದೂವರೆ"
        2 -> "ಎರಡೂವರೆ"
        3 -> "ಮೂರುವರೆ"
        4 -> "ನಾಲ್ಕೂವರೆ"
        5 -> "ಐದೂವರೆ"
        6 -> "ಆರೂವರೆ"
        7 -> "ಏಳೂವರೆ"
        8 -> "ಎಂಟೂವರೆ"
        9 -> "ಒಂಬತ್ತೂವರೆ"
        10 -> "ಹತ್ತೂವರೆ"
        11 -> "ಹನ್ನೊಂದೂವರೆ"
        12 -> "ಹನ್ನೆರಡೂವರೆ"
        else -> number(hour) + " ಗಂಟೆ ಮೂವತ್ತು ನಿಮಿಷ"
    }

    private fun common(time: ClockTime): String {
        val hour = time.dialHour
        val minute = time.minute

        return when {
            minute == 0 -> number(hour) + " ಗಂಟೆ"
            minute == 15 -> hourCommonQuarterPast(hour)
            minute == 30 -> hourCommonHalfPast(hour)
            else -> number(hour) + " ಗಂಟೆ " + number(minute) + " ನಿಮಿಷ"
        }
    }

    private fun formal(time: ClockTime, is24Hour: Boolean, withSeconds: Boolean): String {
        val minute = time.minute
        val hour = if (!is24Hour) time.dialHour else time.hour
        var text = if (minute == 0) {
            number(hour) + " ಗಂಟೆ"
        } else {
            number(hour) + " ಗಂಟೆ " + number(minute) + " ನಿಮಿಷ"
        }
        val second = time.second
        if (withSeconds && second != 0) {
            text += " " + number(second) + " ಸೆಕೆಂಡು"
        }
        return text
    }

    override fun intervalAnnouncement(interval: SpeakingInterval): String = when (interval) {
        SpeakingInterval.EVERY_15_SECONDS -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಹದಿನೈದು ಸೆಕೆಂಡು"
        SpeakingInterval.EVERY_20_SECONDS -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಇಪ್ಪತ್ತು ಸೆಕೆಂಡು"
        SpeakingInterval.EVERY_30_SECONDS -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಮೂವತ್ತು ಸೆಕೆಂಡು"
        SpeakingInterval.EVERY_MINUTE -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ನಿಮಿಷ"
        SpeakingInterval.EVERY_EVEN_MINUTE -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಸಮ ನಿಮಿಷ"
        SpeakingInterval.EVERY_ODD_MINUTE -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಬೆಸ ನಿಮಿಷ"
        SpeakingInterval.EVERY_5_MINUTES -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಐದು ನಿಮಿಷ"
        SpeakingInterval.EVERY_10_MINUTES -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಹತ್ತು ನಿಮಿಷ"
        SpeakingInterval.EVERY_15_MINUTES -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಹದಿನೈದು ನಿಮಿಷ"
        SpeakingInterval.EVERY_20_MINUTES -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಇಪ್ಪತ್ತು ನಿಮಿಷ"
        SpeakingInterval.EVERY_30_MINUTES -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಮೂವತ್ತು ನಿಮಿಷ"
        SpeakingInterval.EVERY_HOUR -> "ಸಮಯದ ಅಂತರ, ಪ್ರತಿ ಗಂಟೆ"
    }
}
