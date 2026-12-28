package com.example.data.audio

import android.content.Context
import android.net.Uri
import com.example.data.ChapterAudioData
import com.example.data.VerseTimestamp
import com.example.data.WordTimestampSegment
import com.example.data.local.ProgressRepository
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class CachedVerseTimestampDto(
    val verseKey: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val timestampFromMs: Long,
    val timestampToMs: Long,
    val segments: List<List<Long>>,
)

class OfflineAudioManager(
    context: Context,
    private val repository: ProgressRepository,
) {
    private val recitationsDir = File(context.applicationContext.filesDir, "recitations").apply {
        mkdirs()
    }

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, CachedVerseTimestampDto::class.java)
    private val adapter by lazy { moshi.adapter<List<CachedVerseTimestampDto>>(listType) }

    suspend fun getLocalChapterAudio(reciterId: Int, surahNumber: Int): ChapterAudioData? =
        withContext(Dispatchers.IO) {
            val cached = repository.getCachedAudio(reciterId, surahNumber) ?: return@withContext null
            val file = File(cached.localFilePath)
            if (!file.exists() || file.length() <= 0L) {
                repository.deleteCachedAudio(reciterId, surahNumber)
                return@withContext null
            }
            val verses = decodeTimestamps(cached.timestampsJson)
            val durationMs = verses.maxOfOrNull { it.timestampToMs } ?: 0L
            ChapterAudioData(
                reciterId = reciterId,
                surahNumber = surahNumber,
                audioUrl = Uri.fromFile(file).toString(),
                durationMs = durationMs,
                verseTimestamps = verses,
                isOfflineLocal = true,
            )
        }

    suspend fun downloadSurahAudio(
        reciterId: Int,
        surahNumber: Int,
        onProgress: (Int) -> Unit,
    ): ChapterAudioData = withContext(Dispatchers.IO) {
        onProgress(5)
        val response = QuranRecitationApi.service.getChapterRecitation(
            reciterId = reciterId,
            chapterNumber = surahNumber,
            segments = true,
        )
        val chapterData = QuranRecitationApi.mapToDomain(reciterId, surahNumber, response)
        onProgress(15)

        val tempFile = File(recitationsDir, "${reciterId}_${surahNumber}.mp3.part")
        val targetFile = File(recitationsDir, "${reciterId}_${surahNumber}.mp3")

        val request = Request.Builder().url(chapterData.audioUrl).build()
        okHttp.newCall(request).execute().use { httpResp ->
            if (!httpResp.isSuccessful) {
                error("HTTP ${httpResp.code}")
            }
            val body = httpResp.body ?: error("Empty body")
            val totalBytes = body.contentLength()
            var copied = 0L
            val buffer = ByteArray(16 * 1024)
            body.byteStream().use { input ->
                FileOutputStream(tempFile).use { output ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (totalBytes > 0L) {
                            val pct = (15 + (copied * 80L / totalBytes)).toInt().coerceIn(15, 95)
                            onProgress(pct)
                        }
                    }
                    output.flush()
                }
            }
        }

        if (targetFile.exists()) targetFile.delete()
        if (!tempFile.renameTo(targetFile)) {
            tempFile.copyTo(targetFile, overwrite = true)
            tempFile.delete()
        }

        val tsJson = encodeTimestamps(chapterData.verseTimestamps)
        repository.saveCachedAudio(
            reciterId = reciterId,
            surahNumber = surahNumber,
            localFilePath = targetFile.absolutePath,
            fileSizeBytes = targetFile.length(),
            timestampsJson = tsJson,
        )
        onProgress(100)

        chapterData.copy(
            audioUrl = Uri.fromFile(targetFile).toString(),
            isOfflineLocal = true,
        )
    }

    suspend fun deleteOfflineAudio(reciterId: Int, surahNumber: Int) = withContext(Dispatchers.IO) {
        val file = File(recitationsDir, "${reciterId}_${surahNumber}.mp3")
        if (file.exists()) file.delete()
        repository.deleteCachedAudio(reciterId, surahNumber)
    }

    private fun encodeTimestamps(verses: List<VerseTimestamp>): String {
        val dto = verses.map { v ->
            CachedVerseTimestampDto(
                verseKey = v.verseKey,
                surahNumber = v.surahNumber,
                ayahNumber = v.ayahNumber,
                timestampFromMs = v.timestampFromMs,
                timestampToMs = v.timestampToMs,
                segments = v.segments.map { seg ->
                    listOf(seg.wordPositionFrom.toLong(), seg.wordPositionTo.toLong(), seg.startMs, seg.endMs)
                },
            )
        }
        return adapter.toJson(dto)
    }

    private fun decodeTimestamps(json: String): List<VerseTimestamp> {
        return runCatching {
            adapter.fromJson(json).orEmpty().map { v ->
                VerseTimestamp(
                    verseKey = v.verseKey,
                    surahNumber = v.surahNumber,
                    ayahNumber = v.ayahNumber,
                    timestampFromMs = v.timestampFromMs,
                    timestampToMs = v.timestampToMs,
                    segments = v.segments.mapNotNull { s ->
                        if (s.size == 4) {
                            WordTimestampSegment(s[0].toInt(), s[1].toInt(), s[2], s[3])
                        } else null
                    },
                )
            }
        }.getOrDefault(emptyList())
    }
}
