package com.abhay.studypilot

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

data class StudyReminder(val id: Int, val time: String, val title: String, val enabled: Boolean = true)

object ReminderStore {
    private const val PREF = "studypilot"
    private const val KEY = "reminders"
    fun defaults() = listOf(
        StudyReminder(1,"07:30","Maths practice"),
        StudyReminder(2,"09:00","Science study"),
        StudyReminder(3,"10:30","SST session"),
        StudyReminder(4,"11:15","English / Hindi practice"),
        StudyReminder(5,"13:00","Maths / Science revision"),
        StudyReminder(6,"15:00","Coaching"),
        StudyReminder(7,"17:00","Online class 1"),
        StudyReminder(8,"20:00","Online class 2"),
        StudyReminder(9,"21:45","Quick revision"),
        StudyReminder(10,"22:30","Sleep preparation")
    )
    fun load(c: Context): List<StudyReminder> {
        val raw=c.getSharedPreferences(PREF,0).getString(KEY,null) ?: return defaults()
        return try {
            val a=JSONArray(raw); (0 until a.length()).map { i ->
                val o=a.getJSONObject(i); StudyReminder(o.getInt("id"),o.getString("time"),o.getString("title"),o.optBoolean("enabled",true))
            }
        } catch (_: Exception) { defaults() }
    }
    fun save(c: Context, items: List<StudyReminder>) {
        val a=JSONArray()
        items.forEach { a.put(JSONObject().put("id",it.id).put("time",it.time).put("title",it.title).put("enabled",it.enabled)) }
        c.getSharedPreferences(PREF,0).edit().putString(KEY,a.toString()).apply()
        scheduleAll(c)
    }
    fun scheduleAll(c: Context) {
        val am=c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        load(c).forEach { r ->
            val i=Intent(c,AlarmReceiver::class.java).putExtra("title",r.title).putExtra("id",r.id)
            val pi=PendingIntent.getBroadcast(c,r.id,i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            am.cancel(pi)
            if (!r.enabled) return@forEach
            val p=r.time.split(":"); if(p.size!=2) return@forEach
            val cal=Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY,p[0].toIntOrNull() ?: 0); set(Calendar.MINUTE,p[1].toIntOrNull() ?: 0)
                set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0)
                if(timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR,1)
            }
            try {
                if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.timeInMillis,pi)
                else am.setExact(AlarmManager.RTC_WAKEUP,cal.timeInMillis,pi)
            } catch (_: SecurityException) {
                am.set(AlarmManager.RTC_WAKEUP,cal.timeInMillis,pi)
            }
        }
    }
}
