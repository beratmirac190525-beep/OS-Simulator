package com.example.ui.games

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TerminalAmber
import com.example.ui.theme.TerminalCyan
import com.example.ui.theme.TerminalEmerald
import com.example.ui.theme.TerminalRose
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.random.Random

private val WinLines = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
    listOf(0, 4, 8), listOf(2, 4, 6),
)

@Composable
fun TicTacToeGame(
    onWin: () -> Unit,
) {
    var vsAi by remember { mutableStateOf(true) }
    var board by remember { mutableStateOf(List(9) { "" }) }
    var currentPlayer by remember { mutableStateOf("X") }
    var winner by remember { mutableStateOf<String?>(null) }
    var winLine by remember { mutableStateOf<List<Int>>(emptyList()) }
    var isDraw by remember { mutableStateOf(false) }

    var xScore by remember { mutableIntStateOf(0) }
    var oScore by remember { mutableIntStateOf(0) }
    var drawScore by remember { mutableIntStateOf(0) }

    fun resetBoard() {
        board = List(9) { "" }
        currentPlayer = "X"
        winner = null
        winLine = emptyList()
        isDraw = false
    }

    fun applyMove(index: Int, player: String) {
        if (board[index].isNotEmpty() || winner != null || isDraw) return
        val updated = board.toMutableList().apply { this[index] = player }
        board = updated

        val matched = WinLines.firstOrNull { (a, b, c) ->
            updated[a] == player && updated[b] == player && updated[c] == player
        }
        if (matched != null) {
            winner = player
            winLine = matched
            if (player == "X") {
                xScore++
                onWin()
            } else {
                oScore++
            }
        } else if (updated.none { it.isEmpty() }) {
            isDraw = true
            drawScore++
        } else {
            currentPlayer = if (player == "X") "O" else "X"
        }
    }

    // Smart AI turn
    LaunchedEffect(board, currentPlayer, vsAi, winner, isDraw) {
        if (vsAi && currentPlayer == "O" && winner == null && !isDraw) {
            delay(360L)
            val aiMove = pickBestAiMove(board)
            if (aiMove != -1) {
                applyMove(aiMove, "O")
            }
        }
    }

    val statusText = when {
        winner == "X" -> if (vsAi) "Tebrikler! Kazandın!" else "X Oyuncusu Kazandı!"
        winner == "O" -> if (vsAi) "Bilgisayar Kazandı" else "O Oyuncusu Kazandı!"
        isDraw -> "Berabere!"
        vsAi && currentPlayer == "O" -> "Bilgisayar düşünüyor..."
        else -> "Sıra: $currentPlayer"
    }

    val statusColor = when {
        winner == "X" -> TerminalCyan
        winner == "O" -> TerminalRose
        isDraw -> TerminalAmber
        currentPlayer == "X" -> TerminalCyan
        else -> TerminalRose
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SlateSurface)
                .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ModeChip(
                text = "Bilgisayara Karşı",
                icon = Icons.Rounded.SmartToy,
                selected = vsAi,
                accent = TerminalCyan,
                testTag = "xox_mode_ai",
                modifier = Modifier.weight(1f),
                onClick = {
                    if (!vsAi) {
                        vsAi = true
                        resetBoard()
                    }
                },
            )
            ModeChip(
                text = "Arkadaşla",
                icon = Icons.Rounded.Group,
                selected = !vsAi,
                accent = TerminalRose,
                testTag = "xox_mode_pvp",
                modifier = Modifier.weight(1f),
                onClick = {
                    if (vsAi) {
                        vsAi = false
                        resetBoard()
                    }
                },
            )
        }

        // Scoreboard
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            XoxScoreCard(
                label = if (vsAi) "Sen (X)" else "Oyuncu X",
                score = xScore,
                accent = TerminalCyan,
                active = winner == null && !isDraw && currentPlayer == "X",
                modifier = Modifier.weight(1f),
            )
            XoxScoreCard(
                label = "Berabere",
                score = drawScore,
                accent = TerminalAmber,
                active = isDraw,
                modifier = Modifier.weight(1f),
            )
            XoxScoreCard(
                label = if (vsAi) "Bot (O)" else "Oyuncu O",
                score = oScore,
                accent = TerminalRose,
                active = winner == null && !isDraw && currentPlayer == "O",
                modifier = Modifier.weight(1f),
            )
        }

        // Status Banner
        Surface(
            color = statusColor.copy(alpha = 0.14f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
        ) {
            Text(
                text = statusText,
                color = statusColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )
        }

        // 3x3 Board
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(SlateSurface)
                .border(1.dp, SlateBorder, RoundedCornerShape(24.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (row in 0..2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (col in 0..2) {
                        val index = row * 3 + col
                        val cell = board[index]
                        val isWinCell = index in winLine
                        val canTap = cell.isEmpty() && winner == null && !isDraw && !(vsAi && currentPlayer == "O")

                        val cellScale by animateFloatAsState(
                            targetValue = if (cell.isNotEmpty()) 1f else 0.9f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium,
                            ),
                            label = "cell_scale_$index",
                        )

                        val accent = when (cell) {
                            "X" -> TerminalCyan
                            "O" -> TerminalRose
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    when {
                                        isWinCell -> accent.copy(alpha = 0.25f)
                                        cell.isNotEmpty() -> SlateSurfaceElevated
                                        else -> Color(0xFF131B2B)
                                    }
                                )
                                .border(
                                    width = if (isWinCell) 2.dp else 1.dp,
                                    color = if (isWinCell) accent else SlateBorder.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(18.dp),
                                )
                                .clickable(enabled = canTap) {
                                    applyMove(index, currentPlayer)
                                }
                                .semantics {
                                    contentDescription = if (cell.isEmpty()) {
                                        "Boş kare ${index + 1}"
                                    } else {
                                        "$cell işaretli kare ${index + 1}"
                                    }
                                }
                                .testTag("xox_cell_$index"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (cell.isNotEmpty()) {
                                Text(
                                    text = cell,
                                    color = if (isWinCell) TerminalEmerald else accent,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.scale(cellScale),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = { resetBoard() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TerminalCyan,
                    contentColor = Color(0xFF060A12),
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("xox_restart_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Yeni Oyun",
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Yeni Oyun", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = {
                    xScore = 0
                    oScore = 0
                    drawScore = 0
                    resetBoard()
                },
                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                    brush = SolidColor(SlateBorder),
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("xox_reset_scores_button"),
            ) {
                Text(text = "Sıfırla", color = TextSecondary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ModeChip(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.18f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) accent.copy(alpha = 0.5f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = if (selected) accent else TextSecondary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = if (selected) TextPrimary else TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun XoxScoreCard(
    label: String,
    score: Int,
    accent: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) accent.copy(alpha = 0.14f) else SlateSurface)
            .border(
                width = if (active) 1.5.dp else 1.dp,
                color = if (active) accent else SlateBorder,
                shape = RoundedCornerShape(16.dp),
            )
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "$score",
            color = accent,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 11.sp,
            maxLines = 1,
        )
    }
}

private fun pickBestAiMove(board: List<String>): Int {
    val empty = board.indices.filter { board[it].isEmpty() }
    if (empty.isEmpty()) return -1

    // 1. Win if possible
    for (idx in empty) {
        val copy = board.toMutableList().apply { this[idx] = "O" }
        if (WinLines.any { (a, b, c) -> copy[a] == "O" && copy[b] == "O" && copy[c] == "O" }) {
            return idx
        }
    }
    // 2. Block player win
    for (idx in empty) {
        val copy = board.toMutableList().apply { this[idx] = "X" }
        if (WinLines.any { (a, b, c) -> copy[a] == "X" && copy[b] == "X" && copy[c] == "X" }) {
            return idx
        }
    }
    // 3. Take center
    if (board[4].isEmpty()) return 4

    // 4. Take a random corner
    val corners = listOf(0, 2, 6, 8).filter { board[it].isEmpty() }
    if (corners.isNotEmpty()) return corners[Random.nextInt(corners.size)]

    // 5. Any remaining cell
    return empty[Random.nextInt(empty.size)]
}
