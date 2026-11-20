package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class UkClockSnapshot(
    val formattedTime: String,
    val dateKey: String,
    val isoDayOfWeek: Int, // 1 = Mon .. 7 = Sun
    val dayName: String,
    val hour24: Int,
    val minute: Int,
    val isApproaching9Pm: Boolean, // 20:55 .. 21:49 UK
    val isBedtime950Pm: Boolean,   // 21:50 .. 23:59 or 00:00 .. 05:59 UK
    val weekDays: List<UkDaySlot>,
)

data class UkDaySlot(
    val isoDayOfWeek: Int,
    val shortLetter: String,
    val dayName: String,
    val dateKey: String,
    val isToday: Boolean,
)

object UkClockUtil {
    private val ukTimeZone: TimeZone = TimeZone.getTimeZone("Europe/London")

    fun nowSnapshot(): UkClockSnapshot {
        val cal = Calendar.getInstance(ukTimeZone, Locale.UK)
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val totalMinutes = hour24 * 60 + minute

        val timeFormat = SimpleDateFormat("h:mm a", Locale.UK).apply {
            timeZone = ukTimeZone
        }
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.UK).apply {
            timeZone = ukTimeZone
        }
        val dayNameFormat = SimpleDateFormat("EEEE", Locale.UK).apply {
            timeZone = ukTimeZone
        }

        val todayDateKey = dateFormat.format(cal.time)
        val todayIsoDow = calendarDowToIso(cal.get(Calendar.DAY_OF_WEEK))
        val formattedTime = "${timeFormat.format(cal.time).uppercase(Locale.UK)} UK"

        // Approaching 9:00 PM UK: 20:55 (1255) through 21:49 (1309)
        val isApproaching9Pm = totalMinutes in 1255..1309
        // Bedtime 9:50 PM UK: 21:50 (1310) onwards until 06:00 (360)
        val isBedtime950Pm = totalMinutes >= 1310 || totalMinutes < 360

        // Compute Monday..Sunday slots for the current UK week
        val mondayOffset = -(todayIsoDow - 1)
        val weekCal = (cal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, mondayOffset)
        }

        val shortLetters = listOf("M", "T", "W", "T", "F", "S", "S")
        val fullNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val slots = (0..6).map { index ->
            val slotCal = (weekCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, index)
            }
            val key = dateFormat.format(slotCal.time)
            UkDaySlot(
                isoDayOfWeek = index + 1,
                shortLetter = shortLetters[index],
                dayName = fullNames[index],
                dateKey = key,
                isToday = key == todayDateKey,
            )
        }

        return UkClockSnapshot(
            formattedTime = formattedTime,
            dateKey = todayDateKey,
            isoDayOfWeek = todayIsoDow,
            dayName = dayNameFormat.format(cal.time),
            hour24 = hour24,
            minute = minute,
            isApproaching9Pm = isApproaching9Pm,
            isBedtime950Pm = isBedtime950Pm,
            weekDays = slots,
        )
    }

    private fun calendarDowToIso(calendarDayOfWeek: Int): Int = when (calendarDayOfWeek) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        Calendar.SATURDAY -> 6
        Calendar.SUNDAY -> 7
        else -> 1
    }
}
