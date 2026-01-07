package com.example.calendarapp.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions ORDER BY id DESC")
    fun observeAll(): Flow<List<SubscriptionEntity>>
    @Query("SELECT * FROM subscriptions WHERE enabled = 1")
    suspend fun getEnabledOnce(): List<SubscriptionEntity>
    @Insert
    suspend fun insert(s: SubscriptionEntity): Long
    @Update
    suspend fun update(s: SubscriptionEntity)
    @Delete
    suspend fun delete(s: SubscriptionEntity)
}