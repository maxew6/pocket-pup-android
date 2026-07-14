package im.manus.pocketpup.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import im.manus.pocketpup.domain.PetStateMachine
import im.manus.pocketpup.domain.model.PetEvent
import im.manus.pocketpup.domain.model.PetSettings
import im.manus.pocketpup.domain.model.PetState
import im.manus.pocketpup.domain.repository.BatteryRepository
import im.manus.pocketpup.domain.repository.BatteryStatus
import im.manus.pocketpup.domain.usecase.GetPetSettingsUseCase
import im.manus.pocketpup.domain.usecase.ToggleOverlayUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getPetSettingsUseCase: GetPetSettingsUseCase,
    private val toggleOverlayUseCase: ToggleOverlayUseCase,
    private val stateMachine: PetStateMachine,
    private val batteryRepository: BatteryRepository
) : ViewModel() {

    val petSettings: StateFlow<PetSettings> = getPetSettingsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PetSettings())

    val petState: StateFlow<PetState> = stateMachine.state
    
    val batteryStatus: StateFlow<BatteryStatus> = batteryRepository.getBatteryStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BatteryStatus(0, false))

    fun toggleOverlay(enabled: Boolean) {
        viewModelScope.launch {
            toggleOverlayUseCase(enabled)
        }
    }

    fun onPetEvent(event: PetEvent) {
        stateMachine.onEvent(event)
    }
}
