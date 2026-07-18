package org.knp.bingeboard.notifications

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Schedules the watchlist refresh worker to run once a day around 6 AM local time.
 *
 * Uses a 24-hour PeriodicWorkRequest with an initial delay aligned to the next
 * 6 AM, so the daily run lands near the target time while keeping the
 * reliability of periodic work on Samsung/OEM devices with aggressive battery
 * management (it survives Doze, app standby, and OEM battery killers).
 *
 * The UPDATE policy re-aligns the schedule to 6 AM on every schedule() call
 * (e.g. app launch) without cancelling in-flight work — this also self-heals
 * drift after timezone changes or clock adjustments.
 */
object WatchlistRefreshScheduler {

    private const val TAG = "WatchlistRefreshScheduler"
    private const val WORK_NAME = "watchlist_periodic_refresh"
    private val TARGET_TIME: LocalTime = LocalTime.of(6, 0)

    fun schedule(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            // Removed setRequiresBatteryNotLow — Samsung reports "battery low"
            // even at high charge, which prevents the worker from running.
            .build()

        val initialDelay = delayUntilNext(TARGET_TIME)

        val request = PeriodicWorkRequestBuilder<WatchlistRefreshWorker>(
            24, TimeUnit.HOURS
        )
            .setInitialDelay(initialDelay.toMinutes(), TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )

        Log.d(TAG, "Daily watchlist refresh scheduled; next run in ${initialDelay.toMinutes()} min (~6 AM local)")
    }

    private fun delayUntilNext(target: LocalTime): Duration {
        val now = LocalDateTime.now()
        var next = LocalDateTime.of(LocalDate.now(), target)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val duration = Duration.between(now, next)
        return if (duration.toMinutes() < 1) Duration.ofMinutes(1) else duration
    }
}
