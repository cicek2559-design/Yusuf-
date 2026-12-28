package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WordReviewCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CatNounEmerald
import com.example.ui.theme.CatVerbAmber
import kotlin.random.Random

private enum class StudyMode { FLASHCARD, QUIZ }

@Composable
fun StudyQuizPane(
    cards: List<WordReviewCard>,
    dueCount: Int,
    dailyStreak: Int,
    accuracyPercent: Int,
    onRecordReview: (wordKey: String, quality: Int) -> Unit,
    onResetReviews: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
) {
    var mode by remember { mutableStateOf(StudyMode.FLASHCARD) }
    var freePractice by remember { mutableStateOf(false) }
    var cardPointer by remember { mutableIntStateOf(0) }
    var isRevealed by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf<String?>(null) }

    val activeQueue = remember(cards, freePractice) {
        val now = System.currentTimeMillis()
        val due = cards.filter { it.nextReviewMillis <= now }
            .sortedBy { it.nextReviewMillis }
        if (due.isNotEmpty() && !freePractice) due else cards.shuffled(Random(cardPointer / 10 + 7))
    }

    val currentCard = if (activeQueue.isNotEmpty()) {
        activeQueue[cardPointer % activeQueue.size]
    } else null

    val quizOptions = remember(currentCard?.wordKey, cards.size) {
        if (currentCard == null) emptyList()
        else {
            val distractors = cards
                .filter { it.turkish != currentCard.turkish && it.turkish.isNotBlank() }
                .map { it.turkish }
                .distinct()
                .shuffled(Random(currentCard.wordKey.hashCode()))
                .take(3)
            (distractors + currentCard.turkish).shuffled(Random(currentCard.arabic.hashCode() + cardPointer))
        }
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "quiz_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.quiz_title),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = stringResource(R.string.quiz_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Stats Strip
            item(key = "quiz_stats") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatMiniCard(
                        icon = Icons.Rounded.Psychology,
                        label = stringResource(R.string.quiz_due_today, dueCount),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    StatMiniCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        label = stringResource(R.string.quiz_streak, dailyStreak),
                        color = CatVerbAmber,
                        modifier = Modifier.weight(1f),
                    )
                    StatMiniCard(
                        icon = Icons.Rounded.CheckCircle,
                        label = stringResource(R.string.quiz_accuracy, accuracyPercent),
                        color = CatNounEmerald,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Mode Switcher
            item(key = "mode_switch") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = mode == StudyMode.FLASHCARD,
                            onClick = {
                                mode = StudyMode.FLASHCARD
                                isRevealed = false
                                selectedOption = null
                            },
                            label = { Text(stringResource(R.string.quiz_mode_flashcard)) },
                            leadingIcon = { Icon(Icons.Rounded.Style, null, Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier.testTag("mode_flashcard_chip"),
                        )
                        FilterChip(
                            selected = mode == StudyMode.QUIZ,
                            onClick = {
                                mode = StudyMode.QUIZ
                                isRevealed = false
                                selectedOption = null
                            },
                            label = { Text(stringResource(R.string.quiz_mode_choice)) },
                            leadingIcon = { Icon(Icons.Rounded.Quiz, null, Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier.testTag("mode_quiz_chip"),
                        )
                    }
                    Text(
                        text = stringResource(R.string.quiz_vocab_pool, cards.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (dueCount == 0 && !freePractice) {
                item(key = "all_done") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(CatNounEmerald.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = CatNounEmerald,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Text(
                                text = stringResource(R.string.quiz_all_done_title),
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(R.string.quiz_all_done_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Button(onClick = { freePractice = true }) {
                                Text(stringResource(R.string.quiz_practice_more))
                            }
                        }
                    }
                }
            } else if (currentCard != null) {
                item(key = "progress_line") {
                    val reviewed = cards.count { it.repetitions > 0 }
                    val ratio = if (cards.isEmpty()) 0f else reviewed.toFloat() / cards.size
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = CatNounEmerald,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }

                item(key = "study_card_${currentCard.wordKey}") {
                    AnimatedContent(
                        targetState = mode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "studyModeContent",
                    ) { activeMode ->
                        if (activeMode == StudyMode.FLASHCARD) {
                            FlashcardView(
                                card = currentCard,
                                isRevealed = isRevealed,
                                onReveal = { isRevealed = true },
                                onRate = { quality ->
                                    onRecordReview(currentCard.wordKey, quality)
                                    isRevealed = false
                                    cardPointer++
                                },
                            )
                        } else {
                            MultipleChoiceQuizView(
                                card = currentCard,
                                options = quizOptions,
                                selectedOption = selectedOption,
                                onSelectOption = { option ->
                                    if (selectedOption == null) {
                                        selectedOption = option
                                        val correct = option == currentCard.turkish
                                        onRecordReview(currentCard.wordKey, if (correct) 1 else 0)
                                    }
                                },
                                onNext = {
                                    selectedOption = null
                                    cardPointer++
                                },
                            )
                        }
                    }
                }
            }

            item(key = "reset_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    TextButton(
                        onClick = {
                            onResetReviews()
                            cardPointer = 0
                            isRevealed = false
                            selectedOption = null
                            freePractice = false
                        },
                        modifier = Modifier.testTag("quiz_reset_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.quiz_reset_progress))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun FlashcardView(
    card: WordReviewCard,
    isRevealed: Boolean,
    onReveal: () -> Unit,
    onRate: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.5.dp,
                color = if (isRevealed) card.category.color else MaterialTheme.colorScheme.outline,
            ),
            shadowElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("flashcard_surface"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isRevealed, onClick = onReveal)
                    .padding(horizontal = 24.dp, vertical = 34.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = "${card.surahNumber}:${card.ayahNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                Text(
                    text = card.arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 44.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )

                if (isRevealed) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = card.category.color,
                    ) {
                        Text(
                            text = card.turkish,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                    Text(
                        text = "${stringResource(R.string.root_prefix, card.root)} · ${card.hint}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(card.category.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = card.category.color,
                    )
                } else {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.quiz_tap_to_reveal),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        if (isRevealed) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { onRate(0) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flashcard_rate_hard"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(R.string.quiz_rate_hard))
                }
                Button(
                    onClick = { onRate(1) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flashcard_rate_good"),
                    colors = ButtonDefaults.buttonColors(containerColor = CatVerbAmber),
                ) {
                    Text(stringResource(R.string.quiz_rate_good))
                }
                Button(
                    onClick = { onRate(2) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flashcard_rate_easy"),
                    colors = ButtonDefaults.buttonColors(containerColor = CatNounEmerald),
                ) {
                    Text(stringResource(R.string.quiz_rate_easy))
                }
            }
        }
    }
}

@Composable
private fun MultipleChoiceQuizView(
    card: WordReviewCard,
    options: List<String>,
    selectedOption: String?,
    onSelectOption: (String) -> Unit,
    onNext: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.quiz_question_prompt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = card.arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 42.sp,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (card.root != "—") {
                    Text(
                        text = stringResource(R.string.root_prefix, card.root),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        options.forEachIndexed { idx, opt ->
            val isAnswered = selectedOption != null
            val isCorrectOpt = opt == card.turkish
            val isChosen = opt == selectedOption

            val bg = when {
                !isAnswered -> MaterialTheme.colorScheme.surface
                isCorrectOpt -> CatNounEmerald
                isChosen && !isCorrectOpt -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.surface
            }
            val fg = when {
                !isAnswered -> MaterialTheme.colorScheme.onBackground
                isCorrectOpt || (isChosen && !isCorrectOpt) -> Color.White
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = bg,
                border = BorderStroke(1.dp, if (isAnswered && isCorrectOpt) CatNounEmerald else MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_option_$idx"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isAnswered) { onSelectOption(opt) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.titleMedium,
                        color = fg,
                    )
                }
            }
        }

        if (selectedOption != null) {
            val isCorrect = selectedOption == card.turkish
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isCorrect) {
                        stringResource(R.string.quiz_correct)
                    } else {
                        stringResource(R.string.quiz_wrong, card.turkish)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isCorrect) CatNounEmerald else MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onNext,
                    modifier = Modifier.testTag("quiz_next_button"),
                ) {
                    Text(stringResource(R.string.quiz_next_question))
                }
            }
        }
    }
}
