package com.example.calendarapp
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "日程提醒"
        val note = intent.getStringExtra(EXTRA_NOTE) ?: "你有一个日程要开始啦"
        Log.d("ReminderReceiver", "onReceive fired: $title")
        NotificationUtil.show(context, "日程提醒", title, note)
    }
    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_NOTE = "extra_note"
    }
}