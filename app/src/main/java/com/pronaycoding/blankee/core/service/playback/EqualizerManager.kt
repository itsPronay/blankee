package com.pronaycoding.blankee.core.service.playback

import android.content.Context
import android.media.AudioManager
import android.media.audiofx.Equalizer
import android.util.Log
import com.pronaycoding.blankee.core.datastore.PreferenceManagerRepository
import com.pronaycoding.blankee.feature.home.SoundManager

/**
 * Owns the audio session shared by all players in [SoundManager] and the [Equalizer] attached to it.
 *
 * Band count, frequencies and level range depend on the device. When the device has no equalizer,
 * [isAvailable] is false and every call is a no-op.
 *
 * @param context The application context used to generate the audio session id
 * @param prefManager Source of the saved equalizer settings
 *
 * @see PreferenceManagerRepository for equalizer persistence
 */
class EqualizerManager(
    context: Context,
    prefManager: PreferenceManagerRepository,
) {
    val audioSessionId: Int =
        (context.getSystemService(Context.AUDIO_SERVICE) as AudioManager).generateAudioSessionId()

    private var equalizer: Equalizer? = null

    var bandFrequencies: List<Int> = emptyList()
        private set

    /** Lowest and highest level a band can be set to, in millibels. */
    var levelRange: IntRange = 0..0
        private set

    val isAvailable: Boolean
        get() = equalizer != null

    init {
        try {
            val eq = Equalizer(0, audioSessionId)
            val frequencies = (0 until eq.numberOfBands).map { band -> eq.getCenterFreq(band.toShort()) / 1000 }
            val range = eq.bandLevelRange.let { (min, max) -> min.toInt()..max.toInt() }
            equalizer = eq
            bandFrequencies = frequencies
            levelRange = range
        } catch (e: Exception) {
            Log.e(TAG, "Equalizer not available: ${e.message}", e)
        }
        if (equalizer != null) {
            val savedLevels = prefManager.getEqualizerBandLevelsBlocking()
            if (savedLevels.size == bandFrequencies.size) {
                savedLevels.forEachIndexed { band, level -> setBandLevel(band, level) }
            }
            setEnabled(prefManager.getEqualizerEnabledBlocking(false))
        }
    }

    fun isEnabled(): Boolean = equalizer?.enabled == true

    fun bandLevels(): List<Int> =
        try {
            equalizer
                ?.let { eq -> bandFrequencies.indices.map { band -> eq.getBandLevel(band.toShort()).toInt() } }
                .orEmpty()
        } catch (e: Exception) {
            Log.e(TAG, "Error reading band levels: ${e.message}", e)
            List(bandFrequencies.size) { 0 }
        }

    fun setEnabled(enabled: Boolean) {
        try {
            equalizer?.setEnabled(enabled)
        } catch (e: Exception) {
            Log.e(TAG, "Error setting equalizer enabled to $enabled: ${e.message}", e)
        }
    }

    fun setBandLevel(
        band: Int,
        level: Int,
    ) {
        try {
            equalizer?.setBandLevel(band.toShort(), level.coerceIn(levelRange).toShort())
        } catch (e: Exception) {
            Log.e(TAG, "Error setting band $band to $level: ${e.message}", e)
        }
    }

    private companion object {
        const val TAG = "EqualizerManager"
    }
}
