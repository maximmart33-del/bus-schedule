package com.bus.schedule

import java.time.ZoneId
import java.time.ZonedDateTime

data class DirectionStatus(
    val past2: List<String>,
    val next3: List<String>,
    val widgetBadge: String,
    val statusType: String // "normal" | "break" | "last" | "ended"
)

object BusData {
    val MSK_ZONE: ZoneId = ZoneId.of("Europe/Moscow")

    private fun t(h: Int, m: Int): Int = h * 60 + m

    fun fmt(mins: Int): String {
        val h = (mins / 60) % 24
        val m = mins % 60
        return String.format("%02d:%02d", h, m)
    }

    private fun fmtDurSec(totalSec: Int): String {
        if (totalSec <= 0) return "сейчас"
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return if (h > 0) {
            String.format("%dч %02dм", h, m)
        } else {
            String.format("%02d:%02d", m, s)
        }
    }

    val ZAKHAROVA_49 = listOf(
        t(7, 0), t(7, 40), t(8, 20), t(9, 0), t(9, 40),
        t(10, 20), t(11, 0), t(11, 40), t(12, 20),
        t(14, 20), t(15, 0), t(15, 40), t(16, 20), t(17, 0),
        t(17, 40), t(18, 20), t(19, 0), t(19, 40), t(20, 20), t(21, 0)
    )

    val RADIOGORKA_49 = listOf(
        t(6, 40), t(7, 20), t(8, 0), t(8, 40), t(9, 20),
        t(10, 0), t(10, 40), t(11, 20), t(12, 0), t(12, 40),
        t(14, 40), t(15, 20), t(16, 0), t(16, 40), t(17, 20),
        t(18, 0), t(18, 40), t(19, 20), t(20, 0), t(20, 40)
    )

    val ZAKHAROVA_55 = listOf(
        t(7, 20), t(8, 0), t(8, 40), t(9, 20), t(10, 0),
        t(10, 40), t(11, 20), t(12, 0), t(12, 40), t(13, 20), t(14, 0),
        t(16, 0), t(16, 40), t(17, 20), t(18, 0), t(18, 40),
        t(19, 20), t(20, 0), t(20, 40)
    )

    val RADIOGORKA_55 = listOf(
        t(7, 0), t(7, 40), t(8, 20), t(9, 0), t(9, 40),
        t(10, 20), t(11, 0), t(11, 40), t(12, 20), t(13, 0), t(13, 40),
        t(15, 40), t(16, 20), t(17, 0), t(17, 40), t(18, 20),
        t(19, 0), t(19, 40), t(20, 20), t(21, 0)
    )

    fun getStatus(times: List<Int>, now: ZonedDateTime = ZonedDateTime.now(MSK_ZONE)): DirectionStatus {
        val nowSec = now.hour * 3600 + now.minute * 60 + now.second
        val secs = times.map { it * 60 }

        var breakStartIdx = -1
        for (i in 0 until secs.size - 1) {
            if (secs[i + 1] - secs[i] >= 90 * 60) {
                breakStartIdx = i
                break
            }
        }

        val nextIdx = secs.indexOfFirst { it >= nowSec }

        if (nextIdx == -1) {
            return DirectionStatus(
                past2 = listOf(fmt(times[times.size - 2]), fmt(times[times.size - 1])),
                next3 = listOf(fmt(times[0]), fmt(times[1]), fmt(times[2])),
                widgetBadge = "Завтра ${fmt(times[0])}",
                statusType = "ended"
            )
        }

        val past2 = listOf(
            if (nextIdx - 2 >= 0) fmt(times[nextIdx - 2]) else "--:--",
            if (nextIdx - 1 >= 0) fmt(times[nextIdx - 1]) else "--:--"
        )
        val next3 = listOf(
            fmt(times[nextIdx]),
            if (nextIdx + 1 < times.size) fmt(times[nextIdx + 1]) else "--:--",
            if (nextIdx + 2 < times.size) fmt(times[nextIdx + 2]) else "--:--"
        )

        val diffSec = secs[nextIdx] - nowSec
        val isBreakNow = breakStartIdx != -1 && nextIdx == breakStartIdx + 1 && nowSec > secs[breakStartIdx]
        val isLastBeforeBreak = breakStartIdx != -1 && nextIdx == breakStartIdx

        val (badge, type) = when {
            isBreakNow -> "Перерыв ${fmtDurSec(diffSec)}" to "break"
            isLastBeforeBreak -> "Посл.! ${fmtDurSec(diffSec)}" to "last"
            else -> fmtDurSec(diffSec) to "normal"
        }

        return DirectionStatus(past2, next3, badge, type)
    }
}
