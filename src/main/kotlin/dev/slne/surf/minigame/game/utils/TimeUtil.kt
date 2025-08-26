package dev.slne.surf.minigame.game.utils

import dev.slne.surf.surfapi.core.api.messages.adventure.buildText
import net.kyori.adventure.text.format.TextColor
import java.util.concurrent.TimeUnit


object TimeUtil {

    fun formatLongTimestamp(
        timeUnit: TimeUnit,
        time: Long,
        textColor: TextColor?
    ) = buildText {
        val hours = timeUnit.toHours(time)
        val minutes = timeUnit.toMinutes(time) % 60
        val seconds = timeUnit.toSeconds(time) % 60

        var formatted = ""

        if (hours > 0) {
            formatted += hours.toString() + " Stunde" + (if (hours > 1) "n" else "") + " "
        }

        if (minutes > 0) {
            formatted += minutes.toString() + " Minute" + (if (minutes > 1) "n" else "") + " "
        }

        if (seconds > 0) {
            formatted += seconds.toString() + " Sekunde" + (if (seconds > 1) "n" else "") + " "
        }

        text(formatted.trim { it <= ' ' }, textColor)
    }

    fun formatTimestamp(timeUnit: TimeUnit, time: Long, textColor: TextColor?) = buildText {
        text(formatTimestampString(timeUnit, time), textColor)
    }

    fun formatTimestampString(timeUnit: TimeUnit, time: Long): String {
        val hours = timeUnit.toHours(time)
        val minutes = timeUnit.toMinutes(time) % 60
        val seconds = timeUnit.toSeconds(time) % 60

        return "%1$02d:%2$02d:%3$02d".format(hours, minutes, seconds)
    }
}