package com.bharatvoice.ai.data.local

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Telephony
import com.bharatvoice.ai.core.permissions.PermissionHelper
import com.bharatvoice.ai.domain.model.Contact
import com.bharatvoice.ai.domain.model.SmsPreview
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Reads real Contacts and real Today's SMS from the Android device when the user grants permission,
 * and also resolves single contacts picked via the Android system contact picker.
 */
object AndroidDeviceDataReader {

    fun loadDeviceContacts(context: Context, limit: Int = 30): List<Contact> {
        if (!PermissionHelper.hasContactsPermission(context)) return emptyList()
        val result = mutableListOf<Contact>()
        val seenNames = mutableSetOf<String>()

        runCatching {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                while (cursor.moveToNext() && result.size < limit) {
                    val id = if (idIdx >= 0) cursor.getString(idIdx).orEmpty() else ""
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx)?.trim().orEmpty() else ""
                    val rawNumber = if (numIdx >= 0) cursor.getString(numIdx)?.trim().orEmpty() else ""
                    if (name.isNotBlank() && seenNames.add(name.lowercase())) {
                        result += Contact(
                            id = "device_contact_${id}_${result.size}",
                            name = name,
                            relation = "Phone Contact",
                            phoneMasked = rawNumber.ifBlank { "Saved on Device" },
                            initials = buildInitials(name),
                            rawPhoneNumber = rawNumber,
                            isRealDeviceContact = true
                        )
                    }
                }
            }
        }
        return result
    }

    fun resolvePickedContactUri(context: Context, contactUri: Uri): Contact? {
        return runCatching {
            var name = ""
            var contactId = ""
            context.contentResolver.query(
                contactUri,
                arrayOf(
                    ContactsContract.Contacts._ID,
                    ContactsContract.Contacts.DISPLAY_NAME
                ),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                    val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    if (idIdx >= 0) contactId = cursor.getString(idIdx).orEmpty()
                    if (nameIdx >= 0) name = cursor.getString(nameIdx)?.trim().orEmpty()
                }
            }

            var phone = ""
            if (contactId.isNotBlank() && PermissionHelper.hasContactsPermission(context)) {
                context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                    "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                    arrayOf(contactId),
                    null
                )?.use { pCursor ->
                    if (pCursor.moveToFirst()) {
                        val numIdx = pCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        if (numIdx >= 0) phone = pCursor.getString(numIdx)?.trim().orEmpty()
                    }
                }
            }

            if (name.isBlank()) null
            else Contact(
                id = "picked_contact_${contactId.ifBlank { System.currentTimeMillis().toString() }}",
                name = name,
                relation = "Phone Contact",
                phoneMasked = phone.ifBlank { "Device Contact" },
                initials = buildInitials(name),
                rawPhoneNumber = phone,
                isRealDeviceContact = true
            )
        }.getOrNull()
    }

    fun loadTodaysDeviceSms(context: Context, limit: Int = 15): List<SmsPreview> {
        if (!PermissionHelper.hasSmsPermission(context)) return emptyList()
        val list = mutableListOf<SmsPreview>()

        runCatching {
            val startOfToday = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            val timeFormatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val projection = arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE
            )
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                "${Telephony.Sms.DATE} >= ?",
                arrayOf(startOfToday.toString()),
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(Telephony.Sms._ID)
                val addrIdx = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndex(Telephony.Sms.BODY)
                val dateIdx = cursor.getColumnIndex(Telephony.Sms.DATE)

                while (cursor.moveToNext() && list.size < limit) {
                    val id = if (idIdx >= 0) cursor.getString(idIdx).orEmpty() else "${list.size}"
                    val sender = if (addrIdx >= 0) cursor.getString(addrIdx)?.trim().orEmpty() else "SMS"
                    val body = if (bodyIdx >= 0) cursor.getString(bodyIdx)?.trim().orEmpty() else ""
                    val dateMillis = if (dateIdx >= 0) cursor.getLong(dateIdx) else System.currentTimeMillis()
                    if (body.isNotBlank()) {
                        list += SmsPreview(
                            id = "real_sms_$id",
                            sender = sender.ifBlank { "Unknown Sender" },
                            body = body,
                            receivedTime = "Today, ${timeFormatter.format(Date(dateMillis))} • Device SMS",
                            isSimulated = false
                        )
                    }
                }
            }
        }
        return list
    }

    fun buildInitials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "BV"
        }
    }
}
