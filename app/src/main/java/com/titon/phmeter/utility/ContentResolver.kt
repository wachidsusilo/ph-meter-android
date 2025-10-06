package com.titon.phmeter.utility

import android.content.Context
import com.titon.phmeter.R

object ContentResolver {

    fun getString(context: Context, value: String): String {
        return when (value.lowercase()) {
            "connect" -> context.getString(R.string.connect)
            "disconnect" -> context.getString(R.string.disconnect)
            "connected" -> context.getString(R.string.connected)
            "disconnected" -> context.getString(R.string.disconnected)
            "date and time" -> context.getString(R.string.date_and_time)
            "time" -> context.getString(R.string.time)
            "date" -> context.getString(R.string.date)
            "about" -> context.getString(R.string.about)
            "security" -> context.getString(R.string.security)
            "version" -> context.getString(R.string.version)
            else -> value
        }
    }

}