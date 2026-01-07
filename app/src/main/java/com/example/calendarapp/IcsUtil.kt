package com.example.calendarapp
import com.example.calendarapp.data.EventEntity
import org.w3c.dom.Text
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.concurrent.timer

object IcsUtil {
    private val utcFmt = SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    private val utcParse = SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    private val localParse = SimpleDateFormat("yyyyMMdd'T'HHmmss", Locale.US)
    fun exportIcs(events: List<EventEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCALENDAR")
        sb.appendLine("VERSION:2.0")
        sb.appendLine("PRODID:-//CalendarApp//CN")
        sb.appendLine("CALSCALE:GREGORIAN")
        for (e in events) {
            sb.appendLine("BEGIN:VEVENT")
            sb.appendLine("UID:${e.id}@calendarapp")
            sb.appendLine("DTSTAMP:${utcFmt.format(Date(System.currentTimeMillis()))}")
            sb.appendLine("SUMMARY:${escapeText(e.title)}")
            sb.appendLine("DESCRIPTION:${escapeText(e.note)}")
            sb.appendLine("DTSTART:${utcFmt.format(Date(e.startTime))}")
            sb.appendLine("DTEND:${utcFmt.format(Date(e.endTime))}")
            sb.appendLine("END:VEVENT")
        }
        sb.appendLine("END:VCALENDAR")
        return sb.toString()
    }
    fun importIcs(icsText: String): List<EventEntity> {
        val lines = unfoldLines(icsText)
        val result =mutableListOf<EventEntity>()
        var inEvent = false
        var title: String? = null
        var note: String? = null
        var dtStart: Long? = null
        var dtEnd: Long? = null
        var durationMs: Long? = null
        fun flushEvent() {
            val t = title?.trim().orEmpty()
            val s = dtStart
            var e = dtEnd
            if (s != null && e == null && durationMs != null) {
                e = s+ durationMs!!
            }
            if (s != null && e == null) {
                e = s + 60 * 60 * 1000L
            }
            if(t.isNotEmpty() && s != null && e != null) {
                result.add(
                    EventEntity(
                        title = unescapeText(t),
                        note = unescapeText(note ?: ""),
                        startTime = s,
                        endTime = e,
                        remindTime = -1L
                    )
                )
            }
            title = null; note = null; dtStart = null; dtEnd = null
        }
        for (raw in lines) {
            val line = raw.trim()
            when {
                line.equals("BEGIN: VEVENT", ignoreCase = true) -> {
                    inEvent = true
                    durationMs = null
                    title = null; note = null; dtStart = null; dtEnd = null
                }
                line.equals("END:VEVENT", ignoreCase = true) -> {
                    if (inEvent) flushEvent()
                    inEvent = false
                }
                inEvent -> {
                    when {
                        line.startsWith("SUMMARY", ignoreCase = true) -> {
                            title = line.substringAfterLast(":", "")
                        }
                        line.startsWith("DESCRIPTION", ignoreCase = true) -> {
                            note = line.substringAfterLast(":", "")
                        }
                        line.startsWith("DTSTART", ignoreCase = true) -> {
                            val v = line.substringAfterLast(":", "")
                            dtStart = parseDateValue(v)
                        }
                        line.startsWith("DTEND", ignoreCase = true) -> {
                            val v = line.substringAfterLast(":", "")
                            dtEnd = parseDateValue(v)
                        }
                        line.startsWith("DURATION", ignoreCase = true) -> {
                            val dv = line.substringAfterLast(":", "")
                            durationMs = parseDurationToMills(dv)
                        }
                    }
                }
            }
        }
        return result
    }
    private fun parseDurationToMills(v: String): Long? {
        return try {
            var s = v.trim()
            if (!s.startsWith("P")) return null
            s = s.substring(1)
            var days = 0L
            var hours = 0L
            var mins = 0L
            var secs = 0L
            val parts = s.split("T")
            val datePart = parts[0]
            val timePart = if (parts.size > 1) parts[1] else ""
            if (datePart.contains("D")) {
                days = datePart.substringBefore("D").toLongOrNull() ?: 0L
            }
            fun readNumberBefore(ch: Char, str: String): Long {
                return if (str.contains(ch)) str.substringBefore(ch).toLongOrNull() ?: 0L else 0L
            }
            if (timePart.isNotEmpty()) {
                var t = timePart
                if (t.contains("H")) {
                    hours = readNumberBefore('H', t)
                    t = t.substringAfter("H", "")
                }
                if (t.contains("M")) {
                    mins = readNumberBefore('M', t)
                    t = t.substringAfter("M", "")
                }
                if (t.contains("S")) {
                    secs = readNumberBefore('S', t)
                }
            }
            (((days * 24 + hours) * 60 + mins) * 60 + secs) * 1000L
        } catch (_: Exception){
            null
        }
    }
    private fun unfoldLines(text: String): List<String> {
        val raw = text.replace("\r\n", "\n").split("\n")
        val out = mutableListOf<String>()
        for (l in raw) {
            if (l.startsWith(" ") || l.startsWith("\t")) {
                if (out.isNotEmpty()) out[out.lastIndex] = out.last() + l.trimStart()
            } else {
                out.add(l)
            }
        }
        return out
    }
    private fun parseDateValue(v: String): Long? {
        fun tryParse(fmt: java.text.SimpleDateFormat): Long? =
            try { fmt.parse(v)?.time } catch (_: Exception) {null}
        val utcNoSec = java.text.SimpleDateFormat("yyyyMMdd'T'HHmm'Z'", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        val localNoSec = java.text.SimpleDateFormat("yyyyMMdd'T'HHmm", java.util.Locale.US)
        return try {
            when {
                v.endsWith("Z") -> tryParse(utcParse) ?: tryParse(utcNoSec)
                v.contains("T") -> tryParse(localParse) ?: tryParse(localNoSec)
                v.length == 8 -> {
                    val y = v.substring(0, 4).toInt()
                    val m = v.substring(4, 6).toInt()
                    val d = v.substring(6, 8).toInt()
                    val cal = java.util.Calendar.getInstance()
                    cal.set(y, m - 1, d, 0, 0, 0)
                    cal.set(java.util.Calendar.MILLISECOND, 0)
                    cal.timeInMillis
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }
    private fun escapeText(s: String): String =
        s.replace("\\", "\\\\")
            .replace("\n", "\\n")
            .replace(";", "\\;")
            .replace(",", "\\,")
    private fun unescapeText(s: String): String =
        s.replace("\\n", "\n")
            .replace("\\;", ";")
            .replace("\\,", ",")
            .replace("\\\\", "\\")
}