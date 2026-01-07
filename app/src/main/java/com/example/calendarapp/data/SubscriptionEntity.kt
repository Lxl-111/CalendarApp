package com.example.calendarapp.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val url: String,
    val enabled: Boolean = true,
    val lastSyncTime: Long = 0L
)