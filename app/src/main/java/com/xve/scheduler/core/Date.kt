package com.xve.scheduler.core

import java.util.*
import kotlin.math.abs

class Date (val day: Int, val month: Int, val year: Int){

  init {
    // TODO Validation
  }

  override fun toString(): String = "%02d-%02d-%04d".format(day, month, year)

  operator fun compareTo(other :Date) : Int {
    val t = listOf(year - other.year, month - other.month, day - other.day)
    for (i in t) {
      if (i != 0) return i / abs(i)
    }
    return 0
  }

  override operator fun equals(other: Any?) =
    when (other) {
      is Date -> Triple(other.day, other.month, other.year) == Triple(day, month, year)
      else -> false
    }

  fun getCalendar() : Calendar{
    val cal = Calendar.getInstance()
    cal.set(year,month-1,day)
    cal.set(Calendar.MILLISECOND,0)
    cal.set(Calendar.HOUR_OF_DAY,0) // was HOUR (12-hour field): gave 12:00 for PM calls
    cal.set(Calendar.MINUTE,0)
    cal.set(Calendar.SECOND,0)
    return cal
  }

  /** This date moved by [n] days (negative = back). */
  fun plusDays(n: Int): Date {
    val cal = getCalendar()
    cal.add(Calendar.DAY_OF_MONTH, n)
    return Date(cal.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR))
  }

  /** Midnight UTC of this date, the format MaterialDatePicker uses. */
  fun toUtcMillis(): Long {
    val c = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    c.clear(); c.set(year, month - 1, day)
    return c.timeInMillis
  }

  /** e.g. "Friday, 11 December 2026" in the phone's language. */
  fun longLabel(): String =
    java.text.SimpleDateFormat("EEEE, d MMMM yyyy", java.util.Locale.getDefault()).format(getCalendar().time)

  /** "Today", "Tomorrow", "Yesterday" or the weekday name. */
  fun relativeLabel(): String {
    val today = current()
    return when (this) {
      today -> "Today"
      today.plusDays(1) -> "Tomorrow"
      today.plusDays(-1) -> "Yesterday"
      else -> java.text.SimpleDateFormat("EEEE", java.util.Locale.getDefault()).format(getCalendar().time)
    }
  }

  override fun hashCode(): Int {
    var result = day
    result = 31 * result + month
    result = 31 * result + year
    return result
  }

  companion object {
    val millisInDay : Long = 24 * 60 * 60 * 1000
    fun difference(d1 : Date,d2 : Date) : Int {
      val t1 = d1.getCalendar().timeInMillis
      val t2 = d2.getCalendar().timeInMillis
      val diff = abs(t1 - t2)
      assert(diff % millisInDay == 0L) // for local testing only
      return (diff / millisInDay).toInt()
    }

    fun fromUtcMillis(ms: Long): Date {
      val c = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
      c.timeInMillis = ms
      return Date(c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR))
    }

    fun current(): Date {
      val cal = Calendar.getInstance()
      return Date(
        cal.get(Calendar.DAY_OF_MONTH),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.YEAR)
      )
    }
  }
}