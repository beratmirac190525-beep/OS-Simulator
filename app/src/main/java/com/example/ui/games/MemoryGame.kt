package com.example.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TerminalAmber
import com.example.ui.theme.TerminalCyan
import com.example.ui.theme.TerminalEmerald
import com.example.ui.theme.TerminalRose
import com.example.ui.theme.TerminalViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private data class MemoryCard(
    val id: Int,
    val pairId: Int,
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
)

private fun createShuffledDeck(): List<MemoryCard> {
    val templates = listOf(
        Triple("Kalp", Icons.Rounded.Favorite, Color(0xFFFB7185)),
        Triple("Yıldız", Icons.Rounded.Star, Color(0xFFFBBF24)),
        Triple("Şimşek", Icons.Rounded.Bolt, Color(0xFF22D3EE)),
        Triple("Pati", Icons.Rounded.Pets, Color(0xFF34D399)),
        Triple("Müzik", Icons.Rounded.MusicNote, Color(0xFFA78BFA)),
        Triple("Güneş", Icons.Rounded.WbSunny, Color(0xFFFB923C)),
        Triple("Elmas", Icons.Rounded.Diamond, Color(0xFF60A5FA)),
        Triple("Roket", Icons.Rounded.RocketLaunch, Color(0xFFF472B6)),
    )
    val cards = mutableListOf<MemoryCard>()
    var idCounter = 0
    templates.forEachIndexed { pairId, (label, icon, color) ->
        cards.add(MemoryCard(id = idCounter++, pairId = pairId, label = label, icon = icon, color = color))
        cards.add(MemoryCard(id = idCounter++, pairId = pairId, label = label, icon = icon, color = color))
    }
    return cards.shuffled()
}

@Composable
fun MemoryGame(
    bestMoves: Int,
    onNewBest: (Int) -> Unit,
) {
    var deck by remember { mutableStateOf(createShuffledDeck()) }
    var flippedIndices by remember { mutableStateOf<List<Int>>(emptyList()) }
    var isChecking by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var hasStarted by remember { mutableStateOf(false) }

    val matchedPairs = deck.count { it.isMatched } / 2
    val isComplete = matchedPairs == 8

    fun restartGame() {
        deck = createShuffledDeck()
        flippedIndices = emptyList()
        isChecking = false
        moves = 0
        elapsedSeconds = 0
        hasStarted = false
    }

    // Timer
    LaunchedEffect(hasStarted, isComplete) {
        if (hasStarted && !isComplete) {
            while (true) {
                delay(1000L)
                elapsedSeconds++
            }
        }
    }

    // Pair check
    LaunchedEffect(flippedIndices) {
        if (flippedIndices.size == 2) {
            isChecking = true
            val firstIdx = flippedIndices[0]
            val secondIdx = flippedIndices[1]
            val first = deck[firstIdx]
            val second = deck[secondIdx]

            if (first.pairId == second.pairId) {
                delay(260L)
                val updated = deck.mapIndexed { idx, card ->
                    if (idx == firstIdx || idx == secondIdx) card.copy(isMatched = true, isFaceUp = true) else card
                }
                deck = updated
                flippedIndices = emptyList()
                isChecking = false

                if (updated.all { it.isMatched }) {
                    if (bestMoves == 0 || moves < bestMoves) {
                        onNewBest(moves)
                    }
                }
            } else {
                delay(650L)
                deck = deck.mapIndexed { idx, card ->
                    if (idx == firstIdx || idx == secondIdx) card.copy(isFaceUp = false) else card
                }
                flippedIndices = emptyList()
                isChecking = false
            }
        }
    }

    fun onCardTap(index: Int) {
        if (isChecking || isComplete) return
        val card = deck[index]
        if (card.isFaceUp || card.isMatched || index in flippedIndices) return

        if (!hasStarted) hasStarted = true

        deck = deck.mapIndexed { idx, item ->
            if (idx == index) item.copy(isFaceUp = true) else item
        }
        val nextFlipped = flippedIndices + index
        flippedIndices = nextFlipped
        if (nextFlipped.size == 2) {
            moves++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Stats Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MemoryStatPill(label = "Hamle", value = "$moves", accent = TerminalRose, modifier = Modifier.weight(1f))
            MemoryStatPill(label = "Çift", value = "$matchedPairs/8", accent = TerminalEmerald, modifier = Modifier.weight(1f))
            MemoryStatPill(label = "Süre", value = "${elapsedSeconds}sn", accent = TerminalCyan, modifier = Modifier.weight(1f))
            MemoryStatPill(
                label = "En İyi",
                value = if (bestMoves > 0) "$bestMoves" else "-",
                accent = TerminalAmber,
                modifier = Modifier.weight(1f),
            )
        }

        // Win Banner
        AnimatedVisibility(visible = isComplete) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF0E3B2B), Color(0xFF282047))
                        )
                    )
                    .border(1.5.dp, TerminalEmerald.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Tebrikler",
                    tint = TerminalAmber,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Hepsini Buldun!",
                        color = TerminalEmerald,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "$moves hamle • $elapsedSeconds saniye" +
                            if (bestMoves == moves && moves > 0) " • Yeni Rekor!" else "",
                        color = TextPrimary,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        // 4x4 Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(SlateSurface)
                .border(1.dp, SlateBorder, RoundedCornerShape(24.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (row in 0..3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (col in 0..3) {
                        val index = row * 4 + col
                        val card = deck[index]
                        MemoryCardTile(
                            card = card,
                            index = index,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            onClick = { onCardTap(index) },
                        )
                    }
                }
            }
        }

        // Restart Button
        Button(
            onClick = { restartGame() },
            colors = ButtonDefaults.buttonColors(
                containerColor = TerminalRose,
                contentColor = Color.White,
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .height(50.dp)
                .testTag("memory_restart_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Yeni Oyun",
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Kartları Karıştır", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MemoryCardTile(
    card: MemoryCard,
    index: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val revealed = card.isFaceUp || card.isMatched
    val rotation by animateFloatAsState(
        targetValue = if (revealed) 180f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "card_flip_$index",
    )
    val showFront = rotation >= 90f

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                when {
                    showFront && card.isMatched -> card.color.copy(alpha = 0.24f)
                    showFront -> card.color.copy(alpha = 0.16f)
                    else -> Color(0xFF1A253A)
                }
            )
            .border(
                width = if (showFront && card.isMatched) 2.dp else 1.dp,
                color = if (showFront) card.color.copy(alpha = 0.75f) else TerminalViolet.copy(alpha = 0.28f),
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(enabled = !revealed, onClick = onClick)
            .semantics {
                contentDescription = if (revealed) card.label else "Kapalı kart ${index + 1}"
            }
            .testTag("memory_card_$index"),
        contentAlignment = Alignment.Center,
    ) {
        if (showFront) {
            Icon(
                imageVector = card.icon,
                contentDescription = card.label,
                tint = card.color,
                modifier = Modifier
                    .size(32.dp)
                    .graphicsLayer { rotationY = 180f },
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.QuestionMark,
                contentDescription = "Kapalı",
                tint = TextSecondary.copy(alpha = 0.65f),
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun MemoryStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SlateSurface)
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = accent,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
        Text(text = label, color = TextSecondary, fontSize = 10.sp, maxLines = 1)
    }
}
