package com.example.calendarapp.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val note: String = "",
    val startTime: Long,
    val endTime: Long,
    val remindTime: Long = -1L,
    val source: String = "local"
)