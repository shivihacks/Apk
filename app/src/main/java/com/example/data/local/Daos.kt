package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SensitivityDao {
    @Query("SELECT * FROM sensitivity_profiles ORDER BY isBuiltIn DESC, updatedAt DESC")
    fun getAllProfiles(): Flow<List<SensitivityProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: SensitivityProfile): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(profiles: List<SensitivityProfile>)

    @Update
    suspend fun updateProfile(profile: SensitivityProfile)

    @Delete
    suspend fun deleteProfile(profile: SensitivityProfile)

    @Query("DELETE FROM sensitivity_profiles WHERE isBuiltIn = 0")
    suspend fun clearCustomProfiles()

    @Query("SELECT COUNT(*) FROM sensitivity_profiles")
    suspend fun count(): Int
}

@Dao
interface NetworkHistoryDao {
    @Query("SELECT * FROM network_history ORDER BY testedAt DESC LIMIT 30")
    fun getRecentResults(): Flow<List<NetworkTestResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: NetworkTestResult)

    @Query("DELETE FROM network_history WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM network_history")
    suspend fun clearHistory()
}
