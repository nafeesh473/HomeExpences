package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.ExpenseModes
import com.example.data.FormatUtils
import com.example.data.local.ExpenseEntity
import java.io.File
import java.io.FileOutputStream

data class CategorySummary(
    val category: String,
    val total: Double,
    val count: Int,
    val share: Float
)

data class MemberSummary(
    val memberId: Int?,
    val name: String,
    val relation: String,
    val total: Double,
    val count: Int,
    val share: Float
)

data class DailySummary(
    val isoDate: String,
    val total: Double,
    val count: Int
)

data class ReportPayload(
    val userName: String,
    val mode: String,
    val familyName: String?,
    val monthKey: String,
    val monthTotal: Double,
    val prevMonthTotal: Double,
    val budgetAmount: Double?,
    val categorySummaries: List<CategorySummary>,
    val memberSummaries: List<MemberSummary>,
    val dailySummaries: List<DailySummary>,
    val expenses: List<ExpenseEntity>,
    val memberNamesById: Map<Int, String>
)

object PdfReportGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    private val primaryColor = Color.rgb(57, 131, 77)
    private val secondaryBg = Color.rgb(234, 245, 236)
    private val darkText = Color.rgb(22, 34, 25)
    private val mutedText = Color.rgb(95, 110, 99)
    private val lineColor = Color.rgb(220, 230, 221)
    private val altRowBg = Color.rgb(247, 249, 246)

    fun generateAndShare(context: Context, payload: ReportPayload): Result<File> {
        return try {
            val file = generatePdfFile(context, payload)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "HomeExpenses Report - ${FormatUtils.formatMonthLabel(payload.monthKey)}"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share Monthly Expense PDF")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun generatePdfFile(context: Context, payload: ReportPayload): File {
        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(
            PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        )
        var canvas = page.canvas
        var y = MARGIN

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(225, 242, 229)
            textSize = 11f
        }
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 10f
        }
        val bodyBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            textSize = 9.5f
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = lineColor
            strokeWidth = 0.8f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > PAGE_HEIGHT - MARGIN - 20f) {
                drawFooter(canvas, pageNumber, mutedPaint)
                document.finishPage(page)
                pageNumber++
                page = document.startPage(
                    PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                )
                canvas = page.canvas
                y = MARGIN
            }
        }

        // Header banner
        fillPaint.color = primaryColor
        canvas.drawRoundRect(
            RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 76f),
            12f,
            12f,
            fillPaint
        )
        canvas.drawText("HomeExpenses Manager", MARGIN + 18f, y + 29f, titlePaint)
        val modeLabel = if (payload.mode == ExpenseModes.FAMILY) {
            "Family Mode${payload.familyName?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""}"
        } else {
            "Single Mode • Personal Expenses"
        }
        canvas.drawText(
            "${FormatUtils.formatMonthLabel(payload.monthKey)} Report  |  $modeLabel",
            MARGIN + 18f,
            y + 49f,
            subtitlePaint
        )
        canvas.drawText(
            "Prepared for: ${payload.userName}  |  Generated: ${FormatUtils.todayIso()}",
            MARGIN + 18f,
            y + 64f,
            subtitlePaint
        )
        y += 92f

        // Summary KPI cards
        val cardWidth = (PAGE_WIDTH - MARGIN * 2 - 16f) / 3f
        val kpis = listOf(
            "Month Total" to FormatUtils.formatRupee(payload.monthTotal),
            "Previous Month" to FormatUtils.formatRupee(payload.prevMonthTotal),
            "Transactions" to "${payload.expenses.size}"
        )
        kpis.forEachIndexed { idx, (label, value) ->
            val left = MARGIN + idx * (cardWidth + 8f)
            fillPaint.color = secondaryBg
            canvas.drawRoundRect(RectF(left, y, left + cardWidth, y + 54f), 8f, 8f, fillPaint)
            canvas.drawText(label, left + 12f, y + 20f, mutedPaint)
            val valPaint = Paint(bodyBoldPaint).apply {
                textSize = 14f
                color = primaryColor
            }
            canvas.drawText(value, left + 12f, y + 40f, valPaint)
        }
        y += 66f

        // Budget or comparison note
        val diff = payload.monthTotal - payload.prevMonthTotal
        val comparisonText = when {
            payload.prevMonthTotal <= 0.0 -> "No expenses recorded in previous month."
            diff > 0 -> "Spending increased by ${FormatUtils.formatRupee(diff)} compared to last month."
            diff < 0 -> "Spending decreased by ${FormatUtils.formatRupee(-diff)} compared to last month."
            else -> "Spending matches last month's total."
        }
        val budgetNote = payload.budgetAmount?.takeIf { it > 0 }?.let {
            "  |  Budget: ${FormatUtils.formatRupee(it)}"
        } ?: ""
        canvas.drawText(comparisonText + budgetNote, MARGIN, y + 10f, mutedPaint)
        y += 28f

        // Category breakdown
        canvas.drawText("Category-wise Summary", MARGIN, y, headingPaint)
        y += 14f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, strokePaint)
        y += 14f

        if (payload.categorySummaries.isEmpty()) {
            canvas.drawText("No category data for this month.", MARGIN, y, mutedPaint)
            y += 18f
        } else {
            payload.categorySummaries.forEach { cat ->
                ensureSpace(22f)
                val pct = (cat.share * 100f).toInt()
                canvas.drawText("${cat.category} (${cat.count})", MARGIN, y, bodyPaint)
                canvas.drawText("$pct%", 320f, y, mutedPaint)
                val barLeft = 360f
                val barMax = 110f
                fillPaint.color = altRowBg
                canvas.drawRoundRect(RectF(barLeft, y - 8f, barLeft + barMax, y), 3f, 3f, fillPaint)
                fillPaint.color = primaryColor
                canvas.drawRoundRect(
                    RectF(barLeft, y - 8f, barLeft + (barMax * cat.share).coerceAtLeast(3f), y),
                    3f,
                    3f,
                    fillPaint
                )
                val amountStr = FormatUtils.formatRupee(cat.total)
                canvas.drawText(
                    amountStr,
                    PAGE_WIDTH - MARGIN - bodyBoldPaint.measureText(amountStr),
                    y,
                    bodyBoldPaint
                )
                y += 18f
            }
        }
        y += 12f

        // Family Member breakdown
        if (payload.mode == ExpenseModes.FAMILY && payload.memberSummaries.isNotEmpty()) {
            ensureSpace(48f)
            canvas.drawText("Member-wise Summary", MARGIN, y, headingPaint)
            y += 14f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, strokePaint)
            y += 14f
            payload.memberSummaries.forEach { m ->
                ensureSpace(20f)
                val label = if (m.relation.isNotBlank()) "${m.name} (${m.relation})" else m.name
                canvas.drawText(label, MARGIN, y, bodyPaint)
                canvas.drawText("${m.count} items", 310f, y, mutedPaint)
                val amtStr = FormatUtils.formatRupee(m.total)
                canvas.drawText(
                    amtStr,
                    PAGE_WIDTH - MARGIN - bodyBoldPaint.measureText(amtStr),
                    y,
                    bodyBoldPaint
                )
                y += 18f
            }
            y += 12f
        }

        // Daily summary
        if (payload.dailySummaries.isNotEmpty()) {
            ensureSpace(48f)
            canvas.drawText("Daily Expense Summary", MARGIN, y, headingPaint)
            y += 14f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, strokePaint)
            y += 14f
            payload.dailySummaries.forEach { day ->
                ensureSpace(18f)
                canvas.drawText(day.isoDate, MARGIN, y, bodyPaint)
                canvas.drawText("${day.count} expense(s)", 200f, y, mutedPaint)
                val amtStr = FormatUtils.formatRupee(day.total)
                canvas.drawText(
                    amtStr,
                    PAGE_WIDTH - MARGIN - bodyBoldPaint.measureText(amtStr),
                    y,
                    bodyBoldPaint
                )
                y += 16f
            }
            y += 12f
        }

        // Full Transactions table
        ensureSpace(56f)
        canvas.drawText("Detailed Transactions", MARGIN, y, headingPaint)
        y += 14f
        fillPaint.color = secondaryBg
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 20f, fillPaint)
        canvas.drawText("Date", MARGIN + 6f, y + 13f, bodyBoldPaint)
        canvas.drawText("Title", MARGIN + 82f, y + 13f, bodyBoldPaint)
        canvas.drawText("Category", MARGIN + 250f, y + 13f, bodyBoldPaint)
        if (payload.mode == ExpenseModes.FAMILY) {
            canvas.drawText("Member", MARGIN + 345f, y + 13f, bodyBoldPaint)
        }
        val amtHeader = "Amount"
        canvas.drawText(
            amtHeader,
            PAGE_WIDTH - MARGIN - 6f - bodyBoldPaint.measureText(amtHeader),
            y + 13f,
            bodyBoldPaint
        )
        y += 24f

        payload.expenses.forEachIndexed { idx, exp ->
            ensureSpace(20f)
            if (idx % 2 == 1) {
                fillPaint.color = altRowBg
                canvas.drawRect(MARGIN, y - 10f, PAGE_WIDTH - MARGIN, y + 8f, fillPaint)
            }
            canvas.drawText(exp.expenseDate, MARGIN + 6f, y + 2f, mutedPaint)
            val shortTitle = if (exp.title.length > 26) exp.title.take(24) + "…" else exp.title
            canvas.drawText(shortTitle, MARGIN + 82f, y + 2f, bodyPaint)
            canvas.drawText(exp.category, MARGIN + 250f, y + 2f, mutedPaint)
            if (payload.mode == ExpenseModes.FAMILY) {
                val memberName = exp.memberId?.let { payload.memberNamesById[it] } ?: "Removed"
                val shortMember = if (memberName.length > 14) memberName.take(12) + "…" else memberName
                canvas.drawText(shortMember, MARGIN + 345f, y + 2f, mutedPaint)
            }
            val amt = FormatUtils.formatRupee(exp.amount)
            canvas.drawText(
                amt,
                PAGE_WIDTH - MARGIN - 6f - bodyBoldPaint.measureText(amt),
                y + 2f,
                bodyBoldPaint
            )
            y += 18f
        }

        drawFooter(canvas, pageNumber, mutedPaint)
        document.finishPage(page)

        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val modeSlug = payload.mode.lowercase()
        val file = File(dir, "HomeExpenses_${modeSlug}_${payload.monthKey}.pdf")
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
        return file
    }

    private fun drawFooter(canvas: Canvas, pageNumber: Int, paint: Paint) {
        val text = "HomeExpenses Manager (100% Offline SQLite)  •  Page $pageNumber"
        canvas.drawText(
            text,
            (PAGE_WIDTH - paint.measureText(text)) / 2f,
            PAGE_HEIGHT - 18f,
            paint
        )
    }
}
