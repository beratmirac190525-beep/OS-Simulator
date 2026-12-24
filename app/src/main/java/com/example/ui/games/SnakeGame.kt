package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TerminalAmber
import com.example.ui.theme.TerminalEmerald
import com.example.ui.theme.TerminalRose
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private const val GRID_SIZE = 16

private data class GridPos(val x: Int, val y: Int)

private enum class SnakeDir(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun isOpposite(other: SnakeDir): Boolean = dx == -other.dx && dy == -other.dy
}

private fun initialSnake(): List<GridPos> = listOf(
    GridPos(8, 8),
    GridPos(7, 8),
    GridPos(6, 8),
)

private fun spawnFood(snake: List<GridPos>): GridPos {
    val occupied = snake.toSet()
    val free = mutableListOf<GridPos>()
    for (y in 0 until GRID_SIZE) {
        for (x in 0 until GRID_SIZE) {
            val pos = GridPos(x, y)
            if (pos !in occupied) free.add(pos)
        }
    }
    return if (free.isNotEmpty()) free[Random.nextInt(free.size)] else GridPos(0, 0)
}

@Composable
fun SnakeGame(
    bestScore: Int,
    onNewBest: (Int) -> Unit,
) {
    var snake by remember { mutableStateOf(initialSnake()) }
    var direction by remember { mutableStateOf(SnakeDir.RIGHT) }
    var pendingDir by remember { mutableStateOf(SnakeDir.RIGHT) }
    var food by remember { mutableStateOf(spawnFood(initialSnake())) }
    var score by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }
    var hasStarted by remember { mutableStateOf(false) }

    fun requestDirection(next: SnakeDir) {
        if (!direction.isOpposite(next)) {
            pendingDir = next
            if (!hasStarted && !isGameOver) {
                hasStarted = true
                isRunning = true
            }
        }
    }

    fun restartGame(autoStart: Boolean = true) {
        val startSnake = initialSnake()
        snake = startSnake
        direction = SnakeDir.RIGHT
        pendingDir = SnakeDir.RIGHT
        food = spawnFood(startSnake)
        score = 0
        isGameOver = false
        hasStarted = autoStart
        isRunning = autoStart
    }

    LaunchedEffect(isRunning, isGameOver, score) {
        if (!isRunning || isGameOver) return@LaunchedEffect
        val tickDelay = (190L - score * 6L).coerceAtLeast(95L)
        while (isRunning && !isGameOver) {
            delay(tickDelay)
            direction = pendingDir
            val head = snake.first()
            val nextHead = GridPos(head.x + direction.dx, head.y + direction.dy)

            val hitWall = nextHead.x !in 0 until GRID_SIZE || nextHead.y !in 0 until GRID_SIZE
            val hitSelf = nextHead in snake.dropLast(1)

            if (hitWall || hitSelf) {
                isGameOver = true
                isRunning = false
                break
            }

            val ateFood = nextHead == food
            val updatedSnake = if (ateFood) {
                listOf(nextHead) + snake
            } else {
                listOf(nextHead) + snake.dropLast(1)
            }
            snake = updatedSnake

            if (ateFood) {
                val nextScore = score + 1
                score = nextScore
                if (nextScore > bestScore) {
                    onNewBest(nextScore)
                }
                food = spawnFood(updatedSnake)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Score Bar & Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SnakeStatPill(
                label = "Skor",
                value = "$score",
                accent = TerminalEmerald,
                modifier = Modifier.weight(1f),
            )
            SnakeStatPill(
                label = "Rekor",
                value = "$bestScore",
                accent = TerminalAmber,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    if (isGameOver) {
                        restartGame(autoStart = true)
                    } else {
                        hasStarted = true
                        isRunning = !isRunning
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) TerminalAmber else TerminalEmerald,
                    contentColor = Color(0xFF060A12),
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("snake_toggle_button"),
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isRunning) "Duraklat" else "Başla",
                    modifier = Modifier.size(22.dp),
                )
            }
            OutlinedButton(
                onClick = { restartGame(autoStart = true) },
                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                    brush = SolidColor(SlateBorder),
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("snake_restart_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Yeniden Başlat",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // Game Canvas Board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 390.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF081411))
                .border(2.dp, TerminalEmerald.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                .pointerInput(Unit) {
                    var totalDragX = 0f
                    var totalDragY = 0f
                    detectDragGestures(
                        onDragStart = {
                            totalDragX = 0f
                            totalDragY = 0f
                        },
                        onDrag = { _, dragAmount ->
                            totalDragX += dragAmount.x
                            totalDragY += dragAmount.y
                            val threshold = 28f
                            if (abs(totalDragX) > threshold || abs(totalDragY) > threshold) {
                                if (abs(totalDragX) > abs(totalDragY)) {
                                    requestDirection(if (totalDragX > 0) SnakeDir.RIGHT else SnakeDir.LEFT)
                                } else {
                                    requestDirection(if (totalDragY > 0) SnakeDir.DOWN else SnakeDir.UP)
                                }
                                totalDragX = 0f
                                totalDragY = 0f
                            }
                        },
                    )
                }
                .testTag("snake_board"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val cellW = size.width / GRID_SIZE
                val cellH = size.height / GRID_SIZE

                // Subtle checkerboard grid
                for (y in 0 until GRID_SIZE) {
                    for (x in 0 until GRID_SIZE) {
                        val isLight = (x + y) % 2 == 0
                        drawRect(
                            color = if (isLight) Color(0xFF0D1E1A) else Color(0xFF0A1814),
                            topLeft = Offset(x * cellW, y * cellH),
                            size = Size(cellW, cellH),
                        )
                    }
                }

                // Draw Food (glowing coral apple)
                val foodCenter = Offset(
                    food.x * cellW + cellW / 2f,
                    food.y * cellH + cellH / 2f,
                )
                drawCircle(
                    color = TerminalRose.copy(alpha = 0.28f),
                    radius = cellW * 0.52f,
                    center = foodCenter,
                )
                drawCircle(
                    color = TerminalRose,
                    radius = cellW * 0.36f,
                    center = foodCenter,
                )
                drawCircle(
                    color = TerminalAmber,
                    radius = cellW * 0.1f,
                    center = Offset(foodCenter.x - cellW * 0.1f, foodCenter.y - cellH * 0.1f),
                )

                // Draw Snake Body
                snake.forEachIndexed { idx, segment ->
                    val isHead = idx == 0
                    val inset = if (isHead) 1.5f else 2.5f
                    val segColor = when {
                        isHead -> Color(0xFF4ADE80)
                        idx % 2 == 0 -> TerminalEmerald
                        else -> Color(0xFF10B981)
                    }
                    drawRoundRect(
                        color = segColor,
                        topLeft = Offset(segment.x * cellW + inset, segment.y * cellH + inset),
                        size = Size(cellW - inset * 2f, cellH - inset * 2f),
                        cornerRadius = CornerRadius(cellW * 0.28f, cellW * 0.28f),
                    )

                    if (isHead) {
                        val eyeRadius = cellW * 0.08f
                        val cx = segment.x * cellW + cellW / 2f
                        val cy = segment.y * cellH + cellH / 2f
                        val eyeOffset = cellW * 0.18f
                        val (e1, e2) = when (direction) {
                            SnakeDir.RIGHT -> Pair(
                                Offset(cx + eyeOffset * 0.8f, cy - eyeOffset),
                                Offset(cx + eyeOffset * 0.8f, cy + eyeOffset),
                            )
                            SnakeDir.LEFT -> Pair(
                                Offset(cx - eyeOffset * 0.8f, cy - eyeOffset),
                                Offset(cx - eyeOffset * 0.8f, cy + eyeOffset),
                            )
                            SnakeDir.UP -> Pair(
                                Offset(cx - eyeOffset, cy - eyeOffset * 0.8f),
                                Offset(cx + eyeOffset, cy - eyeOffset * 0.8f),
                            )
                            SnakeDir.DOWN -> Pair(
                                Offset(cx - eyeOffset, cy + eyeOffset * 0.8f),
                                Offset(cx + eyeOffset, cy + eyeOffset * 0.8f),
                            )
                        }
                        drawCircle(color = Color(0xFF06130E), radius = eyeRadius, center = e1)
                        drawCircle(color = Color(0xFF06130E), radius = eyeRadius, center = e2)
                    }
                }
            }

            // State Overlay
            if (!isRunning || isGameOver) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xAA060D0B))
                        .clickable {
                            if (isGameOver) restartGame(autoStart = true)
                            else {
                                hasStarted = true
                                isRunning = true
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = when {
                                isGameOver -> "Oyun Bitti!"
                                hasStarted -> "Duraklatıldı"
                                else -> "Yılan Oyunu"
                            },
                            color = if (isGameOver) TerminalRose else TerminalEmerald,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = when {
                                isGameOver -> "Skor: $score • Tekrar için dokun"
                                hasStarted -> "Devam etmek için dokun"
                                else -> "Kaydır veya yön tuşlarını kullan"
                            },
                            color = TextPrimary,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }

        // Ergonomic D-Pad Controls
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 4.dp),
        ) {
            DpadButton(
                icon = Icons.Rounded.KeyboardArrowUp,
                description = "Yukarı",
                testTag = "snake_up",
                onClick = { requestDirection(SnakeDir.UP) },
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DpadButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    description = "Sol",
                    testTag = "snake_left",
                    onClick = { requestDirection(SnakeDir.LEFT) },
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SlateSurface)
                        .border(1.dp, SlateBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(TerminalEmerald.copy(alpha = 0.6f)),
                    )
                }
                DpadButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    description = "Sağ",
                    testTag = "snake_right",
                    onClick = { requestDirection(SnakeDir.RIGHT) },
                )
            }
            DpadButton(
                icon = Icons.Rounded.KeyboardArrowDown,
                description = "Aşağı",
                testTag = "snake_down",
                onClick = { requestDirection(SnakeDir.DOWN) },
            )
        }
    }
}

@Composable
private fun DpadButton(
    icon: ImageVector,
    description: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SlateSurface)
            .border(1.dp, TerminalEmerald.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = TerminalEmerald,
            modifier = Modifier.size(30.dp),
        )
    }
}

@Composable
private fun SnakeStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SlateSurface)
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = accent,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(text = label, color = TextSecondary, fontSize = 10.sp)
    }
}
