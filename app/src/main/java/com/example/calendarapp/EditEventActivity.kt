package com.example.calendarapp
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.calendarapp.data.AppDatabase
import com.example.calendarapp.data.EventEntity
import kotlinx.coroutines.launch
import java.util.Calendar
import android.app.TimePickerDialog
import android.widget.TextView
import android.widget.Toast
import java.util.Locale
import android.widget.ArrayAdapter
import android.widget.Spinner
class EditEventActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_event)
        val dayStart = intent.getLongExtra(EXTRA_DAY_START, -1L)
        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etNote = findViewById<EditText>(R.id.etNote)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val dao = AppDatabase.get(this).eventDao()
        val eventId = intent.getIntExtra(EXTRA_EVENT_ID, -1)
        var startHour = 9
        var startMinute = 0
        var endHour = 10
        var endMinute = 0
        val tvStart = findViewById<TextView>(R.id.tvStart)
        val tvEnd = findViewById<TextView>(R.id.tvEnd)
        val btnPickStart = findViewById<Button>(R.id.btnPickStart)
        val btnPickEnd = findViewById<Button>(R.id.btnPickEnd)
        fun updateTimeLabels() {
            tvStart.text = String.format(Locale.getDefault(), "开始时间： %02d:%02d", startHour, startMinute)
            tvEnd.text = String.format(Locale.getDefault(), "结束时间: %02d:%02d", endHour, endMinute)
        }
        updateTimeLabels()
        val spinnerRemind = findViewById<Spinner>(R.id.spinnerRemind)
        val remindOptions = listOf(
            "不提醒",
            "提前 5 分钟",
            "提前 10 分钟"
        )
        val remindMinutes = listOf(
            0,
            5,
            10
        )
        spinnerRemind.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            remindOptions
        )
        btnPickStart.setOnClickListener {
            TimePickerDialog(this, {_, h, m ->
                startHour = h; startMinute = m
                if (endHour < startHour || (endHour == startHour && endMinute <= startMinute)){
                    endHour = (startHour + 1) %24
                    endMinute = startMinute
                }
                updateTimeLabels()
            }, startHour, startMinute, true).show()
        }
        btnPickEnd.setOnClickListener {
            TimePickerDialog(this, {_, h, m ->
                endHour = h; endMinute = m
                updateTimeLabels()
            }, endHour, endMinute, true).show()
        }
        if (eventId != -1) {
            lifecycleScope.launch {
                val old = dao.getById(eventId)
                old?.let {
                    etTitle.setText(it.title)
                    etNote.setText(it.note)
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = it.startTime
                    startHour = cal.get(Calendar.HOUR_OF_DAY)
                    startMinute = cal.get(Calendar.MINUTE)
                    cal.timeInMillis = it.endTime
                    endHour = cal.get(Calendar.HOUR_OF_DAY)
                    endMinute = cal.get(Calendar.MINUTE)
                    updateTimeLabels()
                    val index = remindMinutes.indexOf(
                        if (it.remindTime <= 0) 0
                        else ((it.startTime - it.remindTime) / 60_000L).toInt()
                    )
                    if (index >= 0) spinnerRemind.setSelection(index)
                }
            }
        }
        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            if (title.isEmpty()) {
                etTitle.error = "标题不能为空"
                return@setOnClickListener
            }
            val dayStart = intent.getLongExtra(EXTRA_DAY_START, -1L)
            if (dayStart <= 0) {
                Toast.makeText(this, "缺少日期信息(dayStart)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val cal = Calendar.getInstance()
            cal.timeInMillis = dayStart
            cal.set(Calendar.HOUR_OF_DAY, startHour)
            cal.set(Calendar.MINUTE, startMinute)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val start = cal.timeInMillis
            cal.set(Calendar.HOUR_OF_DAY, endHour)
            cal.set(Calendar.MINUTE, endMinute)
            val leadMinutes = remindMinutes[spinnerRemind.selectedItemPosition]
            val remindTime =
                if (leadMinutes == 0) -1L
                else start - leadMinutes * 60_000L
            val end = cal.timeInMillis
            if (end <= start) {
                Toast.makeText(this, "结束时间必须晚于开始时间", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                if (eventId == -1) {
                    val newId = dao.insert(
                        EventEntity(
                            title = title,
                            note = etNote.text.toString(),
                            startTime = start,
                            endTime = end,
                            remindTime = remindTime
                        )
                    ).toInt()
                    ReminderScheduler.schedule(
                        this@EditEventActivity,
                        newId,
                        remindTime,
                        title,
                        etNote.text.toString()
                    )
                } else {
                    dao.update(
                        EventEntity(
                            id = eventId,
                            title = title,
                            note = etNote.text.toString(),
                            startTime = start,
                            endTime = end,
                            remindTime = remindTime
                        )
                    )
                    ReminderScheduler.cancel(this@EditEventActivity, eventId)
                    ReminderScheduler.schedule(
                        this@EditEventActivity,
                        eventId,
                        remindTime,
                        title,
                        etNote.text.toString()
                    )
                }
                finish()
            }
        }
    }
    companion object{
        const val EXTRA_DAY_START = "day_start"
        const val EXTRA_EVENT_ID = "event_id"
    }
}