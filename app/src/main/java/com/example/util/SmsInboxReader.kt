package com.example.util

import android.content.Context
import android.provider.Telephony
import com.example.model.ParsedSmsItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads standard SMS messages stored in the Android SMS inbox database
 * (used by Google Messages and other default SMS apps).
 *
 * Note: RCS-only end-to-end encrypted chats are private to Google Messages and
 * are not stored in Telephony.Sms.Inbox; standard bank SMS alerts are always available here.
 */
object SmsInboxReader {
  data class ScanResult(
    val items: List<ParsedSmsItem>,
    val totalScanned: Int,
    val permissionMissing: Boolean = false
  )

  suspend fun readBankMessages(
    context: Context,
    maxMessages: Int = 120
  ): ScanResult = withContext(Dispatchers.IO) {
    val results = mutableListOf<ParsedSmsItem>()
    var scanned = 0
    try {
      val projection = arrayOf(
        Telephony.Sms._ID,
        Telephony.Sms.ADDRESS,
        Telephony.Sms.BODY,
        Telephony.Sms.DATE
      )
      val cursor = context.contentResolver.query(
        Telephony.Sms.Inbox.CONTENT_URI,
        projection,
        null,
        null,
        "${Telephony.Sms.DATE} DESC"
      )

      cursor?.use { c ->
        val bodyIdx = c.getColumnIndex(Telephony.Sms.BODY)
        val addrIdx = c.getColumnIndex(Telephony.Sms.ADDRESS)
        while (c.moveToNext() && scanned < maxMessages) {
          scanned++
          val body = if (bodyIdx >= 0) c.getString(bodyIdx).orEmpty() else ""
          val address = if (addrIdx >= 0) c.getString(addrIdx).orEmpty() else ""
          if (body.isBlank()) continue
          if (!SmsParser.isLikelyBankTransaction(body, address)) continue
          val parsed = SmsParser.parseSingleStrictToman(body)
          if (parsed != null) {
            results.add(parsed)
          }
        }
      }
      ScanResult(items = results, totalScanned = scanned, permissionMissing = false)
    } catch (_: SecurityException) {
      ScanResult(items = emptyList(), totalScanned = 0, permissionMissing = true)
    } catch (_: Exception) {
      ScanResult(items = emptyList(), totalScanned = scanned, permissionMissing = false)
    }
  }
}
