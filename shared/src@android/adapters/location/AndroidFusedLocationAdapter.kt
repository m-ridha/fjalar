package com.muhammadridha.fjalar.adapters.location

import com.muhammadridha.fjalar.domain.model.LocationFix
import com.muhammadridha.fjalar.domain.model.LocationAvailability
import com.muhammadridha.fjalar.domain.model.TrackingTier
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.time.TimeSource
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import android.content.Context
import android.content.Intent
import android.os.Build
import com.muhammadridha.fjalar.domain.model.GeoCoordinates
import com.muhammadridha.fjalar.domain.ports.inbound.HandleLocationUpdatePort
import com.muhammadridha.fjalar.domain.ports.outbound.LocationTrackerPort
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Android implementation of [LocationTrackerPort] coordinating with [com.muhammadridha.fjalar.FjalarLocationService]
 * via [LocationPlatformGateway].
 *
 * Alarm requests may keep the service in the foreground for background monitoring.
 * The independent map owner may keep its regular service alive only while the map UI is foregrounded.
 */
class AndroidFusedLocationAdapter(
    private val context: Context? = null,
    private val updatePort: HandleLocationUpdatePort? = null,
    private val updatePortProvider: (() -> HandleLocationUpdatePort?)? = null,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val gateway: LocationPlatformGateway = DefaultAndroidLocationPlatformGateway(
        context = requireNotNull(context) { "Context is required when gateway is not provided" },
    ),
) : LocationTrackerPort {

    private val stream = LocationFixStream()
    private val ownershipMutex = Mutex()
    private var alarmOwned = false
    private var mapOwned = false
    private var alarmIntervalMillis: Long = 10_000L
    private var alarmTier: TrackingTier = TrackingTier.APPROACH
    private var lastConfiguredTier: TrackingTier? = null
    override fun observeFixes() = stream.fixes
    override fun observeAvailability() = stream.availability
    fun reportAvailability(value: LocationAvailability) = stream.reportAvailability(value)

    private val adapterScope = CoroutineScope(SupervisorJob() + coroutineDispatcher)

    @Volatile
    private var isTrackingActive: Boolean = false

    val isTracking: Boolean
        get() = isTrackingActive && gateway.isTracking()

    init {
        gateway.setLocationListener { coordinates, accuracy ->
            submitLocationUpdate(coordinates, accuracy)
        }
    }

    override suspend fun startTracking(updateIntervalMillis: Long) = startTracking(
        updateIntervalMillis,
        TrackingTier.fromInterval(updateIntervalMillis),
    )

    override suspend fun startTracking(updateIntervalMillis: Long, tier: TrackingTier) = ownershipMutex.withLock {
        if (!alarmOwned) stream.invalidateQueuedFixes()
        alarmOwned = true
        alarmIntervalMillis = updateIntervalMillis
        alarmTier = tier
        gateway.setAlarmOwnership(true)
        reconcileTracking()
    }

    override suspend fun stopTracking() = ownershipMutex.withLock {
        if (alarmOwned) stream.invalidateQueuedFixes()
        alarmOwned = false
        gateway.setAlarmOwnership(false)
        reconcileTracking()
    }

    override suspend fun setForegroundMapTracking(enabled: Boolean) = ownershipMutex.withLock {
        if (mapOwned != enabled) stream.invalidateQueuedFixes()
        mapOwned = enabled
        reconcileTracking()
    }

    private fun reconcileTracking() {
        if (alarmOwned || mapOwned) {
            val effectiveInterval = if (mapOwned) 10_000L else alarmIntervalMillis
            val effectiveTier = if (mapOwned) TrackingTier.APPROACH else alarmTier
            if (!isTrackingActive || !gateway.isTracking() || effectiveTier != lastConfiguredTier) {
                gateway.startForegroundService(effectiveInterval, effectiveTier)
                lastConfiguredTier = effectiveTier
            }
            isTrackingActive = true
        } else {
            if (isTrackingActive || gateway.isTracking()) gateway.stopForegroundService()
            isTrackingActive = false
            lastConfiguredTier = null
            stream.reportAvailability(LocationAvailability.PROVIDER_UNAVAILABLE)
        }
    }

    /** Publish on the native callback before queued alarm handling can be overtaken by failure. */
    fun submitLocationUpdate(
        coordinates: GeoCoordinates,
        horizontalAccuracyMeters: Float,
        observedAt: Instant = Clock.System.now(),
        observationAgeMillis: Long = 0L,
    ) {
        if (!horizontalAccuracyMeters.isFinite() || horizontalAccuracyMeters < 0f) return
        if (observationAgeMillis !in 0L..30_000L) return
        val observation = TimeSource.Monotonic.markNow() - observationAgeMillis.milliseconds
        stream.publish(LocationFix(coordinates, horizontalAccuracyMeters, observedAt, observation))
        val generation = stream.currentGeneration()
        adapterScope.launch {
            if (!stream.isCurrent(generation)) return@launch
            try {
                forwardLocationUpdate(coordinates, horizontalAccuracyMeters)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Throwable) {
                // Isolate native callback and teardown-time resolution errors from adapterScope.
            }
        }
    }

    suspend fun dispatchLocationUpdate(
        coordinates: GeoCoordinates,
        horizontalAccuracyMeters: Float,
        observedAt: Instant = Clock.System.now(),
    ) {
        if (!horizontalAccuracyMeters.isFinite() || horizontalAccuracyMeters < 0f) return
        if (!stream.publish(LocationFix(coordinates, horizontalAccuracyMeters, observedAt))) return
        forwardLocationUpdate(coordinates, horizontalAccuracyMeters)
    }

    private suspend fun forwardLocationUpdate(coordinates: GeoCoordinates, accuracy: Float) {
        val port = updatePort ?: updatePortProvider?.invoke()
        port?.handleLocationUpdate(coordinates, accuracy)
    }

    fun close() {
        stream.invalidateQueuedFixes()
        gateway.stopForegroundService()
        gateway.setLocationListener(null)
        adapterScope.cancel()
    }

    companion object {
        const val DEFAULT_SERVICE_CLASS_NAME = "com.muhammadridha.fjalar.FjalarLocationService"
        const val ACTION_START_TRACKING = "com.muhammadridha.fjalar.action.START_TRACKING"
        const val ACTION_STOP_TRACKING = "com.muhammadridha.fjalar.action.STOP_TRACKING"
        const val EXTRA_ALARM_OWNED = "com.muhammadridha.fjalar.extra.ALARM_OWNED"
        const val EXTRA_UPDATE_INTERVAL = "com.muhammadridha.fjalar.extra.UPDATE_INTERVAL"
        const val EXTRA_TRACKING_TIER = "com.muhammadridha.fjalar.extra.TRACKING_TIER"

        fun resolveDefaultService(): Class<*>? {
            return try {
                Class.forName(DEFAULT_SERVICE_CLASS_NAME)
            } catch (_: ClassNotFoundException) {
                null
            }
        }
    }
}

/**
 * SPI boundary for starting/stopping the Android location foreground service
 * and observing location updates.
 */
interface LocationPlatformGateway {
    fun setAlarmOwnership(enabled: Boolean) {}
    fun startForegroundService(updateIntervalMillis: Long)
    fun startForegroundService(updateIntervalMillis: Long, tier: TrackingTier) {
        startForegroundService(updateIntervalMillis)
    }
    fun stopForegroundService()
    fun isTracking(): Boolean
    fun setLocationListener(listener: ((coordinates: GeoCoordinates, horizontalAccuracyMeters: Float) -> Unit)?)
}

/**
 * Production implementation of [LocationPlatformGateway] dispatching to Android foreground service.
 */
open class DefaultAndroidLocationPlatformGateway(
    private val context: Context,
    private val serviceClass: Class<*>? = AndroidFusedLocationAdapter.resolveDefaultService(),
) : LocationPlatformGateway {

    @Volatile
    private var tracking: Boolean = false

    @Volatile
    private var locationListener: ((GeoCoordinates, Float) -> Unit)? = null

    private var alarmOwned = false
    private var intervalMillis = 10_000L
    private var currentTier = TrackingTier.APPROACH

    override fun setAlarmOwnership(enabled: Boolean) {
        if (alarmOwned == enabled) return
        alarmOwned = enabled
        if (tracking) startForegroundService(intervalMillis, currentTier)
    }

    override fun startForegroundService(updateIntervalMillis: Long) {
        startForegroundService(updateIntervalMillis, TrackingTier.fromInterval(updateIntervalMillis))
    }

    override fun startForegroundService(updateIntervalMillis: Long, tier: TrackingTier) {
        if (tracking && intervalMillis == updateIntervalMillis && currentTier == tier) return
        intervalMillis = updateIntervalMillis
        currentTier = tier
        val intent = createServiceIntent(AndroidFusedLocationAdapter.ACTION_START_TRACKING).apply {
            putExtra(AndroidFusedLocationAdapter.EXTRA_UPDATE_INTERVAL, updateIntervalMillis)
            putExtra(AndroidFusedLocationAdapter.EXTRA_TRACKING_TIER, tier.name)
            putExtra(AndroidFusedLocationAdapter.EXTRA_ALARM_OWNED, alarmOwned)
        }
        try {
            if (alarmOwned && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            tracking = true
        } catch (_: Exception) {
            // Defensive: handles background start restrictions if applicable
            tracking = false
        }
    }

    override fun stopForegroundService() {
        tracking = false
        val intent = createServiceIntent(AndroidFusedLocationAdapter.ACTION_STOP_TRACKING)
        try {
            context.stopService(intent)
        } catch (_: Exception) {
            // Defensive
        }
    }

    override fun isTracking(): Boolean {
        val serviceRunning = resolveServiceRunningState()
        return if (serviceRunning != null) {
            // When serviceClass with isServiceRunning is available, it is the true lifecycle source.
            // Clear stale tracking flag if the service has stopped.
            if (!serviceRunning && tracking) {
                tracking = false
            }
            serviceRunning
        } else {
            tracking
        }
    }

    private fun resolveServiceRunningState(): Boolean? {
        return try {
            val clazz = serviceClass ?: AndroidFusedLocationAdapter.resolveDefaultService()
            if (clazz != null) {
                val field = clazz.getField("isServiceRunning")
                field.getBoolean(null)
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        }
    }

    override fun setLocationListener(listener: ((coordinates: GeoCoordinates, horizontalAccuracyMeters: Float) -> Unit)?) {
        locationListener = listener
    }

    private fun createServiceIntent(action: String): Intent {
        return if (serviceClass != null) {
            Intent(context, serviceClass)
        } else {
            Intent(action).setPackage(context.packageName)
        }.apply {
            this.action = action
        }
    }
}
