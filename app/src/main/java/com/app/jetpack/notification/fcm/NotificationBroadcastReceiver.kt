package com.app.jetpack.notification.fcm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager

//class NotificationBroadcastReceiver : BroadcastReceiver() {
//    override fun onReceive(context : Context? , intent : Intent?) {
//        intent?.let {
//            val title = it.getStringExtra(NOTIFICATION_TITLE) ?: "Title"
//            val message = it.getStringExtra(NOTIFICATION_MESSAGE) ?: "Message"
//
//            val notificationData = Data.Builder()
//                .putString(NOTIFICATION_TITLE , title)
//                .putString(NOTIFICATION_MESSAGE , message)
//                .build()
//            val work = OneTimeWorkRequest.Builder(ScheduleWorker::class.java)
//                .setInputData(notificationData)
//                .build()
//
//            WorkManager.getInstance().beginWith(work).enqueue()
//            Log.d("FCM" , "Alarm just fired : $title : $message")
//        }
//    }
//}
//class NotificationBroadcastReceiver : BroadcastReceiver() {
//
//}