package com.example.labpdm.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.labpdm.MyApplication
import com.example.labpdm.todo.data.PushResult
import com.example.labpdm.todo.data.RefreshResult
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.TimeUnit

// Background task: sends the changes made on the phone, then reads the server list.
// WorkManager runs it when the phone is online, even if the app was closed in the meantime.
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as MyApplication).container
        if (container.tokenStore.token == null) return Result.success() // not logged in

        return try {
            val push = container.itemRepository.pushPending()
            val refresh = container.itemRepository.refresh()
            // Changes saved while online are sent at once, so they need no message.
            val wasOffline = inputData.getBoolean(KEY_OFFLINE, false) || runAttemptCount > 0
            report(push, refresh, wasOffline)
            Result.success()
        } catch (e: IOException) {
            Result.retry() // no connection or the server is down
        } catch (e: HttpException) {
            if (e.code() >= 500) Result.retry() else Result.success()
        }
    }

    private fun report(push: PushResult, refresh: RefreshResult, wasOffline: Boolean) {
        val lines = mutableListOf<String>()
        if (wasOffline && push.synced > 0) lines += "${push.synced} change(s) made offline were sent."
        if (push.conflicts > 0) lines += "${push.conflicts} change(s) were replaced by a newer version on the server."
        if (push.failed > 0) lines += "${push.failed} change(s) were refused by the server."
        if (refresh.newItems > 0) lines += "${refresh.newItems} new to-do(s) on the server."
        if (lines.isNotEmpty()) Notifier.show(applicationContext, "To-dos synchronised", lines.joinToString("\n"))
    }

    companion object {
        private const val KEY_OFFLINE = "offline"
        private const val NOW = "sync-now"
        private const val PERIODIC = "sync-periodic"

        private val needsNetwork = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // as soon as the phone is online
        fun syncNow(context: Context, savedOffline: Boolean = false) {
            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(needsNetwork)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .setInputData(workDataOf(KEY_OFFLINE to savedOffline))
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork(NOW, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
        }

        // every 15 minutes, which is the shortest time WorkManager allows
        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(needsNetwork)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, request)
        }

        fun cancelAll(context: Context) {
            val workManager = WorkManager.getInstance(context)
            workManager.cancelUniqueWork(NOW)
            workManager.cancelUniqueWork(PERIODIC)
        }
    }
}
