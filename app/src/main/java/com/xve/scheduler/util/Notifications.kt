package com.xve.scheduler.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.xve.scheduler.R

/** Notification + exact-alarm helpers shared by the app. */
object Notifications {

  fun createChannel(context: Context) {
    val channel = NotificationChannel(
      context.getString(R.string.default_channel_id),
      "Event reminders",
      NotificationManager.IMPORTANCE_HIGH
    ).apply {
      description = "A reminder when a scheduled event starts"
      enableVibration(true)
    }
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
  }

  /** Android 13+ needs the user to allow notifications at runtime. */
  fun needsPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED

  /** Exact alarms: allowed via USE_EXACT_ALARM; on Android 12 SCHEDULE_EXACT_ALARM may be revoked. */
  fun canExact(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
      context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

  /** Wake-up alarm at [at]: exact when allowed, otherwise near-exact (never throws SecurityException). */
  fun setAlarm(context: Context, at: Long, pi: PendingIntent) {
    val am = context.getSystemService(AlarmManager::class.java)
    if (canExact(context)) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
  }
}
