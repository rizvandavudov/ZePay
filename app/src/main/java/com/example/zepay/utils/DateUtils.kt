package com.example.zepay.utils

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {

    private val displayDateFormat = SimpleDateFormat(Constants.DATE_FORMAT_DISPLAY, Locale("az", "AZ")).apply {
        timeZone = TimeZone.getTimeZone("Asia/Baku")
    }

    private val inputDateFormat = SimpleDateFormat(Constants.DATE_FORMAT_INPUT, Locale("az", "AZ")).apply {
        timeZone = TimeZone.getTimeZone("Asia/Baku")
        isLenient = false
    }

    /**
     * Tarixi "dd MMM yyyy" formatında qaytarır
     */
    fun formatDisplayDate(date: Date): String = displayDateFormat.format(date)

    /**
     * Tarixi "dd.MM.yyyy" formatında qaytarır
     */
    fun formatInputDate(date: Date): String = inputDateFormat.format(date)

    /**
     * String-dən Date obyekti yaradır
     */
    fun parseInputDate(dateString: String): Date? {
        if (dateString.isBlank()) return null

        return try {
            val cleanInput = dateString.trim().replace(Regex("\\s+"), "")

            if (!isValidDateFormat(cleanInput)) return null

            val date = inputDateFormat.parse(cleanInput)

            if (date != null && isReasonableDate(date)) date else null

        } catch (e: ParseException) {
            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Date format validation
     */
    private fun isValidDateFormat(input: String): Boolean {
        val regex = Regex("^\\d{2}\\.\\d{2}\\.\\d{4}$")
        return regex.matches(input)
    }

    /**
     * Reasonable date check - More flexible
     */
    private fun isReasonableDate(date: Date): Boolean {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Baku"))

        // Allow dates from 50 years ago (more flexible)
        calendar.add(Calendar.YEAR, -50)
        val fiftyYearsAgo = calendar.time

        // Allow up to tomorrow
        calendar.time = Date()
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrow = calendar.time

        return date.after(fiftyYearsAgo) && date.before(tomorrow)
    }

    /**
     * Bugünün başlanğıcını qaytarır
     */
    fun getTodayStart(): Date {
        return Calendar.getInstance(TimeZone.getTimeZone("Asia/Baku")).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }

    /**
     * Sabahın başlanğıcını qaytarır
     */
    fun getTomorrowStart(): Date {
        return Calendar.getInstance(TimeZone.getTimeZone("Asia/Baku")).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }

    /**
     * Minimum icazə verilən tarixi qaytarır - More flexible (50 years)
     */
    fun getMinAllowedDate(): Date {
        return Calendar.getInstance(TimeZone.getTimeZone("Asia/Baku")).apply {
            add(Calendar.YEAR, -50) // Changed from -10 to -50 years
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }

    /**
     * Tarixə günlər əlavə edir
     */
    fun addDays(date: Date, days: Int): Date {
        return Calendar.getInstance(TimeZone.getTimeZone("Asia/Baku")).apply {
            time = date
            add(Calendar.DAY_OF_YEAR, days)
        }.time
    }

    /**
     * İş günü yoxlaması - KEPT for future use but not used in validation
     */
    fun isBusinessDay(date: Date): Boolean {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Baku")).apply {
            time = date
        }

        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        // Şənbə və Bazar yoxla
        if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
            return false
        }

        // Azerbaycan bayramlarını yoxla
        return !isAzerbaijaniHoliday(calendar)
    }

    /**
     * Azerbaycan bayramları - KEPT for reference
     */
    private fun isAzerbaijaniHoliday(calendar: Calendar): Boolean {
        val month = calendar.get(Calendar.MONTH) + 1 // 1-based
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val holidays = setOf(
            1 to 1, 1 to 2,    // Yeni il
            3 to 8,            // Qadınlar günü
            3 to 20, 3 to 21, 3 to 22, 3 to 23, 3 to 24, // Novruz
            5 to 9,            // Qələbə günü
            5 to 28,           // Respublika günü
            6 to 15,           // Milli qurtuluş günü
            6 to 26,           // Silahlı Qüvvələr günü
            10 to 18,          // Dövlət müstəqilliyi günü
            11 to 9,           // Dövlət bayrağı günü
            11 to 12,          // Konstitusiya günü
            12 to 31           // Həmrəylik günü
        )

        return holidays.contains(month to day)
    }

    /**
     * İki tarix arasındakı günlərin sayı
     */
    fun daysBetween(startDate: Date, endDate: Date): Long {
        val diffInMillis = endDate.time - startDate.time
        return diffInMillis / (24 * 60 * 60 * 1000)
    }

    /**
     * Helper method - Check if date is weekend
     */
    fun isWeekend(date: Date): Boolean {
        val calendar = Calendar.getInstance().apply { time = date }
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        return dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
    }

    /**
     * Helper method - Check if date is holiday
     */
    fun isHoliday(date: Date): Boolean {
        val calendar = Calendar.getInstance().apply { time = date }
        return isAzerbaijaniHoliday(calendar)
    }
}