package im.manus.pocketpup.overlay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import im.manus.pocketpup.domain.PetStateMachine
import im.manus.pocketpup.domain.model.PetEvent
import im.manus.pocketpup.domain.model.PetState
import im.manus.pocketpup.domain.repository.PetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PetOverlayViewModel @Inject constructor(
    private val stateMachine: PetStateMachine,
    private val repository: PetRepository,
    private val overlayController: OverlayController
) : ViewModel() {

    val petState: StateFlow<PetState> = stateMachine.state
    
    private val _position = MutableStateFlow(Pair(100f, 100f))
    val position: StateFlow<Pair<Float, Float>> = _position.asStateFlow()

    fun onEvent(event: PetEvent) {
        stateMachine.onEvent(event)
    }

    fun updatePosition(dx: Float, dy: Float) {
        val newX = _position.value.first + dx
        val newY = _position.value.second + dy
        _position.value = Pair(newX, newY)
        overlayController.updatePosition(newX.toInt(), newY.toInt())
        
        viewModelScope.launch {
            repository.updatePosition(newX, newY)
        }
    }
}
