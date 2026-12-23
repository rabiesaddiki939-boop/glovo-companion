package com.rabie.glovocompanion.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface OrderDao {

    @Insert
    suspend fun insert(event: OrderEvent)

    @Query("SELECT * FROM order_events ORDER BY timestamp DESC")
    fun observeAll(): LiveData<List<OrderEvent>>

    @Query("SELECT COUNT(*) FROM order_events")
    fun observeCount(): LiveData<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM order_events")
    fun observeTotal(): LiveData<Double>

    @Query("DELETE FROM order_events")
    suspend fun clearAll()
}
