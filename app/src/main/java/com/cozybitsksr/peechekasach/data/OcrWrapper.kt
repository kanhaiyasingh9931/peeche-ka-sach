package com.cozybitsksr.peechekasach.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object OcrWrapper {
    private val latinRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }
    private val devanagariRecognizer by lazy {
        TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
    }
    private val barcodeScanner by lazy {
        BarcodeScanning.getClient()
    }

    suspend fun recognizeLabelText(context: Context, imageUri: Uri): String {
        val image = InputImage.fromFilePath(context, imageUri)
        val latin = runRecognizer(latinRecognizer, image)
        val devanagari = runRecognizer(devanagariRecognizer, image)
        return listOf(latin, devanagari).filter { it.isNotBlank() }.joinToString("\n")
    }

    suspend fun recognizeLabelText(bitmap: Bitmap): String {
        val image = InputImage.fromBitmap(bitmap, 0)
        val latin = runRecognizer(latinRecognizer, image)
        val devanagari = runRecognizer(devanagariRecognizer, image)
        return listOf(latin, devanagari).filter { it.isNotBlank() }.joinToString("\n")
    }

    suspend fun scanBarcode(bitmap: Bitmap): String? = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)
        barcodeScanner.process(image)
            .addOnSuccessListener { list ->
                val hit = list.firstOrNull {
                    it.format == Barcode.FORMAT_EAN_13 ||
                        it.format == Barcode.FORMAT_EAN_8 ||
                        it.format == Barcode.FORMAT_UPC_A ||
                        it.format == Barcode.FORMAT_UPC_E
                }?.rawValue
                if (cont.isActive) cont.resume(hit)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(null)
            }
    }

    private suspend fun runRecognizer(
        client: com.google.mlkit.vision.text.TextRecognizer,
        image: InputImage,
    ): String = suspendCancellableCoroutine { cont ->
        client.process(image)
            .addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result.text.orEmpty())
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume("")
            }
    }
}
