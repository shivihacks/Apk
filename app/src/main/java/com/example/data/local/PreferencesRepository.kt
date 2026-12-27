package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.SurfaceTone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "shv_preferences")

data class UserPreferences(
    val accentPreset: AccentPreset = AccentPreset.NEON_MATRIX,
    val surfaceTone: SurfaceTone = SurfaceTone.OBSIDIAN,
    val hapticsEnabled: Boolean = true,
    val fpsOverlayActive: Boolean = false,
    val activeProfileId: Int = -1,
    val completedChecklistIds: Set<String> = emptySet(),
    val bestAimScore: Int = 0,
    val bestReactionMs: Int = 0,
    val customFireButtonPct: Int = 52
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ACCENT = stringPreferencesKey("accent_preset")
        val SURFACE_TONE = stringPreferencesKey("surface_tone")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val FPS_OVERLAY = booleanPreferencesKey("fps_overlay_active")
        val ACTIVE_PROFILE = intPreferencesKey("active_profile_id")
        val CHECKLIST = stringSetPreferencesKey("completed_checklist")
        val BEST_AIM_SCORE = intPreferencesKey("best_aim_score")
        val BEST_REACTION_MS = intPreferencesKey("best_reaction_ms")
        val FIRE_BUTTON_PCT = intPreferencesKey("fire_button_pct")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            accentPreset = AccentPreset.fromKey(prefs[Keys.ACCENT] ?: AccentPreset.NEON_MATRIX.key),
            surfaceTone = SurfaceTone.fromKey(prefs[Keys.SURFACE_TONE] ?: SurfaceTone.OBSIDIAN.key),
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            fpsOverlayActive = prefs[Keys.FPS_OVERLAY] ?: false,
            activeProfileId = prefs[Keys.ACTIVE_PROFILE] ?: -1,
            completedChecklistIds = prefs[Keys.CHECKLIST] ?: emptySet(),
            bestAimScore = prefs[Keys.BEST_AIM_SCORE] ?: 0,
            bestReactionMs = prefs[Keys.BEST_REACTION_MS] ?: 0,
            customFireButtonPct = prefs[Keys.FIRE_BUTTON_PCT] ?: 52
        )
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.dataStore.edit { it[Keys.ACCENT] = preset.key }
    }

    suspend fun setSurfaceTone(tone: SurfaceTone) {
        context.dataStore.edit { it[Keys.SURFACE_TONE] = tone.key }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setFpsOverlayActive(active: Boolean) {
        context.dataStore.edit { it[Keys.FPS_OVERLAY] = active }
    }

    suspend fun setActiveProfileId(id: Int) {
        context.dataStore.edit { it[Keys.ACTIVE_PROFILE] = id }
    }

    suspend fun toggleChecklistItem(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CHECKLIST] ?: emptySet()
            prefs[Keys.CHECKLIST] = if (id in current) current - id else current + id
        }
    }

    suspend fun recordAimDrillResult(score: Int, avgReactionMs: Int) {
        context.dataStore.edit { prefs ->
            val bestScore = prefs[Keys.BEST_AIM_SCORE] ?: 0
            if (score > bestScore) prefs[Keys.BEST_AIM_SCORE] = score
            val bestReact = prefs[Keys.BEST_REACTION_MS] ?: 0
            if (avgReactionMs > 0 && (bestReact == 0 || avgReactionMs < bestReact)) {
                prefs[Keys.BEST_REACTION_MS] = avgReactionMs
            }
        }
    }

    suspend fun setFireButtonPct(pct: Int) {
        context.dataStore.edit { it[Keys.FIRE_BUTTON_PCT] = pct.coerceIn(30, 80) }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
