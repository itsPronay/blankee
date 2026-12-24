package com.pronaycoding.blankee.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pronaycoding.blankee.R
import com.pronaycoding.blankee.core.model.EqualizerPreset
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerSheet(
    showEqualizerSheet: Boolean,
    setEqualizerSheetFalse: () -> Unit,
    equalizerEnabled: Boolean,
    equalizerBandFrequencies: List<Int>,
    equalizerLevelRange: IntRange,
    equalizerBandLevels: List<Int>,
    equalizerPresets: List<EqualizerPreset>,
    updateEqualizerEnabled: (Boolean) -> Unit,
    previewEqualizerBandLevel: (Int, Int) -> Unit,
    saveEqualizerBandLevels: () -> Unit,
    resetEqualizer: () -> Unit,
    saveEqualizerPreset: (String) -> Unit,
    applyEqualizerPreset: (EqualizerPreset) -> Unit,
    deleteEqualizerPreset: (EqualizerPreset) -> Unit,
) {
    var presetNameInput by rememberSaveable { mutableStateOf("") }
    var showSavePresetDialog by rememberSaveable { mutableStateOf(false) }
    var pendingDeletePreset by remember { mutableStateOf<EqualizerPreset?>(null) }

    if (showEqualizerSheet) {
        ModalBottomSheet(
            onDismissRequest = setEqualizerSheetFalse,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.statusBarsPadding(),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.settings_equalizer),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(onClick = setEqualizerSheetFalse) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.dialog_cancel),
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.settings_equalizer_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.equalizer_enable),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Switch(
                                checked = equalizerEnabled,
                                onCheckedChange = updateEqualizerEnabled,
                            )
                        }

                        equalizerBandFrequencies.forEachIndexed { band, frequency ->
                            val level = equalizerBandLevels[band]
                            val frequencyLabel = formatBandFrequency(frequency)
                            val levelLabel = formatBandLevel(level)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = frequencyLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = levelLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Slider(
                                colors =
                                    SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                        inactiveTrackColor = Color.Gray.copy(.5f),
                                        disabledThumbColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                        disabledActiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                        disabledInactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                    ),
                                value = level.toFloat(),
                                onValueChange = { value ->
                                    previewEqualizerBandLevel(band, ((value / 50f).roundToInt() * 50).coerceIn(equalizerLevelRange))
                                },
                                onValueChangeFinished = saveEqualizerBandLevels,
                                valueRange = equalizerLevelRange.first.toFloat()..equalizerLevelRange.last.toFloat(),
                                enabled = equalizerEnabled,
                                modifier =
                                    Modifier.semantics {
                                        contentDescription = frequencyLabel
                                        stateDescription = levelLabel
                                    },
                            )
                        }

                        TextButton(
                            onClick = resetEqualizer,
                            enabled = equalizerEnabled,
                            modifier = Modifier.align(Alignment.End).padding(top = 8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.equalizer_reset))
                        }
                    }
                }

                Button(
                    onClick = {
                        presetNameInput = ""
                        showSavePresetDialog = true
                    },
                    enabled = equalizerEnabled,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = stringResource(R.string.equalizer_save_preset),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.presets_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (equalizerPresets.isEmpty()) {
                        Text(
                            text = stringResource(R.string.presets_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        equalizerPresets.forEach { preset ->
                            EqualizerPresetItem(
                                preset = preset,
                                selected = preset.bandLevels == equalizerBandLevels,
                                enabled = equalizerEnabled,
                                onApply = { applyEqualizerPreset(preset) },
                                onDelete = { pendingDeletePreset = preset },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSavePresetDialog) {
        val untitledPresetName = stringResource(R.string.equalizer_preset_untitled)
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text(stringResource(R.string.equalizer_save_preset_dialog_title)) },
            text = {
                OutlinedTextField(
                    supportingText = { Text(stringResource(R.string.equalizer_preset_name_hint)) },
                    value = presetNameInput,
                    onValueChange = { presetNameInput = it },
                    label = { Text(stringResource(R.string.preset_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        saveEqualizerPreset(presetNameInput.ifBlank { untitledPresetName })
                        presetNameInput = ""
                        showSavePresetDialog = false
                    },
                ) {
                    Text(stringResource(R.string.preset_dialog_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }

    pendingDeletePreset?.let { preset ->
        AlertDialog(
            onDismissRequest = { pendingDeletePreset = null },
            title = { Text(stringResource(R.string.preset_delete_confirm_title)) },
            text = { Text(stringResource(R.string.preset_delete_confirm_message, preset.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteEqualizerPreset(preset)
                        pendingDeletePreset = null
                    },
                ) {
                    Text(stringResource(R.string.delete_sound_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePreset = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
}

@Composable
private fun EqualizerPresetItem(
    preset: EqualizerPreset,
    selected: Boolean,
    enabled: Boolean,
    onApply: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        selected = selected,
        onClick = onApply,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier =
            Modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.38f),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = if (selected) Icons.Default.Check else Icons.Default.Equalizer,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = preset.name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            IconButton(onClick = onDelete, enabled = enabled) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    tint = MaterialTheme.colorScheme.error,
                    contentDescription = stringResource(R.string.preset_delete_desc),
                )
            }
        }
    }
}

@Composable
private fun formatBandFrequency(hz: Int): String =
    when {
        hz < 1000 -> stringResource(R.string.equalizer_hz_format, hz.toString())
        hz % 1000 == 0 -> stringResource(R.string.equalizer_khz_format, (hz / 1000).toString())
        else -> stringResource(R.string.equalizer_khz_format, "%.1f".format(hz / 1000f))
    }

@Composable
private fun formatBandLevel(millibels: Int): String =
    stringResource(
        R.string.equalizer_db_format,
        if (millibels == 0) "0" else "%+.1f".format(millibels / 100f),
    )
