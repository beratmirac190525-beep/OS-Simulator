package com.example.ui.games

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TerminalAmber
import com.example.ui.theme.TerminalCyan
import com.example.ui.theme.TerminalEmerald
import com.example.ui.theme.TerminalRose
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.random.Random

private enum class ReflexState {
    IDLE,
    WAITING,
    READY,
    RESULT,
    TOO_EARLY,
}

@Composable
fun ReflexGame(
    bestMs: Int,
    onNewBest: (Int) -> Unit,
) {
    var state by remember { mutableStateOf(ReflexState.IDLE) }
    var readyTimestamp by remember { mutableLongStateOf(0L) }
    var lastMs by remember { mutableIntStateOf(0) }
    val recentAttempts = remember { mutableStateListOf<Int>() }

    LaunchedEffect(state) {
        if (state == ReflexState.WAITING) {
            val waitMillis = Random.nextLong(1500L, 4201L)
            delay(waitMillis)
            readyTimestamp = SystemClock.elapsedRealtime()
            state = ReflexState.READY
        }
    }

    fun handleZonePress() {
        when (state) {
            ReflexState.IDLE, ReflexState.RESULT, ReflexState.TOO_EARLY -> {
                state = ReflexState.WAITING
            }
            ReflexState.WAITING -> {
                state = ReflexState.TOO_EARLY
            }
            ReflexState.READY -> {
                val reaction = (SystemClock.elapsedRealtime() - readyTimestamp).toInt().coerceAtLeast(1)
                lastMs = reaction
                recentAttempts.add(0, reaction)
                if (recentAttempts.size > 5) {
                    recentAttempts.removeAt(recentAttempts.lastIndex)
                }
                if (bestMs == 0 || reaction < bestMs) {
                    onNewBest(reaction)
                }
                state = ReflexState.RESULT
            }
        }
    }

    val (bgColors, accent, icon, title, subtitle) = when (state) {
        ReflexState.IDLE -> Quintuple(
            listOf(Color(0xFF1A253A), Color(0xFF0E1626)),
            TerminalCyan,
            Icons.Rounded.Bolt,
            "Refleks Testi",
            "Başlamak için dokun.\nEkran yeşile dönünce hemen bas!",
        )
        ReflexState.WAITING -> Quintuple(
            listOf(Color(0xFF541624), Color(0xFF2B0B14)),
            TerminalRose,
            Icons.Rounded.HourglassTop,
            "Bekle...",
            "Yeşil olunca dokun",
        )
        ReflexState.READY -> Quintuple(
            listOf(Color(0xFF0B6B46), Color(0xFF06422C)),
            TerminalEmerald,
            Icons.Rounded.Timer,
            "ŞİMDİ DOKUN!",
            "Hızlı ol!",
        )
        ReflexState.TOO_EARLY -> Quintuple(
            listOf(Color(0xFF523508), Color(0xFF291B05)),
            TerminalAmber,
            Icons.Rounded.WarningAmber,
            "Çok Erken!",
            "Yeşil yanmasını bekle. Tekrar denemek için dokun.",
        )
        ReflexState.RESULT -> Quintuple(
            listOf(Color(0xFF122C42), Color(0xFF0B1929)),
            TerminalCyan,
            Icons.Rounded.Bolt,
            "${lastMs} ms",
            "${reactionRating(lastMs)}\nTekrar denemek için dokun",
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top Stats
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ReflexStatBox(
                label = "En İyi Süre",
                value = if (bestMs > 0) "$bestMs ms" else "-",
                accent = TerminalAmber,
                modifier = Modifier.weight(1f),
            )
            ReflexStatBox(
                label = "Ortalama",
                value = if (recentAttempts.isNotEmpty()) "${recentAttempts.average().toInt()} ms" else "-",
                accent = TerminalCyan,
                modifier = Modifier.weight(1f),
            )
        }

        // Main Interactive Tap Zone
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(bgColors))
                .border(2.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
                .pointerInput(state) {
                    detectTapGestures(
                        onPress = {
                            handleZonePress()
                        }
                    )
                }
                .semantics {
                    role = Role.Button
                    contentDescription = "$title $subtitle"
                }
                .testTag("reflex_tap_zone"),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f))
                        .border(2.dp, accent.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(44.dp),
                    )
                }

                Text(
                    text = title,
                    color = if (state == ReflexState.READY) Color.White else TextPrimary,
                    fontFamily = if (state == ReflexState.RESULT) JetBrainsMonoFontFamily else null,
                    fontSize = if (state == ReflexState.RESULT) 44.sp else 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = subtitle,
                    color = if (state == ReflexState.READY) Color(0xFFD1FAE5) else TextSecondary,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Last 5 Attempts Strip
        if (recentAttempts.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Son Denemeler",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    recentAttempts.forEachIndexed { idx, ms ->
                        val isBest = ms == bestMs
                        val chipAccent = if (isBest) TerminalAmber else TerminalCyan
                        Surface(
                            color = chipAccent.copy(alpha = if (isBest) 0.2f else 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    1.dp,
                                    chipAccent.copy(alpha = if (isBest) 0.65f else 0.28f),
                                    RoundedCornerShape(12.dp),
                                ),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "${ms}",
                                    color = chipAccent,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (idx == 0) "son" else "ms",
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Restart Button
        Button(
            onClick = { state = ReflexState.WAITING },
            colors = ButtonDefaults.buttonColors(
                containerColor = TerminalAmber,
                contentColor = Color(0xFF0A0D14),
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .height(50.dp)
                .testTag("reflex_start_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Başlat",
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (state == ReflexState.IDLE) "Testi Başlat" else "Tekrar Dene",
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ReflexStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SlateSurface)
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = accent,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(text = label, color = TextSecondary, fontSize = 11.sp)
    }
}

private fun reactionRating(ms: Int): String = when {
    ms < 200 -> "Şimşek Gibi! ⚡"
    ms < 260 -> "Çok Hızlı!"
    ms < 340 -> "Harika Refleks!"
    ms < 450 -> "İyi!"
    else -> "Biraz Daha Hızlı!"
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E,
)
