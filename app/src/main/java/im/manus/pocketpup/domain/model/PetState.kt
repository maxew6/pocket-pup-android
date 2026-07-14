package im.manus.pocketpup.domain.model

enum class PetState {
    IDLE,
    GREETING,
    WALKING,
    RUNNING,
    EATING,
    SLEEPING,
    HAPPY,
    TIRED,
    CHARGING,
    LOW_BATTERY
}

enum class PetEvent {
    AppStarted,
    OverlayStarted,
    UserTapped,
    UserFedPet,
    UserRequestedSleep,
    UserRequestedWalk,
    UserRequestedRun,
    InactivityTimeout,
    ScheduledBehavior,
    BatteryChanged,
    ChargerConnected,
    ChargerDisconnected
}
