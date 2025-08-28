package sszj.s.mytodoapp.alarm

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import sszj.s.mytodoapp.MainActivity
import sszj.s.mytodoapp.R
import android.os.PowerManager
import androidx.annotation.RequiresPermission

class AlarmReceiver : BroadcastReceiver() {
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onReceive(context: Context, intent: Intent) {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock: PowerManager.WakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "MyTodoApp::AlarmWakeLockTag"
        )
        wakeLock.acquire(5000)

        try {
            val title = intent.getStringExtra("EXTRA_TITLE") ?: "To-Do Reminder"
            val description =
                intent.getStringExtra("EXTRA_DESCRIPTION") ?: "You have a task to complete."
            val todoId = intent.getStringExtra("EXTRA_TODO_ID") ?: ""

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("TODO_ID_FROM_NOTIFICATION", todoId)
            }

            val pendingIntent: PendingIntent = PendingIntent.getActivity(
                context,
                todoId.hashCode(),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val alarmSound: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

            val builder = NotificationCompat.Builder(context, "due_reminders")
                .setSmallIcon(R.drawable.baseline_notifications_24)
                .setContentTitle(title)
                .setContentText(description)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setSound(alarmSound)
                .setDefaults(NotificationCompat.DEFAULT_VIBRATE)

            NotificationManagerCompat.from(context).notify(todoId.hashCode(), builder.build())
        } finally {
            if (wakeLock.isHeld) {
                wakeLock.release()
            }
        }
    }
}