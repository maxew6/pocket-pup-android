package im.manus.pocketpup.domain

import im.manus.pocketpup.domain.model.PetEvent
import im.manus.pocketpup.domain.model.PetState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PetStateMachine @Inject constructor() {
    private val _state = MutableStateFlow(PetState.IDLE)
    val state: StateFlow<PetState> = _state.asStateFlow()

    fun onEvent(event: PetEvent) {
        val currentState = _state.value
        val nextState = when (event) {
            PetEvent.AppStarted, PetEvent.OverlayStarted -> PetState.IDLE
            PetEvent.UserTapped -> PetState.GREETING
            PetEvent.UserFedPet -> PetState.HAPPY
            PetEvent.UserRequestedSleep -> PetState.SLEEPING
            PetEvent.UserRequestedWalk -> PetState.WALKING
            PetEvent.UserRequestedRun -> PetState.RUNNING
            PetEvent.InactivityTimeout -> PetState.IDLE
            PetEvent.ScheduledBehavior -> handleScheduledBehavior(currentState)
            PetEvent.BatteryChanged -> currentState // Handled by BatteryReactionController
            PetEvent.ChargerConnected -> PetState.CHARGING
            PetEvent.ChargerDisconnected -> PetState.IDLE
        }
        
        if (isValidTransition(currentState, nextState)) {
            _state.value = nextState
        }
    }

    private fun handleScheduledBehavior(current: PetState): PetState {
        return when (current) {
            PetState.IDLE -> if (Math.random() > 0.5) PetState.WALKING else PetState.IDLE
            PetState.WALKING -> if (Math.random() > 0.8) PetState.IDLE else PetState.WALKING
            else -> current
        }
    }

    private fun isValidTransition(from: PetState, to: PetState): Boolean {
        // Prevent incompatible states (e.g., sleeping and running)
        if (from == PetState.SLEEPING && to == PetState.RUNNING) return false
        if (from == PetState.CHARGING && to == PetState.RUNNING) return false
        return true
    }
    
    fun updateState(newState: PetState) {
        _state.value = newState
    }
}
