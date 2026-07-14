package im.manus.pocketpup.domain

import im.manus.pocketpup.domain.model.PetEvent
import im.manus.pocketpup.domain.model.PetState
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PetStateMachineTest {

    private lateinit var stateMachine: PetStateMachine

    @Before
    fun setup() {
        stateMachine = PetStateMachine()
    }

    @Test
    fun `initial state should be IDLE`() {
        assertEquals(PetState.IDLE, stateMachine.state.value)
    }

    @Test
    fun `UserTapped event should transition to GREETING`() {
        stateMachine.onEvent(PetEvent.UserTapped)
        assertEquals(PetState.GREETING, stateMachine.state.value)
    }

    @Test
    fun `UserFedPet event should transition to HAPPY`() {
        stateMachine.onEvent(PetEvent.UserFedPet)
        assertEquals(PetState.HAPPY, stateMachine.state.value)
    }

    @Test
    fun `UserRequestedSleep event should transition to SLEEPING`() {
        stateMachine.onEvent(PetEvent.UserRequestedSleep)
        assertEquals(PetState.SLEEPING, stateMachine.state.value)
    }

    @Test
    fun `UserRequestedWalk event should transition to WALKING`() {
        stateMachine.onEvent(PetEvent.UserRequestedWalk)
        assertEquals(PetState.WALKING, stateMachine.state.value)
    }

    @Test
    fun `UserRequestedRun event should transition to RUNNING`() {
        stateMachine.onEvent(PetEvent.UserRequestedRun)
        assertEquals(PetState.RUNNING, stateMachine.state.value)
    }

    @Test
    fun `InactivityTimeout event should transition to IDLE`() {
        stateMachine.onEvent(PetEvent.UserRequestedWalk)
        stateMachine.onEvent(PetEvent.InactivityTimeout)
        assertEquals(PetState.IDLE, stateMachine.state.value)
    }

    @Test
    fun `ChargerConnected event should transition to CHARGING`() {
        stateMachine.onEvent(PetEvent.ChargerConnected)
        assertEquals(PetState.CHARGING, stateMachine.state.value)
    }

    @Test
    fun `invalid transition from SLEEPING to RUNNING should be rejected`() {
        stateMachine.onEvent(PetEvent.UserRequestedSleep)
        stateMachine.onEvent(PetEvent.UserRequestedRun)
        assertEquals(PetState.SLEEPING, stateMachine.state.value)
    }
}
