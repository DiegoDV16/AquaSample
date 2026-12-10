package com.example.aquasample.data.report

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.aquasample.data.local.entity.MuestraConDetalle
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Formatea el calibre; una muestra sin mediciones se muestra como “—”. */
private fun formatCalibre(value: Double): String =
    if (value > 0.0) String.format(Locale.US, "%.2f", value) else "—"

/** Reporte consolidado de varias muestras (jornada o centro) en PDF o CSV. */
class JourneyReportGenerator(private val context: Context) {

    suspend fun generatePdf(samples: List<MuestraConDetalle>): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "reportes").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(directory, "AquaSample_Jornada_$stamp.pdf")

        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(
            PdfDocument.PageInfo.Builder(842, 595, pageNumber).create()
        )
        var canvas = page.canvas
        var y = drawHeader(canvas, pageNumber, samples.size)

        val rowPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 8f
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 0.5f
        }

        samples.forEachIndexed { index, detalle ->
            if (y > 545) {
                drawFooter(canvas, pageNumber)
                document.finishPage(page)
                pageNumber++
                page = document.startPage(
                    PdfDocument.PageInfo.Builder(842, 595, pageNumber).create()
                )
                canvas = page.canvas
                y = drawHeader(canvas, pageNumber, samples.size)
            }

            val muestra = detalle.muestra
            val values = listOf(
                muestra.id,
                muestra.fechaHora,
                detalle.centroNombre ?: muestra.concesion,
                "${muestra.tren} / ${muestra.linea}",
                muestra.conteoManual,
                formatCalibre(muestra.averageCalibre),
                muestra.estado,
                detalle.operadorNombreCompleto ?: muestra.operatorAlias
            )
            val xs = floatArrayOf(20f, 90f, 230f, 390f, 500f, 555f, 630f, 710f)
            values.forEachIndexed { column, value ->
                canvas.drawText(value.take(28), xs[column], y, rowPaint)
            }
            if (index % 2 == 1) {
                canvas.drawLine(20f, y + 4f, 822f, y + 4f, linePaint)
            }
            y += 18f
        }

        drawFooter(canvas, pageNumber)
        document.finishPage(page)

        // Anexo: una página por cada fotografía de cada muestra.
        var photoPageNumber = pageNumber
        samples.forEach { detalle ->
            val total = detalle.muestra.fotos.size
            detalle.muestra.fotos.forEachIndexed { index, path ->
                val bitmap = decodePhoto(path) ?: return@forEachIndexed
                photoPageNumber++
                val photoPage = document.startPage(
                    PdfDocument.PageInfo.Builder(842, 595, photoPageNumber).create()
                )
                drawPhotoPage(
                    photoPage.canvas,
                    bitmap,
                    detalle.muestra.id,
                    index + 1,
                    total,
                    photoPageNumber
                )
                document.finishPage(photoPage)
                bitmap.recycle()
            }
        }

        file.outputStream().use { document.writeTo(it) }
        document.close()
        file
    }

    suspend fun generateCsv(samples: List<MuestraConDetalle>): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "reportes").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(directory, "AquaSample_Jornada_$stamp.csv")
        file.writeText(JourneyCsv.build(samples), Charsets.UTF_8)
        file
    }

    private fun drawHeader(canvas: android.graphics.Canvas, page: Int, total: Int): Float {
        val title = Paint().apply {
            color = Color.rgb(0, 90, 140)
            textSize = 16f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val subtitle = Paint().apply {
            color = Color.DKGRAY
            textSize = 9f
            isAntiAlias = true
        }
        val header = Paint().apply {
            color = Color.WHITE
            textSize = 8.5f
            isFakeBoldText = true
            isAntiAlias = true
        }

        canvas.drawText("AquaSample · Reporte consolidado", 20f, 28f, title)
        canvas.drawText(
            "$total muestras · generado ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}",
            20f,
            45f,
            subtitle
        )

        canvas.drawRect(20f, 58f, 822f, 76f, Paint().apply { color = Color.rgb(0, 90, 140) })
        val headers = listOf("ID", "Fecha", "Centro", "Tren / Línea", "Conteo", "Calibre", "Estado", "Operador")
        val xs = floatArrayOf(20f, 90f, 230f, 390f, 500f, 555f, 630f, 710f)
        headers.forEachIndexed { index, text -> canvas.drawText(text, xs[index], 70f, header) }
        return 92f
    }

    private fun drawFooter(canvas: android.graphics.Canvas, page: Int) {
        val paint = Paint().apply {
            color = Color.GRAY
            textSize = 7f
            isAntiAlias = true
        }
        canvas.drawText("AquaSample · página $page", 20f, 585f, paint)
    }

    private fun drawPhotoPage(
        canvas: android.graphics.Canvas,
        bitmap: android.graphics.Bitmap,
        sampleId: String,
        photoNumber: Int,
        totalPhotos: Int,
        pageNumber: Int
    ) {
        val title = Paint().apply {
            color = Color.rgb(0, 90, 140)
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }
        canvas.drawText(
            "Evidencia fotográfica · $sampleId · Foto $photoNumber/$totalPhotos",
            20f,
            30f,
            title
        )

        val availableWidth = 802f
        val availableHeight = 500f
        val scale = minOf(availableWidth / bitmap.width, availableHeight / bitmap.height)
        val drawWidth = bitmap.width * scale
        val drawHeight = bitmap.height * scale
        val left = 20f + (availableWidth - drawWidth) / 2f
        val top = 45f

        canvas.drawBitmap(
            bitmap,
            null,
            android.graphics.RectF(left, top, left + drawWidth, top + drawHeight),
            Paint().apply { isFilterBitmap = true }
        )
        canvas.drawRect(
            left,
            top,
            left + drawWidth,
            top + drawHeight,
            Paint().apply {
                style = Paint.Style.STROKE
                strokeWidth = 1f
                color = Color.LTGRAY
            }
        )
        drawFooter(canvas, pageNumber)
    }

    private fun decodePhoto(path: String): android.graphics.Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > 1600 || bounds.outHeight / sampleSize > 1600) {
            sampleSize *= 2
        }
        return runCatching {
            android.graphics.BitmapFactory.decodeFile(
                path,
                android.graphics.BitmapFactory.Options().apply { inSampleSize = sampleSize }
            )
        }.getOrNull()
    }
}

/** Genera el CSV con BOM UTF-8 y separador ; para abrirlo directamente en Excel. */
object JourneyCsv {

    fun build(samples: List<MuestraConDetalle>): String {
        val builder = StringBuilder()
        builder.append('\uFEFF')
        builder.append("ID;Fecha;Centro;Tren;Linea;Conteo;Calibre promedio (mm);Estado;Operador;Observaciones\n")
        samples.forEach { detalle ->
            val muestra = detalle.muestra
            val fields = listOf(
                muestra.id,
                muestra.fechaHora,
                detalle.centroNombre ?: muestra.concesion,
                muestra.tren,
                muestra.linea,
                muestra.conteoManual,
                formatCalibre(muestra.averageCalibre),
                muestra.estado,
                detalle.operadorNombreCompleto ?: muestra.operatorAlias,
                muestra.observaciones
            )
            builder.append(fields.joinToString(";") { escape(it) }).append('\n')
        }
        return builder.toString()
    }

    private fun escape(value: String): String = "\"${value.replace("\"", "\"\"")}\""
}
