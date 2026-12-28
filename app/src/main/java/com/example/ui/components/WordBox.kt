package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.QuranWord
import com.example.ui.theme.ActiveWordDarkBg
import com.example.ui.theme.ActiveWordGoldBorder
import com.example.ui.theme.ActiveWordLightBg
import com.example.ui.theme.ArabicWordTextStyle
import com.example.ui.theme.HiddenMeaningDarkBg
import com.example.ui.theme.HiddenMeaningLightBg

@Composable
fun WordBox(
    word: QuranWord,
    isActiveReciting: Boolean,
    isMeaningConcealed: Boolean,
    isDimmedByCategory: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val scale by animateFloatAsState(
        targetValue = if (isActiveReciting) 1.05f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "wordScale",
    )
    val elevation by animateDpAsState(
        targetValue = if (isActiveReciting) 6.dp else 0.dp,
        animationSpec = tween(durationMillis = 160),
        label = "wordElevation",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActiveReciting) ActiveWordGoldBorder else MaterialTheme.colorScheme.outline,
        animationSpec = tween(durationMillis = 150),
        label = "wordBorder",
    )
    val cardBg by animateColorAsState(
        targetValue = if (isActiveReciting) {
            if (isDark) ActiveWordDarkBg else ActiveWordLightBg
        } else {
            MaterialTheme.colorScheme.background
        },
        animationSpec = tween(durationMillis = 150),
        label = "wordBg",
    )
    val meaningBg = if (isMeaningConcealed) {
        if (isDark) HiddenMeaningDarkBg else HiddenMeaningLightBg
    } else {
        word.category.color
    }
    val activeDescription = if (isActiveReciting) stringResource(R.string.cd_word_active) else null

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Surface(
            modifier = modifier
                .scale(scale)
                .alpha(if (isDimmedByCategory && !isActiveReciting) 0.34f else 1f)
                .widthIn(min = 104.dp, max = 148.dp)
                .testTag(testTag)
                .semantics {
                    if (activeDescription != null) {
                        contentDescription = "$activeDescription: ${word.arabic}, ${word.turkish}"
                    }
                },
            shape = RoundedCornerShape(14.dp),
            color = cardBg,
            border = BorderStroke(if (isActiveReciting) 2.2.dp else 1.dp, borderColor),
            shadowElevation = elevation,
        ) {
            Column(
                modifier = Modifier
                    .clickable(onClick = onClick)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (isActiveReciting) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(ActiveWordGoldBorder),
                        )
                    }
                    Text(
                        text = word.arabic,
                        style = ArabicWordTextStyle,
                        color = if (isActiveReciting) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = if (isActiveReciting) 2.dp else 0.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(meaningBg)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isMeaningConcealed) "•••••" else word.turkish,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isMeaningConcealed) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        } else {
                            Color.White
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(1.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.root_prefix, word.root),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = word.hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
