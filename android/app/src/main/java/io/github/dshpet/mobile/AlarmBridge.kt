package io.github.dshpet.mobile

import android.app.AlarmManager
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Brücke to the phone's clock app.
 *
 * Android exposes only the *next* alarm through the public API
 * (`AlarmManager.getNextAlarmClock`), which is exactly what a countdown needs —
 * no root, no reading the clock app's database, no private permissions.
 */
object AlarmBridge {
    /** The next alarm that will actually ring, with the time left in minutes. */
    data class Next(val triggerTime: Long, val minutesLeft: Long)

    fun next(context: Context): Next? {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return null
        val info = try {
            manager.nextAlarmClock
        } catch (_: Exception) {
            null
        } ?: return null
        val left = info.triggerTime - System.currentTimeMillis()
        // An alarm already ringing (or just dismissed) has nothing to announce.
        if (left <= 0L) return null
        return Next(info.triggerTime, left / 60_000L)
    }

    /** 24-hour clock time of the alarm, e.g. "07:20". */
    fun clockText(triggerTime: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(triggerTime))
}
