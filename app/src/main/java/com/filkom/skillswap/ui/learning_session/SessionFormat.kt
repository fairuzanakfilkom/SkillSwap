package com.filkom.skillswap.ui.learning_session

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Format tanggal bahasa Indonesia untuk timestamp ISO dari Supabase. */
object SessionFormat {
    private val id: Locale = Locale.forLanguageTag("id-ID")

    private fun parse(iso: String?): ZonedDateTime? = iso?.let {
        runCatching { OffsetDateTime.parse(it).atZoneSameInstant(ZoneId.systemDefault()) }.getOrNull()
    }

    private fun fmt(iso: String?, pattern: String, fallback: String = "-") =
        parse(iso)?.format(DateTimeFormatter.ofPattern(pattern, id)) ?: fallback

    fun day(iso: String?) = fmt(iso, "d")
    fun monthShort(iso: String?) = fmt(iso, "MMM", "")
    fun time(iso: String?) = fmt(iso, "HH.mm")
    fun fullDate(iso: String?) = fmt(iso, "EEEE, d MMMM yyyy")
    fun dateTime(iso: String?) = fmt(iso, "d MMM yyyy, HH.mm")
}
