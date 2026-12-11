package com.pronaycoding.blankee.feature.settings

/**
 * ViewModel for the Settings screen managing user preferences.
 *
 * Responsibilities:
 * - Theme preference management (light/dark/system)
 * - Language/locale preference management
 * - Equalizer state, band levels and presets
 *
 * State exposed:
 * - `selectedTheme`: Current theme mode
 * - `selectedLanguage`: Current language tag (BCP 47)
 * - `themeChoices`: Available theme options
 * - `languageChoices`: Available language options
 * - `equalizerEnabled`, `equalizerBandLevels`, `equalizerPresets`: Equalizer settings
 *
 * Theme changes require Activity recreation to apply new theme/language.
 *
 * @see PreferenceManagerRepository for preference persistence
 * @see EqualizerManager for applying equalizer settings to playback
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pronaycoding.blankee.R
import com.pronaycoding.blankee.core.common.Constants
import com.pronaycoding.blankee.core.datastore.PreferenceManagerRepository
import com.pronaycoding.blankee.core.model.EqualizerPreset
import com.pronaycoding.blankee.core.service.playback.EqualizerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class SettingsViewModel(
    private val prefManager: PreferenceManagerRepository,
    private val equalizerManager: EqualizerManager,
) : ViewModel() {
    val themeChoices =
        listOf(
            ThemeChoice(Constants.MODE_LIGHT, R.string.theme_light),
            ThemeChoice(Constants.MODE_DARK, R.string.theme_dark),
            ThemeChoice(Constants.MODE_SYSTEM, R.string.theme_auto),
        )

    val languageChoices =
        listOf(
            LanguageChoice(Constants.LANGUAGE_TAG_SYSTEM, R.string.language_system),
            LanguageChoice(Constants.LANGUAGE_TAG_ENGLISH, R.string.language_english),
            LanguageChoice(Constants.LANGUAGE_TAG_CHINESE, R.string.language_chinese),
            LanguageChoice(Constants.LANGUAGE_TAG_HINDI, R.string.language_hindi),
            LanguageChoice(Constants.LANGUAGE_TAG_SPANISH, R.string.language_spanish),
            LanguageChoice(Constants.LANGUAGE_TAG_KOREAN, R.string.language_korean),
            LanguageChoice(Constants.LANGUAGE_TAG_ARABIC, R.string.language_arabic),
            LanguageChoice(Constants.LANGUAGE_TAG_FRENCH, R.string.language_french),
            LanguageChoice(Constants.LANGUAGE_TAG_BENGALI, R.string.language_bengali),
            LanguageChoice(Constants.LANGUAGE_TAG_PORTUGUESE, R.string.language_portuguese),
            LanguageChoice(Constants.LANGUAGE_TAG_TAMIL, R.string.language_tamil),
            LanguageChoice(Constants.LANGUAGE_TAG_URDU, R.string.language_urdu),
            LanguageChoice(Constants.LANGUAGE_TAG_INDONESIAN, R.string.language_indonesian),
            LanguageChoice(Constants.LANGUAGE_TAG_JAPANESE, R.string.language_japanese),
            LanguageChoice(Constants.LANGUAGE_TAG_RUSSIAN, R.string.language_russian),
            LanguageChoice(Constants.LANGUAGE_TAG_GERMAN, R.string.language_german),
            LanguageChoice(Constants.LANGUAGE_TAG_TURKISH, R.string.language_turkish),
            LanguageChoice(Constants.LANGUAGE_TAG_VIETNAMESE, R.string.language_vietnamese),
            LanguageChoice(Constants.LANGUAGE_TAG_THAI, R.string.language_thai),
            LanguageChoice(Constants.LANGUAGE_TAG_PERSIAN, R.string.language_persian),
            LanguageChoice(Constants.LANGUAGE_TAG_PUNJABI, R.string.language_punjabi),
        )

    private val _selectedTheme =
        MutableStateFlow(prefManager.getThemeModeBlocking(Constants.MODE_DARK))
    val selectedTheme: StateFlow<String> = _selectedTheme.asStateFlow()

    private val _amoledDark = MutableStateFlow(prefManager.getAmoledDarkBlocking(false))
    val amoledDark: StateFlow<Boolean> = _amoledDark.asStateFlow()

    private val _accentColor =
        MutableStateFlow(prefManager.getAccentColorBlocking(Constants.ACCENT_DEFAULT))
    val accentColor: StateFlow<String> = _accentColor.asStateFlow()

    private val _selectedLanguage =
        MutableStateFlow(
            prefManager.getLanguageTagBlocking(Constants.LANGUAGE_TAG_SYSTEM),
        )
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    val equalizerAvailable: Boolean = equalizerManager.isAvailable
    val equalizerBandFrequencies: List<Int> = equalizerManager.bandFrequencies
    val equalizerLevelRange: IntRange = equalizerManager.levelRange

    private val _equalizerEnabled = MutableStateFlow(equalizerManager.isEnabled())
    val equalizerEnabled: StateFlow<Boolean> = _equalizerEnabled.asStateFlow()

    private val _equalizerBandLevels = MutableStateFlow(equalizerManager.bandLevels())
    val equalizerBandLevels: StateFlow<List<Int>> = _equalizerBandLevels.asStateFlow()

    private val _equalizerPresets = MutableStateFlow(prefManager.getEqualizerPresetsBlocking())
    val equalizerPresets: StateFlow<List<EqualizerPreset>> = _equalizerPresets.asStateFlow()

    fun updateTheme(mode: String) {
        if (_selectedTheme.value == mode) return
        _selectedTheme.value = mode
        runBlocking {
            prefManager.setThemeMode(mode)
        }
    }

    fun updateAmoledDark(enabled: Boolean) {
        if (_amoledDark.value == enabled) return
        _amoledDark.value = enabled
        runBlocking {
            prefManager.setAmoledDark(enabled)
        }
    }

    fun updateAccentColor(id: String) {
        if (_accentColor.value == id) return
        _accentColor.value = id
        viewModelScope.launch {
            prefManager.setAccentColor(id)
        }
    }

    fun updateLanguage(tag: String) {
        if (_selectedLanguage.value == tag) return
        _selectedLanguage.value = tag
        viewModelScope.launch {
            prefManager.setLanguageTag(tag)
        }
    }

    fun updateEqualizerEnabled(enabled: Boolean) {
        if (_equalizerEnabled.value == enabled) return
        _equalizerEnabled.value = enabled
        equalizerManager.setEnabled(enabled)
        viewModelScope.launch {
            prefManager.setEqualizerEnabled(enabled)
        }
    }

    fun previewEqualizerBandLevel(
        band: Int,
        level: Int,
    ) {
        _equalizerBandLevels.update { levels -> levels.toMutableList().apply { set(band, level) } }
        equalizerManager.setBandLevel(band, level)
    }

    fun saveEqualizerBandLevels() {
        viewModelScope.launch {
            prefManager.setEqualizerBandLevels(_equalizerBandLevels.value)
        }
    }

    fun resetEqualizer() {
        applyEqualizerBandLevels(List(equalizerBandFrequencies.size) { 0 })
    }

    fun applyEqualizerPreset(preset: EqualizerPreset) {
        if (preset.bandLevels.size != equalizerBandFrequencies.size) return
        applyEqualizerBandLevels(preset.bandLevels)
    }

    fun saveEqualizerPreset(name: String) {
        val preset = EqualizerPreset(name = name.trim(), bandLevels = _equalizerBandLevels.value)
        _equalizerPresets.update { presets -> presets.filterNot { it.name == preset.name } + preset }
        viewModelScope.launch {
            prefManager.setEqualizerPresets(_equalizerPresets.value)
        }
    }

    fun deleteEqualizerPreset(preset: EqualizerPreset) {
        _equalizerPresets.update { presets -> presets - preset }
        viewModelScope.launch {
            prefManager.setEqualizerPresets(_equalizerPresets.value)
        }
    }

    private fun applyEqualizerBandLevels(levels: List<Int>) {
        levels.forEachIndexed { band, level -> equalizerManager.setBandLevel(band, level) }
        _equalizerBandLevels.value = levels
        saveEqualizerBandLevels()
    }
}

data class ThemeChoice(
    val mode: String,
    val labelRes: Int,
)

data class LanguageChoice(
    val tag: String,
    val labelRes: Int,
)
