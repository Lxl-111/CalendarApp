package com.example.calendarapp
import android.os.Build
import android.icu.util.ChineseCalendar
import java.util.Calendar
object LunarUtil {
    private val lunarMonthNames = arrayOf(
        "", "正", "二", "三", "四", "五", "六",
        "七", "八", "九", "十", "冬", "腊"
    )
    private val lunarDayNames = arrayOf(
        "",
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    )
    fun lunarShort(year: Int, month: Int, day: Int): String{
        if (Build.VERSION.SDK_INT < 24) return ""
        val cc = ChineseCalendar()
        val g = Calendar.getInstance()
        g.set(Calendar.YEAR, year)
        g.set(Calendar.MONTH, month-1)
        g.set(Calendar.DAY_OF_MONTH, day)
        g.set(Calendar.HOUR_OF_DAY, 0)
        g.set(Calendar.MINUTE, 0)
        g.set(Calendar.SECOND, 0)
        g.set(Calendar.MILLISECOND, 0)
        cc.timeInMillis = g.timeInMillis
        val lunarMonth = cc.get(ChineseCalendar.MONTH)+1
        val lunarDay = cc.get(ChineseCalendar.DAY_OF_MONTH)
        val isLeap = cc.get(ChineseCalendar.IS_LEAP_MONTH) == 1
        val m = (if (isLeap) "闰" else "") + lunarMonthNames[lunarMonth] + "月"
        val d = lunarDayNames.getOrElse(lunarDay) {""}
        return if (lunarDay == 1) m else d
    }
    fun lunarLong(year: Int, month: Int, day: Int): String {
        if(Build.VERSION.SDK_INT < 24) return ""
        val cc = ChineseCalendar()
        val g = Calendar.getInstance()
        g.set(year, month-1, day, 0, 0, 0)
        g.set(Calendar.MILLISECOND, 0)
        cc.timeInMillis = g.timeInMillis
        val lunarMonth = cc.get(ChineseCalendar.MONTH) + 1
        val lunarDay = cc.get(ChineseCalendar.DAY_OF_MONTH)
        val isLeap = cc.get(ChineseCalendar.IS_LEAP_MONTH) == 1
        val m = (if (isLeap) "闰" else "") + lunarMonthNames[lunarMonth] + "月"
        val d = lunarDayNames.getOrElse(lunarDay) {""}
        return "农历: $m$d"
    }
}