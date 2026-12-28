package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AudioPlaybackState
import com.example.data.AyahAnnotation
import com.example.data.AyahData
import com.example.data.AyahHighlight
import com.example.data.CachedAudioInfo
import com.example.data.DEFAULT_RECITERS
import com.example.data.PlaybackStatus
import com.example.data.SurahInfo
import com.example.data.WordCategory
import com.example.ui.components.WordBox
import com.example.ui.theme.ActiveWordGoldBorder
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CatNounEmerald
import com.example.util.SurahPdfPrinter

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderPane(
    surah: SurahInfo,
    isCompleted: Boolean,
    isFromCache: Boolean,
    isLoadingWordPack: Boolean,
    hasWordPackError: Boolean,
    hideMeanings: Boolean,
    isFullScreen: Boolean,
    onToggleFullScreen: () -> Unit,
    peekedWordKeys: Set<String>,
    highlightedCategory: WordCategory?,
    audio: AudioPlaybackState,
    cachedAudioInfo: CachedAudioInfo?,
    audioDownloadProgress: Int?,
    hasAudioDownloadError: Boolean,
    annotations: Map<String, AyahAnnotation>,
    jumpToAyahNumber: Int?,
    onConsumeJump: () -> Unit,
    onToggleComplete: () -> Unit,
    onToggleHideMeanings: () -> Unit,
    onToggleCategoryHighlight: (WordCategory) -> Unit,
    onWordTap: (ayahNumber: Int, wordIndex: Int) -> Unit,
    onPlaySurah: () -> Unit,
    onPlayAyah: (Int) -> Unit,
    onSelectReciter: (Int) -> Unit,
    onRetryAudio: () -> Unit,
    onDownloadWords: () -> Unit,
    onDownloadAudioOffline: () -> Unit,
    onDeleteOfflineAudio: () -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onSaveNote: (ayahNumber: Int, noteText: String, highlight: AyahHighlight) -> Unit,
    onSelectSurah: (Int) -> Unit,
    modifier: Modifier = Modifier,
    bottomInsetPadding: PaddingValues = PaddingValues(16.dp),
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var reciterMenuExpanded by remember { mutableStateOf(false) }
    var editingAyahNumber by remember { mutableStateOf<Int?>(null) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_pattern_1798474069268)
    } else null

    LaunchedEffect(surah.number, jumpToAyahNumber) {
        if (jumpToAyahNumber != null && surah.hasWordPack) {
            val ayahIndex = surah.ayahs.indexOfFirst { it.number == jumpToAyahNumber }
            if (ayahIndex >= 0) {
                listState.animateScrollToItem(index = 3 + ayahIndex)
            }
            onConsumeJump()
        }
    }

    LaunchedEffect(audio.activeAyahNumber, audio.surahNumber, audio.isPlaying) {
        if (audio.isPlaying && audio.surahNumber == surah.number && surah.hasWordPack) {
            val activeNo = audio.activeAyahNumber ?: return@LaunchedEffect
            val ayahIndex = surah.ayahs.indexOfFirst { it.number == activeNo }
            if (ayahIndex >= 0) {
                val targetListIndex = 3 + ayahIndex
                val visible = listState.layoutInfo.visibleItemsInfo.any { it.index == targetListIndex }
                if (!visible) {
                    listState.animateScrollToItem(targetListIndex)
                }
            }
        }
    }

    val isThisSurahAudio = audio.surahNumber == surah.number
    val selectedReciter = DEFAULT_RECITERS.firstOrNull { it.id == audio.reciterId } ?: DEFAULT_RECITERS.first()

    editingAyahNumber?.let { targetAyah ->
        val existing = annotations["${surah.number}:$targetAyah"]
        NoteHighlightBottomSheet(
            surahNumber = surah.number,
            ayahNumber = targetAyah,
            initialNote = existing?.noteText.orEmpty(),
            initialHighlight = existing?.highlight ?: AyahHighlight.NONE,
            onDismiss = { editingAyahNumber = null },
            onSave = { note, highlight ->
                onSaveNote(targetAyah, note, highlight)
                editingAyahNumber = null
            },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = bottomInsetPadding,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Surah Header Banner
            item(key = "surah_header_${surah.number}") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = R.drawable.img_hero_pattern_1798474069268,
                            contentDescription = stringResource(R.string.cd_hero_pattern),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xE60A3C35), Color(0xB30F5C53), Color(0x800D544C))
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.surah_title_format, surah.number, surah.name),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.juz_ayah_meta,
                                                surah.juz,
                                                surah.totalAyahs,
                                                surah.revelationPlace,
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.85f),
                                        )
                                        if (isFromCache) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color.White.copy(alpha = 0.22f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.words_cached_badge),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = surah.arabicName,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 30.sp,
                                    color = Color(0xFFF3D58D),
                                    modifier = Modifier.padding(start = 12.dp),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = onToggleComplete,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isCompleted) CatNounEmerald else Color.White.copy(alpha = 0.18f),
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier.testTag("mark_done_button"),
                                ) {
                                    Icon(
                                        imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isCompleted) stringResource(R.string.marked_done)
                                        else stringResource(R.string.mark_done),
                                        maxLines = 1,
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (!surah.hasWordPack) {
                                            Toast.makeText(context, context.getString(R.string.pdf_no_data), Toast.LENGTH_SHORT).show()
                                        } else if (!SurahPdfPrinter.printSurah(context, surah)) {
                                            Toast.makeText(context, context.getString(R.string.pdf_print_error), Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.testTag("print_pdf_button"),
                                ) {
                                    Icon(Icons.Rounded.Print, null, Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("PDF", maxLines = 1)
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                IconButton(
                                    onClick = onToggleFullScreen,
                                    modifier = Modifier.testTag("toggle_fullscreen_button"),
                                ) {
                                    Icon(
                                        imageVector = if (isFullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                        contentDescription = stringResource(
                                            if (isFullScreen) R.string.fullscreen_exit else R.string.fullscreen_enter
                                        ),
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Recitation Audio & Offline Cache Controls Card
            item(key = "recitation_card_${surah.number}") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onPlaySurah,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("listen_surah_button"),
                            ) {
                                when {
                                    isThisSurahAudio && audio.status is PlaybackStatus.Loading -> {
                                        CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    isThisSurahAudio && audio.isPlaying && audio.targetAyahNumber == null -> {
                                        Icon(Icons.Rounded.Pause, null, Modifier.size(20.dp))
                                    }
                                    else -> {
                                        Icon(Icons.Rounded.PlayArrow, null, Modifier.size(20.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isThisSurahAudio && audio.status is PlaybackStatus.Loading -> stringResource(R.string.loading_audio)
                                        isThisSurahAudio && audio.isPlaying && audio.targetAyahNumber == null -> stringResource(R.string.pause_audio)
                                        else -> stringResource(R.string.listen_surah)
                                    },
                                    maxLines = 1,
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { reciterMenuExpanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reciter_picker_button"),
                                ) {
                                    Icon(Icons.Rounded.RecordVoiceOver, null, Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = selectedReciter.name.substringBefore(" "),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                DropdownMenu(
                                    expanded = reciterMenuExpanded,
                                    onDismissRequest = { reciterMenuExpanded = false },
                                ) {
                                    DEFAULT_RECITERS.forEach { reciter ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(
                                                        text = reciter.name,
                                                        fontWeight = if (reciter.id == audio.reciterId) FontWeight.Bold else FontWeight.Normal,
                                                    )
                                                    Text(
                                                        text = reciter.subtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            },
                                            onClick = {
                                                reciterMenuExpanded = false
                                                onSelectReciter(reciter.id)
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        // Offline Audio Cache Row
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                        when {
                            audioDownloadProgress != null -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = stringResource(R.string.audio_downloading, audioDownloadProgress),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    LinearProgressIndicator(
                                        progress = { audioDownloadProgress / 100f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                    )
                                }
                            }
                            cachedAudioInfo != null -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DownloadDone,
                                            contentDescription = null,
                                            tint = CatNounEmerald,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.audio_offline_ready,
                                                formatFileSize(cachedAudioInfo.fileSizeBytes),
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CatNounEmerald,
                                        )
                                    }
                                    IconButton(
                                        onClick = onDeleteOfflineAudio,
                                        modifier = Modifier.testTag("delete_offline_audio_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = stringResource(R.string.audio_delete_cache),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                            else -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    if (hasAudioDownloadError) {
                                        Text(
                                            text = stringResource(R.string.audio_download_error),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.weight(1f),
                                        )
                                    } else {
                                        Text(
                                            text = "İnternetsiz dinlemek için sesi cihaza kaydet",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    TextButton(
                                        onClick = onDownloadAudioOffline,
                                        modifier = Modifier.testTag("download_audio_offline_button"),
                                    ) {
                                        Icon(Icons.Rounded.CloudDownload, null, Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.download_audio))
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = isThisSurahAudio && audio.status is PlaybackStatus.Error) {
                            val err = audio.status as? PlaybackStatus.Error
                            if (err != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = stringResource(err.messageRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = onRetryAudio) {
                                        Icon(Icons.Rounded.Refresh, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Tekrar")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Category Legend & Hide/Show Meanings Toolbar
            item(key = "legend_toolbar") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WordCategory.entries) { category ->
                            val selected = highlightedCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleCategoryHighlight(category) },
                                label = { Text(stringResource(category.labelRes), style = MaterialTheme.typography.labelMedium) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) Color.White else category.color),
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = category.color,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = category.color.copy(alpha = 0.45f),
                                    selectedBorderColor = category.color,
                                ),
                                modifier = Modifier.testTag("legend_chip_${category.name.lowercase()}"),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (hideMeanings) stringResource(R.string.word_peek_tip)
                            else "Kelime kutusuna dokunarak ilgili kelimeden dinle",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        )
                        OutlinedButton(
                            onClick = onToggleHideMeanings,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("toggle_hide_meanings_button"),
                        ) {
                            Icon(
                                imageVector = if (hideMeanings) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (hideMeanings) R.string.toggle_show_meanings else R.string.toggle_hide_meanings
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // 4. Ayah Cards OR Live Word-Pack Download Card for any of the 114 Surahs
            if (!surah.hasWordPack) {
                item(key = "download_word_pack") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isLoadingWordPack) {
                                    CircularProgressIndicator(strokeWidth = 3.dp, modifier = Modifier.size(26.dp))
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoStories,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                            Text(
                                text = if (isLoadingWordPack) stringResource(R.string.loading_words)
                                else stringResource(R.string.no_word_pack_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = if (hasWordPackError) stringResource(R.string.words_fetch_error)
                                else "Bu surenin ${surah.totalAyahs} ayeti için Diyanet meali ve kelime altı Türkçe anlamları canlı olarak indirip çevrimdışı saklayabilirsiniz.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (hasWordPackError) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = onDownloadWords,
                                enabled = !isLoadingWordPack,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("download_word_pack_button"),
                            ) {
                                Icon(Icons.Rounded.CloudDownload, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.download_words_cta))
                            }
                        }
                    }
                }
            } else {
                items(items = surah.ayahs, key = { "${surah.number}:${it.number}" }) { ayah ->
                    val isAyahActive = isThisSurahAudio && audio.activeAyahNumber == ayah.number
                    val isAyahPlaying = isAyahActive && audio.isPlaying
                    val annotation = annotations["${surah.number}:${ayah.number}"]
                    AyahCard(
                        surahNumber = surah.number,
                        ayah = ayah,
                        annotation = annotation,
                        hideMeanings = hideMeanings,
                        peekedWordKeys = peekedWordKeys,
                        highlightedCategory = highlightedCategory,
                        isAyahActive = isAyahActive,
                        isAyahPlaying = isAyahPlaying,
                        activeWordIndex = if (isAyahActive) audio.activeWordIndex else null,
                        onPlayAyah = { onPlayAyah(ayah.number) },
                        onToggleBookmark = { onToggleBookmark(ayah.number) },
                        onEditNote = { editingAyahNumber = ayah.number },
                        onWordTap = { wordIndex -> onWordTap(ayah.number, wordIndex) },
                    )
                }
            }

            // 5. Prev / Next Surah Footer
            item(key = "surah_nav_footer") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (surah.number > 1) {
                        OutlinedButton(
                            onClick = { onSelectSurah(surah.number - 1) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("prev_surah_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.prev_surah))
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (surah.number < 114) {
                        Button(
                            onClick = { onSelectSurah(surah.number + 1) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("next_surah_button"),
                        ) {
                            Text(stringResource(R.string.next_surah))
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AyahCard(
    surahNumber: Int,
    ayah: AyahData,
    annotation: AyahAnnotation?,
    hideMeanings: Boolean,
    peekedWordKeys: Set<String>,
    highlightedCategory: WordCategory?,
    isAyahActive: Boolean,
    isAyahPlaying: Boolean,
    activeWordIndex: Int?,
    onPlayAyah: () -> Unit,
    onToggleBookmark: () -> Unit,
    onEditNote: () -> Unit,
    onWordTap: (Int) -> Unit,
) {
    val highlight = annotation?.highlight ?: AyahHighlight.NONE
    val highlightColor = highlightColorFor(highlight)
    val isBookmarked = annotation?.isBookmarked == true

    val cardBorderColor = when {
        isAyahActive -> ActiveWordGoldBorder
        highlight != AyahHighlight.NONE -> highlightColor.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.outline
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${surahNumber}_${ayah.number}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isAyahActive || highlight != AyahHighlight.NONE) 1.6.dp else 1.dp, cardBorderColor),
        shadowElevation = if (isAyahActive) 3.dp else 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isAyahActive) MaterialTheme.colorScheme.secondaryContainer
                        else if (highlight != AyahHighlight.NONE) highlightColor.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (isAyahPlaying) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            Text(
                                text = stringResource(R.string.ayah_header, surahNumber, ayah.number),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isAyahActive) MaterialTheme.colorScheme.onSecondaryContainer
                                else if (highlight != AyahHighlight.NONE) highlightColor
                                else MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.word_count, ayah.words.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditNote,
                        modifier = Modifier.testTag("note_ayah_${surahNumber}_${ayah.number}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = stringResource(R.string.edit_note),
                            tint = if (!annotation?.noteText.isNullOrBlank()) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_ayah_${surahNumber}_${ayah.number}"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = stringResource(
                                if (isBookmarked) R.string.bookmark_remove else R.string.bookmark_add
                            ),
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    IconButton(
                        onClick = onPlayAyah,
                        modifier = Modifier.testTag("play_ayah_${surahNumber}_${ayah.number}"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isAyahPlaying) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primaryContainer
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isAyahPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(
                                    if (isAyahPlaying) R.string.cd_pause_ayah else R.string.cd_play_ayah
                                ),
                                tint = if (isAyahPlaying) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ayah.words.forEachIndexed { index, word ->
                        val peekKey = "$surahNumber:${ayah.number}:$index"
                        val isConcealed = hideMeanings && peekKey !in peekedWordKeys
                        val isDimmed = highlightedCategory != null && word.category != highlightedCategory
                        val isWordReciting = isAyahActive && activeWordIndex == index

                        WordBox(
                            word = word,
                            isActiveReciting = isWordReciting,
                            isMeaningConcealed = isConcealed,
                            isDimmedByCategory = isDimmed,
                            onClick = { onWordTap(index) },
                            testTag = "word_box_${surahNumber}_${ayah.number}_$index",
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))

            Text(
                text = "${stringResource(R.string.meal_label)} ${ayah.translation}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )

            if (!annotation?.noteText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${stringResource(R.string.personal_note_prefix)} ${annotation.noteText}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteHighlightBottomSheet(
    surahNumber: Int,
    ayahNumber: Int,
    initialNote: String,
    initialHighlight: AyahHighlight,
    onDismiss: () -> Unit,
    onSave: (String, AyahHighlight) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var noteText by remember(surahNumber, ayahNumber) { mutableStateOf(initialNote) }
    var highlight by remember(surahNumber, ayahNumber) { mutableStateOf(initialHighlight) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.note_sheet_title, surahNumber, ayahNumber),
                style = MaterialTheme.typography.titleLarge,
            )

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = { Text(stringResource(R.string.note_placeholder)) },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ayah_note_input"),
            )

            Text(
                text = stringResource(R.string.highlight_label),
                style = MaterialTheme.typography.labelLarge,
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(AyahHighlight.entries) { option ->
                    val isSelected = highlight == option
                    val dotColor = if (option == AyahHighlight.NONE) MaterialTheme.colorScheme.outline
                    else highlightColorFor(option)
                    FilterChip(
                        selected = isSelected,
                        onClick = { highlight = option },
                        label = { Text(option.label) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(dotColor),
                            )
                        },
                        modifier = Modifier.testTag("highlight_chip_${option.name.lowercase()}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (initialNote.isNotBlank() || initialHighlight != AyahHighlight.NONE) {
                    OutlinedButton(
                        onClick = { onSave("", AyahHighlight.NONE) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.delete_note))
                    }
                }
                Button(
                    onClick = { onSave(noteText, highlight) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_note_button"),
                ) {
                    Text(stringResource(R.string.save_note))
                }
            }
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    val mb = bytes / (1024f * 1024f)
    return if (mb >= 1f) "%.1f MB".format(mb) else "${(bytes / 1024L).coerceAtLeast(1L)} KB"
}
