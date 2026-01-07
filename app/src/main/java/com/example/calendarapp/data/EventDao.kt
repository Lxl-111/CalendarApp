package com.example.calendarapp.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface EventDao {
    @Query("SELECT * FROM events WHERE startTime BETWEEN :dayStart AND :dayEnd ORDER BY startTime ASC")
    fun getEventsOfDay(dayStart: Long, dayEnd: Long): Flow<List<EventEntity>>
    @Query("SELECT * FROM events WHERE startTime BETWEEN :start AND :end ORDER BY startTime ASC")
    fun getEventsBetween(start: Long, end: Long): kotlinx.coroutines.flow.Flow<List<EventEntity>>
    @Query("DELETE FROM events WHERE source = :source")
    suspend fun deleteBySource(source: String)
    @Insert
    suspend fun insert(event: EventEntity): Long
    @Update
    suspend fun update(event: EventEntity)
    @Delete
    suspend fun delete(event: EventEntity)
    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): EventEntity?
    @Query("SELECT * FROM events ORDER BY startTime ASC")
    suspend fun getAllEventsOnce(): List<EventEntity>
    @Insert
    suspend fun insertAll(events: List<EventEntity>)
}