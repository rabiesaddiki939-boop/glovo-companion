package com.rabie.glovocompanion.notif

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.rabie.glovocompanion.data.AppDatabase
import com.rabie.glovocompanion.data.OrderEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.regex.Pattern

/**
 * Reads notifications posted by the Glovo Rider (courier) app on this phone
 * and stores a local copy of their title/text so the companion app can show
 * history and basic stats.
 *
 * This NEVER logs in to Glovo, never calls any Glovo server, and never touches
 * notifications from any other app. It only works on notifications that
 * Android already delivered to this device from an app the rider installed
 * and is logged into themselves.
 *
 * IMPORTANT: Glovo's courier app package name can change between versions/
 * regions. If nothing is being captured, check GLOVO_PACKAGE_CANDIDATES below
 * against the real package name (Settings > Apps > Glovo Rider > Advanced ->
 * package name, or `adb shell dumpsys package glovo`), and add it.
 */
class GlovoNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName ?: return

        // Loose match: anything from a package whose name contains "glovo".
        if (!pkg.contains("glovo", ignoreCase = true)) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val text = extras.getCharSequence("android.text")?.toString().orEmpty()

        if (title.isBlank() && text.isBlank()) return

        Log.d(TAG, "Captured from $pkg: title='$title' text='$text'")

        val amount = extractAmount("$title $text")

        val event = OrderEvent(
            timestamp = sbn.postTime,
            title = title,
            text = text,
            amount = amount,
            rawPackage = pkg
        )

        scope.launch {
            AppDatabase.getInstance(applicationContext).orderDao().insert(event)
        }
    }

    companion object {
        private const val TAG = "GlovoListener"

        // Matches things like "24,50 MAD", "24.50 MAD", "24 MAD", "24,50 DH"
        private val AMOUNT_PATTERN: Pattern = Pattern.compile(
            "(\\d+[.,]?\\d*)\\s*(MAD|DH|DHS)",
            Pattern.CASE_INSENSITIVE
        )

        fun extractAmount(source: String): Double? {
            val matcher = AMOUNT_PATTERN.matcher(source)
            if (matcher.find()) {
                val raw = matcher.group(1)?.replace(",", ".") ?: return null
                return raw.toDoubleOrNull()
            }
            return null
        }
    }
}
