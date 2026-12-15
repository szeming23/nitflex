package com.nitflex.app.utils

/**
 * Supported subtitle languages and their code in each subtitle source.
 *
 * The [canonical] id (OpenSubtitles' `sublanguageid`, ISO 639-2/B) is what we persist in
 * [UserPreferences.subtitleLanguages] and in the data export. [subdl] is SubDL's 2-letter
 * code and [iso1] is the ISO 639-1 code used to match results coming back from the sources.
 */
enum class SubtitleLanguage(
    val canonical: String,
    val subdl: String,
    val iso1: String,
    val displayName: String,
) {
    ENGLISH("eng", "EN", "en", "English"),
    SPANISH("spa", "ES", "es", "Spanish"),
    FRENCH("fre", "FR", "fr", "French"),
    GERMAN("ger", "DE", "de", "German"),
    ITALIAN("ita", "IT", "it", "Italian"),
    PORTUGUESE("por", "PT", "pt", "Portuguese"),
    DUTCH("dut", "NL", "nl", "Dutch"),
    POLISH("pol", "PL", "pl", "Polish"),
    TURKISH("tur", "TR", "tr", "Turkish"),
    RUSSIAN("rus", "RU", "ru", "Russian"),
    ARABIC("ara", "AR", "ar", "Arabic"),
    JAPANESE("jpn", "JA", "ja", "Japanese"),
    KOREAN("kor", "KO", "ko", "Korean"),
    CHINESE("chi", "ZH", "zh", "Chinese"),
    HINDI("hin", "HI", "hi", "Hindi"),
    INDONESIAN("ind", "ID", "id", "Indonesian"),
    THAI("tha", "TH", "th", "Thai"),
    VIETNAMESE("vie", "VI", "vi", "Vietnamese"),
    SWEDISH("swe", "SV", "sv", "Swedish"),
    GREEK("gre", "EL", "el", "Greek");

    companion object {
        val DEFAULT = ENGLISH

        fun fromCanonical(id: String): SubtitleLanguage? =
            entries.find { it.canonical.equals(id, ignoreCase = true) }

        /** Resolve stored canonical ids to languages, falling back to English if none resolve. */
        fun forCanonicals(ids: Collection<String>): List<SubtitleLanguage> =
            ids.mapNotNull { fromCanonical(it) }.ifEmpty { listOf(DEFAULT) }

        /** Languages ordered for display in the settings picker. */
        val sortedByName: List<SubtitleLanguage>
            get() = entries.sortedBy { it.displayName }
    }
}
