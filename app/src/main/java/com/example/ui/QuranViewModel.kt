package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.AudioPlaybackState
import com.example.data.AyahAnnotation
import com.example.data.AyahData
import com.example.data.AyahHighlight
import com.example.data.CachedAudioInfo
import com.example.data.DEFAULT_RECITERS
import com.example.data.RootEntry
import com.example.data.SurahCatalog
import com.example.data.SurahFilter
import com.example.data.SurahInfo
import com.example.data.WordCategory
import com.example.data.WordReviewCard
import com.example.data.audio.OfflineAudioManager
import com.example.data.audio.QuranContentApi
import com.example.data.audio.RecitationController
import com.example.data.local.ProgressRepository
import com.example.data.local.QuranDatabase
import com.example.data.local.WordReviewEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MainUiState(
    val activeTab: AppTab = AppTab.READER,
    val activeSurahNumber: Int = 1,
    val lastReadAyahNumber: Int = 1,
    val searchQuery: String = "",
    val surahFilter: SurahFilter = SurahFilter.ALL,
    val rootSearchQuery: String = "",
    val hideMeanings: Boolean = false,
    val peekedWordKeys: Set<String> = emptySet(),
    val highlightedCategory: WordCategory? = null,
    val completedSurahs: Set<Int> = emptySet(),
    val audio: AudioPlaybackState = AudioPlaybackState(),
    val jumpToAyahNumber: Int? = null,
    // Module 1: Cached full 114-surah word packs
    val cachedAyahsBySurah: Map<Int, List<AyahData>> = emptyMap(),
    val loadingWordPackSurahs: Set<Int> = emptySet(),
    val wordPackErrors: Map<Int, Boolean> = emptyMap(),
    // Module 2: Offline audio cache
    val cachedAudio: Map<String, CachedAudioInfo> = emptyMap(),
    val audioDownloadProgress: Map<String, Int> = emptyMap(),
    val audioDownloadErrors: Set<String> = emptySet(),
    // Module 3: Notes & Bookmarks
    val annotations: Map<String, AyahAnnotation> = emptyMap(),
    // Module 4: Spaced Repetition / Quiz
    val wordReviews: Map<String, WordReviewEntity> = emptyMap(),
    val dailyStreak: Int = 0,
) {
    val allSurahsResolved: List<SurahInfo>
        get() = SurahCatalog.allSurahs.map { base ->
            if (base.hasWordPack) base
            else {
                val cached = cachedAyahsBySurah[base.number]
                if (!cached.isNullOrEmpty()) base.copy(ayahs = cached) else base
            }
        }

    val activeSurah: SurahInfo
        get() = allSurahsResolved.firstOrNull { it.number == activeSurahNumber } ?: SurahCatalog.allSurahs.first()

    val isActiveSurahFromCache: Boolean
        get() = !SurahCatalog.getSurah(activeSurahNumber).hasWordPack &&
            !cachedAyahsBySurah[activeSurahNumber].isNullOrEmpty()

    val completedPercent: Int
        get() = ((completedSurahs.size.toFloat() / 114f) * 100f).toInt().coerceIn(0, 100)

    val filteredSurahs: List<SurahInfo>
        get() {
            val q = searchQuery.trim().lowercase()
            return allSurahsResolved.filter { surah ->
                val hasOfflineAudio = cachedAudio.values.any { it.surahNumber == surah.number }
                val matchesFilter = when (surahFilter) {
                    SurahFilter.ALL -> true
                    SurahFilter.WITH_WORDS -> surah.hasWordPack
                    SurahFilter.OFFLINE_READY -> surah.hasWordPack || hasOfflineAudio
                    SurahFilter.COMPLETED -> surah.number in completedSurahs
                }
                if (!matchesFilter) return@filter false
                if (q.isEmpty()) return@filter true

                surah.name.lowercase().contains(q) ||
                    surah.arabicName.contains(q) ||
                    surah.number.toString() == q ||
                    surah.revelationPlace.lowercase().contains(q) ||
                    surah.ayahs.any { ayah ->
                        ayah.translation.lowercase().contains(q) ||
                            ayah.words.any { w ->
                                w.arabic.contains(q) ||
                                    w.turkish.lowercase().contains(q) ||
                                    w.root.contains(q)
                            }
                    }
            }
        }

    val filteredRoots: List<RootEntry>
        get() {
            val q = rootSearchQuery.trim().lowercase()
            if (q.isEmpty()) return SurahCatalog.rootIndex
            return SurahCatalog.rootIndex.filter { entry ->
                entry.root.contains(q) ||
                    entry.root.replace(" ", "").contains(q.replace(" ", "")) ||
                    entry.occurrences.any { occ ->
                        occ.word.turkish.lowercase().contains(q) ||
                            occ.word.arabic.contains(q) ||
                            occ.surahName.lowercase().contains(q)
                    }
            }
        }

    val reviewCards: List<WordReviewCard>
        get() {
            val cards = mutableListOf<WordReviewCard>()
            val seenArabic = mutableSetOf<String>()
            allSurahsResolved.filter { it.hasWordPack }.forEach { surah ->
                surah.ayahs.forEach { ayah ->
                    ayah.words.forEachIndexed { idx, word ->
                        // Keep unique Arabic word forms for cleaner quiz decks
                        if (word.turkish.isNotBlank() && word.turkish != "—" && seenArabic.add(word.arabic)) {
                            val key = "${surah.number}:${ayah.number}:$idx"
                            val rev = wordReviews[key]
                            cards.add(
                                WordReviewCard(
                                    wordKey = key,
                                    surahNumber = surah.number,
                                    ayahNumber = ayah.number,
                                    wordIndex = idx,
                                    arabic = word.arabic,
                                    turkish = word.turkish,
                                    root = word.root,
                                    category = word.category,
                                    hint = word.hint,
                                    repetitions = rev?.repetitions ?: 0,
                                    intervalDays = rev?.intervalDays ?: 0,
                                    easeFactor = rev?.easeFactor ?: 2.5f,
                                    nextReviewMillis = rev?.nextReviewMillis ?: 0L,
                                    correctCount = rev?.correctCount ?: 0,
                                    wrongCount = rev?.wrongCount ?: 0,
                                )
                            )
                        }
                    }
                }
            }
            return cards
        }

    val dueReviewCardsCount: Int
        get() {
            val now = System.currentTimeMillis()
            return reviewCards.count { it.nextReviewMillis <= now }
        }

    val quizAccuracyPercent: Int
        get() {
            val totalCorrect = wordReviews.values.sumOf { it.correctCount }
            val totalWrong = wordReviews.values.sumOf { it.wrongCount }
            val total = totalCorrect + totalWrong
            return if (total == 0) 0 else ((totalCorrect * 100f) / total).toInt().coerceIn(0, 100)
        }
}

class QuranViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProgressRepository(
        QuranDatabase.getInstance(application).progressDao()
    )
    private val offlineAudioManager = OfflineAudioManager(application, repository)
    private val recitationController = RecitationController(application, offlineAudioManager)

    private val localState = MutableStateFlow(LocalUiState())
    private val decodedCache = mutableMapOf<Int, Pair<String, List<AyahData>>>()

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<MainUiState> = combine(
        listOf(
            localState,
            repository.completedSurahs,
            recitationController.state,
            repository.cachedSurahWords,
            repository.cachedAudio,
            repository.annotations,
            repository.wordReviews,
            repository.settings,
        )
    ) { values ->
        val local = values[0] as LocalUiState
        val completed = values[1] as Set<Int>
        val audio = values[2] as AudioPlaybackState
        val cachedWordsEntities = values[3] as Map<Int, com.example.data.local.CachedSurahWordsEntity>
        val cachedAudio = values[4] as Map<String, CachedAudioInfo>
        val annotations = values[5] as Map<String, AyahAnnotation>
        val reviews = values[6] as Map<String, WordReviewEntity>
        val settings = values[7] as Map<String, String>

        val decodedMap = cachedWordsEntities.mapValues { (surahNo, entity) ->
            val prev = decodedCache[surahNo]
            if (prev != null && prev.first == entity.jsonPayload) {
                prev.second
            } else {
                val parsed = QuranContentApi.decodeCacheJson(entity.jsonPayload)
                decodedCache[surahNo] = entity.jsonPayload to parsed
                parsed
            }
        }
        val streak = settings[ProgressRepository.KEY_DAILY_STREAK]?.toIntOrNull() ?: 0

        MainUiState(
            activeTab = local.activeTab,
            activeSurahNumber = local.activeSurahNumber,
            lastReadAyahNumber = local.lastReadAyahNumber,
            searchQuery = local.searchQuery,
            surahFilter = local.surahFilter,
            rootSearchQuery = local.rootSearchQuery,
            hideMeanings = local.hideMeanings,
            peekedWordKeys = local.peekedWordKeys,
            highlightedCategory = local.highlightedCategory,
            completedSurahs = completed,
            audio = audio,
            jumpToAyahNumber = local.jumpToAyahNumber,
            cachedAyahsBySurah = decodedMap,
            loadingWordPackSurahs = local.loadingWordPackSurahs,
            wordPackErrors = local.wordPackErrors,
            cachedAudio = cachedAudio,
            audioDownloadProgress = local.audioDownloadProgress,
            audioDownloadErrors = local.audioDownloadErrors,
            annotations = annotations,
            wordReviews = reviews,
            dailyStreak = streak,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MainUiState(),
    )

    init {
        viewModelScope.launch {
            val saved = repository.settings.first()
            val lastSurah = saved[ProgressRepository.KEY_LAST_SURAH]?.toIntOrNull()?.coerceIn(1, 114) ?: 1
            val lastAyah = saved[ProgressRepository.KEY_LAST_AYAH]?.toIntOrNull()?.coerceAtLeast(1) ?: 1
            val hideMeanings = saved[ProgressRepository.KEY_HIDE_MEANINGS]?.toBooleanStrictOrNull() ?: false
            val reciterId = saved[ProgressRepository.KEY_RECITER_ID]?.toIntOrNull()
                ?.takeIf { id -> DEFAULT_RECITERS.any { it.id == id } }
                ?: DEFAULT_RECITERS.first().id
            val speed = saved[ProgressRepository.KEY_PLAYBACK_SPEED]?.toFloatOrNull() ?: 1.0f
            val repeatAyah = saved[ProgressRepository.KEY_REPEAT_AYAH]?.toBooleanStrictOrNull() ?: false

            localState.update {
                it.copy(
                    activeSurahNumber = lastSurah,
                    lastReadAyahNumber = lastAyah,
                    hideMeanings = hideMeanings,
                )
            }
            recitationController.applyInitialPreferences(reciterId, speed, repeatAyah)
        }
    }

    fun selectTab(tab: AppTab) {
        localState.update { it.copy(activeTab = tab) }
    }

    fun selectSurah(surahNumber: Int, navigateToReader: Boolean = true, ayahNumber: Int? = null) {
        val clamped = surahNumber.coerceIn(1, 114)
        val savedAyah = ayahNumber ?: 1
        localState.update {
            it.copy(
                activeSurahNumber = clamped,
                lastReadAyahNumber = savedAyah,
                activeTab = if (navigateToReader) AppTab.READER else it.activeTab,
                peekedWordKeys = emptySet(),
                jumpToAyahNumber = ayahNumber,
            )
        }
        viewModelScope.launch {
            repository.setSetting(ProgressRepository.KEY_LAST_SURAH, clamped.toString())
            repository.setSetting(ProgressRepository.KEY_LAST_AYAH, savedAyah.toString())
        }
    }

    fun consumeJumpToAyah() {
        localState.update { it.copy(jumpToAyahNumber = null) }
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun updateSurahFilter(filter: SurahFilter) {
        localState.update { it.copy(surahFilter = filter) }
    }

    fun updateRootSearchQuery(query: String) {
        localState.update { it.copy(rootSearchQuery = query) }
    }

    fun toggleHideMeanings() {
        val newValue = !localState.value.hideMeanings
        localState.update {
            it.copy(hideMeanings = newValue, peekedWordKeys = emptySet())
        }
        viewModelScope.launch {
            repository.setSetting(ProgressRepository.KEY_HIDE_MEANINGS, newValue.toString())
        }
    }

    fun togglePeekWord(surahNumber: Int, ayahNumber: Int, wordIndex: Int) {
        val key = "$surahNumber:$ayahNumber:$wordIndex"
        localState.update { st ->
            val updated = if (key in st.peekedWordKeys) st.peekedWordKeys - key else st.peekedWordKeys + key
            st.copy(peekedWordKeys = updated)
        }
    }

    fun toggleCategoryHighlight(category: WordCategory) {
        localState.update { st ->
            st.copy(highlightedCategory = if (st.highlightedCategory == category) null else category)
        }
    }

    fun toggleSurahCompleted(surahNumber: Int) {
        val isDone = surahNumber in uiState.value.completedSurahs
        viewModelScope.launch {
            repository.toggleSurahCompleted(surahNumber, isDone)
        }
    }

    // Module 1: Fetch & cache full 114-surah word-by-word pack
    fun fetchWordPackForSurah(surahNumber: Int) {
        if (surahNumber in localState.value.loadingWordPackSurahs) return
        localState.update {
            it.copy(
                loadingWordPackSurahs = it.loadingWordPackSurahs + surahNumber,
                wordPackErrors = it.wordPackErrors - surahNumber,
            )
        }
        viewModelScope.launch {
            try {
                val ayahs = withContext(Dispatchers.IO) {
                    QuranContentApi.fetchFullSurah(surahNumber)
                }
                if (ayahs.isEmpty()) error("Empty verses")
                val json = withContext(Dispatchers.IO) { QuranContentApi.encodeCacheJson(ayahs) }
                repository.saveCachedSurahWords(surahNumber, json)
                localState.update {
                    it.copy(loadingWordPackSurahs = it.loadingWordPackSurahs - surahNumber)
                }
            } catch (e: Exception) {
                localState.update {
                    it.copy(
                        loadingWordPackSurahs = it.loadingWordPackSurahs - surahNumber,
                        wordPackErrors = it.wordPackErrors + (surahNumber to true),
                    )
                }
            }
        }
    }

    // Module 2: Offline MP3 audio download & deletion
    fun downloadSurahAudioOffline(surahNumber: Int) {
        val reciterId = uiState.value.audio.reciterId
        val key = "${reciterId}_$surahNumber"
        if (key in localState.value.audioDownloadProgress) return

        localState.update {
            it.copy(
                audioDownloadProgress = it.audioDownloadProgress + (key to 0),
                audioDownloadErrors = it.audioDownloadErrors - key,
            )
        }
        viewModelScope.launch {
            try {
                offlineAudioManager.downloadSurahAudio(
                    reciterId = reciterId,
                    surahNumber = surahNumber,
                    onProgress = { pct ->
                        localState.update { st ->
                            st.copy(audioDownloadProgress = st.audioDownloadProgress + (key to pct))
                        }
                    },
                )
                recitationController.invalidateCache(reciterId, surahNumber)
                localState.update {
                    it.copy(audioDownloadProgress = it.audioDownloadProgress - key)
                }
            } catch (e: Exception) {
                localState.update {
                    it.copy(
                        audioDownloadProgress = it.audioDownloadProgress - key,
                        audioDownloadErrors = it.audioDownloadErrors + key,
                    )
                }
            }
        }
    }

    fun deleteOfflineAudio(surahNumber: Int) {
        val reciterId = uiState.value.audio.reciterId
        viewModelScope.launch {
            offlineAudioManager.deleteOfflineAudio(reciterId, surahNumber)
            recitationController.invalidateCache(reciterId, surahNumber)
        }
    }

    // Module 3: Personal bookmarks, notes, and ayah highlight colors
    fun toggleBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            repository.toggleBookmark(surahNumber, ayahNumber)
        }
    }

    fun saveAyahNote(surahNumber: Int, ayahNumber: Int, noteText: String, highlight: AyahHighlight) {
        viewModelScope.launch {
            repository.saveNoteAndHighlight(surahNumber, ayahNumber, noteText, highlight)
        }
    }

    // Module 4: SM-2 lightweight spaced repetition review tracking
    // quality: 0 = hard/wrong, 1 = good, 2 = easy
    fun recordWordReview(wordKey: String, quality: Int) {
        val existing = uiState.value.wordReviews[wordKey]
        val prevReps = existing?.repetitions ?: 0
        val prevInterval = existing?.intervalDays ?: 0
        val prevEase = existing?.easeFactor ?: 2.5f
        val prevCorrect = existing?.correctCount ?: 0
        val prevWrong = existing?.wrongCount ?: 0

        val (newReps, newInterval, newEase) = when (quality) {
            0 -> Triple(0, 0, (prevEase - 0.2f).coerceAtLeast(1.3f))
            1 -> {
                val interval = when (prevReps) {
                    0 -> 1
                    1 -> 3
                    else -> (prevInterval * prevEase).toInt().coerceAtLeast(3)
                }
                Triple(prevReps + 1, interval, prevEase)
            }
            else -> {
                val interval = when (prevReps) {
                    0 -> 3
                    1 -> 6
                    else -> (prevInterval * prevEase * 1.25f).toInt().coerceAtLeast(6)
                }
                Triple(prevReps + 1, interval, (prevEase + 0.15f).coerceAtMost(3.0f))
            }
        }

        val now = System.currentTimeMillis()
        val nextReview = if (newInterval == 0) {
            now + 10 * 60 * 1000L // Retry in 10 minutes
        } else {
            now + newInterval * 24L * 60L * 60L * 1000L
        }

        val entity = WordReviewEntity(
            wordKey = wordKey,
            repetitions = newReps,
            intervalDays = newInterval,
            easeFactor = newEase,
            nextReviewMillis = nextReview,
            correctCount = prevCorrect + if (quality > 0) 1 else 0,
            wrongCount = prevWrong + if (quality == 0) 1 else 0,
        )

        viewModelScope.launch {
            repository.saveWordReview(entity)
            updateDailyStreak()
        }
    }

    fun resetWordReviews() {
        viewModelScope.launch { repository.resetAllWordReviews() }
    }

    private suspend fun updateDailyStreak() {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val today = fmt.format(Date())
        val yesterday = fmt.format(Date(System.currentTimeMillis() - 24L * 60L * 60L * 1000L))
        val settings = repository.settings.first()
        val lastDate = settings[ProgressRepository.KEY_LAST_STUDY_DATE]
        if (lastDate == today) return
        val prevStreak = settings[ProgressRepository.KEY_DAILY_STREAK]?.toIntOrNull() ?: 0
        val newStreak = if (lastDate == yesterday) prevStreak + 1 else 1
        repository.setSetting(ProgressRepository.KEY_LAST_STUDY_DATE, today)
        repository.setSetting(ProgressRepository.KEY_DAILY_STREAK, newStreak.toString())
    }

    // Audio recitation actions
    fun playSurahAudio(surahNumber: Int) {
        rememberLastPosition(surahNumber, 1)
        recitationController.playSurah(surahNumber)
    }

    fun playAyahAudio(surahNumber: Int, ayahNumber: Int) {
        rememberLastPosition(surahNumber, ayahNumber)
        recitationController.playAyah(surahNumber, ayahNumber)
    }

    fun onWordTapped(surahNumber: Int, ayahNumber: Int, wordIndex: Int) {
        rememberLastPosition(surahNumber, ayahNumber)
        val state = uiState.value
        if (state.hideMeanings) {
            togglePeekWord(surahNumber, ayahNumber, wordIndex)
        }
        if (state.audio.isActive && state.audio.surahNumber == surahNumber) {
            recitationController.seekToWord(surahNumber, ayahNumber, wordIndex)
        }
    }

    private fun rememberLastPosition(surahNumber: Int, ayahNumber: Int) {
        localState.update { it.copy(lastReadAyahNumber = ayahNumber) }
        viewModelScope.launch {
            repository.setSetting(ProgressRepository.KEY_LAST_SURAH, surahNumber.toString())
            repository.setSetting(ProgressRepository.KEY_LAST_AYAH, ayahNumber.toString())
        }
    }

    fun togglePlayPause() = recitationController.togglePlayPause()

    fun seekToMs(ms: Long) = recitationController.seekToMs(ms)

    fun prevAyah() = recitationController.jumpAyahRelative(-1)

    fun nextAyah() = recitationController.jumpAyahRelative(+1)

    fun stopAudio() = recitationController.stop()

    fun retryAudio() = recitationController.retry()

    fun cyclePlaybackSpeed() {
        val current = uiState.value.audio.playbackSpeed
        val next = when {
            current < 0.9f -> 1.0f
            current < 1.15f -> 1.25f
            else -> 0.75f
        }
        recitationController.setSpeed(next)
        viewModelScope.launch {
            repository.setSetting(ProgressRepository.KEY_PLAYBACK_SPEED, next.toString())
        }
    }

    fun toggleRepeatAyah() {
        val next = !uiState.value.audio.repeatAyah
        recitationController.setRepeatAyah(next)
        viewModelScope.launch {
            repository.setSetting(ProgressRepository.KEY_REPEAT_AYAH, next.toString())
        }
    }

    fun selectReciter(reciterId: Int) {
        recitationController.setReciter(reciterId)
        viewModelScope.launch {
            repository.setSetting(ProgressRepository.KEY_RECITER_ID, reciterId.toString())
        }
    }

    override fun onCleared() {
        super.onCleared()
        recitationController.release()
    }

    private data class LocalUiState(
        val activeTab: AppTab = AppTab.READER,
        val activeSurahNumber: Int = 1,
        val lastReadAyahNumber: Int = 1,
        val searchQuery: String = "",
        val surahFilter: SurahFilter = SurahFilter.ALL,
        val rootSearchQuery: String = "",
        val hideMeanings: Boolean = false,
        val peekedWordKeys: Set<String> = emptySet(),
        val highlightedCategory: WordCategory? = null,
        val jumpToAyahNumber: Int? = null,
        val loadingWordPackSurahs: Set<Int> = emptySet(),
        val wordPackErrors: Map<Int, Boolean> = emptyMap(),
        val audioDownloadProgress: Map<String, Int> = emptyMap(),
        val audioDownloadErrors: Set<String> = emptySet(),
    )
}
