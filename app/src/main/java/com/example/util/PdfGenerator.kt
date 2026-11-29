package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import com.example.data.repository.FormulaWithBookmark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object PdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_TOP = 40f
    private const val MARGIN_BOTTOM = 60f
    private const val LEFT_MARGIN = 40f

    suspend fun generateFormulaSheetPdf(context: Context, formulas: List<FormulaWithBookmark>) {
        val result = withContext(Dispatchers.IO) {
            val pdfDocument = PdfDocument()

            val titlePaint = Paint().apply {
                textSize = 16f
                isFakeBoldText = true
                color = Color.rgb(25, 118, 210)
            }
            val subPaint = Paint().apply {
                textSize = 10f
                color = Color.GRAY
            }
            val textPaint = Paint().apply {
                textSize = 11f
                color = Color.BLACK
            }
            val formulaPaint = Paint().apply {
                textSize = 11f
                isFakeBoldText = true
                color = Color.rgb(0, 102, 204)
            }
            val footerPaint = Paint().apply {
                textSize = 9f
                color = Color.GRAY
            }

            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas: Canvas = page.canvas
            var y = MARGIN_TOP

            val subjectLabel = if (formulas.any { it.formula.subject == com.example.data.model.Subject.PHYSICS }) "Physics, Chemistry & Math" else "Mathematics (Std 10th & 12th)"
            canvas.drawText("MathVerse - Formula Sheet: $subjectLabel", LEFT_MARGIN, y, titlePaint)
            y += 18f
            canvas.drawText("Generated offline for student board exam & entrance preparation", LEFT_MARGIN, y, subPaint)
            y += 28f

            for (item in formulas) {
                if (y > PAGE_HEIGHT - MARGIN_BOTTOM) {
                    canvas.drawText("Page $pageNumber", (PAGE_WIDTH - 80).toFloat(), (PAGE_HEIGHT - 20).toFloat(), footerPaint)
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    y = MARGIN_TOP
                }
                canvas.drawText("• ${item.formula.title} [${item.formula.category.title}]", LEFT_MARGIN, y, titlePaint)
                y += 16f
                canvas.drawText("   Formula: ${item.formula.formulaDisplay}", LEFT_MARGIN, y, formulaPaint)
                y += 16f
                canvas.drawText("   Note: ${item.formula.description}", LEFT_MARGIN, y, textPaint)
                y += 22f
            }

            canvas.drawText("Page $pageNumber", (PAGE_WIDTH - 80).toFloat(), (PAGE_HEIGHT - 20).toFloat(), footerPaint)
            pdfDocument.finishPage(page)

            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "MathVerse_Formula_Sheet.pdf")
            try {
                pdfDocument.writeTo(FileOutputStream(file))
                pdfDocument.close()
                Result.success("Formula Sheet PDF saved ($pageNumber pages)!")
            } catch (e: IOException) {
                e.printStackTrace()
                pdfDocument.close()
                Result.failure(e)
            }
        }

        withContext(Dispatchers.Main) {
            result.fold(
                onSuccess = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() },
                onFailure = { Toast.makeText(context, "Failed to save PDF: ${it.localizedMessage}", Toast.LENGTH_SHORT).show() }
            )
        }
    }

    suspend fun generateRootsPdf(context: Context) {
        val result = withContext(Dispatchers.IO) {
            val pdfDocument = PdfDocument()

            val titlePaint = Paint().apply {
                textSize = 16f
                isFakeBoldText = true
                color = Color.rgb(56, 142, 60)
            }
            val headerPaint = Paint().apply {
                textSize = 11f
                isFakeBoldText = true
                color = Color.BLACK
            }
            val rowPaint = Paint().apply {
                textSize = 10f
                color = Color.BLACK
            }
            val footerPaint = Paint().apply {
                textSize = 9f
                color = Color.GRAY
            }

            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas: Canvas = page.canvas
            var y = MARGIN_TOP

            canvas.drawText("MathVerse - Square & Cube Roots Table (1–50)", LEFT_MARGIN, y, titlePaint)
            y += 25f

            fun drawHeader() {
                canvas.drawText(
                    String.format(java.util.Locale.US, "%-4s | %-12s | %-15s | %-10s | %-10s", "N", "Square (N²)", "Square Root (√N)", "Cube (N³)", "Cube Root (∛N)"),
                    LEFT_MARGIN, y, headerPaint
                )
                y += 18f
            }

            drawHeader()

            for (n in 1..50) {
                if (y > PAGE_HEIGHT - MARGIN_BOTTOM) {
                    canvas.drawText("Page $pageNumber", (PAGE_WIDTH - 80).toFloat(), (PAGE_HEIGHT - 20).toFloat(), footerPaint)
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    y = MARGIN_TOP
                    drawHeader()
                }
                val sq = n.toLong() * n
                val sqrtVal = kotlin.math.sqrt(n.toDouble())
                val cb = n.toLong() * n * n
                val cbrtVal = kotlin.math.cbrt(n.toDouble())
                val line = String.format(java.util.Locale.US, "%-4d | %-12d | %-15.4f | %-10d | %.4f", n, sq, sqrtVal, cb, cbrtVal)
                canvas.drawText(line, LEFT_MARGIN, y, rowPaint)
                y += 16f
            }

            canvas.drawText("Page $pageNumber", (PAGE_WIDTH - 80).toFloat(), (PAGE_HEIGHT - 20).toFloat(), footerPaint)
            pdfDocument.finishPage(page)

            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "MathVerse_Roots_Table.pdf")
            try {
                pdfDocument.writeTo(FileOutputStream(file))
                pdfDocument.close()
                Result.success("Roots Table PDF saved ($pageNumber pages)!")
            } catch (e: IOException) {
                e.printStackTrace()
                pdfDocument.close()
                Result.failure(e)
            }
        }

        withContext(Dispatchers.Main) {
            result.fold(
                onSuccess = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() },
                onFailure = { Toast.makeText(context, "Failed to save PDF: ${it.localizedMessage}", Toast.LENGTH_SHORT).show() }
            )
        }
    }
}
