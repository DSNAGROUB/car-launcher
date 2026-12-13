package com.mycar.launcher.data

import android.icu.util.IslamicCalendar
import java.util.Calendar

/** Arabic date text with western digits, plus the Umm al-Qura Hijri date. */
object HijriDate {
    private val HIJRI_MONTHS = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )
    private val MONTHS = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )
    private val DAYS = listOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")

    private fun islamic(now: Long): IslamicCalendar {
        val ic = IslamicCalendar()
        ic.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
        ic.timeInMillis = now
        return ic
    }

    /** 0-based Hijri month (8 = Ramadan). */
    fun month(now: Long): Int = islamic(now).get(android.icu.util.Calendar.MONTH)

    fun hijriText(now: Long): String {
        val ic = islamic(now)
        val d = ic.get(android.icu.util.Calendar.DAY_OF_MONTH)
        val m = ic.get(android.icu.util.Calendar.MONTH)
        val y = ic.get(android.icu.util.Calendar.YEAR)
        return "$d ${HIJRI_MONTHS[m.coerceIn(0, 11)]} $y هـ"
    }

    fun gregorianText(now: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        val day = DAYS[c.get(Calendar.DAY_OF_WEEK) - 1]
        return "$day · ${c.get(Calendar.DAY_OF_MONTH)} ${MONTHS[c.get(Calendar.MONTH)]}"
    }

    fun timeText(now: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        val h = c.get(Calendar.HOUR).let { if (it == 0) 12 else it }
        return "$h:" + c.get(Calendar.MINUTE).toString().padStart(2, '0')
    }
}
