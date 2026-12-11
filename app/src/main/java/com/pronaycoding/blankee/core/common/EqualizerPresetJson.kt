package com.pronaycoding.blankee.core.common

import com.pronaycoding.blankee.core.model.EqualizerPreset
import org.json.JSONArray
import org.json.JSONObject

/**
 * Utility object for converting equalizer presets and JSON strings.
 *
 * Ex. JSON: `[{"name":"Soft bass","levels":[300,150,0,0,-100]}]`
 */
internal object EqualizerPresetJson {
    fun presetsToJson(presets: List<EqualizerPreset>): String {
        val array = JSONArray()
        presets.forEach { preset ->
            array.put(
                JSONObject()
                    .put("name", preset.name)
                    .put("levels", JSONArray(preset.bandLevels)),
            )
        }
        return array.toString()
    }

    fun jsonToPresets(json: String): List<EqualizerPreset> {
        if (json.isBlank()) return emptyList()
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            val levels = o.getJSONArray("levels")
            EqualizerPreset(
                name = o.getString("name"),
                bandLevels = (0 until levels.length()).map { levels.getInt(it) },
            )
        }
    }
}
