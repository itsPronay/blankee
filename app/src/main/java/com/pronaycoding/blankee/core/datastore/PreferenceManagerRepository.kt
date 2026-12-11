package com.pronaycoding.blankee.core.datastore

import com.pronaycoding.blankee.core.model.EqualizerPreset
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing app preferences and settings.
 *
 * This interface provides access to user preferences stored in DataStore, including:
 * - Theme mode (light/dark/system)
 * - Language/locale settings
 * - Equalizer state, band levels and presets
 * - App usage tracking (launch count)
 * - UI prompt display state
 *
 * The implementation uses Android DataStore as the backing storage for type-safe, encrypted preference management.
 *
 * @see PreferenceManagerRepositoryImpl for the concrete implementation
 */
interface PreferenceManagerRepository {
    /**
     * Retrieves the current theme mode synchronously (blocking operation).
     *
     * Should only be used when synchronous access is necessary, such as in Activity.onCreate().
     * Prefer [PreferenceManagerRepositoryImpl.premiumUnlockedFlow] for reactive theme changes.
     *
     * @param defaultValue The value to return if theme mode has not been set
     * @return The stored theme mode (e.g., "light", "dark", "system")
     */
    fun getThemeModeBlocking(defaultValue: String): String

    /**
     * Sets the theme mode preference.
     *
     * @param mode The theme mode to set (e.g., "light", "dark", "system")
     */
    suspend fun setThemeMode(mode: String)

    /** Returns whether the AMOLED (pure black) variant of the dark theme is enabled. */
    fun getAmoledDarkBlocking(defaultValue: Boolean): Boolean

    /** Enables or disables the AMOLED variant of the dark theme. */
    suspend fun setAmoledDark(enabled: Boolean)

    /** Returns the id of the selected accent color (see AccentColors). */
    fun getAccentColorBlocking(defaultValue: String): String

    /** Emits the selected accent color id whenever it changes. */
    fun accentColorFlow(defaultValue: String): Flow<String>

    /** Stores the id of the selected accent color. */
    suspend fun setAccentColor(id: String)

    /**
     * Retrieves the current language tag synchronously (blocking operation).
     *
     * The stored value is a BCP 47 language tag (e.g., "en", "hi", "es").
     * Special value: use Constants.LANGUAGE_TAG_SYSTEM for system language.
     *
     * Should only be used when synchronous access is necessary, such as in Activity.attachBaseContext().
     *
     * @param defaultValue The value to return if language tag has not been set
     * @return The stored BCP 47 language tag
     */
    fun getLanguageTagBlocking(defaultValue: String): String

    /** Emits the stored language tag whenever it changes. */
    fun languageTagFlow(defaultValue: String): Flow<String>

    /**
     * Sets the language tag preference.
     *
     * @param tag The BCP 47 language tag to set
     */
    suspend fun setLanguageTag(tag: String)

    /** Returns whether the equalizer is enabled. */
    fun getEqualizerEnabledBlocking(defaultValue: Boolean): Boolean

    /** Enables or disables the equalizer. */
    suspend fun setEqualizerEnabled(enabled: Boolean)

    /** Returns the saved level of each equalizer band in millibels, or an empty list if never saved. */
    fun getEqualizerBandLevelsBlocking(): List<Int>

    /** Stores the level of each equalizer band in millibels. */
    suspend fun setEqualizerBandLevels(levels: List<Int>)

    /** Returns the user's saved equalizer presets, or an empty list if there are none. */
    fun getEqualizerPresetsBlocking(): List<EqualizerPreset>

    /** Stores the user's equalizer presets, replacing the saved list. */
    suspend fun setEqualizerPresets(presets: List<EqualizerPreset>)

    /**
     * Increments and returns the app launch count.
     *
     * This counter tracks how many times the app has been launched, useful for
     * showing prompts or analytics after N launches.
     *
     * @return The new launch count after incrementing
     */
    suspend fun incrementLaunchCount(): Int

    /**
     * Retrieves the current app launch count.
     *
     * @return The number of times the app has been launched
     */
    suspend fun getLaunchCount(): Int

    /**
     * Checks if the "Enjoy Blankee" prompt has been shown to the user.
     *
     * @return true if the prompt has been shown, false otherwise
     */
    suspend fun isEnjoyPromptShown(): Boolean

    /**
     * Sets the state of whether the "Enjoy Blankee" prompt has been shown.
     *
     * @param shown true to mark the prompt as shown
     */
    suspend fun setEnjoyPromptShown(shown: Boolean)

    /**
     * Checks if the notification permission primer has been shown to the user.
     *
     * @return true if the primer has been shown, false otherwise
     */
    suspend fun isNotificationPrimerShown(): Boolean

    /**
     * Sets the state of whether the notification permission primer has been shown.
     *
     * @param shown true to mark the primer as shown
     */
    suspend fun setNotificationPrimerShown(shown: Boolean)
}
