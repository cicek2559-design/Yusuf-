package com.example.data

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CatAdjPurple
import com.example.ui.theme.CatNounEmerald
import com.example.ui.theme.CatParticleTurquoise
import com.example.ui.theme.CatVerbAmber

enum class WordCategory(
    val color: Color,
    @param:StringRes val labelRes: Int,
) {
    ISIM(CatNounEmerald, R.string.cat_isim),
    FIIL(CatVerbAmber, R.string.cat_fiil),
    SIFAT(CatAdjPurple, R.string.cat_sifat),
    EDAT(CatParticleTurquoise, R.string.cat_edat),
}

data class QuranWord(
    val arabic: String,
    val turkish: String,
    val root: String,
    val category: WordCategory,
    val hint: String,
)

data class AyahData(
    val number: Int,
    val translation: String,
    val words: List<QuranWord>,
)

data class SurahInfo(
    val number: Int,
    val name: String,
    val arabicName: String,
    val juz: Int,
    val totalAyahs: Int,
    val revelationPlace: String,
    val ayahs: List<AyahData> = emptyList(),
) {
    val hasWordPack: Boolean get() = ayahs.isNotEmpty()
}

data class RootOccurrence(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val wordIndex: Int,
    val word: QuranWord,
)

data class RootEntry(
    val root: String,
    val primaryCategory: WordCategory,
    val occurrences: List<RootOccurrence>,
) {
    val distinctMeanings: List<String>
        get() = occurrences.map { it.word.turkish }.distinct()
}

data class ReciterOption(
    val id: Int,
    val name: String,
    val subtitle: String,
)

val DEFAULT_RECITERS = listOf(
    ReciterOption(id = 7, name = "Mishary Rashid Alafasy", subtitle = "Kelime zamanlamalı · Murattal"),
    ReciterOption(id = 2, name = "Abdul Basit Abdus Samad", subtitle = "Murattal · Klasik"),
    ReciterOption(id = 6, name = "Mahmoud Khalil Al-Husary", subtitle = "Ağır ve öğretici"),
    ReciterOption(id = 4, name = "Abu Bakr Al-Shatri", subtitle = "Akıcı tilavet"),
)

enum class SurahFilter { ALL, WITH_WORDS, OFFLINE_READY, COMPLETED }
enum class AppTab { SURAHS, READER, QUIZ, ROOTS, NOTES }

enum class AyahHighlight(val index: Int, val label: String) {
    NONE(0, "Yok"),
    EMERALD(1, "Yeşil"),
    AMBER(2, "Kehribar"),
    PURPLE(3, "Mor"),
    TURQUOISE(4, "Turkuaz");

    companion object {
        fun fromIndex(index: Int): AyahHighlight = entries.firstOrNull { it.index == index } ?: NONE
    }
}

data class AyahAnnotation(
    val surahNumber: Int,
    val ayahNumber: Int,
    val isBookmarked: Boolean = false,
    val noteText: String = "",
    val highlight: AyahHighlight = AyahHighlight.NONE,
    val updatedAtMillis: Long = System.currentTimeMillis(),
) {
    val verseKey: String get() = "$surahNumber:$ayahNumber"
    val hasAnyContent: Boolean get() = isBookmarked || noteText.isNotBlank() || highlight != AyahHighlight.NONE
}

data class CachedAudioInfo(
    val reciterId: Int,
    val surahNumber: Int,
    val localFilePath: String,
    val fileSizeBytes: Long,
    val timestampsJson: String,
) {
    val cacheKey: String get() = "${reciterId}_$surahNumber"
}

data class WordReviewCard(
    val wordKey: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val wordIndex: Int,
    val arabic: String,
    val turkish: String,
    val root: String,
    val category: WordCategory,
    val hint: String,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Float = 2.5f,
    val nextReviewMillis: Long = 0L,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
)

data class WordTimestampSegment(
    val wordPositionFrom: Int, // 1-indexed
    val wordPositionTo: Int,
    val startMs: Long,
    val endMs: Long,
)

data class VerseTimestamp(
    val verseKey: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val timestampFromMs: Long,
    val timestampToMs: Long,
    val segments: List<WordTimestampSegment>,
)

data class ChapterAudioData(
    val reciterId: Int,
    val surahNumber: Int,
    val audioUrl: String,
    val durationMs: Long,
    val verseTimestamps: List<VerseTimestamp>,
    val isOfflineLocal: Boolean = false,
) {
    fun findVerse(ayahNumber: Int): VerseTimestamp? =
        verseTimestamps.firstOrNull { it.ayahNumber == ayahNumber }

    fun findActivePosition(positionMs: Long): Pair<Int, Int?>? {
        val verse = verseTimestamps.firstOrNull {
            positionMs >= it.timestampFromMs && positionMs <= it.timestampToMs
        } ?: verseTimestamps.lastOrNull { positionMs >= it.timestampFromMs }
            ?: return null

        val segment = verse.segments.firstOrNull {
            positionMs >= it.startMs && positionMs <= it.endMs
        } ?: verse.segments.lastOrNull {
            positionMs >= it.startMs && positionMs <= verse.timestampToMs
        }
        // Convert 1-indexed API word position to 0-indexed list index
        val wordIdx = segment?.let { (it.wordPositionFrom - 1).coerceAtLeast(0) }
        return verse.ayahNumber to wordIdx
    }
}

sealed interface PlaybackStatus {
    data object Idle : PlaybackStatus
    data object Loading : PlaybackStatus
    data object Playing : PlaybackStatus
    data object Paused : PlaybackStatus
    data class Error(val messageRes: Int) : PlaybackStatus
}

data class AudioPlaybackState(
    val status: PlaybackStatus = PlaybackStatus.Idle,
    val reciterId: Int = DEFAULT_RECITERS.first().id,
    val surahNumber: Int? = null,
    val targetAyahNumber: Int? = null, // non-null when playing single ayah
    val activeAyahNumber: Int? = null,
    val activeWordIndex: Int? = null, // 0-indexed
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val repeatAyah: Boolean = false,
) {
    val isActive: Boolean
        get() = status !is PlaybackStatus.Idle
    val isPlaying: Boolean
        get() = status is PlaybackStatus.Playing
}
