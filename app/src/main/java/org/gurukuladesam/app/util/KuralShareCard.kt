package org.gurukuladesam.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import org.gurukuladesam.app.R
import java.io.File
import java.io.FileOutputStream

object KuralShareCard {
    fun shareAsImage(
        context: Context,
        kuralNum: Int,
        adhikaram: String,
        line1: String,
        line2: String
    ) {
        runCatching {
            val size = 1080
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)

            // Sacred crimson gradient background
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, size.toFloat(), size.toFloat(),
                    intArrayOf(
                        Color.parseColor("#7B1D26"),
                        Color.parseColor("#4E1219"),
                        Color.parseColor("#210E14")
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

            // Outer antique gold frame
            val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 8f
                color = Color.parseColor("#D4A017")
            }
            canvas.drawRoundRect(RectF(42f, 42f, size - 42f, size - 42f), 40f, 40f, framePaint)

            val innerFrame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.argb(120, 244, 200, 74)
            }
            canvas.drawRoundRect(RectF(62f, 62f, size - 62f, size - 62f), 30f, 30f, innerFrame)

            // Emblem
            val logoRaw = BitmapFactory.decodeResource(context.resources, R.drawable.gkd_logo)
            if (logoRaw != null) {
                val logoScaled = Bitmap.createScaledBitmap(logoRaw, 148, 148, true)
                canvas.drawBitmap(logoScaled, (size - 148) / 2f, 108f, null)
            }

            // Header
            val goldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F4C84A")
                textSize = 34f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("✦  திருக்குறள் #$kuralNum  ✦", size / 2f, 326f, goldPaint)

            // Divider
            val divPaint = Paint().apply {
                color = Color.argb(150, 244, 200, 74)
                strokeWidth = 3f
            }
            canvas.drawLine(220f, 360f, size - 220f, 360f, divPaint)

            // Verse text (auto-wraps gracefully)
            val versePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FDF3D7")
                textSize = 54f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val verseText = "$line1\n$line2"
            val layout = StaticLayout.Builder
                .obtain(verseText, 0, verseText.length, versePaint, size - 190)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(14f, 1.1f)
                .build()

            canvas.save()
            val textTop = (size - layout.height) / 2f + 35f
            canvas.translate(95f, textTop)
            layout.draw(canvas)
            canvas.restore()

            // Adhikaram label
            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#EED9B7")
                textSize = 36f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(adhikaram, size / 2f, 790f, subPaint)

            // Footer branding
            val footPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D4A017")
                textSize = 28f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Guru Kula Desam  •  gurukuladesam.org", size / 2f, 956f, footPaint)

            // Save to cache and share via FileProvider
            val outDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val outFile = File(outDir, "thirukkural_$kuralNum.png")
            FileOutputStream(outFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            bmp.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "திருக்குறள் #$kuralNum ($adhikaram)\n$line1\n$line2\n— Guru Kula Desam (https://gurukuladesam.org)"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Thirukkural Card"))
        }.onFailure {
            // Plain text fallback if anything goes wrong
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Thirukkural #$kuralNum ($adhikaram)\n$line1\n$line2\n— Guru Kula Desam (https://gurukuladesam.org)"
                )
            }
            context.startActivity(Intent.createChooser(fallback, "Share Thirukkural"))
        }
    }
}
