package com.hasbyte.hasbynet.utils

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun FormatDateID(dateString: String): String {
    if (dateString.isEmpty()) return ""

    val parsedDate = ZonedDateTime.parse(dateString)
    val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id"))
    return parsedDate.format(formatter)
}