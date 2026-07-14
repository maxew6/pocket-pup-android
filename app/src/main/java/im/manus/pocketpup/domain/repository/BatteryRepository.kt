package im.manus.pocketpup.domain.repository

import kotlinx.coroutines.flow.Flow

data class BatteryStatus(
    val percentage: Int,
    val isCharging: Boolean
)

interface BatteryRepository {
    fun getBatteryStatus(): Flow<BatteryStatus>
}
