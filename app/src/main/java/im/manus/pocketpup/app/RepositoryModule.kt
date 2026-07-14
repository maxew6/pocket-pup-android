package im.manus.pocketpup.app

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import im.manus.pocketpup.data.battery.BatteryRepositoryImpl
import im.manus.pocketpup.data.repository.PetRepositoryImpl
import im.manus.pocketpup.domain.repository.BatteryRepository
import im.manus.pocketpup.domain.repository.PetRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPetRepository(
        petRepositoryImpl: PetRepositoryImpl
    ): PetRepository

    @Binds
    @Singleton
    abstract fun bindBatteryRepository(
        batteryRepositoryImpl: BatteryRepositoryImpl
    ): BatteryRepository
}
