package com.example.application.buyer

import android.content.Context
import android.net.Uri
import android.util.Log
import java.io.*

object FileUtils {

    // Convert URI (gallery image) → File (for upload)
    fun getFile(context: Context, uri: Uri): File? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val file = File(context.cacheDir, "temp_${System.currentTimeMillis()}.jpg")
            val outputStream: OutputStream = FileOutputStream(file)
            val buffer = ByteArray(4096)
            var read: Int
            while (inputStream?.read(buffer).also { read = it ?: -1 } != -1) {
                outputStream.write(buffer, 0, read)
            }
            outputStream.flush()
            inputStream?.close()
            outputStream.close()
            file
        } catch (e: Exception) {
            Log.e("FileUtils", "Error converting URI to file: ${e.message}")
            null
        }
    }
}
