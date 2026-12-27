package com.example.data.local

import kotlinx.coroutines.flow.Flow

class ShvRepository(
    private val sensitivityDao: SensitivityDao,
    private val networkHistoryDao: NetworkHistoryDao
) {
    val profiles: Flow<List<SensitivityProfile>> = sensitivityDao.getAllProfiles()
    val networkHistory: Flow<List<NetworkTestResult>> = networkHistoryDao.getRecentResults()

    suspend fun ensureDefaultPresets() {
        if (sensitivityDao.count() == 0) {
            sensitivityDao.insertAll(AppDatabase.DEFAULT_PRESETS)
        }
    }

    suspend fun saveProfile(profile: SensitivityProfile): Long = sensitivityDao.insertProfile(profile)

    suspend fun updateProfile(profile: SensitivityProfile) = sensitivityDao.updateProfile(profile)

    suspend fun deleteProfile(profile: SensitivityProfile) {
        if (!profile.isBuiltIn) {
            sensitivityDao.deleteProfile(profile)
        }
    }

    suspend fun clearCustomProfiles() = sensitivityDao.clearCustomProfiles()

    suspend fun saveNetworkResult(result: NetworkTestResult) = networkHistoryDao.insertResult(result)

    suspend fun deleteNetworkResult(id: Int) = networkHistoryDao.deleteById(id)

    suspend fun clearNetworkHistory() = networkHistoryDao.clearHistory()
}
