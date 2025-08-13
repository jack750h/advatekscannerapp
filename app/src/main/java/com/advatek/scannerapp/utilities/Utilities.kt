package com.advatek.scannerapp.utilities

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.Application
import android.content.Context
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

object Utilities {
    @SuppressLint("StaticFieldLeak")
    private var appContext: Context? = null
    private var toast: Toast? = null

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun init(context: Application) {
        appContext = context.applicationContext
    }

    fun getVersionName(context: Context): String {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: "N/A"
        } catch (e: Exception) {
            "N/A"
        }
    }

    fun getBarcodeSerialNo(barcode: String): String {
        return if (barcode.length >= 12) barcode.takeLast(12) else ""
    }

    fun stripBarcodeSerialNo(barcode: String): String {
        // Start parsing from the end
        for (i in barcode.length - 2 downTo 0) {
            val code = barcode.substring(i, i + 2)
            if (code == "21" || code == "95") {
                return barcode.substring(i) // Return from matched index to end
            }
        }
        return "" // If not found, return empty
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
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && dateTime is LocalDateTime) {
            val formatter = DateTimeFormatter.ofPattern(format)
            dateTime.format(formatter)
        } else if (dateTime is Date) {
            val sdf = SimpleDateFormat(format, Locale.getDefault())
            sdf.format(dateTime)
        } else {
            throw IllegalArgumentException("Invalid date object")
        }
    }

    fun showToast(message: String) {
        CoroutineScope(Dispatchers.Main).launch {
            appContext?.let {
                toast?.cancel()
                toast = Toast.makeText(it, message, Toast.LENGTH_SHORT)
                toast?.show()
            }
                ?: throw IllegalStateException("ToastHelper is not initialized. Call ToastHelper.init(application) in Application class.")
        }
    }

    fun showConfirmationDialog(
        context: Context,
        title: String,
        message: String,
        positiveTitle: String,
        negativeTitle: String,
        onYes: () -> Unit = {},
        onNo: () -> Unit = {}
    ) {
        val builder = android.app.AlertDialog.Builder(context)
        builder.setTitle(title)
        builder.setMessage(message)

        builder.setPositiveButton(positiveTitle) { dialog, _ ->
            onYes()
            dialog.dismiss()
        }

        builder.setNegativeButton(negativeTitle) { dialog, _ ->
            onNo()
            dialog.dismiss()
        }

        val dialog = builder.create()
        dialog.show()
    }

    fun showInputDialog(context: Context, onTextEntered: (String) -> Unit) {
        val editText = EditText(context)
        editText.hint = "Enter quantity."

        val dialog = AlertDialog.Builder(context)
            .setTitle("Input Required")
            .setMessage("Please enter the quantity:")
            .setView(editText)
            .setPositiveButton("OK") { dialog, _ ->
                val inputText = editText.text.toString()
                onTextEntered(inputText)  // Pass the input back to caller
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.cancel()
            }
            .create()

        dialog.show()
    }

    fun showAlertDialog(
        context: Context,
        title: String,
        message: String,
        buttonTitle: String,
        onAction: () -> Unit = {}
    ) {
        Handler(Looper.getMainLooper()).post {
            val builder = android.app.AlertDialog.Builder(context)
            builder.setTitle(title)
            builder.setMessage(message)

            builder.setPositiveButton(buttonTitle) { dialog, _ ->
                onAction()
                dialog.dismiss()
            }

            val dialog = builder.create()
            dialog.show()
        }
    }

    fun formatDate(input: String): String {
        val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val outputFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy")
        val dateTime = LocalDateTime.parse(input, inputFormatter)
        return dateTime.format(outputFormatter)
    }

    fun dialogBoxInput(
        context: Context,
        title: String,
        message: String,
        onTextEntered: (String) -> Unit
    ) {
        val editText = EditText(context).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Enter quantity."
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(16, 16, 16, 0)
            }
        }

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            addView(editText)
        }

        //val message = "Amount Needed: $amount\nScanned: $scanned\nRemaining: $remaining"

        val spannableMessage = SpannableString(message).apply {
            setSpan(StyleSpan(Typeface.BOLD_ITALIC), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(spannableMessage)
            .setView(container)
            .setPositiveButton("OK") { dialog, _ ->
                val inputText = editText.text.toString()
                onTextEntered(inputText)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.cancel()
            }
            .create()

        dialog.show()
    }
}