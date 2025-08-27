package com.app.jetpack.notification.fcm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.compose.ui.text.intl.Locale
import androidx.core.app.NotificationCompat
import com.app.jetpack.notification.NotificationScreen
import com.app.jetpack.utils.NotificationUtil
import com.app.jetpack.utils.isTimeAutomatic
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.text.SimpleDateFormat

//class MyFirebaseMessagingService : FirebaseMessagingService(){
//    override fun onMessageReceived(remoteMessage : RemoteMessage) {
//        remoteMessage.data.isNotEmpty().let{
//            Log.d("FCM" , "Message data payload: ${remoteMessage.data}")
//
//            val title = remoteMessage.data["title"] ?: "Title"
//            val message = remoteMessage.data["message"] ?: "Message"
//
//            //Check that 'Automatic Date and Time' settings are turned on
//            //if it's not turned on, return
//            if(! isTimeAutomatic(applicationContext)){
//                Log.d("FCM", "`Automatic Date and Time` is not enabled")
//                return
//            }
//            //check whether notification is scheduled or not
//            val isScheduled = remoteMessage.data["isScheduled"]?.toBoolean()
//            isScheduled?.let {
//                if(it){
//                    val scheduledTime = remoteMessage.data["scheduledTime"]
//                    scheduleAlarm(scheduledTime, title, message)
//                }
//            }
//        }
//    }
//    private fun scheduleAlarm(
//        scheduleTimeString : String?,
//        title : String?,
//        message: String?
//    ){
//        val alarmMgr = applicationContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
//        val alarmIntent = Intent(
//            applicationContext ,
//            NotificationBroadcastReceiver::class.java
//        ).let {
//            intent ->
//            intent.putExtra(NOTIFICATION_TITLE , title)
//            intent.putExtra(NOTIFICATION_MESSAGE , message)
//            PendingIntent.getBroadcast(applicationContext, 0, intent, PendingIntent.FLAG_IMMUTABLE)
//        }
//        val scheduleTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss" , java.util.Locale.getDefault())
//            .parse(scheduleTimeString!!)
//        scheduleTime?.let {
//            alarmMgr.set(
//                AlarmManager.RTC_WAKEUP,
//                it.time,
//                alarmIntent
//            )
//        }
//    }
//
//    private fun showNotification(title: String, message: String) {
//        Log.d(TAG, "showNotification: ")
//        NotificationUtil(applicationContext).showNotification(title , message)
//    }
//
//    override fun onNewToken(token : String) {
//        Log.d(TAG, "Refreshed token: $token")
//    }
//    companion object{
//        private const val TAG = "MyFirebaseMsgService"
//    }
//
//}

class MyFirebaseMessagingService : FirebaseMessagingService(){
    override fun onNewToken(token : String) {
        super.onNewToken(token)
        Log.d("FCM" , "Refreshed token: $token")
    }
    override fun onMessageReceived(message : RemoteMessage) {
        super.onMessageReceived(message)
        message.notification?.let {
            showNotification(it)
        }

        //check if message contains a data payload
        if(message.data.isNotEmpty()){
            handleDataMessage()
        }
    }
    private fun handleDataMessage(){
        Log.d("FCM" , "Message data payload: ")
    }
    fun showNotification(message: RemoteMessage.Notification){
        val intent = Intent(this , NotificationScreen::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val channelId = "default_channel_id"
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setContentTitle(message.title)
            .setContentText(message.body)
            .setSmallIcon(com.app.jetpack.R.drawable.ic_launcher_foreground)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelName = "Firebase Messaging"
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
           val channel = NotificationChannel(channelId , channelName , NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(channel)
        }
        notificationManager.notify(0 , notificationBuilder)
    }
}