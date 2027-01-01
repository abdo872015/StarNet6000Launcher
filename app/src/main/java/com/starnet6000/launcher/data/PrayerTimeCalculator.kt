package com.starnet6000.launcher.data

import com.starnet6000.launcher.model.PrayerCity
import com.starnet6000.launcher.model.PrayerScheduleInfo
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Offline solar prayer time calculator (Egyptian General Authority / Umm al-Qura angles)
 * so StarNet Twin 6000 Combo displays accurate prayer times & Ramadan Maghrib countdown even offline.
 */
object PrayerTimeCalculator {

    private data class PrayerSlot(val nameAr: String, val nameEn: String, val minutesFromMidnight: Int)

    fun compute(city: PrayerCity, now: Calendar = Calendar.getInstance()): PrayerScheduleInfo {
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) + 1
        val day = now.get(Calendar.DAY_OF_MONTH)

        val jd = julianDay(year, month, day) - city.lng / (15.0 * 24.0)
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))

        val noon = fixHour(12.0 - eqTime + city.utcOffsetHours - city.lng / 15.0)
        val fajr = noon - hourAngle(19.5, city.lat, decl)
        val dhuhr = noon + 2.0 / 60.0
        val asrAngle = -atanDeg(1.0 / (1.0 + tanDeg(kotlin.math.abs(city.lat - decl))))
        val asr = noon + hourAngle(-asrAngle, city.lat, decl)
        val maghrib = noon + hourAngle(0.833, city.lat, decl)
        val isha = noon + hourAngle(17.5, city.lat, decl)

        val slots = listOf(
            PrayerSlot("الفجر", "Fajr", toMinutes(fajr)),
            PrayerSlot("الظهر", "Dhuhr", toMinutes(dhuhr)),
            PrayerSlot("العصر", "Asr", toMinutes(asr)),
            PrayerSlot("المغرب", "Maghrib", toMinutes(maghrib)),
            PrayerSlot("العشاء", "Isha", toMinutes(isha))
        )

        val nowSeconds = now.get(Calendar.HOUR_OF_DAY) * 3600 +
            now.get(Calendar.MINUTE) * 60 +
            now.get(Calendar.SECOND)

        val next = slots.firstOrNull { it.minutesFromMidnight * 60 > nowSeconds }
            ?: slots.first()
        val nextDiffSec = if (next.minutesFromMidnight * 60 > nowSeconds) {
            next.minutesFromMidnight * 60 - nowSeconds
        } else {
            (24 * 3600 - nowSeconds) + next.minutesFromMidnight * 60
        }

        val maghribMin = slots[3].minutesFromMidnight
        val maghribDiffSec = if (maghribMin * 60 > nowSeconds) {
            maghribMin * 60 - nowSeconds
        } else {
            (24 * 3600 - nowSeconds) + maghribMin * 60
        }

        return PrayerScheduleInfo(
            nextPrayerNameAr = next.nameAr,
            nextPrayerNameEn = next.nameEn,
            nextPrayerTime = formatMinutes(next.minutesFromMidnight),
            countdownToNext = formatCountdown(nextDiffSec),
            maghribTime = formatMinutes(maghribMin),
            countdownToMaghrib = formatCountdown(maghribDiffSec)
        )
    }

    private fun hourAngle(angleDeg: Double, lat: Double, decl: Double): Double {
        val term = (-sinDeg(angleDeg) - sinDeg(lat) * sinDeg(decl)) / (cosDeg(lat) * cosDeg(decl))
        return acosDeg(term.coerceIn(-1.0, 1.0)) / 15.0
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun toMinutes(hours: Double): Int =
        ((fixHour(hours) * 60.0).toInt()).coerceIn(0, 23 * 60 + 59)

    private fun formatMinutes(mins: Int): String =
        String.format("%02d:%02d", (mins / 60) % 24, mins % 60)

    private fun formatCountdown(totalSec: Int): String {
        val s = totalSec.coerceAtLeast(0)
        val h = s / 3600
        val m = (s % 3600) / 60
        val sec = s % 60
        return String.format("%d:%02d:%02d", h, m, sec)
    }

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(h: Double): Double {
        val res = h - 24.0 * floor(h / 24.0)
        return if (res < 0) res + 24.0 else res
    }

    private fun sinDeg(d: Double) = sin(d * PI / 180.0)
    private fun cosDeg(d: Double) = cos(d * PI / 180.0)
    private fun tanDeg(d: Double) = tan(d * PI / 180.0)
    private fun asinDeg(x: Double) = asin(x) * 180.0 / PI
    private fun acosDeg(x: Double) = acos(x) * 180.0 / PI
    private fun atanDeg(x: Double) = atan(x) * 180.0 / PI
    private fun atan2Deg(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
}
