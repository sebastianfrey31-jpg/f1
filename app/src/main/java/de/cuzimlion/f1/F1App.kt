package de.cuzimlion.f1

import android.app.Application
import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import de.cuzimlion.f1.data.F1Store
import de.cuzimlion.f1.live.Channels
import de.cuzimlion.f1.live.Scheduler
import de.cuzimlion.f1.widget.F1Widget
import java.util.concurrent.TimeUnit

class F1App : Application() {
    override fun onCreate() {
        super.onCreate()
        Channels.create(this)
        runCatching { Scheduler.schedule(this) }
        runCatching { RefreshWorker.enqueue(this) }
    }
}

/** Alle 15 Minuten: Kalender/WM aktuell halten und das Widget (Countdown) auffrischen. */
class RefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val store = F1Store.get(applicationContext)
        store.refreshSeason()
        runCatching { Scheduler.schedule(applicationContext) }
        runCatching { F1Widget.updateNow(applicationContext) }
        return Result.success()
    }

    companion object {
        fun enqueue(context: Context) {
            val req = PeriodicWorkRequestBuilder<RefreshWorker>(15, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork("refresh", ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }
}
