package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AyahAnnotation
import com.example.data.AyahHighlight
import com.example.data.SurahInfo
import com.example.ui.theme.CatAdjPurple
import com.example.ui.theme.CatNounEmerald
import com.example.ui.theme.CatParticleTurquoise
import com.example.ui.theme.CatVerbAmber

private enum class NotesFilter { ALL, BOOKMARKS, NOTES, HIGHLIGHTS }

fun highlightColorFor(highlight: AyahHighlight): Color = when (highlight) {
    AyahHighlight.NONE -> Color.Transparent
    AyahHighlight.EMERALD -> CatNounEmerald
    AyahHighlight.AMBER -> CatVerbAmber
    AyahHighlight.PURPLE -> CatAdjPurple
    AyahHighlight.TURQUOISE -> CatParticleTurquoise
}

@Composable
fun BookmarksNotesPane(
    annotations: Map<String, AyahAnnotation>,
    allSurahs: List<SurahInfo>,
    onJumpToAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onToggleBookmark: (surahNumber: Int, ayahNumber: Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
) {
    var filter by remember { mutableStateOf(NotesFilter.ALL) }

    val filteredList = remember(annotations, filter) {
        annotations.values
            .filter { ann ->
                when (filter) {
                    NotesFilter.ALL -> ann.hasAnyContent
                    NotesFilter.BOOKMARKS -> ann.isBookmarked
                    NotesFilter.NOTES -> ann.noteText.isNotBlank()
                    NotesFilter.HIGHLIGHTS -> ann.highlight != AyahHighlight.NONE
                }
            }
            .sortedByDescending { it.updatedAtMillis }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "notes_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.notes_title),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = stringResource(R.string.notes_subtitle, filteredList.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "notes_filters") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = filter == NotesFilter.ALL,
                            onClick = { filter = NotesFilter.ALL },
                            label = { Text(stringResource(R.string.notes_filter_all)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier.testTag("notes_filter_all"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = filter == NotesFilter.BOOKMARKS,
                            onClick = { filter = NotesFilter.BOOKMARKS },
                            label = { Text(stringResource(R.string.notes_filter_bookmarks)) },
                            leadingIcon = { Icon(Icons.Rounded.Bookmark, null, Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier.testTag("notes_filter_bookmarks"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = filter == NotesFilter.NOTES,
                            onClick = { filter = NotesFilter.NOTES },
                            label = { Text(stringResource(R.string.notes_filter_notes)) },
                            leadingIcon = { Icon(Icons.Rounded.EditNote, null, Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier.testTag("notes_filter_notes"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = filter == NotesFilter.HIGHLIGHTS,
                            onClick = { filter = NotesFilter.HIGHLIGHTS },
                            label = { Text(stringResource(R.string.notes_filter_highlights)) },
                            leadingIcon = { Icon(Icons.Rounded.Palette, null, Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier.testTag("notes_filter_highlights"),
                        )
                    }
                }
            }

            if (filteredList.isEmpty()) {
                item(key = "notes_empty") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkBorder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text = stringResource(R.string.notes_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(items = filteredList, key = { it.verseKey }) { ann ->
                    val surah = allSurahs.firstOrNull { it.number == ann.surahNumber }
                    val ayahMeal = surah?.ayahs?.firstOrNull { it.number == ann.ayahNumber }?.translation
                    val accentColor = highlightColorFor(ann.highlight)

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (ann.highlight != AyahHighlight.NONE) 1.5.dp else 1.dp,
                            color = if (ann.highlight != AyahHighlight.NONE) {
                                accentColor.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("annotation_card_${ann.surahNumber}_${ann.ayahNumber}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onJumpToAyah(ann.surahNumber, ann.ayahNumber) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            if (ann.highlight != AyahHighlight.NONE) {
                                Box(
                                    modifier = Modifier
                                        .width(5.dp)
                                        .height(60.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(accentColor),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "${surah?.name ?: "${ann.surahNumber}. Sure"} · Ayet ${ann.ayahNumber}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                    if (ann.highlight != AyahHighlight.NONE) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(accentColor),
                                        )
                                    }
                                }

                                if (ann.noteText.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                    ) {
                                        Text(
                                            text = ann.noteText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }

                                if (!ayahMeal.isNullOrBlank()) {
                                    Text(
                                        text = ayahMeal,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onToggleBookmark(ann.surahNumber, ann.ayahNumber) },
                                modifier = Modifier.testTag("notes_toggle_bm_${ann.surahNumber}_${ann.ayahNumber}"),
                            ) {
                                Icon(
                                    imageVector = if (ann.isBookmarked) {
                                        Icons.Rounded.Bookmark
                                    } else {
                                        Icons.Rounded.BookmarkBorder
                                    },
                                    contentDescription = stringResource(
                                        if (ann.isBookmarked) R.string.bookmark_remove else R.string.bookmark_add
                                    ),
                                    tint = if (ann.isBookmarked) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
