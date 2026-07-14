package im.manus.pocketpup.domain.repository

import im.manus.pocketpup.domain.model.PetSettings
import kotlinx.coroutines.flow.Flow

interface PetRepository {
    fun getPetSettings(): Flow<PetSettings>
    suspend fun updatePetSettings(settings: PetSettings)
    suspend fun updatePosition(x: Float, y: Float)
    suspend fun setOverlayEnabled(enabled: Boolean)
}
