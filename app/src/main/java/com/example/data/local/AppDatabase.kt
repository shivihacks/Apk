package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SensitivityProfile::class, NetworkTestResult::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sensitivityDao(): SensitivityDao
    abstract fun networkHistoryDao(): NetworkHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val DEFAULT_PRESETS = listOf(
            SensitivityProfile(
                name = "Balanced Smooth",
                deviceTier = "All Devices",
                general = 148,
                redDot = 132,
                scope2x = 114,
                scope4x = 98,
                sniperScope = 64,
                freeLook = 105,
                fireButtonSize = 52,
                dpiNote = "Default DPI",
                isBuiltIn = true
            ),
            SensitivityProfile(
                name = "One-Tap Rush",
                deviceTier = "90Hz / 120Hz",
                general = 186,
                redDot = 172,
                scope2x = 146,
                scope4x = 122,
                sniperScope = 72,
                freeLook = 128,
                fireButtonSize = 46,
                dpiNote = "500–600 suggested",
                isBuiltIn = true
            ),
            SensitivityProfile(
                name = "Control Sniper",
                deviceTier = "Mid / High End",
                general = 135,
                redDot = 118,
                scope2x = 102,
                scope4x = 88,
                sniperScope = 52,
                freeLook = 96,
                fireButtonSize = 55,
                dpiNote = "Default DPI",
                isBuiltIn = true
            ),
            SensitivityProfile(
                name = "Low-End 60Hz",
                deviceTier = "3–4 GB RAM",
                general = 196,
                redDot = 180,
                scope2x = 158,
                scope4x = 138,
                sniperScope = 76,
                freeLook = 132,
                fireButtonSize = 48,
                dpiNote = "Default / 480 max",
                isBuiltIn = true
            )
        )

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shv_ff_smooth.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
