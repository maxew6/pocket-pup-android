package im.manus.pocketpup.domain.model

data class PetSettings(
    val name: String = "Buddy",
    val soundEnabled: Boolean = true,
    val animationSpeed: Float = 1.0f,
    val petSize: Float = 1.0f,
    val lowBatteryThreshold: Int = 30,
    val overlayEnabled: Boolean = false,
    val lastPositionX: Float = 0.5f,
    val lastPositionY: Float = 0.5f
)
