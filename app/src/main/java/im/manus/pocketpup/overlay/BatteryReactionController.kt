package im.manus.pocketpup.overlay

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import im.manus.pocketpup.domain.PetStateMachine
import im.manus.pocketpup.domain.model.PetState
import im.manus.pocketpup.domain.repository.BatteryRepository
import im.manus.pocketpup.domain.repository.PetRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BatteryReactionController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val batteryRepository: BatteryRepository,
    private val petRepository: PetRepository,
    private val stateMachine: PetStateMachine
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var hasNotifiedLowBattery = false

    fun startMonitoring() {
        scope.launch {
            combine(
                batteryRepository.getBatteryStatus(),
                petRepository.getPetSettings()
            ) { status, settings ->
                Pair(status, settings)
            }.collect { (status, settings) ->
                val nextState = when {
                    status.isCharging -> PetState.CHARGING
                    status.percentage <= 15 -> PetState.SLEEPING
                    status.percentage <= settings.lowBatteryThreshold -> PetState.LOW_BATTERY
                    status.percentage <= 50 -> PetState.TIRED
                    status.percentage <= 75 -> PetState.HAPPY
                    else -> PetState.IDLE
                }
                
                stateMachine.updateState(nextState)
                
                if (status.percentage <= settings.lowBatteryThreshold && !status.isCharging) {
                    if (!hasNotifiedLowBattery) {
                        sendLowBatteryNotification()
                        hasNotifiedLowBattery = true
                    }
                } else {
                    hasNotifiedLowBattery = false
                }
            }
        }
    }

    private fun sendLowBatteryNotification() {
        val builder = NotificationCompat.Builder(context, "pocket_pup_channel")
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle("Pocket Pup is tired")
            .setContentText("🐕 Charge me! I’m getting tired.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            
        with(NotificationManagerCompat.from(context)) {
            notify(2, builder.build())
        }
    }
}
