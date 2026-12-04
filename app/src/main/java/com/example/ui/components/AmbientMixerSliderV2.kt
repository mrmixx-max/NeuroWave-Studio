package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.audio.AmbientDspEngineV2
import com.example.audio.AmbientWorldV2
import kotlin.math.roundToInt
import com.example.model.Lang
import com.example.model.Strings

/**
 * AmbientMixerSliderV2
 * ---------------------------------------------------------------------------
 * Kurzes Jetpack-Compose-Beispiel fuer den unabhaengigen Ambient-Bus der
 * [AmbientDspEngineV2].
 *
 * Der Schieberegler steuert ausschliesslich die Ambient-Lautstaerke. Das
 * Entrainment-Signal (Binaural/Isochron) bleibt davon voellig unberuehrt -
 * beide Busse sind getrennt regelbar.
 *
 * Wertebereich: -60 dB (Stille) bis +6 dB. Bei -60 dB schaltet die Engine
 * sauber auf echtes Nullsignal.
 */
@Composable
fun AmbientMixerSliderV2(
    lang: Lang,
    engine: AmbientDspEngineV2,
    modifier: Modifier = Modifier
) {
    val s = Strings.of(lang)
    var db by remember { mutableFloatStateOf(engine.ambientDbForUi()) }
    var muted by remember { mutableStateOf(engine.isAmbientMuted()) }
    var world by remember { mutableStateOf(engine.currentWorld()) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.ambientLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (muted || db <= AmbientDspEngineV2.MIN_DB) {
                    s.silence
                } else {
                    "%+.1f dB".format(db)
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Slider(
            value = db,
            onValueChange = {
                db = it
                engine.setAmbientDb(it)
                if (it > AmbientDspEngineV2.MIN_DB && muted) {
                    muted = false
                    engine.setAmbientMuted(false)
                }
            },
            valueRange = AmbientDspEngineV2.MIN_DB..AmbientDspEngineV2.MAX_DB,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.mixerMute,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Switch(
                checked = muted,
                onCheckedChange = {
                    muted = it
                    engine.setAmbientMuted(it)
                }
            )
        }

        // Klangwelt waehlen - Wechsel laeuft ueber einen 1,5-s-Equal-Power-Crossfade
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AmbientWorldV2.entries.forEach { candidate ->
                AssistChip(
                    onClick = {
                        world = candidate
                        engine.setWorld(candidate)
                    },
                    label = { Text(candidate.displayName) },
                    colors = if (candidate == world) {
                        AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    } else {
                        AssistChipDefaults.assistChipColors()
                    }
                )
            }
        }

        Text(
            text = world.displayName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "${s.packLevel}: ${((db + 60f) / 66f * 100f).roundToInt()} %",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
        )
    }
}