package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Grid3x3
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TerminalAmber
import com.example.ui.theme.TerminalCyan
import com.example.ui.theme.TerminalEmerald
import com.example.ui.theme.TerminalRose
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class MiniGameRoute(val title: String) {
    HUB("Mini Oyun"),
    XOX("XOX"),
    REFLEX("Refleks Testi"),
    MEMORY("Hafıza Kartları"),
    SNAKE("Yılan Oyunu"),
}

private data class GameCardMeta(
    val route: MiniGameRoute,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val accent: Color,
    val bgStart: Color,
    val bgEnd: Color,
)

@Composable
fun MiniGameHubScreen() {
    var activeGame by remember { mutableStateOf(MiniGameRoute.HUB) }
    var bestSnakeScore by remember { mutableIntStateOf(0) }
    var bestReflexMs by remember { mutableIntStateOf(0) }
    var bestMemoryMoves by remember { mutableIntStateOf(0) }
    var xoxWins by remember { mutableIntStateOf(0) }

    BackHandler(enabled = activeGame != MiniGameRoute.HUB) {
        activeGame = MiniGameRoute.HUB
    }

    val games = listOf(
        GameCardMeta(
            route = MiniGameRoute.XOX,
            title = "XOX",
            subtitle = "Bilgisayara karşı veya arkadaşınla oyna",
            badge = if (xoxWins > 0) "$xoxWins galibiyet" else "1-2 Oyuncu",
            icon = Icons.Rounded.Grid3x3,
            accent = TerminalCyan,
            bgStart = Color(0xFF0E2A3F),
            bgEnd = Color(0xFF0B1524),
        ),
        GameCardMeta(
            route = MiniGameRoute.REFLEX,
            title = "Refleks Testi",
            subtitle = "Renk değişince en hızlı sen dokun",
            badge = if (bestReflexMs > 0) "En iyi: ${bestReflexMs}ms" else "Hız Oyunu",
            icon = Icons.Rounded.Bolt,
            accent = TerminalAmber,
            bgStart = Color(0xFF3A280A),
            bgEnd = Color(0xFF1A140B),
        ),
        GameCardMeta(
            route = MiniGameRoute.MEMORY,
            title = "Hafıza Kartları",
            subtitle = "8 renkli çifti en az hamleyle eşleştir",
            badge = if (bestMemoryMoves > 0) "En iyi: $bestMemoryMoves hamle" else "Zeka Oyunu",
            icon = Icons.Rounded.Style,
            accent = TerminalRose,
            bgStart = Color(0xFF3B1328),
            bgEnd = Color(0xFF190C16),
        ),
        GameCardMeta(
            route = MiniGameRoute.SNAKE,
            title = "Yılan Oyunu",
            subtitle = "Yemleri topla, duvara çarpmadan büyü",
            badge = if (bestSnakeScore > 0) "Rekor: $bestSnakeScore" else "Klasik",
            icon = Icons.Rounded.Timeline,
            accent = TerminalEmerald,
            bgStart = Color(0xFF0B3527),
            bgEnd = Color(0xFF081A14),
        ),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0F172A), Color(0xFF090D16), Color(0xFF060911))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        AnimatedContent(
            targetState = activeGame,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "game_nav",
        ) { route ->
            when (route) {
                MiniGameRoute.HUB -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Hub Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFFF6B6B), Color(0xFF22D3EE))
                                        )
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = "Mini Oyun",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Mini Oyun",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimary,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "4 hızlı oyun • Rekorlarını kır",
                                    color = TextSecondary,
                                    fontSize = 13.sp,
                                )
                            }
                        }

                        // Mini Score Summary Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SummaryStatPill(
                                label = "Yılan Rekoru",
                                value = if (bestSnakeScore > 0) "$bestSnakeScore" else "-",
                                accent = TerminalEmerald,
                                modifier = Modifier.weight(1f),
                            )
                            SummaryStatPill(
                                label = "En Hızlı",
                                value = if (bestReflexMs > 0) "${bestReflexMs}ms" else "-",
                                accent = TerminalAmber,
                                modifier = Modifier.weight(1f),
                            )
                            SummaryStatPill(
                                label = "XOX Galibiyet",
                                value = "$xoxWins",
                                accent = TerminalCyan,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Game Cards
                        games.forEach { card ->
                            GameHubCard(
                                meta = card,
                                onClick = { activeGame = card.route },
                            )
                        }
                    }
                }

                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Consistent Game Top Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = { activeGame = MiniGameRoute.HUB },
                                modifier = Modifier.testTag("game_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Oyunlara Dön",
                                    tint = TextPrimary,
                                )
                            }
                            Text(
                                text = route.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            when (route) {
                                MiniGameRoute.XOX -> TicTacToeGame(
                                    onWin = { xoxWins++ },
                                )
                                MiniGameRoute.REFLEX -> ReflexGame(
                                    bestMs = bestReflexMs,
                                    onNewBest = { bestReflexMs = it },
                                )
                                MiniGameRoute.MEMORY -> MemoryGame(
                                    bestMoves = bestMemoryMoves,
                                    onNewBest = { bestMemoryMoves = it },
                                )
                                MiniGameRoute.SNAKE -> SnakeGame(
                                    bestScore = bestSnakeScore,
                                    onNewBest = { bestSnakeScore = it },
                                )
                                MiniGameRoute.HUB -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF131C2D))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = accent,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 10.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun GameHubCard(
    meta: GameCardMeta,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(meta.bgStart, meta.bgEnd)))
            .border(1.dp, meta.accent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(18.dp)
            .testTag("game_card_${meta.route.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(meta.accent.copy(alpha = 0.2f))
                .border(1.dp, meta.accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = meta.icon,
                contentDescription = meta.title,
                tint = meta.accent,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = meta.title,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = meta.subtitle,
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = meta.accent.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = meta.badge,
                    color = meta.accent,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(meta.accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Oyna",
                tint = Color(0xFF060A12),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
