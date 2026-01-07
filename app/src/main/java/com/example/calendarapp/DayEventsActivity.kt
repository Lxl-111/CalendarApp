package com.example.calendarapp
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.calendarapp.data.AppDatabase
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import android.net.Uri
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.example.calendarapp.ui.theme.CalendarAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

class DayEventsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_day_events)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeButtonEnabled(true)
        val dayStart = intent.getLongExtra(EXTRA_DAY_START, -1L)
        val dayEnd = intent.getLongExtra(EXTRA_DAY_END, -1L)
        if (dayStart == -1L || dayEnd == -1L) {
            finish()
            return
        }
        val tvTitle=findViewById<TextView>(R.id.tvTitle)
        val rv = findViewById<RecyclerView>(R.id.rvEvents)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        cal.timeInMillis = dayStart
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val lunar = LunarUtil.lunarLong(y, m, d)
        tvTitle.text = "日程列表： ${sdf.format(Date(dayStart))}  $lunar"
        val dao = AppDatabase.get(this).eventDao()
        val btnExportIcs = findViewById<Button>(R.id.btnExportIcs)
        val btnImportIcs = findViewById<Button>(R.id.btnImportIcs)
        val btnSubscribe = findViewById<Button>(R.id.btnSubscribe)
        btnExportIcs.setOnClickListener {
            exportLauncher.launch("calendar_export.ics")
        }
        btnImportIcs.setOnClickListener {
            importLauncher.launch(arrayOf("*/*"))
        }
        btnSubscribe.setOnClickListener {
            startActivity(Intent(this, SubscribeActivity::class.java))
        }
        val adapter = SimpleEventAdapter(
            onItemClick = {event ->
                val i = Intent(this, EditEventActivity::class.java)
                i.putExtra(EditEventActivity.EXTRA_EVENT_ID, event.id)
                startActivity(i)
            },
            onItemLongClick = {event ->
                lifecycleScope.launch {
                    ReminderScheduler.cancel(this@DayEventsActivity, event.id)
                    dao.delete(event)
                }
            }
        )
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
        lifecycleScope.launch {
            dao.getEventsOfDay(dayStart, dayEnd).collect { list ->
                adapter.submit(list)
            }
        }
        btnAdd.setOnClickListener {
            val i= Intent(this, EditEventActivity::class.java)
            i.putExtra(EditEventActivity.EXTRA_DAY_START, dayStart)
            startActivity(i)
        }
    }
    private val exportLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) {uri ->
            if (uri != null) exportToUri(uri)
        }
    private val importLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) {uri ->
            if (uri != null) importFromUri(uri)
        }
    private fun exportToUri(uri: Uri) {
        val dao = AppDatabase.get(this).eventDao()
        lifecycleScope.launch {
            val events = withContext(Dispatchers.IO) {dao.getAllEventsOnce()}
            val ics = IcsUtil.exportIcs(events)
            if (events.isNotEmpty()) {
                Toast.makeText(
                    this@DayEventsActivity,
                    "首条start=${events[0].startTime}, end=${events[0].endTime}",
                    Toast.LENGTH_LONG
                ).show()
            }
            android.widget.Toast.makeText(this@DayEventsActivity, "导出内容长度=${ics.length}", android.widget.Toast.LENGTH_SHORT).show()
            withContext(Dispatchers.IO) {
                contentResolver.openOutputStream(uri)?.use { os ->
                    OutputStreamWriter(os, StandardCharsets.UTF_8).use { it.write(ics) }
                }
            }
        }
    }
    private fun importFromUri(uri: Uri) {
        val dao = AppDatabase.get(this).eventDao()
        lifecycleScope.launch {
            val text = withContext(Dispatchers.IO) {
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8)).readText()
                } ?: ""
            }
            val firstDt = text
                .replace("\r\n", "\n")
                .split("\n")
                .firstOrNull {it.trim().startsWith("DTSTART", ignoreCase = true)}
            Toast.makeText(this@DayEventsActivity, firstDt ?: "找不到DTSTART行", Toast.LENGTH_LONG).show()
            val firstDtEnd = text
                .replace("\r\n", "\n")
                .split("\n")
                .firstOrNull {it.trim().startsWith("DTEND", ignoreCase = true)}
            Toast.makeText(this@DayEventsActivity, firstDtEnd ?: "找不到DTEND行", Toast.LENGTH_LONG).show()
            Toast.makeText(this@DayEventsActivity, "读取字符数=${text.length}", Toast.LENGTH_SHORT).show()
            val events = IcsUtil.importIcs(text)
            Toast.makeText(this@DayEventsActivity, "解析到事件数=${events.size}", Toast.LENGTH_SHORT).show()
            Toast.makeText(this@DayEventsActivity, text.take(200), Toast.LENGTH_SHORT).show()
            Toast.makeText(this@DayEventsActivity, "包含VEVENT=${text.contains("BEGIN:VEVENT")}", Toast.LENGTH_SHORT).show()
            if (events.isNotEmpty()) {
                withContext(Dispatchers.IO) {dao.insertAll(events)}
            }
        }
    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
    companion object{
        const val EXTRA_DAY_START = "day_start"
        const val EXTRA_DAY_END = "day_end"
    }
}