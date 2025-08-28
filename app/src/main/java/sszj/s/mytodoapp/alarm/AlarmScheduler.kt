package sszj.s.mytodoapp.alarm

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import sszj.s.mytodoapp.data.model.Todo
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val am = context.getSystemService(AlarmManager::class.java)

    @SuppressLint("ScheduleExactAlarm")
    fun schedule(todo: Todo) {
        val due = todo.dueAt ?: return
        val pi = pendingIntent(todo)

        // This is the new, correct code
        val alarmInfo = AlarmManager.AlarmClockInfo(due, pi)
        am.setAlarmClock(alarmInfo, pi)
    }

    fun cancel(todo: Todo) {
        am.cancel(pendingIntent(todo))
    }

    private fun pendingIntent(todo: Todo): PendingIntent {
        val i = Intent(context, AlarmReceiver::class.java)
            .putExtra("EXTRA_TODO_ID", todo.id)
            .putExtra("EXTRA_TITLE", todo.title)
            .putExtra("EXTRA_DESCRIPTION", todo.description)

        return PendingIntent.getBroadcast(
            context,
            todo.id.hashCode(),
            i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}