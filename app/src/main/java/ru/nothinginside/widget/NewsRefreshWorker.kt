package ru.nothinginside.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class NewsRefreshWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {
    override suspend fun doWork(): Result =
        if (NewsRepository.refresh(applicationContext)) {
            CompactWidgetReceiver.update(applicationContext)
            SquareWidgetReceiver.update(applicationContext)
            TallWidgetReceiver.update(applicationContext)
            Result.success()
        } else Result.retry()
}
