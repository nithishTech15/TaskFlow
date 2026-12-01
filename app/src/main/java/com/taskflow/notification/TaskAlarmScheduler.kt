package com.taskflow.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.taskflow.domain.model.Task
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

interface TaskAlarmScheduler {
    fun scheduleAlarm(task: Task)
    fun cancelAlarm(task: Task)
}

@Singleton
class TaskAlarmSchedulerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : TaskAlarmScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun scheduleAlarm(task: Task) {
        if (task.isCompleted) return

        val triggerAtMillis = computeTriggerTimeMillis(task)
        if (triggerAtMillis <= System.currentTimeMillis()) {
            return // Don't schedule past times
        }

        val intent = Intent(context, TaskAlarmReceiver::class.java).apply {
            action = TaskAlarmReceiver.ACTION_TASK_ALARM
            putExtra(TaskAlarmReceiver.EXTRA_TASK_ID, task.id)
            putExtra(TaskAlarmReceiver.EXTRA_TASK_TITLE, task.title)
            putExtra(TaskAlarmReceiver.EXTRA_TASK_DESC, task.description.ifBlank { "${task.category.label} • ${task.scheduledTime}" })
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent,
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent,
                )
            }
        } catch (e: Exception) {
            // Fallback for strict alarm restrictions on Android 12+
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        }
    }

    override fun cancelAlarm(task: Task) {
        val intent = Intent(context, TaskAlarmReceiver::class.java).apply {
            action = TaskAlarmReceiver.ACTION_TASK_ALARM
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun computeTriggerTimeMillis(task: Task): Long {
        val date = task.dueDate ?: LocalDate.now()
        val time = parseScheduledTime(task.scheduledTime)
        val ldt = LocalDateTime.of(date, time)
        return ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun parseScheduledTime(timeString: String): LocalTime {
        return try {
            val formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
            LocalTime.parse(timeString.trim().uppercase(), formatter)
        } catch (e: Exception) {
            try {
                val formatter24 = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
                LocalTime.parse(timeString.trim(), formatter24)
            } catch (e2: Exception) {
                LocalTime.of(10, 0)
            }
        }
    }
}
