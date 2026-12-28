package com.example.data.audio

import com.example.data.AyahData
import com.example.data.QuranWord
import com.example.data.WordCategory
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class VersesByChapterResponse(
    @param:Json(name = "verses") val verses: List<VerseDto> = emptyList(),
    @param:Json(name = "pagination") val pagination: PaginationDto? = null,
)

@JsonClass(generateAdapter = true)
data class PaginationDto(
    @param:Json(name = "current_page") val currentPage: Int = 1,
    @param:Json(name = "next_page") val nextPage: Int? = null,
    @param:Json(name = "total_pages") val totalPages: Int = 1,
)

@JsonClass(generateAdapter = true)
data class VerseDto(
    @param:Json(name = "verse_number") val verseNumber: Int = 0,
    @param:Json(name = "verse_key") val verseKey: String = "",
    @param:Json(name = "words") val words: List<WordDto> = emptyList(),
    @param:Json(name = "translations") val translations: List<TranslationDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class WordDto(
    @param:Json(name = "position") val position: Int = 0,
    @param:Json(name = "char_type_name") val charTypeName: String = "word",
    @param:Json(name = "text_uthmani") val textUthmani: String? = null,
    @param:Json(name = "text") val text: String? = null,
    @param:Json(name = "translation") val translation: WordTextDto? = null,
    @param:Json(name = "transliteration") val transliteration: WordTextDto? = null,
)

@JsonClass(generateAdapter = true)
data class WordTextDto(
    @param:Json(name = "text") val text: String? = null,
)

@JsonClass(generateAdapter = true)
data class TranslationDto(
    @param:Json(name = "id") val id: Int = 0,
    @param:Json(name = "text") val text: String = "",
)

@JsonClass(generateAdapter = true)
data class SerializableAyahCache(
    val number: Int,
    val translation: String,
    val words: List<SerializableWordCache>,
)

@JsonClass(generateAdapter = true)
data class SerializableWordCache(
    val arabic: String,
    val turkish: String,
    val root: String,
    val category: String,
    val hint: String,
)

interface QuranContentService {
    @GET("verses/by_chapter/{chapterNumber}")
    suspend fun getVersesByChapter(
        @Path("chapterNumber") chapterNumber: Int,
        @Query("language") language: String = "tr",
        @Query("words") words: Boolean = true,
        @Query("word_fields") wordFields: String = "text_uthmani,location",
        @Query("translations") translations: String = "77", // Diyanet İşleri Meali
        @Query("per_page") perPage: Int = 50,
        @Query("page") page: Int = 1,
    ): VersesByChapterResponse
}

object QuranContentApi {
    private const val BASE_URL = "https://api.quran.com/api/v4/"
    private val htmlTagRegex = Regex("<sup[^>]*>.*?</sup>|<[^>]+>")

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    val service: QuranContentService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(QuranContentService::class.java)
    }

    private val cacheListType = Types.newParameterizedType(List::class.java, SerializableAyahCache::class.java)
    private val cacheAdapter by lazy { moshi.adapter<List<SerializableAyahCache>>(cacheListType) }

    suspend fun fetchFullSurah(surahNumber: Int): List<AyahData> {
        val collected = mutableListOf<AyahData>()
        var page = 1
        var hasMore = true
        while (hasMore && page <= 10) {
            val response = service.getVersesByChapter(chapterNumber = surahNumber, page = page)
            response.verses.forEach { verse ->
                val cleanMeal = verse.translations.firstOrNull()?.text
                    ?.replace(htmlTagRegex, "")
                    ?.replace(Regex("\\s+"), " ")
                    ?.trim()
                    .orEmpty()
                val mappedWords = verse.words
                    .filter { it.charTypeName == "word" }
                    .mapNotNull { w ->
                        val ar = (w.textUthmani ?: w.text)?.trim().orEmpty()
                        if (ar.isEmpty()) return@mapNotNull null
                        val tr = w.translation?.text?.trim().orEmpty().ifEmpty { "—" }
                        val translit = w.transliteration?.text?.trim().orEmpty().ifEmpty { "kelime" }
                        val category = classifyCategory(ar, tr)
                        val guessedRoot = lookupCommonRoot(ar)
                        QuranWord(
                            arabic = ar,
                            turkish = tr,
                            root = guessedRoot,
                            category = category,
                            hint = translit,
                        )
                    }
                if (mappedWords.isNotEmpty()) {
                    collected.add(
                        AyahData(
                            number = verse.verseNumber,
                            translation = cleanMeal.ifEmpty { "Meal yüklenemedi." },
                            words = mappedWords,
                        )
                    )
                }
            }
            val nextPage = response.pagination?.nextPage
            if (nextPage != null && nextPage > page) {
                page = nextPage
            } else {
                hasMore = false
            }
        }
        return collected
    }

    fun encodeCacheJson(ayahs: List<AyahData>): String {
        val dto = ayahs.map { a ->
            SerializableAyahCache(
                number = a.number,
                translation = a.translation,
                words = a.words.map { w ->
                    SerializableWordCache(
                        arabic = w.arabic,
                        turkish = w.turkish,
                        root = w.root,
                        category = w.category.name,
                        hint = w.hint,
                    )
                },
            )
        }
        return cacheAdapter.toJson(dto)
    }

    fun decodeCacheJson(json: String): List<AyahData> {
        return runCatching {
            cacheAdapter.fromJson(json).orEmpty().map { a ->
                AyahData(
                    number = a.number,
                    translation = a.translation,
                    words = a.words.map { w ->
                        QuranWord(
                            arabic = w.arabic,
                            turkish = w.turkish,
                            root = w.root,
                            category = WordCategory.entries.firstOrNull { it.name == w.category } ?: WordCategory.ISIM,
                            hint = w.hint,
                        )
                    },
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun stripDiacritics(input: String): String =
        input.replace(Regex("[\u064B-\u065F\u0670\u06D6-\u06ED]"), "")

    private val particleExact = setOf(
        "في", "من", "الى", "إلى", "على", "عن", "ان", "إن", "أن", "انّ", "لا", "ما", "لم", "لن",
        "قد", "بل", "ثم", "او", "أو", "ام", "أم", "هو", "هي", "هم", "انت", "أنت", "انتم", "أنتم",
        "انا", "أنا", "نحن", "الذي", "الذين", "التي", "هذا", "هذه", "ذلك", "تلك", "اذا", "إذا",
        "اذ", "إذ", "حتى", "مع", "عند", "بين", "كل", "الا", "إلا", "لكن", "يا", "هل", "كيف",
    )

    private val commonRoots = mapOf(
        "الله" to "أ ل ه", "لله" to "أ ل ه", "بالله" to "أ ل ه", "والله" to "أ ل ه", "اله" to "أ ل ه",
        "رب" to "ر ب ب", "ربك" to "ر ب ب", "ربهم" to "ر ب ب", "ربنا" to "ر ب ب", "برب" to "ر ب ب",
        "الرحمن" to "ر ح م", "الرحيم" to "ر ح م", "رحمة" to "ر ح م",
        "قال" to "ق و ل", "قالوا" to "ق و ل", "قل" to "ق و ل", "يقول" to "ق و ل",
        "امنوا" to "أ م ن", "آمنوا" to "أ م ن", "مؤمنين" to "أ م ن", "المؤمنون" to "أ م ن", "ايمان" to "أ م ن",
        "علم" to "ع ل م", "يعلم" to "ع ل م", "العالمين" to "ع ل م", "عليم" to "ع ل م", "اعلم" to "ع ل م",
        "يوم" to "ي و م", "اليوم" to "ي و م", "دين" to "د ي ن", "الدين" to "د ي ن",
        "كتاب" to "ك ت ب", "الكتاب" to "ك ت ب", "كتب" to "ك ت ب",
        "ناس" to "ن و س", "الناس" to "ن و س", "الانسان" to "أ ن س", "الإنسان" to "أ ن س",
        "خلق" to "خ ل ق", "السماوات" to "س م و", "السماء" to "س م و", "الارض" to "أ ر ض", "الأرض" to "أ ر ض",
        "عملوا" to "ع م ل", "الصالحات" to "ص ل ح", "صلح" to "ص ل ح",
        "نار" to "ن و ر", "النار" to "ن و ر", "جنة" to "ج ن ن", "جنات" to "ج ن ن",
        "حق" to "ح ق ق", "الحق" to "ح ق ق", "صبر" to "ص ب ر", "الصبر" to "ص ب ر",
        "حمد" to "ح م د", "الحمد" to "ح م د", "سبح" to "س ب ح", "غفور" to "غ ف ر", "استغفر" to "غ ف ر",
        "صلاة" to "ص ل و", "الصلاة" to "ص ل و", "زكاة" to "ز ك و", "قلب" to "ق ل ب", "قلوبهم" to "ق ل ب",
        "كفروا" to "ك ف ر", "الكافرين" to "ك ف ر", "الكافرون" to "ك ف ر",
        "شر" to "ش ر ر", "خير" to "خ ي ر", "نصر" to "ن ص ر", "هدى" to "ه د ي", "الهدى" to "ه د ي",
    )

    private fun lookupCommonRoot(arabic: String): String {
        val bare = stripDiacritics(arabic).trim()
        commonRoots[bare]?.let { return it }
        val withoutWaFa = bare.removePrefix("و").removePrefix("ف").removePrefix("ب").removePrefix("ل")
        commonRoots[withoutWaFa]?.let { return it }
        return "—"
    }

    private fun classifyCategory(arabic: String, turkish: String): WordCategory {
        val bare = stripDiacritics(arabic).trim()
        val bareNoPrefix = bare.removePrefix("و").removePrefix("ف")
        val trLower = turkish.lowercase()

        if (bare in particleExact || bareNoPrefix in particleExact) return WordCategory.EDAT
        if (trLower.contains("şüphesiz") || trLower.contains("ancak") || trLower.contains("eğer") ||
            trLower.contains("zaman") || trLower.contains("değil") || trLower == "ve" || trLower == "o" ||
            trLower == "ey" || trLower == "ki" || trLower == "içinde" || trLower == "üzerine"
        ) return WordCategory.EDAT

        if (trLower.endsWith("ler") || trLower.endsWith("lar")) {
            if (trLower.contains("edenler") || trLower.contains("yapanlar") || trLower.contains("olanlar")) {
                return WordCategory.SIFAT
            }
        }
        if (trLower.endsWith("dık") || trLower.endsWith("dik") || trLower.endsWith("dı") ||
            trLower.endsWith("di") || trLower.endsWith("du") || trLower.endsWith("dü") ||
            trLower.endsWith("tu") || trLower.endsWith("tü") || trLower.endsWith("ir") ||
            trLower.endsWith("ır") || trLower.endsWith("ur") || trLower.endsWith("ür") ||
            trLower.endsWith("er") || trLower.endsWith("ar") || trLower.endsWith("yor") ||
            trLower.contains("de ki") || trLower.contains("dedi") || trLower.contains("kıl")
        ) {
            if (bare.startsWith("ال")) return WordCategory.ISIM
            return WordCategory.FIIL
        }
        if (bare.startsWith("ال") && (bare.endsWith("يم") || bare.endsWith("ير") || bare.endsWith("ان") || bare.endsWith("ون"))) {
            return WordCategory.SIFAT
        }
        if (trLower.contains("büyük") || trLower.contains("güzel") || trLower.contains("doğru") ||
            trLower.contains("merhamet") || trLower.contains("yüce") || trLower.contains("alim") ||
            trLower.contains("hakim") || trLower.contains("azim") || trLower.contains("kerim")
        ) return WordCategory.SIFAT

        return WordCategory.ISIM
    }
}
