package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensitivity_profiles")
data class SensitivityProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val deviceTier: String,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int,
    val fireButtonSize: Int = 52,
    val dpiNote: String = "Default",
    val isBuiltIn: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "network_history")
data class NetworkTestResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val endpointLabel: String,
    val host: String,
    val transportType: String,
    val minPingMs: Int,
    val avgPingMs: Int,
    val maxPingMs: Int,
    val jitterMs: Int,
    val packetLossPercent: Int,
    val samplesSent: Int,
    val stabilityGrade: String,
    val testedAt: Long = System.currentTimeMillis()
)
