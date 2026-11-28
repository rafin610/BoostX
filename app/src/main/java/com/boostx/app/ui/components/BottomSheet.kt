package com.boostx.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.dialog
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.boostx.app.R
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme

/**
 * Obsidian Glass modal bottom sheet: 60% dim scrim, surface2 glass with 28dp top radius,
 * 1dp hairline border and top inner highlight, 300ms slide-up (respecting reduce motion),
 * and back-press / scrim cancellation.
 */
@Composable
fun BoostXBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    showHandle: Boolean = true,
    dismissOnScrimClick: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val reduceMotion = BoostXTheme.reduceMotion
    val hazeState = LocalHazeState.current
    val sheetBlurStyle = remember { BoostXGlassStyles.sheetStyle() }
    val dismissLabel = stringResource(R.string.action_dismiss_sheet)

    BackHandler(enabled = visible) {
        onDismissRequest()
    }

    val scrimDuration = if (reduceMotion) 0 else 250
    val sheetDuration = if (reduceMotion) 0 else 300

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(durationMillis = scrimDuration)),
            exit = fadeOut(animationSpec = tween(durationMillis = scrimDuration)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.scrim)
                    .semantics { contentDescription = dismissLabel }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = dismissOnScrimClick,
                        onClick = onDismissRequest,
                    ),
            )
        }

        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(
                animationSpec = tween(
                    durationMillis = sheetDuration,
                    easing = FastOutSlowInEasing,
                ),
                initialOffsetY = { it },
            ),
            exit = slideOutVertically(
                animationSpec = tween(
                    durationMillis = sheetDuration,
                    easing = FastOutSlowInEasing,
                ),
                targetOffsetY = { it },
            ),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Column(
                    modifier = Modifier
                        .centeredContentColumn()
                        .obsidianGlass(
                            shape = BoostXShapeTokens.BottomSheetShape,
                            hazeState = hazeState,
                            blurStyle = sheetBlurStyle,
                            fallbackBrush = BoostXColors.SheetFallbackBrush,
                            borderColor = colors.hairlineBorder,
                            topHighlightCornerRadius = BoostXShapeTokens.BottomSheetTopRadius,
                            topHighlightColor = colors.topInnerHighlight,
                        )
                        .semantics { dialog() }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                ) {
                    if (showHandle) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(bottom = 14.dp)
                                .size(width = 36.dp, height = 4.dp)
                                .clip(BoostXShapeTokens.PillShape)
                                .background(colors.textMuted.copy(alpha = 0.35f)),
                        )
                    }

                    if (!title.isNullOrBlank()) {
                        Text(
                            text = title,
                            style = textStyles.heroTitle,
                        )
                    }

                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = textStyles.body.copy(color = colors.textMuted),
                        )
                    }

                    if (!title.isNullOrBlank() || !subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    content()
                }
            }
        }
    }
}
