package com.example.calendarapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Calendar
import android.widget.Toast
import com.example.calendarapp.ui.theme.CalendarAppTheme

class MonthFragment : Fragment(R.layout.fragment_month) {
    private val cal: Calendar = Calendar.getInstance()
    private lateinit var tvTitle: TextView
    private lateinit var btnPrev: Button
    private lateinit var btnNext: Button
    private lateinit var rv: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tvTitle = view.findViewById(R.id.tvMonthTitle)
        btnPrev = view.findViewById(R.id.btnPrevMonth)
        btnNext = view.findViewById(R.id.btnNextMonth)
        rv = view.findViewById(R.id.rvMonth)
        rv.layoutManager = GridLayoutManager(requireContext(), 7)
        btnPrev.setOnClickListener {
            cal.add(Calendar.MONTH, -1)
            refreshMonth()
        }
        btnNext.setOnClickListener {
            cal.add(Calendar.MONTH, 1)
            refreshMonth()
        }
        refreshMonth()
    }
    private fun refreshMonth() {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        tvTitle.text = sdf.format(cal.time)
        val items = buildMonthGrid(cal)
        rv.adapter = MonthAdapter(items) {item ->
            if (!item.inCurrentMonth) return@MonthAdapter
            val (start, end) = dayRangeMills(item.year, item.month, item.day)
            val i = Intent(requireContext(), DayEventsActivity::class.java)
            i.putExtra(DayEventsActivity.EXTRA_DAY_START, start)
            i.putExtra(DayEventsActivity.EXTRA_DAY_END, end)
            startActivity(i)
        }
    }
    private fun buildMonthGrid(monthCal: Calendar): List<DayItem> {
        val tmp = monthCal.clone() as Calendar
        tmp.set(Calendar.DAY_OF_MONTH, 1)
        val year = tmp.get(Calendar.YEAR)
        val month0 = tmp.get(Calendar.MONTH)
        val month = month0 + 1
        val firstDayOfWeek = tmp.get(Calendar.DAY_OF_WEEK)
        val startOffset = (firstDayOfWeek + 5) % 7
        tmp.add(Calendar.DAY_OF_MONTH, -startOffset)
        val result = ArrayList<DayItem>(42)
        repeat(42) {
            val y = tmp.get(Calendar.YEAR)
            val m = tmp.get(Calendar.MONTH) + 1
            val d = tmp.get(Calendar.DAY_OF_MONTH)
            val inCurrent = (y == year && m == month)
            result.add(DayItem(y, m, d, inCurrent))
            tmp.add(Calendar.DAY_OF_MONTH, 1)
        }
        return result
    }
    private fun dayRangeMills(year: Int, month: Int,day: Int): Pair<Long, Long> {
        val c = Calendar.getInstance()
        c.set(Calendar.YEAR, year)
        c.set(Calendar.MONTH, month-1)
        c.set(Calendar.DAY_OF_MONTH, day)
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        val start = c.timeInMillis
        c.add(Calendar.DAY_OF_MONTH, 1)
        val end = c.timeInMillis - 1
        return start to end
    }
}