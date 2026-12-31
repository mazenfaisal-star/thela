package com.silah.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** بعد الريستارت أو تغيير الوقت/التحديث: نرجّع التنبيهات. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        AlarmScheduler.scheduleNext(c)
        WakeAlarm.restore(c)
    }
}