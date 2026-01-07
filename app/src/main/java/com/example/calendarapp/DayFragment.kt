package com.example.calendarapp
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.calendarapp.data.AppDatabase
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
class DayFragment : Fragment(R.layout.fragment_day) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val tvTitle = view.findViewById<TextView>(R.id.tvDayTitle)
        val rv = view.findViewById<RecyclerView>(R.id.rvDay)
        val btnAdd = view.findViewById<Button>(R.id.btnAddDay)
        val (dayStart, dayEnd) = todayRange()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        tvTitle.text = "今日日程：${sdf.format(Date(dayStart))}"
        val dao = AppDatabase.get(requireContext()).eventDao()
        val adapter = SimpleEventAdapter(
            onItemClick = {event ->
                val i = Intent(requireContext(), EditEventActivity::class.java)
                i.putExtra(EditEventActivity.EXTRA_EVENT_ID, event.id)
                i.putExtra(EditEventActivity.EXTRA_DAY_START, dayStart)
                startActivity(i)
            },
            onItemLongClick = {event ->
                viewLifecycleOwner.lifecycleScope.launch {
                    ReminderScheduler.cancel(requireContext(), event.id)
                    dao.delete(event)
                }
            }
        )
        rv.layoutManager= LinearLayoutManager(requireContext())
        rv.adapter = adapter
        viewLifecycleOwner.lifecycleScope.launch {
            dao.getEventsOfDay(dayStart, dayEnd).collect { list ->
                adapter.submit(list)
            }
        }
        btnAdd.setOnClickListener {
            val i = Intent(requireContext(), EditEventActivity::class.java)
            i.putExtra(EditEventActivity.EXTRA_DAY_START, dayStart)
            startActivity(i)
        }
    }
    private fun todayRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val end = cal.timeInMillis - 1
        return start to end
    }
}