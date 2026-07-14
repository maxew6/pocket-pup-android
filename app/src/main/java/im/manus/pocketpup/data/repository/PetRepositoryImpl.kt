package im.manus.pocketpup.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import im.manus.pocketpup.domain.model.PetSettings
import im.manus.pocketpup.domain.repository.PetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pet_settings")

@Singleton
class PetRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PetRepository {

    private object PreferencesKeys {
        val NAME = stringPreferencesKey("pet_name")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val PET_SIZE = floatPreferencesKey("pet_size")
        val LOW_BATTERY_THRESHOLD = intPreferencesKey("low_battery_threshold")
        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val LAST_POSITION_X = floatPreferencesKey("last_position_x")
        val LAST_POSITION_Y = floatPreferencesKey("last_position_y")
    }

    override fun getPetSettings(): Flow<PetSettings> = context.dataStore.data.map { preferences ->
        PetSettings(
            name = preferences[PreferencesKeys.NAME] ?: "Buddy",
            soundEnabled = preferences[PreferencesKeys.SOUND_ENABLED] ?: true,
            animationSpeed = preferences[PreferencesKeys.ANIMATION_SPEED] ?: 1.0f,
            petSize = preferences[PreferencesKeys.PET_SIZE] ?: 1.0f,
            lowBatteryThreshold = preferences[PreferencesKeys.LOW_BATTERY_THRESHOLD] ?: 30,
            overlayEnabled = preferences[PreferencesKeys.OVERLAY_ENABLED] ?: false,
            lastPositionX = preferences[PreferencesKeys.LAST_POSITION_X] ?: 0.5f,
            lastPositionY = preferences[PreferencesKeys.LAST_POSITION_Y] ?: 0.5f
        )
    }

    override suspend fun updatePetSettings(settings: PetSettings) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.NAME] = settings.name
            preferences[PreferencesKeys.SOUND_ENABLED] = settings.soundEnabled
            preferences[PreferencesKeys.ANIMATION_SPEED] = settings.animationSpeed
            preferences[PreferencesKeys.PET_SIZE] = settings.petSize
            preferences[PreferencesKeys.LOW_BATTERY_THRESHOLD] = settings.lowBatteryThreshold
        }
    }

    override suspend fun updatePosition(x: Float, y: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_POSITION_X] = x
            preferences[PreferencesKeys.LAST_POSITION_Y] = y
        }
    }

    override suspend fun setOverlayEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.OVERLAY_ENABLED] = enabled
        }
    }
}
