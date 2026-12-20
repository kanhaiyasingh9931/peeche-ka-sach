package com.cozybitsksr.peechekasach.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.cozybitsksr.peechekasach.domain.ParsedLabel
import com.cozybitsksr.peechekasach.domain.ScoreResult
import com.cozybitsksr.peechekasach.domain.Verdict
import java.io.File
import java.io.FileOutputStream

object ShareCardExporter {
    fun shareResultCard(
        context: Context,
        label: ParsedLabel,
        result: ScoreResult,
        lang: String,
    ) {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint().apply { color = Color.parseColor("#FAF8F4") }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val badgeColor = when (result.verdict) {
            Verdict.GREEN -> Color.parseColor("#14532D")
            Verdict.YELLOW -> Color.parseColor("#B45309")
            Verdict.RED -> Color.parseColor("#B91C1C")
        }

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badgeColor }
        canvas.drawRoundRect(RectF(64f, 64f, w - 64f, 340f), 36f, 36f, headerPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 54f
            isFakeBoldText = true
        }
        val verdictText = when (result.verdict) {
            Verdict.GREEN -> if (lang == "hi") "🟢 रोज़ के लिए ठीक" else "🟢 Fine for daily use"
            Verdict.YELLOW -> if (lang == "hi") "🟡 कभी-कभी खाएं" else "🟡 Eat occasionally"
            Verdict.RED -> if (lang == "hi") "🔴 रोज़ मत खाएं" else "🔴 Not for daily eating"
        }
        canvas.drawText(verdictText, 110f, 165f, titlePaint)

        val scorePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 84f
            isFakeBoldText = true
        }
        canvas.drawText("${result.score}/100 (${result.letter})", 110f, 285f, scorePaint)

        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C1917")
            textSize = 46f
            isFakeBoldText = true
        }
        val productTitle = label.productName.ifBlank {
            if (lang == "hi") "स्कैन किया गया पैकेट" else "Scanned Packet"
        }
        canvas.drawText(productTitle.take(36), 80f, 430f, namePaint)

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#44403C")
            textSize = 36f
        }
        var y = 510f
        result.reasons.forEachIndexed { idx, r ->
            val line = "${idx + 1}. ${if (lang == "hi") r.titleHi else r.titleEn}"
            val sl = StaticLayout.Builder.obtain(line, 0, line.length, bodyPaint, w - 160)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(8f, 1.15f)
                .build()
            canvas.save()
            canvas.translate(80f, y)
            sl.draw(canvas)
            canvas.restore()
            y += sl.height + 36f
        }

        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#78716C")
            textSize = 30f
        }
        val footer = if (lang == "hi") {
            "पीछे का सच · फॉर्मूला ${result.formulaVersion} (प्रति 100g लेबल)"
        } else {
            "Peeche Ka Sach · Formula ${result.formulaVersion} (per 100g label)"
        }
        canvas.drawText(footer, 80f, h - 80f, footerPaint)

        val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
        val file = File(dir, "peeche_ka_sach_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 95, out) }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$productTitle — $verdictText (${result.score}/100)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share"))
    }
}
