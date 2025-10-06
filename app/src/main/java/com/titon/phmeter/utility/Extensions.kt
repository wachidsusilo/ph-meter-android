package com.titon.phmeter.utility

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.annotation.FontRes
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.titon.phmeter.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.math.abs

val Int.sp: Float
    get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP, this.toFloat(),
        Resources.getSystem().displayMetrics
    )

val Int.dp: Float
    get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, this.toFloat(),
        Resources.getSystem().displayMetrics
    )

val Int.dip: Int get() = this.dp.toInt()

val Float.sp: Float
    get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP, this,
        Resources.getSystem().displayMetrics
    )

val Float.dp: Float
    get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, this,
        Resources.getSystem().displayMetrics
    )

val Float.dip: Int get() = this.dp.toInt()

val Double.sp: Float
    get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP, this.toFloat(),
        Resources.getSystem().displayMetrics
    )

val Double.dp: Float
    get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, this.toFloat(),
        Resources.getSystem().displayMetrics
    )

val Double.dip: Int get() = this.dp.toInt()

fun Float.formatDecimal(): String {
    return String.format(
        Locale.US,
        when {
            abs(this) < 10 -> "%.2f"
            abs(this) < 100 -> "%.1f"
            else -> "%.0f"
        },
        this,
    )
}

fun Int.elevation(context: Context): String {
    return context.getString(R.string.elevation_format, this)
}

fun Double.latitudeDMS(context: Context): String {
    return String.format(
        Locale.US,
        "%d° %d' %d\" %s",
        this.toInt(),
        (mod(1.0) * 60).toInt(),
        ((mod(1.0) * 60).mod(1.0) * 60).toInt(),
        context.getString(
            if (this >= 0) R.string.latitude_north
            else R.string.latitude_south
        )
    ).replace("-", "")
}

fun Double.longitudeDMS(context: Context): String {
    return String.format(
        Locale.US,
        "%d° %d' %d\" %s",
        this.toInt(),
        (mod(1.0) * 60).toInt(),
        ((mod(1.0) * 60).mod(1.0) * 60).toInt(),
        context.getString(
            if (this >= 0) R.string.longitude_east
            else R.string.longitude_west
        )
    ).replace("-", "")
}

fun Int.secondsToTime(): LocalTime {
    return LocalTime.ofSecondOfDay(this.toLong())
}

fun LocalTime.format(pattern: String): String {
    return format(DateTimeFormatter.ofPattern(pattern))
}

fun String.parseDate(pattern: String): LocalDate? {
    return try {
        LocalDate
            .parse(this, DateTimeFormatter.ofPattern(pattern))
    } catch (_: Exception) {
        null
    }
}

fun LocalDate.format(pattern: String): String {
    return format(DateTimeFormatter.ofPattern(pattern))
}

fun String.unquoted(): String {
    if (length < 2) {
        return this
    }

    return if (startsWith("\"") && endsWith("\"")) {
        substring(1, lastIndex)
    } else {
        this
    }
}

fun runMain(run: () -> Unit) {
    CoroutineScope(Dispatchers.Main).launch {
        run()
    }
}

fun tryRun(run: () -> Unit) {
    try {
        run()
    } catch (_: Exception) {
    }
}

fun makeTimer(interval: Long, isContinuous: Boolean = false, callback: () -> Unit): CountDownTimer {
    return object : CountDownTimer(interval, interval) {
        override fun onTick(millisUntilFinished: Long) {}
        override fun onFinish() {
            callback()
            if (isContinuous) {
                this.start()
            }
        }
    }
}

fun isDarkMode(context: Context): Boolean {
    return context.resources?.configuration?.uiMode?.and(Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}

fun getDeviceName(context: Context): String {
    var model: String? =
        Settings.Global.getString(context.contentResolver, Settings.Global.DEVICE_NAME)

    if (model == null) {
        model = Build.MODEL
    }

    return when {
        model == null -> Build.MANUFACTURER
        model.lowercase().startsWith(Build.MANUFACTURER.lowercase()) -> model.trim()
        else -> "${Build.MANUFACTURER} ${model.trim()}"
    }
}

fun Context.getFont(@FontRes fontRes: Int): Typeface? {
    return try {
        ResourcesCompat.getFont(this, fontRes)
    } catch (_: Exception) {
        null
    }
}

fun Context.hideKeyboard(windowToken: IBinder?) {
    windowToken?.let {
        getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(it, 0)
    }
}

fun Context.showKeyboard(view: View?) {
    view?.let {
        getSystemService(InputMethodManager::class.java)?.showSoftInput(it, 0)
    }
}

fun View.addBackgroundRipple() = with(TypedValue()) {
    context.theme.resolveAttribute(android.R.attr.selectableItemBackground, this, true)
    setBackgroundResource(resourceId)
}

fun View.addBackgroundCircleRipple() = with(TypedValue()) {
    context.theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, this, true)
    setBackgroundResource(resourceId)
}

fun View.addForegroundRipple() = with(TypedValue()) {
    context.theme.resolveAttribute(android.R.attr.selectableItemBackground, this, true)
    foreground = ContextCompat.getDrawable(context, resourceId)
}

fun View.addForegroundCircleRipple() = with(TypedValue()) {
    context.theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, this, true)
    foreground = ContextCompat.getDrawable(context, resourceId)
}

fun View.scaleOnClick(
    scaleOnDown: Float = 0.95f,
    scaleOnUp: Float = 1f,
    durationOnDown: Long = 100,
    durationOnUp: Long = 50,
    rippleEnabled: Boolean = true,
    onPreClick: (view: View) -> Boolean = { false },
    onClick: (view: View) -> Unit = {}
) {
    val rect = Rect()
    var isOutside = false

    setOnTouchListener { v, event ->
        if (onPreClick(this)) {
            return@setOnTouchListener false
        }
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                v.animate().setDuration(durationOnDown).scaleX(scaleOnDown)
                v.animate().setDuration(durationOnDown).scaleY(scaleOnDown)
                isOutside = false
                rect.set(v.left, v.top, v.right, v.bottom)
                if (rippleEnabled) {
                    v.isPressed = true
                }
            }

            MotionEvent.ACTION_MOVE -> {
                if (!isOutside && !rect.contains(
                        (v.left + event.x).toInt(),
                        (v.top + event.y).toInt()
                    )
                ) {
                    isOutside = true
                    v.animate().setDuration(durationOnUp).scaleX(scaleOnUp)
                    v.animate().setDuration(durationOnUp).scaleY(scaleOnUp)
                    if (rippleEnabled) {
                        v.isPressed = false
                    }
                }
            }

            MotionEvent.ACTION_CANCEL -> {
                v.animate().setDuration(durationOnUp).scaleX(scaleOnUp)
                v.animate().setDuration(durationOnUp).scaleY(scaleOnUp)
                if (rippleEnabled) {
                    v.isPressed = false
                }
                return@setOnTouchListener false
            }

            MotionEvent.ACTION_UP -> {
                if (!isOutside) {
                    v.performClick()
                    v.animate().setDuration(durationOnUp).scaleX(scaleOnUp)
                    v.animate().setDuration(durationOnUp).scaleY(scaleOnUp)
                }
                if (rippleEnabled) {
                    v.isPressed = false
                }
            }
        }
        return@setOnTouchListener true
    }

    setOnClickListener {
        if (!onPreClick(it)) {
            onClick(it)
        }
    }
}
