package com.muhammadridha.fjalar

import androidx.lifecycle.ViewModelStore
import com.muhammadridha.fjalar.di.androidPresentationModule
import com.muhammadridha.fjalar.domain.model.LocationAlarm
import com.muhammadridha.fjalar.domain.ports.inbound.DismissAlarmPort
import com.muhammadridha.fjalar.domain.ports.inbound.ObserveAlarmsPort
import com.muhammadridha.fjalar.domain.ports.inbound.SnoozeAlarmPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import com.muhammadridha.fjalar.adapters.storage.KeyValueStorage
import com.muhammadridha.fjalar.di.fjalarModule
import com.muhammadridha.fjalar.domain.model.AppLocale
import com.muhammadridha.fjalar.domain.model.GeoCoordinates
import com.muhammadridha.fjalar.domain.model.GeofenceRegion
import com.muhammadridha.fjalar.domain.model.SearchResultPlace
import com.muhammadridha.fjalar.domain.ports.outbound.AccessibilityPort
import com.muhammadridha.fjalar.domain.ports.outbound.AlarmRingerPort
import com.muhammadridha.fjalar.domain.ports.outbound.AlarmSchedulerPort
import com.muhammadridha.fjalar.domain.ports.outbound.BackgroundSyncPort
import com.muhammadridha.fjalar.domain.ports.outbound.GeofencePort
import com.muhammadridha.fjalar.domain.ports.outbound.LocationTrackerPort
import com.muhammadridha.fjalar.domain.ports.outbound.SearchPlacesPort
import com.muhammadridha.fjalar.domain.service.AlarmService
import com.muhammadridha.fjalar.ui.FjalarViewModel
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Instant
import kotlin.test.Test
import kotlin.test.assertSame
import kotlin.test.assertFalse
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class RestrictedAlarmGraphTest {
    @Test
    fun productionPresentationModuleAcceptsNotificationAlarmIdWithoutStartingServices() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val app = koinApplication {
            modules(androidPresentationModule, module {
                single<ObserveAlarmsPort> {
                    object : ObserveAlarmsPort {
                        override fun observeAlarms() = MutableStateFlow(emptyList<LocationAlarm>())
                    }
                }
                single<DismissAlarmPort> {
                    object : DismissAlarmPort {
                        override suspend fun dismissAlarm(alarmId: String) = Result.success(Unit)
                    }
                }
                single<SnoozeAlarmPort> {
                    object : SnoozeAlarmPort {
                        override suspend fun snoozeAlarm(alarmId: String) = Result.success(Unit)
                    }
                }
            })
        }
        val store = ViewModelStore()
        try {
            val viewModel = app.koin.get<RestrictedAlarmViewModel> { parametersOf("stale-notification") }
            store.put("restricted", viewModel)
            assertFalse(viewModel.controller.state.value.isLoading)
            assertNull(viewModel.controller.state.value.alarm)
        } finally {
            store.clear()
            app.close()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun combinedProductionGraphSharesOneAlarmServiceAcrossViewModels() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val app = koinApplication {
            modules(fjalarModule(fakePlatformModule()), androidPresentationModule)
        }
        val store = ViewModelStore()
        try {
            val koin = app.koin
            val service = koin.get<AlarmService>()

            val mainViewModel = koin.get<FjalarViewModel>()
            store.put("main", mainViewModel)
            val restrictedViewModel = koin.get<RestrictedAlarmViewModel> { parametersOf("missing-alarm") }
            store.put("restricted", restrictedViewModel)

            assertSame(service, koin.get<ObserveAlarmsPort>())
            assertSame(service, koin.get<DismissAlarmPort>())
            assertSame(service, koin.get<SnoozeAlarmPort>())
            assertFalse(restrictedViewModel.controller.state.value.isLoading)
            assertNull(restrictedViewModel.controller.state.value.alarm)
        } finally {
            store.clear()
            app.close()
            Dispatchers.resetMain()
        }
    }

    /** Minimal Android-test copy of the shared fake platform graph (shared test sources are not visible here). */
    private fun fakePlatformModule() = module {
        single<KeyValueStorage> {
            object : KeyValueStorage {
                private val values = mutableMapOf<String, String>()
                override fun getString(key: String): String? = values[key]
                override fun putString(key: String, value: String) {
                    values[key] = value
                }
                override fun remove(key: String) {
                    values.remove(key)
                }
            }
        }
        single<AccessibilityPort> {
            object : AccessibilityPort {
                override val isReduceTransparencyActive: Boolean = false
                override val reduceTransparencyFlow = flowOf(false)
            }
        }
        single<LocationTrackerPort> {
            object : LocationTrackerPort {
                override suspend fun startTracking(updateIntervalMillis: Long) = Unit
                override suspend fun stopTracking() = Unit
            }
        }
        single<AlarmSchedulerPort> {
            object : AlarmSchedulerPort {
                override suspend fun scheduleWakeup(alarmId: String, at: Instant) = Unit
                override suspend fun cancelWakeup(alarmId: String) = Unit
            }
        }
        single<AlarmRingerPort> {
            object : AlarmRingerPort {
                override suspend fun startRinging(alarm: LocationAlarm) = Unit
                override suspend fun stopRinging(alarmId: String) = Unit
            }
        }
        single<SearchPlacesPort> {
            object : SearchPlacesPort {
                override suspend fun searchPlaces(
                    query: String,
                    locale: AppLocale,
                    proximity: GeoCoordinates?,
                ): List<SearchResultPlace> = emptyList()
            }
        }
        single<BackgroundSyncPort> {
            object : BackgroundSyncPort {
                override suspend fun scheduleBackgroundSync(earliestBeginMinutesFromNow: Long) = Unit
                override suspend fun cancelBackgroundSync() = Unit
            }
        }
        single<GeofencePort> {
            object : GeofencePort {
                override suspend fun registerGeofences(regions: List<GeofenceRegion>) = Unit
                override suspend fun unregisterGeofences(regionIds: List<String>) = Unit
            }
        }
    }
}
