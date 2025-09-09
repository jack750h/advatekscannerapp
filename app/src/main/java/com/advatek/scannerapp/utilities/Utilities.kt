package com.advatek.scannerapp.utilities

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

enum class InputTarget { PALLET, LOCATION, LOT }

object Utilities {
    @SuppressLint("StaticFieldLeak")
    private var appContext: Context? = null
    private var toast: Toast? = null

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun init(context: Application) {
        appContext = context.applicationContext
    }

    fun getBarcodeSerialNo(barcode: String): String {
        return if (barcode.length >= 12) barcode.takeLast(12) else ""
    }

    fun stripBarcodeSerialNo(barcode: String): String {
        for (i in barcode.length - 2 downTo 0) {
            val code = barcode.substring(i, i + 2)
            if (code == "21" || code == "95") {
                return barcode.substring(i)
            }
        }
        return ""
    }

    fun extractBarcodeSerialNo(barcode: String): String {
        for (i in barcode.length - 2 downTo 0) {
            val code = barcode.substring(i, i + 2)
            when (code) {
                "21" -> return "21:${barcode.substring(i)}"
                "91" -> return "91:${barcode.substring(i)}"
            }
        }
        return "Unknown: No valid code found"
    }

    fun localDateTimeToString(dateTime: Any, format: String = "yyyy-MM-dd HH:mm:ss"): String {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && dateTime is java.time.LocalDateTime) {
            val formatter = java.time.format.DateTimeFormatter.ofPattern(format)
            dateTime.format(formatter)
        } else if (dateTime is java.util.Date) {
            val sdf = java.text.SimpleDateFormat(format, java.util.Locale.getDefault())
            sdf.format(dateTime)
        } else {
            throw IllegalArgumentException("Invalid date object")
        }
    }

    fun formatDate(input: String): String {
        val inputFormatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val outputFormatter = java.time.format.DateTimeFormatter.ofPattern("MM-dd-yyyy")
        val dateTime = java.time.LocalDateTime.parse(input, inputFormatter)
        return dateTime.format(outputFormatter)
    }
}