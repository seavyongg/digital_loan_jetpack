package com.app.jetpack.notification.fcm

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.app.jetpack.utils.NotificationUtil

/*class ScheduleWorker(context : Context, workerParams : WorkerParameters): Worker(context, workerParams) {
    override fun doWork() : Result {
        Log.d(TAG , "doWork: ")
        val title = inputData.getString(NOTIFICATION_TITLE)
        val message = inputData.getString(NOTIFICATION_MESSAGE)

        NotificationUtil(applicationContext).showNotification(title!! , message!!)
        Log.d(TAG , "doWork: completed")
        return Result.success()

    }
    companion object{
        private const val TAG = "ScheduleWorker"
        const val NOTIFICATION_TITLE = "notification_title"
        const val NOTIFICATION_MESSAGE = "notification_message"
    }
}
        */