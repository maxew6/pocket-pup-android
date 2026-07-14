package im.manus.pocketpup.domain.usecase

import im.manus.pocketpup.domain.PetStateMachine
import im.manus.pocketpup.domain.model.PetEvent
import im.manus.pocketpup.domain.model.PetSettings
import im.manus.pocketpup.domain.repository.PetRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPetSettingsUseCase @Inject constructor(
    private val repository: PetRepository
) {
    operator fun invoke(): Flow<PetSettings> = repository.getPetSettings()
}

class UpdatePetSettingsUseCase @Inject constructor(
    private val repository: PetRepository
) {
    suspend operator fun invoke(settings: PetSettings) = repository.updatePetSettings(settings)
}

class ToggleOverlayUseCase @Inject constructor(
    private val repository: PetRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setOverlayEnabled(enabled)
}

class SendPetEventUseCase @Inject constructor(
    private val stateMachine: PetStateMachine
) {
    operator fun invoke(event: PetEvent) = stateMachine.onEvent(event)
}
