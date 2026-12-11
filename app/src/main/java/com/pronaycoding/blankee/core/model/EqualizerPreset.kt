package com.pronaycoding.blankee.core.model

/**
 * Represents a user-saved equalizer preset.
 *
 * @property name User-friendly name for the preset
 * @property bandLevels Level of each equalizer band in millibels, from the lowest band to the highest
 */
data class EqualizerPreset(
    val name: String,
    val bandLevels: List<Int>,
)
