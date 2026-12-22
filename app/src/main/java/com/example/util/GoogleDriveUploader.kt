package com.example.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

sealed class DriveUploadResult {
  data class Success(
    val fileId: String,
    val fileName: String,
    val webViewLink: String?
  ) : DriveUploadResult()

  data class AuthExpired(val message: String) : DriveUploadResult()
  data class Failure(val message: String) : DriveUploadResult()
}

/**
 * Lightweight Google Drive REST API v3 multipart uploader using standard HttpURLConnection
 * and short-lived OAuth2 access tokens issued by Google Play Services AuthorizationClient.
 *
 * Uses only the user-approved `https://www.googleapis.com/auth/drive.file` scope.
 */
object GoogleDriveUploader {
  const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"
  private const val UPLOAD_ENDPOINT =
    "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id,name,webViewLink"

  suspend fun uploadTextFile(
    accessToken: String,
    fileName: String,
    mimeType: String,
    content: String,
    description: String
  ): DriveUploadResult = withContext(Dispatchers.IO) {
    val boundary = "hesabyar_${UUID.randomUUID().toString().replace("-", "")}"
    val lineEnd = "\r\n"

    val metadata = JSONObject().apply {
      put("name", fileName)
      put("mimeType", mimeType)
      put("description", description)
    }.toString()

    val bodyBytes = buildString {
      append("--").append(boundary).append(lineEnd)
      append("Content-Type: application/json; charset=UTF-8").append(lineEnd)
      append(lineEnd)
      append(metadata).append(lineEnd)
      append("--").append(boundary).append(lineEnd)
      append("Content-Type: ").append(mimeType).append("; charset=UTF-8").append(lineEnd)
      append(lineEnd)
      append(content).append(lineEnd)
      append("--").append(boundary).append("--").append(lineEnd)
    }.toByteArray(Charsets.UTF_8)

    var connection: HttpURLConnection? = null
    try {
      val url = URL(UPLOAD_ENDPOINT)
      connection = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        doOutput = true
        connectTimeout = 15_000
        readTimeout = 20_000
        setRequestProperty("Authorization", "Bearer $accessToken")
        setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
        setRequestProperty("Content-Length", bodyBytes.size.toString())
      }

      BufferedOutputStream(connection.outputStream).use { out ->
        out.write(bodyBytes)
        out.flush()
      }

      val statusCode = connection.responseCode
      val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
      val responseText = stream?.use { input ->
        BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
      }.orEmpty()

      when {
        statusCode in 200..299 -> {
          val json = runCatching { JSONObject(responseText) }.getOrNull()
          val id = json?.optString("id").orEmpty()
          val name = json?.optString("name").orEmpty().ifBlank { fileName }
          val link = json?.optString("webViewLink")?.takeIf { it.isNotBlank() }
          DriveUploadResult.Success(fileId = id, fileName = name, webViewLink = link)
        }
        statusCode == 401 -> {
          DriveUploadResult.AuthExpired("نشست گوگل درایو منقضی شده است. لطفاً دوباره متصل شوید.")
        }
        statusCode == 403 -> {
          val msg = extractErrorMessage(responseText)
            ?: "دسترسی به گوگل درایو رد شد. مجوز درایو را بررسی کنید."
          DriveUploadResult.Failure(msg)
        }
        else -> {
          val msg = extractErrorMessage(responseText) ?: "خطا در آپلود (کد $statusCode)"
          DriveUploadResult.Failure(msg)
        }
      }
    } catch (e: Exception) {
      DriveUploadResult.Failure(e.localizedMessage ?: "خطای شبکه هنگام آپلود به گوگل درایو")
    } finally {
      connection?.disconnect()
    }
  }

  private fun extractErrorMessage(errorJson: String): String? = runCatching {
    val root = JSONObject(errorJson)
    root.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
  }.getOrNull()
}
