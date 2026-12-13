package com.mycar.launcher.data

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class NextPrayer(val name: String, val time: String, val remaining: String)

/**
 * Prayer times computed on the device (no internet), Umm al-Qura method:
 * Fajr at 18.5 degrees, Isha 90 minutes after Maghrib (120 in Ramadan), Asr standard.
 */
object PrayerTimes {
    private val NAMES = listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء")

    /** Minutes after local midnight for the five prayers of the given day. */
    fun forDay(cal: Calendar, lat: Double, lng: Double, ramadan: Boolean): List<Double> {
        val tz = TimeZone.getDefault().getOffset(cal.timeInMillis) / 3_600_000.0
        val jd = julian(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)) -
            lng / (15.0 * 24.0)
        val (decl, eqt) = sun(jd + 0.5)

        fun hourAngle(altitude: Double): Double {
            val v = (dsin(altitude) - dsin(decl) * dsin(lat)) / (dcos(decl) * dcos(lat))
            return dacos(v.coerceIn(-1.0, 1.0)) / 15.0
        }

        val noon = fixHour(12.0 - eqt)
        val fajr = noon - hourAngle(-18.5)
        val asrAltitude = datan(1.0 / (1.0 + dtan(abs(lat - decl))))
        val asr = noon + hourAngle(asrAltitude)
        val maghrib = noon + hourAngle(-0.833)
        val isha = maghrib + if (ramadan) 2.0 else 1.5

        val shift = tz - lng / 15.0
        return listOf(fajr, noon, asr, maghrib, isha).map { (it + shift) * 60.0 }
    }

    fun next(nowMillis: Long, lat: Double, lng: Double): NextPrayer {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE) + cal.get(Calendar.SECOND) / 60.0
        val ramadan = HijriDate.month(nowMillis) == 8

        val today = forDay(cal, lat, lng, ramadan)
        val idx = today.indexOfFirst { it > nowMin }
        val (name, minutes, diff) = if (idx >= 0) {
            Triple(NAMES[idx], today[idx], today[idx] - nowMin)
        } else {
            val tomorrow = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val fajr = forDay(tomorrow, lat, lng, ramadan)[0]
            Triple(NAMES[0], fajr, fajr + 24 * 60 - nowMin)
        }
        return NextPrayer(name, formatMinutes(minutes), formatRemaining(diff))
    }

    private fun formatMinutes(m: Double): String {
        val total = Math.round(m).toInt().mod(24 * 60)
        val h24 = total / 60
        val min = total % 60
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        return "$h12:" + min.toString().padStart(2, '0')
    }

    private fun formatRemaining(diff: Double): String {
        val total = diff.toInt().coerceAtLeast(0)
        val h = total / 60
        val m = total % 60
        return if (h > 0) "بعد $h س $m د" else "بعد $m د"
    }

    // --- astronomy (from the well-known PrayTimes algorithm) ---
    private fun julian(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sun(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = datan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = dasin(dsin(e) * dsin(l))
        return decl to eqt
    }

    private fun dsin(d: Double) = sin(Math.toRadians(d))
    private fun dcos(d: Double) = cos(Math.toRadians(d))
    private fun dtan(d: Double) = tan(Math.toRadians(d))
    private fun dasin(x: Double) = Math.toDegrees(asin(x))
    private fun dacos(x: Double) = Math.toDegrees(acos(x))
    private fun datan(x: Double) = Math.toDegrees(atan(x))
    private fun datan2(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun fixAngle(a: Double) = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double) = a - 24.0 * floor(a / 24.0)
}
