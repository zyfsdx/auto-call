package com.autocall.app.data.local

import androidx.room.*
import com.autocall.app.domain.model.PhoneNumber
import kotlinx.coroutines.flow.Flow

@Dao
interface PhoneNumberDao {
    @Query("SELECT * FROM phone_numbers ORDER BY createdAt DESC")
    fun getAllNumbers(): Flow<List<PhoneNumber>>

    @Query("SELECT * FROM phone_numbers WHERE status = :status")
    fun getNumbersByStatus(status: String): Flow<List<PhoneNumber>>

    @Query("SELECT * FROM phone_numbers WHERE id = :id")
    suspend fun getNumberById(id: Long): PhoneNumber?

    @Query("SELECT * FROM phone_numbers WHERE status = 'PENDING' LIMIT 1")
    suspend fun getNextPendingNumber(): PhoneNumber?

    @Query("SELECT COUNT(*) FROM phone_numbers")
    suspend fun getTotalCount(): Int

    @Query("SELECT COUNT(*) FROM phone_numbers WHERE status = 'COMPLETED'")
    suspend fun getCompletedCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(number: PhoneNumber): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(numbers: List<PhoneNumber>)

    @Update
    suspend fun update(number: PhoneNumber)

    @Delete
    suspend fun delete(number: PhoneNumber)

    @Query("DELETE FROM phone_numbers")
    suspend fun deleteAll()

    @Query("UPDATE phone_numbers SET status = 'PENDING', callResult = NULL, callTime = NULL")
    suspend fun resetAll()
}