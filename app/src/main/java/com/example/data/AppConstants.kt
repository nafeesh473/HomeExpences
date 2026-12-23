package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.ChartPalette
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object ExpenseModes {
    const val SINGLE = "SINGLE"
    const val FAMILY = "FAMILY"
}

data class ExpenseCategoryMeta(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val tintBackground: Color
)

object AppConstants {
    val DEFAULT_CATEGORIES = listOf(
        ExpenseCategoryMeta("Grocery", Icons.Rounded.LocalGroceryStore, ChartPalette[0], Color(0xFFEAF5EC)),
        ExpenseCategoryMeta("Vegetables", Icons.Rounded.Eco, ChartPalette[6], Color(0xFFF0F7E6)),
        ExpenseCategoryMeta("Milk", Icons.Rounded.WaterDrop, ChartPalette[3], Color(0xFFE8F3FA)),
        ExpenseCategoryMeta("Electricity", Icons.Rounded.Bolt, ChartPalette[2], Color(0xFFFEF4E2)),
        ExpenseCategoryMeta("Gas", Icons.Rounded.LocalFireDepartment, ChartPalette[4], Color(0xFFFCEEE8)),
        ExpenseCategoryMeta("Rent", Icons.Rounded.Home, ChartPalette[1], Color(0xFFE6F4F2)),
        ExpenseCategoryMeta("Medical", Icons.Rounded.MedicalServices, ChartPalette[7], Color(0xFFFCEBF2)),
        ExpenseCategoryMeta("Education", Icons.Rounded.School, ChartPalette[5], Color(0xFFEEEFFE)),
        ExpenseCategoryMeta("Transport", Icons.Rounded.DirectionsCar, ChartPalette[8], Color(0xFFF3ECFC)),
        ExpenseCategoryMeta("Shopping", Icons.Rounded.ShoppingBag, ChartPalette[9], Color(0xFFFCF1E6)),
        ExpenseCategoryMeta("Other", Icons.Rounded.Category, ChartPalette[10], Color(0xFFEDF1F4))
    )

    val CATEGORY_NAMES: List<String> = DEFAULT_CATEGORIES.map { it.name }

    val DEFAULT_RELATIONS = listOf(
        "Self",
        "Spouse",
        "Father",
        "Mother",
        "Son",
        "Daughter",
        "Brother",
        "Sister",
        "Grandparent",
        "Other"
    )

    fun categoryMeta(name: String): ExpenseCategoryMeta {
        return DEFAULT_CATEGORIES.firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?: DEFAULT_CATEGORIES.last()
    }
}

object FormatUtils {
    private val indianLocale = Locale("en", "IN")

    fun formatRupee(amount: Double, showDecimalsIfNeeded: Boolean = true): String {
        val formatter = NumberFormat.getNumberInstance(indianLocale)
        if (showDecimalsIfNeeded && amount % 1.0 != 0.0) {
            formatter.minimumFractionDigits = 2
            formatter.maximumFractionDigits = 2
        } else {
            formatter.minimumFractionDigits = 0
            formatter.maximumFractionDigits = 0
        }
        return "₹${formatter.format(amount)}"
    }

    fun formatCompactRupee(amount: Double): String {
        return when {
            amount >= 100000.0 -> String.format(indianLocale, "₹%.1fL", amount / 100000.0)
            amount >= 1000.0 -> String.format(indianLocale, "₹%.1fk", amount / 1000.0)
            else -> formatRupee(amount, showDecimalsIfNeeded = false)
        }
    }

    fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun currentMonthKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        return sdf.format(Date())
    }

    fun shiftMonth(monthKey: String, deltaMonths: Int): String {
        val parser = SimpleDateFormat("yyyy-MM", Locale.US)
        val cal = Calendar.getInstance()
        cal.time = parser.parse(monthKey) ?: Date()
        cal.add(Calendar.MONTH, deltaMonths)
        return parser.format(cal.time)
    }

    fun formatMonthLabel(monthKey: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM", Locale.US)
            val formatter = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
            val date = parser.parse(monthKey) ?: return monthKey
            formatter.format(date)
        } catch (_: Exception) {
            monthKey
        }
    }

    fun formatShortMonthLabel(monthKey: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM", Locale.US)
            val formatter = SimpleDateFormat("MMM yyyy", Locale.ENGLISH)
            val date = parser.parse(monthKey) ?: return monthKey
            formatter.format(date)
        } catch (_: Exception) {
            monthKey
        }
    }

    fun formatDisplayDate(isoDate: String): String {
        val today = todayIso()
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(yesterdayCal.time)
        return when (isoDate) {
            today -> "Today"
            yesterday -> "Yesterday"
            else -> try {
                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val formatter = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
                val date = parser.parse(isoDate) ?: return isoDate
                formatter.format(date)
            } catch (_: Exception) {
                isoDate
            }
        }
    }

    fun formatDayHeader(isoDate: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val formatter = SimpleDateFormat("dd MMM", Locale.ENGLISH)
            val date = parser.parse(isoDate) ?: return isoDate
            formatter.format(date)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun isoFromMillis(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(millis))
    }

    fun millisFromIso(isoDate: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }
            sdf.parse(isoDate)?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }

    fun greetingForCurrentHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}
