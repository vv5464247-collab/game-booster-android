package com.gamebooster.presentation.dashboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.ClickableText
import androidx.compose.ui.text.AnnotatedString

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.platform.LocalContext

import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.spring
import androidx.compose.foundation.ClickableMetadata
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebooster.data.model.GameInfo
import com.gamebooster.presentation.theme.CyberpunkColors
import com.gamebooster.presentation.theme.CyberpunkShapes
import com.gamebooster.presentation.theme.CyberpunkTypography
import com.gamebooster.presentation.theme.GlassCard
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.transform.RoundedCornersTransformation

@Composable
fun GameCard(
    game: GameInfo,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f)
    )
    val borderAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.3f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 200f)
    )

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .graphicsLayer {
                this.scaleX = scale
                this.scaleY = scale
            }
            .clip(CyberpunkShapes.CyberCard)
            .border(
                width = 2.dp,
                color = CyberpunkColors.PrimaryNeon.copy(alpha = borderAlpha)
            )
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ) {
                onLongClick?.invoke()
            }
            .padding(12.dp),
        elevation = if (isSelected) 8.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Game Icon/Cover
            Box(
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (game.iconUrl != null && game.iconUrl!!.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(game.iconUrl!!)
                            .transformations(RoundedCornersTransformation(12.dp))
                            .build(),
                        contentDescription = game.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Placeholder icon
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(CyberpunkColors.SurfaceVariant)
                            .clip(RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Games,
                            contentDescription = null,
                            tint = CyberpunkColors.PrimaryNeon.copy(alpha = 0.5f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // Favorite indicator
                if (game.isFavorite) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Favorite,
                            contentDescription = "Favorite",
                            tint = CyberpunkColors.AccentRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // User added badge
                if (game.isUserAdded) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = "+",
                            style = CyberpunkTypography.LabelSmall.copy(color = CyberpunkColors.AccentGreen),
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // Game Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = game.label,
                    style = CyberpunkTypography.TitleMedium.copy(color = CyberpunkColors.TextPrimary),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = game.packageName,
                    style = CyberpunkTypography.BodySmall.copy(color = CyberpunkColors.TextMuted),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                // Stats row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Last played
                    if (game.lastPlayed > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = CyberpunkColors.TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatRelativeTime(game.lastPlayed),
                                style = CyberpunkTypography.LabelSmall.copy(color = CyberpunkColors.TextMuted)
                            )
                        }
                    }

                    // Play time
                    if (game.totalPlayTime > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Timer,
                                contentDescription = null,
                                tint = CyberpunkColors.TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatDuration(game.totalPlayTime),
                                style = CyberpunkTypography.LabelSmall.copy(color = CyberpunkColors.TextMuted)
                            )
                        }
                    }
                }
            }

            // Launch/Boost button
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(50.dp))
            ) {
                androidx.compose.material3.Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(50.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = CyberpunkColors.PrimaryNeon,
                        contentColor = CyberpunkColors.TextOnNeon
                    )
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.PlayArrow,
                        contentDescription = "Launch",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GameGrid(
    games: List<GameInfo>,
    modifier: Modifier = Modifier,
    onGameClick: (GameInfo) -> Unit,
    onGameLongClick: ((GameInfo) -> Unit)? = null
) {
    LazyHorizontalGrid(
        rows = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        items(games) { game ->
            GameCard(
                game = game,
                onClick = { onGameClick(game) },
                onLongClick = { onGameLongClick?.invoke(game) }
            )
        }
    }
}

@Composable
fun AddGameCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(CyberpunkShapes.CyberCard)
            .border(
                width = 2.dp,
                color = CyberpunkColors.PrimaryNeon.copy(alpha = 0.3f)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.AddCircleOutline,
                    contentDescription = "Add Game",
                    tint = CyberpunkColors.PrimaryNeon,
                    modifier = Modifier.size(48.dp)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Add Game",
                    style = CyberpunkTypography.TitleMedium.copy(color = CyberpunkColors.PrimaryNeon)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap to add a game to your library",
                    style = CyberpunkTypography.BodySmall.copy(color = CyberpunkColors.TextMuted)
                )
            }
        }
    }
}

// Helper functions
private fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000}m ago"
        diff < 86_400_000 -> "${diff / 3_600_000}h ago"
        else -> "${diff / 86_400_000}d ago"
    }
}

private fun formatDuration(millis: Long): String {
    val hours = millis / 3_600_000
    val minutes = (millis % 3_600_000) / 60_000
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

// Import LocalContext
