package com.boostx.app.ui.screens.memory

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.boostx.app.R
import com.boostx.app.ui.components.BoostXSwitch
import com.boostx.app.ui.components.GameTile
import com.boostx.app.ui.components.GlassCard
import com.boostx.app.ui.components.HeroGlassCard
import com.boostx.app.ui.components.PillSearchField
import com.boostx.app.ui.components.centeredContentColumn
import com.boostx.app.ui.components.focusRing
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.ui.theme.tabular
import com.boostx.app.util.FormatUtils

@Composable
fun KeepAppsScreen(
    uiState: KeepAppsUiState,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleApp: (packageName: String, keep: Boolean) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    LifecycleResumeEffect(Unit) {
        onRefresh()
        onPauseOrDispose {}
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier
                    .centeredContentColumn()
                    .statusBarsPadding()
                    .padding(top = 12.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.ghostFill)
                        .border(1.dp, colors.hairlineBorder, CircleShape)
                        .focusRing(backInteraction, CircleShape)
                        .semantics { contentDescription = "Back" }
                        .clickable(
                            interactionSource = backInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = onBackClick,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Text(
                    text = stringResource(R.string.keep_running_title),
                    style = textStyles.pageTitle,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        item(key = "protected_summary") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 14.dp),
            ) {
                HeroGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.accentSoft)
                                .border(
                                    1.dp,
                                    colors.accent.copy(alpha = 0.28f),
                                    RoundedCornerShape(12.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = colors.accentChipText,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = FormatUtils.formatProtectedAppsCount(uiState.protectedCount),
                                style = textStyles.cardTitle.tabular(),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.keep_running_subtitle),
                                style = textStyles.caption,
                            )
                        }
                    }
                }
            }
        }

        item(key = "search_field") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 12.dp),
            ) {
                PillSearchField(
                    query = uiState.searchQuery,
                    placeholder = stringResource(R.string.keep_running_search_placeholder),
                    onQueryChange = onSearchQueryChange,
                )
            }
        }

        when {
            uiState.isLoading && uiState.apps.isEmpty() -> {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .centeredContentColumn()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = colors.accent,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            uiState.apps.isEmpty() -> {
                item(key = "empty_apps") {
                    Box(modifier = Modifier.centeredContentColumn()) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.keep_running_empty_apps),
                                style = textStyles.body.copy(color = colors.textMuted),
                            )
                        }
                    }
                }
            }

            uiState.filteredApps.isEmpty() -> {
                item(key = "empty_search") {
                    Box(
                        modifier = Modifier
                            .centeredContentColumn()
                            .padding(vertical = 32.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.keep_running_empty_search),
                            style = textStyles.body.copy(color = colors.textMuted),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            else -> {
                items(
                    items = uiState.filteredApps,
                    key = { it.packageName },
                ) { item ->
                    Box(
                        modifier = Modifier
                            .centeredContentColumn()
                            .padding(bottom = 8.dp),
                    ) {
                        KeepAppRow(
                            item = item,
                            onToggle = { keep -> onToggleApp(item.packageName, keep) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeepAppRow(
    item: KeepAppItem,
    onToggle: (Boolean) -> Unit,
) {
    val textStyles = BoostXTheme.textStyles
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(20.dp)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .focusRing(interactionSource, shape)
            .semantics {
                stateDescription = if (item.isProtected) "Protected" else "Not protected"
            }
            .toggleable(
                value = item.isProtected,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = onToggle,
            ),
        shape = shape,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameTile(
                name = item.name,
                packageName = item.packageName,
                iconBitmap = item.icon,
                size = 44.dp,
                cornerRadius = BoostXShapeTokens.GameTileRadius,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = textStyles.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = if (item.isDefaultCategory) {
                        "Suggested · ${item.packageName}"
                    } else {
                        item.packageName
                    },
                    style = textStyles.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            BoostXSwitch(
                checked = item.isProtected,
                onCheckedChange = null,
            )
        }
    }
}
