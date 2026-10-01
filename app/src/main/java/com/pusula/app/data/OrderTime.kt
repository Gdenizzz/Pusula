package com.pusula.app.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Firestore timestamps are absolute instants; display consistently in Turkey. */
fun orderTime(timestampMillis: Long): String = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("tr-TR")).apply {
    timeZone = TimeZone.getTimeZone("Europe/Istanbul")
}.format(Date(timestampMillis))
