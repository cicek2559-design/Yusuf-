package com.example.data.local

import com.example.data.AyahAnnotation
import com.example.data.AyahHighlight
import com.example.data.CachedAudioInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProgressRepository(private val dao: ProgressDao) {
    val completedSurahs: Flow<Set<Int>> = dao.observeCompletedSurahNumbers().map { it.toSet() }

    val settings: Flow<Map<String, String>> = dao.observeAllSettings().map { list ->
        list.associate { it.key to it.value }
    }

    val cachedSurahWords: Flow<Map<Int, CachedSurahWordsEntity>> =
        dao.observeCachedSurahWords().map { list -> list.associateBy { it.surahNumber } }

    val cachedAudio: Flow<Map<String, CachedAudioInfo>> =
        dao.observeCachedAudio().map { list ->
            list.associate {
                it.cacheKey to CachedAudioInfo(
                    reciterId = it.reciterId,
                    surahNumber = it.surahNumber,
                    localFilePath = it.localFilePath,
                    fileSizeBytes = it.fileSizeBytes,
                    timestampsJson = it.timestampsJson,
                )
            }
        }

    val annotations: Flow<Map<String, AyahAnnotation>> =
        dao.observeAnnotations().map { list ->
            list.associate {
                it.verseKey to AyahAnnotation(
                    surahNumber = it.surahNumber,
                    ayahNumber = it.ayahNumber,
                    isBookmarked = it.isBookmarked,
                    noteText = it.noteText,
                    highlight = AyahHighlight.fromIndex(it.highlightColorIndex),
                    updatedAtMillis = it.updatedAtMillis,
                )
            }
        }

    val wordReviews: Flow<Map<String, WordReviewEntity>> =
        dao.observeWordReviews().map { list -> list.associateBy { it.wordKey } }

    suspend fun toggleSurahCompleted(surahNumber: Int, currentlyCompleted: Boolean) {
        if (currentlyCompleted) {
            dao.unmarkCompleted(surahNumber)
        } else {
            dao.markCompleted(CompletedSurahEntity(surahNumber = surahNumber))
        }
    }

    suspend fun setSetting(key: String, value: String) {
        dao.putSetting(ReaderSettingEntity(key = key, value = value))
    }

    suspend fun saveCachedSurahWords(surahNumber: Int, jsonPayload: String) {
        dao.saveCachedSurahWords(
            CachedSurahWordsEntity(surahNumber = surahNumber, jsonPayload = jsonPayload)
        )
    }

    suspend fun getCachedAudio(reciterId: Int, surahNumber: Int): CachedAudioEntity? =
        dao.getCachedAudio("${reciterId}_$surahNumber")

    suspend fun saveCachedAudio(
        reciterId: Int,
        surahNumber: Int,
        localFilePath: String,
        fileSizeBytes: Long,
        timestampsJson: String,
    ) {
        dao.saveCachedAudio(
            CachedAudioEntity(
                cacheKey = "${reciterId}_$surahNumber",
                reciterId = reciterId,
                surahNumber = surahNumber,
                localFilePath = localFilePath,
                fileSizeBytes = fileSizeBytes,
                timestampsJson = timestampsJson,
            )
        )
    }

    suspend fun deleteCachedAudio(reciterId: Int, surahNumber: Int) {
        dao.deleteCachedAudio("${reciterId}_$surahNumber")
    }

    suspend fun toggleBookmark(surahNumber: Int, ayahNumber: Int) {
        val key = "$surahNumber:$ayahNumber"
        val existing = dao.getAnnotation(key)
        val newBookmarked = !(existing?.isBookmarked ?: false)
        val updated = AyahAnnotationEntity(
            verseKey = key,
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            isBookmarked = newBookmarked,
            noteText = existing?.noteText.orEmpty(),
            highlightColorIndex = existing?.highlightColorIndex ?: 0,
            updatedAtMillis = System.currentTimeMillis(),
        )
        if (!updated.isBookmarked && updated.noteText.isBlank() && updated.highlightColorIndex == 0) {
            dao.deleteAnnotation(key)
        } else {
            dao.saveAnnotation(updated)
        }
    }

    suspend fun saveNoteAndHighlight(
        surahNumber: Int,
        ayahNumber: Int,
        noteText: String,
        highlight: AyahHighlight,
        isBookmarked: Boolean? = null,
    ) {
        val key = "$surahNumber:$ayahNumber"
        val existing = dao.getAnnotation(key)
        val finalBookmark = isBookmarked ?: (existing?.isBookmarked ?: false)
        val trimmedNote = noteText.trim()
        if (!finalBookmark && trimmedNote.isBlank() && highlight == AyahHighlight.NONE) {
            dao.deleteAnnotation(key)
        } else {
            dao.saveAnnotation(
                AyahAnnotationEntity(
                    verseKey = key,
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    isBookmarked = finalBookmark,
                    noteText = trimmedNote,
                    highlightColorIndex = highlight.index,
                    updatedAtMillis = System.currentTimeMillis(),
                )
            )
        }
    }

    suspend fun saveWordReview(entity: WordReviewEntity) {
        dao.saveWordReview(entity)
    }

    suspend fun resetAllWordReviews() {
        dao.resetAllWordReviews()
    }

    companion object {
        const val KEY_LAST_SURAH = "last_surah"
        const val KEY_LAST_AYAH = "last_ayah"
        const val KEY_RECITER_ID = "reciter_id"
        const val KEY_HIDE_MEANINGS = "hide_meanings"
        const val KEY_PLAYBACK_SPEED = "playback_speed"
        const val KEY_REPEAT_AYAH = "repeat_ayah"
        const val KEY_DAILY_STREAK = "daily_streak"
        const val KEY_LAST_STUDY_DATE = "last_study_date"
    }
}
