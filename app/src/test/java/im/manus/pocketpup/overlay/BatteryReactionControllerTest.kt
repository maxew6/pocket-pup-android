package im.manus.pocketpup.overlay

import android.content.Context
import im.manus.pocketpup.domain.PetStateMachine
import im.manus.pocketpup.domain.model.PetSettings
import im.manus.pocketpup.domain.model.PetState
import im.manus.pocketpup.domain.repository.BatteryRepository
import im.manus.pocketpup.domain.repository.BatteryStatus
import im.manus.pocketpup.domain.repository.PetRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

@OptIn(ExperimentalCoroutinesApi::class)
class BatteryReactionControllerTest {

    private lateinit var controller: BatteryReactionController
    private lateinit var batteryRepository: BatteryRepository
    private lateinit var petRepository: PetRepository
    private lateinit var stateMachine: PetStateMachine
    private lateinit var context: Context

    private val batteryStatusFlow = MutableStateFlow(BatteryStatus(100, false))
    private val petSettingsFlow = MutableStateFlow(PetSettings())

    @Before
    fun setup() {
        batteryRepository = mock(BatteryRepository::class.java)
        petRepository = mock(PetRepository::class.java)
        stateMachine = PetStateMachine()
        context = mock(Context::class.java)

        `when`(batteryRepository.getBatteryStatus()).thenReturn(batteryStatusFlow)
        `when`(petRepository.getPetSettings()).thenReturn(petSettingsFlow)

        controller = BatteryReactionController(
            context,
            batteryRepository,
            petRepository,
            stateMachine
        )
    }

    @Test
    fun `high battery should result in IDLE state`() = runTest {
        controller.startMonitoring()
        batteryStatusFlow.value = BatteryStatus(100, false)
        // Wait for flow collection
        Thread.sleep(100)
        assertEquals(PetState.IDLE, stateMachine.state.value)
    }

    @Test
    fun `charging status should result in CHARGING state regardless of percentage`() = runTest {
        controller.startMonitoring()
        batteryStatusFlow.value = BatteryStatus(10, true)
        Thread.sleep(100)
        assertEquals(PetState.CHARGING, stateMachine.state.value)
    }

    @Test
    fun `battery below threshold should result in LOW_BATTERY state`() = runTest {
        controller.startMonitoring()
        petSettingsFlow.value = PetSettings(lowBatteryThreshold = 30)
        batteryStatusFlow.value = BatteryStatus(25, false)
        Thread.sleep(100)
        assertEquals(PetState.LOW_BATTERY, stateMachine.state.value)
    }

    @Test
    fun `very low battery should result in SLEEPING state`() = runTest {
        controller.startMonitoring()
        batteryStatusFlow.value = BatteryStatus(10, false)
        Thread.sleep(100)
        assertEquals(PetState.SLEEPING, stateMachine.state.value)
    }
}
