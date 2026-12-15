package ru.froggyweather
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
class RefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) { FroggyWidget.refresh(context) }
}
