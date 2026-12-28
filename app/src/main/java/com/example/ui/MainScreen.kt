package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppTab
import com.example.ui.components.AudioPlayerBar
import com.example.ui.screens.BookmarksNotesPane
import com.example.ui.screens.RootExplorerPane
import com.example.ui.screens.StudyQuizPane
import com.example.ui.screens.SurahListPane
import com.example.ui.screens.SurahReaderPane

@Composable
fun MainScreen(
    viewModel: QuranViewModel,
    onFullScreenChanged: (Boolean) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var isFullScreen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(isFullScreen) {
        // Keep system bars hidden in immersive mode by default for true full-page feel
        onFullScreenChanged(true)
    }

    BackHandler(enabled = isFullScreen) {
        isFullScreen = false
    }

    BackHandler(enabled = !isFullScreen && state.activeTab != AppTab.READER) {
        viewModel.selectTab(AppTab.READER)
    }

    val offlineSurahNumbers = state.cachedAudio.values.map { it.surahNumber }.toSet()
    val currentAudioCacheKey = "${state.audio.reciterId}_${state.activeSurahNumber}"
    val currentAudioCached = state.cachedAudio[currentAudioCacheKey]
    val currentDownloadPct = state.audioDownloadProgress[currentAudioCacheKey]
    val currentDownloadErr = currentAudioCacheKey in state.audioDownloadErrors

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isWideScreen = maxWidth >= 720.dp

        val renderDetailPane: @Composable (AppTab, PaddingValues) -> Unit = { tab, pad ->
            when (tab) {
                AppTab.QUIZ -> StudyQuizPane(
                    cards = state.reviewCards,
                    dueCount = state.dueReviewCardsCount,
                    dailyStreak = state.dailyStreak,
                    accuracyPercent = state.quizAccuracyPercent,
                    onRecordReview = viewModel::recordWordReview,
                    onResetReviews = viewModel::resetWordReviews,
                    contentPadding = pad,
                )
                AppTab.ROOTS -> RootExplorerPane(
                    roots = state.filteredRoots,
                    searchQuery = state.rootSearchQuery,
                    onSearchChange = viewModel::updateRootSearchQuery,
                    onJumpToOccurrence = { surahNo, ayahNo ->
                        viewModel.selectSurah(surahNo, navigateToReader = true, ayahNumber = ayahNo)
                    },
                    contentPadding = pad,
                )
                AppTab.NOTES -> BookmarksNotesPane(
                    annotations = state.annotations,
                    allSurahs = state.allSurahsResolved,
                    onJumpToAyah = { surahNo, ayahNo ->
                        viewModel.selectSurah(surahNo, navigateToReader = true, ayahNumber = ayahNo)
                    },
                    onToggleBookmark = viewModel::toggleBookmark,
                    contentPadding = pad,
                )
                else -> SurahReaderPane(
                    surah = state.activeSurah,
                    isCompleted = state.activeSurahNumber in state.completedSurahs,
                    isFromCache = state.isActiveSurahFromCache,
                    isLoadingWordPack = state.activeSurahNumber in state.loadingWordPackSurahs,
                    hasWordPackError = state.wordPackErrors[state.activeSurahNumber] == true,
                    hideMeanings = state.hideMeanings,
                    isFullScreen = isFullScreen,
                    onToggleFullScreen = { isFullScreen = !isFullScreen },
                    peekedWordKeys = state.peekedWordKeys,
                    highlightedCategory = state.highlightedCategory,
                    audio = state.audio,
                    cachedAudioInfo = currentAudioCached,
                    audioDownloadProgress = currentDownloadPct,
                    hasAudioDownloadError = currentDownloadErr,
                    annotations = state.annotations,
                    jumpToAyahNumber = state.jumpToAyahNumber,
                    onConsumeJump = viewModel::consumeJumpToAyah,
                    onToggleComplete = { viewModel.toggleSurahCompleted(state.activeSurahNumber) },
                    onToggleHideMeanings = viewModel::toggleHideMeanings,
                    onToggleCategoryHighlight = viewModel::toggleCategoryHighlight,
                    onWordTap = { ayahNo, wordIdx ->
                        viewModel.onWordTapped(state.activeSurahNumber, ayahNo, wordIdx)
                    },
                    onPlaySurah = { viewModel.playSurahAudio(state.activeSurahNumber) },
                    onPlayAyah = { ayahNo -> viewModel.playAyahAudio(state.activeSurahNumber, ayahNo) },
                    onSelectReciter = viewModel::selectReciter,
                    onRetryAudio = viewModel::retryAudio,
                    onDownloadWords = { viewModel.fetchWordPackForSurah(state.activeSurahNumber) },
                    onDownloadAudioOffline = { viewModel.downloadSurahAudioOffline(state.activeSurahNumber) },
                    onDeleteOfflineAudio = { viewModel.deleteOfflineAudio(state.activeSurahNumber) },
                    onToggleBookmark = { ayahNo -> viewModel.toggleBookmark(state.activeSurahNumber, ayahNo) },
                    onSaveNote = { ayahNo, note, hl ->
                        viewModel.saveAyahNote(state.activeSurahNumber, ayahNo, note, hl)
                    },
                    onSelectSurah = { viewModel.selectSurah(it, navigateToReader = true) },
                    bottomInsetPadding = pad,
                )
            }
        }

        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                AnimatedVisibility(visible = !isFullScreen) {
                    Row(modifier = Modifier.fillMaxHeight()) {
                        SurahListPane(
                            surahs = state.filteredSurahs,
                            activeSurahNumber = state.activeSurahNumber,
                            lastReadSurahName = state.activeSurah.name,
                            lastReadAyahNumber = state.lastReadAyahNumber,
                            completedSurahs = state.completedSurahs,
                            offlineAudioSurahNumbers = offlineSurahNumbers,
                            completedPercent = state.completedPercent,
                            searchQuery = state.searchQuery,
                            surahFilter = state.surahFilter,
                            onSearchChange = viewModel::updateSearchQuery,
                            onFilterChange = viewModel::updateSurahFilter,
                            onSelectSurah = { viewModel.selectSurah(it, navigateToReader = true) },
                            onContinueReading = {
                                viewModel.selectSurah(
                                    state.activeSurahNumber,
                                    navigateToReader = true,
                                    ayahNumber = state.lastReadAyahNumber,
                                )
                            },
                            modifier = Modifier
                                .width(310.dp)
                                .fillMaxHeight(),
                        )
                        VerticalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    AnimatedVisibility(visible = !isFullScreen) {
                        LazyRow(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            item {
                                FilterChip(
                                    selected = state.activeTab == AppTab.READER || state.activeTab == AppTab.SURAHS,
                                    onClick = { viewModel.selectTab(AppTab.READER) },
                                    label = { Text(stringResource(R.string.nav_reader)) },
                                    leadingIcon = { Icon(Icons.Rounded.AutoStories, null) },
                                    modifier = Modifier.testTag("wide_tab_reader"),
                                )
                            }
                            item {
                                FilterChip(
                                    selected = state.activeTab == AppTab.QUIZ,
                                    onClick = { viewModel.selectTab(AppTab.QUIZ) },
                                    label = { Text(stringResource(R.string.nav_quiz)) },
                                    leadingIcon = { Icon(Icons.Rounded.Quiz, null) },
                                    modifier = Modifier.testTag("wide_tab_quiz"),
                                )
                            }
                            item {
                                FilterChip(
                                    selected = state.activeTab == AppTab.ROOTS,
                                    onClick = { viewModel.selectTab(AppTab.ROOTS) },
                                    label = { Text(stringResource(R.string.nav_roots)) },
                                    leadingIcon = { Icon(Icons.Rounded.Translate, null) },
                                    modifier = Modifier.testTag("wide_tab_roots"),
                                )
                            }
                            item {
                                FilterChip(
                                    selected = state.activeTab == AppTab.NOTES,
                                    onClick = { viewModel.selectTab(AppTab.NOTES) },
                                    label = { Text(stringResource(R.string.nav_notes)) },
                                    leadingIcon = { Icon(Icons.Rounded.Bookmarks, null) },
                                    modifier = Modifier.testTag("wide_tab_notes"),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        renderDetailPane(
                            state.activeTab,
                            PaddingValues(
                                start = if (isFullScreen) 14.dp else 20.dp,
                                end = if (isFullScreen) 14.dp else 20.dp,
                                top = if (isFullScreen) 14.dp else 8.dp,
                                bottom = if (state.audio.isActive) 16.dp else 28.dp,
                            ),
                        )
                    }

                    AudioPlayerBar(
                        audio = state.audio,
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onSeekToMs = viewModel::seekToMs,
                        onPrevAyah = viewModel::prevAyah,
                        onNextAyah = viewModel::nextAyah,
                        onCycleSpeed = viewModel::cyclePlaybackSpeed,
                        onToggleRepeat = viewModel::toggleRepeatAyah,
                        onRetry = viewModel::retryAudio,
                        onStop = viewModel::stopAudio,
                    )
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                        AudioPlayerBar(
                            audio = state.audio,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onSeekToMs = viewModel::seekToMs,
                            onPrevAyah = viewModel::prevAyah,
                            onNextAyah = viewModel::nextAyah,
                            onCycleSpeed = viewModel::cyclePlaybackSpeed,
                            onToggleRepeat = viewModel::toggleRepeatAyah,
                            onRetry = viewModel::retryAudio,
                            onStop = viewModel::stopAudio,
                        )
                        AnimatedVisibility(visible = !isFullScreen) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                            ) {
                                NavigationBarItem(
                                    selected = state.activeTab == AppTab.SURAHS,
                                    onClick = { viewModel.selectTab(AppTab.SURAHS) },
                                    icon = {
                                        Icon(
                                            imageVector = if (state.activeTab == AppTab.SURAHS) Icons.Rounded.FormatListBulleted else Icons.Outlined.FormatListBulleted,
                                            contentDescription = stringResource(R.string.nav_surahs),
                                        )
                                    },
                                    label = { Text(stringResource(R.string.nav_surahs)) },
                                    modifier = Modifier.testTag("nav_tab_surahs"),
                                )
                                NavigationBarItem(
                                    selected = state.activeTab == AppTab.READER,
                                    onClick = { viewModel.selectTab(AppTab.READER) },
                                    icon = {
                                        Icon(
                                            imageVector = if (state.activeTab == AppTab.READER) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories,
                                            contentDescription = stringResource(R.string.nav_reader),
                                        )
                                    },
                                    label = { Text(stringResource(R.string.nav_reader)) },
                                    modifier = Modifier.testTag("nav_tab_reader"),
                                )
                                NavigationBarItem(
                                    selected = state.activeTab == AppTab.QUIZ,
                                    onClick = { viewModel.selectTab(AppTab.QUIZ) },
                                    icon = {
                                        Icon(
                                            imageVector = if (state.activeTab == AppTab.QUIZ) Icons.Rounded.Quiz else Icons.Outlined.Quiz,
                                            contentDescription = stringResource(R.string.nav_quiz),
                                        )
                                    },
                                    label = { Text(stringResource(R.string.nav_quiz)) },
                                    modifier = Modifier.testTag("nav_tab_quiz"),
                                )
                                NavigationBarItem(
                                    selected = state.activeTab == AppTab.ROOTS,
                                    onClick = { viewModel.selectTab(AppTab.ROOTS) },
                                    icon = {
                                        Icon(
                                            imageVector = if (state.activeTab == AppTab.ROOTS) Icons.Rounded.Translate else Icons.Outlined.Translate,
                                            contentDescription = stringResource(R.string.nav_roots),
                                        )
                                    },
                                    label = { Text(stringResource(R.string.nav_roots)) },
                                    modifier = Modifier.testTag("nav_tab_roots"),
                                )
                                NavigationBarItem(
                                    selected = state.activeTab == AppTab.NOTES,
                                    onClick = { viewModel.selectTab(AppTab.NOTES) },
                                    icon = {
                                        Icon(
                                            imageVector = if (state.activeTab == AppTab.NOTES) Icons.Rounded.Bookmarks else Icons.Outlined.Bookmarks,
                                            contentDescription = stringResource(R.string.nav_notes),
                                        )
                                    },
                                    label = { Text(stringResource(R.string.nav_notes)) },
                                    modifier = Modifier.testTag("nav_tab_notes"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                val contentPad = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 18.dp)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (state.activeTab == AppTab.SURAHS) {
                        SurahListPane(
                            surahs = state.filteredSurahs,
                            activeSurahNumber = state.activeSurahNumber,
                            lastReadSurahName = state.activeSurah.name,
                            lastReadAyahNumber = state.lastReadAyahNumber,
                            completedSurahs = state.completedSurahs,
                            offlineAudioSurahNumbers = offlineSurahNumbers,
                            completedPercent = state.completedPercent,
                            searchQuery = state.searchQuery,
                            surahFilter = state.surahFilter,
                            onSearchChange = viewModel::updateSearchQuery,
                            onFilterChange = viewModel::updateSurahFilter,
                            onSelectSurah = { viewModel.selectSurah(it, navigateToReader = true) },
                            onContinueReading = {
                                viewModel.selectSurah(
                                    state.activeSurahNumber,
                                    navigateToReader = true,
                                    ayahNumber = state.lastReadAyahNumber,
                                )
                            },
                            contentPadding = contentPad,
                        )
                    } else {
                        renderDetailPane(state.activeTab, contentPad)
                    }
                }
            }
        }
    }
}
