package com.example.data.audio

import com.example.data.ChapterAudioData
import com.example.data.VerseTimestamp
import com.example.data.WordTimestampSegment
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class ChapterAudioResponse(
    @param:Json(name = "audio_file") val audioFile: AudioFileDto? = null,
)

@JsonClass(generateAdapter = true)
data class AudioFileDto(
    @param:Json(name = "chapter_id") val chapterId: Int? = null,
    @param:Json(name = "audio_url") val audioUrl: String? = null,
    @param:Json(name = "timestamps") val timestamps: List<VerseTimestampDto>? = null,
)

@JsonClass(generateAdapter = true)
data class VerseTimestampDto(
    @param:Json(name = "verse_key") val verseKey: String? = null,
    @param:Json(name = "timestamp_from") val timestampFrom: Long? = null,
    @param:Json(name = "timestamp_to") val timestampTo: Long? = null,
    @param:Json(name = "segments") val segments: List<List<Double>>? = null,
)

interface QuranRecitationService {
    @GET("chapter_recitations/{reciterId}/{chapterNumber}")
    suspend fun getChapterRecitation(
        @Path("reciterId") reciterId: Int,
        @Path("chapterNumber") chapterNumber: Int,
        @Query("segments") segments: Boolean = true,
    ): ChapterAudioResponse
}

object QuranRecitationApi {
    private const val BASE_URL = "https://api.quran.com/api/v4/"

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val service: QuranRecitationService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(QuranRecitationService::class.java)
    }

    fun normalizeAudioUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        return when {
            trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("http://") -> trimmed.replaceFirst("http://", "https://")
            trimmed.startsWith("//") -> "https:$trimmed"
            else -> "https://verses.quran.foundation/${trimmed.trimStart('/')}"
        }
    }

    fun mapToDomain(reciterId: Int, surahNumber: Int, response: ChapterAudioResponse): ChapterAudioData {
        val dto = response.audioFile ?: error("Empty audio_file payload")
        val rawUrl = dto.audioUrl ?: error("Missing audio_url")
        val normalizedUrl = normalizeAudioUrl(rawUrl)

        val verses = dto.timestamps.orEmpty().mapNotNull { ts ->
            val key = ts.verseKey ?: return@mapNotNull null
            val parts = key.split(":")
            val sNum = parts.getOrNull(0)?.toIntOrNull() ?: surahNumber
            val aNum = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
            val from = ts.timestampFrom ?: 0L
            val to = ts.timestampTo ?: from
            val parsedSegments = ts.segments.orEmpty().mapNotNull { seg ->
                when (seg.size) {
                    // [word_pos (1-indexed), start_ms, end_ms]
                    3 -> {
                        val pos = seg[0].toInt()
                        val start = seg[1].toLong()
                        val end = seg[2].toLong()
                        if (pos >= 1 && end >= start) WordTimestampSegment(pos, pos, start, end) else null
                    }
                    // [word_from, word_to, start_ms, end_ms]
                    4 -> {
                        val posFrom = seg[0].toInt()
                        val posTo = seg[1].toInt()
                        val start = seg[2].toLong()
                        val end = seg[3].toLong()
                        if (posFrom >= 1 && end >= start) WordTimestampSegment(posFrom, posTo, start, end) else null
                    }
                    else -> null
                }
            }.sortedBy { it.startMs }

            VerseTimestamp(
                verseKey = key,
                surahNumber = sNum,
                ayahNumber = aNum,
                timestampFromMs = from,
                timestampToMs = to,
                segments = parsedSegments,
            )
        }.sortedBy { it.ayahNumber }

        val durationMs = verses.maxOfOrNull { it.timestampToMs } ?: 0L
        return ChapterAudioData(
            reciterId = reciterId,
            surahNumber = surahNumber,
            audioUrl = normalizedUrl,
            durationMs = durationMs,
            verseTimestamps = verses,
        )
    }
}
