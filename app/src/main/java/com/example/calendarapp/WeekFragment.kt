package com.example.calendarapp
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.calendarapp.data.AppDatabase
import com.example.calendarapp.ui.theme.CalendarAppTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
class WeekFragment : Fragment(R.layout.fragment_week) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val tvTitle = view.findViewById<TextView>(R.id.tvWeekTitle)
        val rv = view.findViewById<RecyclerView>(R.id.rvWeek)
        val (weekStart, weekEnd) = weekRangeMonday()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        tvTitle.text = "本周: ${sdf.format(Date(weekStart))} ~ ${sdf.format(Date(weekEnd))}"
        val dao = AppDatabase.get(requireContext()).eventDao()
        val adapter = WeekEventAdapter(
            onItemClick = {event ->
                val i = Intent(requireContext(), EditEventActivity::class.java)
                i.putExtra(EditEventActivity.EXTRA_EVENT_ID, event.id)
                i.putExtra(EditEventActivity.EXTRA_DAY_START, dayStartOf(event.startTime))
                startActivity(i)
            },
            onItemLongClick = {event ->
                viewLifecycleOwner.lifecycleScope.launch {
                    ReminderScheduler.cancel(requireContext(), event.id)
                    dao.delete(event)
                }
            }
        )
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter
        viewLifecycleOwner.lifecycleScope.launch {
            dao.getEventsBetween(weekStart, weekEnd).collect { list ->
                adapter.submit(list)
            }
        }
    }
    private fun weekRangeMonday(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 7)
        val end = cal.timeInMillis - 1
        return start to end
    }
    private fun dayStartOf(timeMillis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timeMillis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}