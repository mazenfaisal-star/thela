package com.silah.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (!PlaceStore.notifications(c)) { AlarmScheduler.scheduleNext(c); return }
        val type = i.getStringExtra("type") ?: return
        val key = i.getStringExtra("key") ?: return
        val name = i.getStringExtra("name") ?: return
        val dk = i.getStringExtra("dk") ?: return
        val id = (key + type).hashCode()

        when (type) {
            "PRE" -> Notifier.show(c, id, Messages.pre(name))
            "AT" -> Notifier.show(c, id, Messages.at(name))
            "LATE" -> if (PlaceStore.late(c) && !Store.isPrayed(c, key, dk)) Notifier.show(c, id, Messages.late(name))
        }
        AlarmScheduler.scheduleNext(c) // جدول الحدث اللي بعده
    }
}