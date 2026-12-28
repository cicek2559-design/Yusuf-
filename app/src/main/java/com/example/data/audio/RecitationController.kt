package com.example.data.audio

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.R
import com.example.data.AudioPlaybackState
import com.example.data.ChapterAudioData
import com.example.data.PlaybackStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

class RecitationController(
    context: Context,
    private val offlineAudioManager: OfflineAudioManager,
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val chapterCache = mutableMapOf<Pair<Int, Int>, ChapterAudioData>()
    private var currentChapter: ChapterAudioData? = null
    private var player: ExoPlayer? = null
    private var syncJob: Job? = null
    private var fetchJob: Job? = null

    private fun ensurePlayer(): ExoPlayer {
        player?.let { return it }
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        return ExoPlayer.Builder(appContext)
            .setAudioAttributes(attrs, true)
            .build()
            .also { exo ->
                exo.addListener(playerListener)
                exo.playbackParameters = PlaybackParameters(_state.value.playbackSpeed)
                player = exo
            }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            val current = _state.value
            if (isPlaying) {
                _state.update { it.copy(status = PlaybackStatus.Playing) }
                startSyncLoop()
            } else {
                stopSyncLoop()
                if (current.status is PlaybackStatus.Playing) {
                    _state.update { it.copy(status = PlaybackStatus.Paused) }
                }
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    if (_state.value.isActive) {
                        _state.update { it.copy(status = PlaybackStatus.Loading) }
                    }
                }
                Player.STATE_READY -> {
                    val exo = player ?: return
                    val total = exo.duration.takeIf { it > 0L } ?: currentChapter?.durationMs ?: 0L
                    _state.update {
                        it.copy(
                            durationMs = total,
                            status = if (exo.isPlaying) PlaybackStatus.Playing else PlaybackStatus.Paused,
                        )
                    }
                }
                Player.STATE_ENDED -> {
                    stopSyncLoop()
                    val chapter = currentChapter
                    val st = _state.value
                    if (st.repeatAyah && st.targetAyahNumber != null && chapter != null) {
                        val verse = chapter.findVerse(st.targetAyahNumber)
                        if (verse != null) {
                            player?.seekTo(verse.timestampFromMs)
                            player?.play()
                            return
                        }
                    }
                    _state.update {
                        it.copy(
                            status = PlaybackStatus.Paused,
                            activeWordIndex = null,
                            positionMs = it.durationMs,
                        )
                    }
                }
                Player.STATE_IDLE -> Unit
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            stopSyncLoop()
            val msgRes = if (error.cause is IOException) {
                R.string.audio_error_offline
            } else {
                R.string.audio_error_retry
            }
            _state.update { it.copy(status = PlaybackStatus.Error(msgRes), activeWordIndex = null) }
        }
    }

    fun applyInitialPreferences(reciterId: Int, speed: Float, repeatAyah: Boolean) {
        _state.update {
            it.copy(
                reciterId = reciterId,
                playbackSpeed = speed.coerceIn(0.5f, 1.5f),
                repeatAyah = repeatAyah,
            )
        }
    }

    fun playSurah(surahNumber: Int) {
        val st = _state.value
        val sameTrack = st.surahNumber == surahNumber &&
            st.targetAyahNumber == null &&
            currentChapter?.reciterId == st.reciterId &&
            player != null &&
            st.status !is PlaybackStatus.Error

        if (sameTrack) {
            togglePlayPause()
            return
        }
        loadAndPlay(surahNumber = surahNumber, ayahNumber = null, startWordIndex = null)
    }

    fun playAyah(surahNumber: Int, ayahNumber: Int) {
        val st = _state.value
        val sameAyah = st.surahNumber == surahNumber &&
            st.targetAyahNumber == ayahNumber &&
            currentChapter?.reciterId == st.reciterId &&
            st.status !is PlaybackStatus.Error &&
            player != null

        if (sameAyah) {
            togglePlayPause()
            return
        }
        loadAndPlay(surahNumber = surahNumber, ayahNumber = ayahNumber, startWordIndex = null)
    }

    fun seekToWord(surahNumber: Int, ayahNumber: Int, wordIndex: Int) {
        val chapter = currentChapter
        val exo = player
        if (chapter != null && exo != null &&
            chapter.surahNumber == surahNumber &&
            chapter.reciterId == _state.value.reciterId
        ) {
            val verse = chapter.findVerse(ayahNumber) ?: return
            val targetPos = wordIndex + 1 // API segments are 1-indexed
            val seg = verse.segments.firstOrNull {
                targetPos in it.wordPositionFrom..it.wordPositionTo
            }
            val seekMs = seg?.startMs ?: verse.timestampFromMs
            exo.seekTo(seekMs)
            _state.update {
                it.copy(
                    positionMs = seekMs,
                    activeAyahNumber = ayahNumber,
                    activeWordIndex = wordIndex,
                )
            }
            if (!exo.isPlaying) exo.play()
        } else {
            loadAndPlay(surahNumber = surahNumber, ayahNumber = ayahNumber, startWordIndex = wordIndex)
        }
    }

    private fun loadAndPlay(surahNumber: Int, ayahNumber: Int?, startWordIndex: Int?) {
        fetchJob?.cancel()
        val reciterId = _state.value.reciterId
        _state.update {
            it.copy(
                status = PlaybackStatus.Loading,
                surahNumber = surahNumber,
                targetAyahNumber = ayahNumber,
                activeAyahNumber = ayahNumber ?: 1,
                activeWordIndex = startWordIndex,
            )
        }

        fetchJob = scope.launch {
            try {
                // Prefer locally downloaded MP3 first for instant offline playback with exact word timestamps
                val localChapter = offlineAudioManager.getLocalChapterAudio(reciterId, surahNumber)
                val chapter = localChapter
                    ?: chapterCache[reciterId to surahNumber]
                    ?: withContext(Dispatchers.IO) {
                        val response = QuranRecitationApi.service.getChapterRecitation(
                            reciterId = reciterId,
                            chapterNumber = surahNumber,
                            segments = true,
                        )
                        QuranRecitationApi.mapToDomain(reciterId, surahNumber, response)
                    }
                chapterCache[reciterId to surahNumber] = chapter

                val exo = ensurePlayer()
                val needsMediaReload = currentChapter?.audioUrl != chapter.audioUrl ||
                    exo.mediaItemCount == 0
                currentChapter = chapter

                val verse = ayahNumber?.let { chapter.findVerse(it) }
                val startMs = when {
                    verse != null && startWordIndex != null -> {
                        val pos = startWordIndex + 1
                        verse.segments.firstOrNull { pos in it.wordPositionFrom..it.wordPositionTo }?.startMs
                            ?: verse.timestampFromMs
                    }
                    verse != null -> verse.timestampFromMs
                    else -> 0L
                }

                if (needsMediaReload) {
                    exo.setMediaItem(MediaItem.fromUri(chapter.audioUrl))
                    exo.prepare()
                }
                exo.playbackParameters = PlaybackParameters(_state.value.playbackSpeed)
                exo.seekTo(startMs)
                exo.playWhenReady = true
                _state.update {
                    it.copy(
                        durationMs = chapter.durationMs,
                        positionMs = startMs,
                        activeAyahNumber = ayahNumber ?: chapter.verseTimestamps.firstOrNull()?.ayahNumber ?: 1,
                    )
                }
            } catch (io: IOException) {
                _state.update { it.copy(status = PlaybackStatus.Error(R.string.audio_error_offline)) }
            } catch (e: Exception) {
                _state.update { it.copy(status = PlaybackStatus.Error(R.string.audio_error_retry)) }
            }
        }
    }

    fun togglePlayPause() {
        val exo = player ?: return
        if (exo.playbackState == Player.STATE_ENDED) {
            val chapter = currentChapter
            val targetAyah = _state.value.targetAyahNumber
            val restartMs = targetAyah?.let { chapter?.findVerse(it)?.timestampFromMs } ?: 0L
            exo.seekTo(restartMs)
            exo.play()
        } else if (exo.isPlaying) {
            exo.pause()
        } else {
            exo.play()
        }
    }

    fun seekToMs(ms: Long) {
        val exo = player ?: return
        val clamped = ms.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
        exo.seekTo(clamped)
        val match = currentChapter?.findActivePosition(clamped)
        _state.update {
            it.copy(
                positionMs = clamped,
                activeAyahNumber = match?.first ?: it.activeAyahNumber,
                activeWordIndex = match?.second,
            )
        }
    }

    fun jumpAyahRelative(delta: Int) {
        val chapter = currentChapter ?: return
        val currentAyah = _state.value.activeAyahNumber ?: 1
        val nextAyah = (currentAyah + delta).coerceIn(1, chapter.verseTimestamps.size.coerceAtLeast(1))
        val verse = chapter.findVerse(nextAyah) ?: return
        val targetMode = if (_state.value.targetAyahNumber != null) nextAyah else null
        player?.seekTo(verse.timestampFromMs)
        _state.update {
            it.copy(
                targetAyahNumber = targetMode,
                activeAyahNumber = nextAyah,
                activeWordIndex = null,
                positionMs = verse.timestampFromMs,
            )
        }
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 1.5f)
        player?.playbackParameters = PlaybackParameters(clamped)
        _state.update { it.copy(playbackSpeed = clamped) }
    }

    fun setRepeatAyah(repeat: Boolean) {
        _state.update { it.copy(repeatAyah = repeat) }
    }

    fun setReciter(reciterId: Int) {
        val prev = _state.value
        if (prev.reciterId == reciterId) return
        _state.update { it.copy(reciterId = reciterId) }
        val surah = prev.surahNumber
        if (prev.isActive && surah != null) {
            loadAndPlay(surahNumber = surah, ayahNumber = prev.targetAyahNumber, startWordIndex = null)
        }
    }

    fun retry() {
        val st = _state.value
        val surah = st.surahNumber ?: return
        loadAndPlay(surahNumber = surah, ayahNumber = st.targetAyahNumber, startWordIndex = null)
    }

    fun stop() {
        fetchJob?.cancel()
        stopSyncLoop()
        player?.stop()
        player?.clearMediaItems()
        currentChapter = null
        _state.update {
            it.copy(
                status = PlaybackStatus.Idle,
                surahNumber = null,
                targetAyahNumber = null,
                activeAyahNumber = null,
                activeWordIndex = null,
                positionMs = 0L,
                durationMs = 0L,
            )
        }
    }

    private fun startSyncLoop() {
        syncJob?.cancel()
        syncJob = scope.launch {
            while (isActive) {
                val exo = player ?: break
                val chapter = currentChapter
                val posMs = exo.currentPosition
                val st = _state.value

                if (chapter != null && st.targetAyahNumber != null) {
                    val targetVerse = chapter.findVerse(st.targetAyahNumber)
                    if (targetVerse != null && posMs >= targetVerse.timestampToMs + 60L) {
                        if (st.repeatAyah) {
                            exo.seekTo(targetVerse.timestampFromMs)
                            delay(40L)
                            continue
                        } else {
                            exo.pause()
                            exo.seekTo(targetVerse.timestampFromMs)
                            _state.update {
                                it.copy(
                                    status = PlaybackStatus.Paused,
                                    activeWordIndex = null,
                                    positionMs = targetVerse.timestampFromMs,
                                )
                            }
                            break
                        }
                    }
                }

                val activePos = chapter?.findActivePosition(posMs)
                _state.update {
                    it.copy(
                        positionMs = posMs,
                        durationMs = exo.duration.takeIf { d -> d > 0L } ?: it.durationMs,
                        activeAyahNumber = activePos?.first ?: it.activeAyahNumber,
                        activeWordIndex = activePos?.second,
                    )
                }
                delay(40L)
            }
        }
    }

    private fun stopSyncLoop() {
        syncJob?.cancel()
        syncJob = null
    }

    fun invalidateCache(reciterId: Int, surahNumber: Int) {
        chapterCache.remove(reciterId to surahNumber)
    }

    fun release() {
        fetchJob?.cancel()
        stopSyncLoop()
        player?.removeListener(playerListener)
        player?.release()
        player = null
        scope.cancel()
    }
}
