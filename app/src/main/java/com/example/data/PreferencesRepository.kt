package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BrainwaveBand
import com.example.model.EntrainmentMode
import com.example.model.FrequencyPreset
import com.example.model.Lang
import com.example.model.PresetCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.neuroWaveDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "neurowave_prefs"
)

data class StoredPreferences(
    val beatHz: Float = 7.83f,
    val carrierHz: Float = 200f,
    val modeName: String = EntrainmentMode.BINAURAL.name,
    val waveformName: String = com.example.model.CarrierWaveform.SINE.name,
    val isochronicSoftness: Float = 0.45f,
    val isochronicDutyCycle: Float = 0.50f,
    val lockUserMode: Boolean = false,
    val toneVolume: Float = 0.72f,
    val ambientVolume: Float = 0.68f,
    val crossfader: Float = 0.0f,
    val timerMinutes: Int = 30,
    val favoriteIds: Set<String> = setOf("ls_7_83", "ls_10_0", "ls_40_0", "ls_2_5"),
    val customPresets: List<FrequencyPreset> = emptyList(),
    val languageName: String = Lang.DE.name,
    val onboardingCompleted: Boolean = false
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val BEAT_HZ = floatPreferencesKey("beat_hz")
        val CARRIER_HZ = floatPreferencesKey("carrier_hz")
        val MODE = stringPreferencesKey("entrainment_mode")
        val WAVEFORM = stringPreferencesKey("carrier_waveform")
        val ISO_SOFTNESS = floatPreferencesKey("iso_softness")
        val ISO_DUTY = floatPreferencesKey("iso_duty")
        val LOCK_USER_MODE = booleanPreferencesKey("lock_user_mode")
        val TONE_VOL = floatPreferencesKey("tone_vol")
        val AMBIENT_VOL = floatPreferencesKey("ambient_vol")
        val CROSSFADER = floatPreferencesKey("crossfader")
        val TIMER_MIN = intPreferencesKey("timer_minutes")
        val FAVORITES = stringSetPreferencesKey("favorite_preset_ids")
        val CUSTOM_PRESETS = stringSetPreferencesKey("custom_presets_encoded")
        val LANGUAGE = stringPreferencesKey("language")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val preferencesFlow: Flow<StoredPreferences> = context.neuroWaveDataStore.data.map { prefs ->
        val rawCustom = prefs[Keys.CUSTOM_PRESETS] ?: emptySet()
        val parsedCustom = rawCustom.mapNotNull { decodeCustomPreset(it) }.sortedBy { it.beatHz }
        StoredPreferences(
            beatHz = prefs[Keys.BEAT_HZ] ?: 7.83f,
            carrierHz = prefs[Keys.CARRIER_HZ] ?: 200f,
            modeName = prefs[Keys.MODE] ?: EntrainmentMode.BINAURAL.name,
            waveformName = prefs[Keys.WAVEFORM] ?: com.example.model.CarrierWaveform.SINE.name,
            isochronicSoftness = prefs[Keys.ISO_SOFTNESS] ?: 0.45f,
            isochronicDutyCycle = prefs[Keys.ISO_DUTY] ?: 0.50f,
            lockUserMode = prefs[Keys.LOCK_USER_MODE] ?: false,
            toneVolume = prefs[Keys.TONE_VOL] ?: 0.72f,
            ambientVolume = prefs[Keys.AMBIENT_VOL] ?: 0.68f,
            crossfader = prefs[Keys.CROSSFADER] ?: 0.0f,
            timerMinutes = prefs[Keys.TIMER_MIN] ?: 30,
            favoriteIds = prefs[Keys.FAVORITES] ?: setOf("ls_7_83", "ls_10_0", "ls_40_0", "ls_2_5"),
            customPresets = parsedCustom,
            languageName = prefs[Keys.LANGUAGE] ?: Lang.DE.name,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
        )
    }

    /** Speichert, ob der interaktive Onboarding-Guide abgeschlossen wurde. */
    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.neuroWaveDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    /** Speichert, ob der gewählte Stimulations-Modus bei Preset-Wechseln erhalten bleibt. */
    suspend fun setLockUserMode(locked: Boolean) {
        context.neuroWaveDataStore.edit { prefs ->
            prefs[Keys.LOCK_USER_MODE] = locked
        }
    }

    /** Speichert die gewählte Sprache dauerhaft. */
    suspend fun saveLanguage(lang: Lang) {
        context.neuroWaveDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = lang.name
        }
    }

    suspend fun saveSessionSettings(
        beatHz: Float,
        carrierHz: Float,
        mode: EntrainmentMode,
        waveform: com.example.model.CarrierWaveform = com.example.model.CarrierWaveform.SINE,
        isochronicSoftness: Float = 0.45f,
        isochronicDutyCycle: Float = 0.50f,
        toneVolume: Float,
        ambientVolume: Float,
        crossfader: Float,
        timerMinutes: Int
    ) {
        context.neuroWaveDataStore.edit { prefs ->
            prefs[Keys.BEAT_HZ] = beatHz
            prefs[Keys.CARRIER_HZ] = carrierHz
            prefs[Keys.MODE] = mode.name
            prefs[Keys.WAVEFORM] = waveform.name
            prefs[Keys.ISO_SOFTNESS] = isochronicSoftness
            prefs[Keys.ISO_DUTY] = isochronicDutyCycle
            prefs[Keys.TONE_VOL] = toneVolume
            prefs[Keys.AMBIENT_VOL] = ambientVolume
            prefs[Keys.CROSSFADER] = crossfader
            prefs[Keys.TIMER_MIN] = timerMinutes
        }
    }

    suspend fun toggleFavorite(presetId: String) {
        context.neuroWaveDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES] ?: setOf("ls_7_83", "ls_10_0", "ls_40_0", "ls_2_5")
            prefs[Keys.FAVORITES] = if (presetId in current) current - presetId else current + presetId
        }
    }

    suspend fun saveCustomPreset(preset: FrequencyPreset) {
        context.neuroWaveDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_PRESETS] ?: emptySet()
            prefs[Keys.CUSTOM_PRESETS] = current + encodeCustomPreset(preset)
        }
    }

    suspend fun deleteCustomPreset(presetId: String) {
        context.neuroWaveDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_PRESETS] ?: emptySet()
            prefs[Keys.CUSTOM_PRESETS] = current.filterNot { it.startsWith("$presetId|") }.toSet()
        }
    }

    private fun encodeCustomPreset(p: FrequencyPreset): String {
        val safeName = p.name.replace("|", " ")
        val safeDesc = p.description.replace("|", " ")
        return "${p.id}|$safeName|${p.beatHz}|${p.recommendedCarrierHz}|${p.recommendedMode.name}|$safeDesc"
    }

    private fun decodeCustomPreset(raw: String): FrequencyPreset? {
        val parts = raw.split("|")
        if (parts.size < 6) return null
        val beat = parts[2].toFloatOrNull() ?: return null
        val carrier = parts[3].toFloatOrNull() ?: return null
        val mode = runCatching { EntrainmentMode.valueOf(parts[4]) }.getOrDefault(EntrainmentMode.BINAURAL)
        return FrequencyPreset(
            id = parts[0],
            name = parts[1],
            beatHz = beat,
            recommendedCarrierHz = carrier,
            band = BrainwaveBand.fromBeatHz(beat),
            category = PresetCategory.CUSTOM,
            recommendedMode = mode,
            shortTag = "Eigenes Preset",
            description = parts[5],
            sourceRef = "Eigene Auswahl",
            isCustom = true
        )
    }
}
