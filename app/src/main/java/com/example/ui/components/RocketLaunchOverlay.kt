package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GiftCategory
import com.example.data.formatIndianCoins
import com.example.ui.GiftCelebrationEvent
import com.example.ui.RocketLaunchEvent
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuRuby
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RocketLaunchOverlay(
    event: RocketLaunchEvent?,
    onFinished: () -> Unit
) {
    if (event == null) return

    val progress = remember(event.id) { Animatable(0f) }
    val pulse = remember(event.id) { Animatable(0f) }

    LaunchedEffect(event.id) {
        pulse.animateTo(1f, animationSpec = tween(450, easing = LinearEasing))
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2700, easing = FastOutSlowInEasing)
        )
        delay(250)
        onFinished()
    }

    val p = progress.value
    val tierFinColors = when (event.tierLevel) {
        1 -> listOf(Color(0xFF1D4ED8), Color(0xFF22D3EE))
        2 -> listOf(Color(0xFF7E22CE), Color(0xFFE879F9))
        3 -> listOf(Color(0xFFDC2626), ZikuGold)
        else -> listOf(ZikuRuby, ZikuMagenta)
    }
    val tierBodyColors = when (event.tierLevel) {
        1 -> listOf(Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFF3B82F6), Color(0xFF1D4ED8))
        2 -> listOf(Color(0xFFC084FC), Color(0xFFFAE8FF), Color(0xFFA855F7), Color(0xFF6B21A8))
        3 -> listOf(Color(0xFFEF4444), Color(0xFFFFF3B0), ZikuGold, Color(0xFFDC2626))
        else -> listOf(Color(0xFFFFB703), Color(0xFFFFF3B0), ZikuGold, Color(0xFFFB8500))
    }
    val tierBannerGradient = when (event.tierLevel) {
        1 -> listOf(Color(0xFF1D4ED8), Color(0xFF0E7490), Color(0xFF0284C7))
        2 -> listOf(Color(0xFF6B21A8), Color(0xFF9333EA), Color(0xFFEC4899))
        3 -> listOf(Color(0xFF991B1B), Color(0xFFD97706), Color(0xFFDC2626))
        else -> listOf(ZikuMagenta.copy(alpha = 0.92f), Color(0xFF4C1D95), ZikuAmber.copy(alpha = 0.92f))
    }
    val headerTitle = if (event.tierLevel in 1..3) {
        "${event.giftEmoji} LV.${event.tierLevel} ROCKET LAUNCHED! ${event.giftEmoji}"
    } else {
        "${event.giftEmoji} ROCKET LAUNCHED! ${event.giftEmoji}"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = (0.48f * (1f - p * 0.5f)).coerceIn(0f, 0.48f)))
    ) {
        // Celebration header banner at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .align(Alignment.TopCenter)
                .background(
                    brush = Brush.horizontalGradient(tierBannerGradient),
                    shape = RoundedCornerShape(20.dp)
                )
                .border(2.dp, ZikuGold, RoundedCornerShape(20.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = ZikuGold,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${event.senderName} launched ${event.giftName} (${formatIndianCoins(event.coins)} Coins) in ${event.recipientName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp
                )
            }
        }

        // Massive upward-flying rocket + plasma exhaust + spark trail
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val rocketY = h * 1.02f - (h * 1.28f * p)

            if (p < 0.45f) {
                val ringAlpha = (1f - (p / 0.45f)).coerceIn(0f, 1f)
                drawCircle(
                    color = tierFinColors.last().copy(alpha = ringAlpha * 0.55f),
                    radius = w * 0.48f * (p / 0.45f),
                    center = Offset(cx, h * 0.82f)
                )
            }

            val tailTop = rocketY + 75.dp.toPx()
            val tailBottom = (tailTop + h * 0.55f).coerceAtMost(h * 1.15f)
            if (tailBottom > tailTop) {
                val exhaustPath = Path().apply {
                    moveTo(cx - 26.dp.toPx(), tailTop)
                    lineTo(cx + 26.dp.toPx(), tailTop)
                    lineTo(cx + 76.dp.toPx(), tailBottom)
                    lineTo(cx - 76.dp.toPx(), tailBottom)
                    close()
                }
                drawPath(
                    path = exhaustPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            ZikuGold,
                            tierFinColors.last(),
                            tierFinColors.first().copy(alpha = 0.6f),
                            Color.Transparent
                        ),
                        startY = tailTop,
                        endY = tailBottom
                    )
                )
            }

            for (i in 0..24) {
                val angle = (i * 29.0) + (p * 180.0)
                val rad = Math.toRadians(angle)
                val spreadX = (cos(rad) * (45.dp.toPx() + (i % 5) * 28.dp.toPx())).toFloat()
                val trailY = tailTop + ((i * 22.dp.toPx()) % (h * 0.45f))
                val sparkColor = when (i % 4) {
                    0 -> ZikuGold
                    1 -> tierFinColors.last()
                    2 -> ZikuCyan
                    else -> Color.White
                }
                drawCircle(
                    color = sparkColor.copy(alpha = 0.85f),
                    radius = (4 + (i % 5) * 1.8).dp.toPx(),
                    center = Offset(cx + spreadX, trailY)
                )
            }

            val bodyW = 92.dp.toPx()
            val bodyH = 210.dp.toPx()
            val topTip = Offset(cx, rocketY - bodyH * 0.55f)
            val bodyBottomY = rocketY + bodyH * 0.35f

            val leftFin = Path().apply {
                moveTo(cx - bodyW * 0.48f, bodyBottomY - 58.dp.toPx())
                lineTo(cx - bodyW * 1.05f, bodyBottomY + 26.dp.toPx())
                lineTo(cx - bodyW * 0.42f, bodyBottomY)
                close()
            }
            val rightFin = Path().apply {
                moveTo(cx + bodyW * 0.48f, bodyBottomY - 58.dp.toPx())
                lineTo(cx + bodyW * 1.05f, bodyBottomY + 26.dp.toPx())
                lineTo(cx + bodyW * 0.42f, bodyBottomY)
                close()
            }
            drawPath(leftFin, brush = Brush.linearGradient(tierFinColors))
            drawPath(rightFin, brush = Brush.linearGradient(tierFinColors))

            val fuselage = Path().apply {
                moveTo(topTip.x, topTip.y)
                cubicTo(
                    cx + bodyW * 0.68f, rocketY - bodyH * 0.15f,
                    cx + bodyW * 0.56f, bodyBottomY - 30.dp.toPx(),
                    cx + bodyW * 0.44f, bodyBottomY
                )
                lineTo(cx - bodyW * 0.44f, bodyBottomY)
                cubicTo(
                    cx - bodyW * 0.56f, bodyBottomY - 30.dp.toPx(),
                    cx - bodyW * 0.68f, rocketY - bodyH * 0.15f,
                    topTip.x, topTip.y
                )
                close()
            }
            drawPath(
                path = fuselage,
                brush = Brush.horizontalGradient(colors = tierBodyColors)
            )

            val noseCone = Path().apply {
                moveTo(topTip.x, topTip.y)
                lineTo(cx + bodyW * 0.36f, rocketY - bodyH * 0.22f)
                lineTo(cx - bodyW * 0.36f, rocketY - bodyH * 0.22f)
                close()
            }
            drawPath(noseCone, color = tierFinColors.first())

            drawCircle(
                color = Color(0xFF1E1B4B),
                radius = 24.dp.toPx(),
                center = Offset(cx, rocketY - 12.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, ZikuCyan, Color(0xFF023E8A))),
                radius = 18.dp.toPx(),
                center = Offset(cx, rocketY - 12.dp.toPx())
            )

            val nozzle = Path().apply {
                moveTo(cx - 24.dp.toPx(), bodyBottomY)
                lineTo(cx + 24.dp.toPx(), bodyBottomY)
                lineTo(cx + 32.dp.toPx(), bodyBottomY + 18.dp.toPx())
                lineTo(cx - 32.dp.toPx(), bodyBottomY + 18.dp.toPx())
                close()
            }
            drawPath(nozzle, color = Color(0xFF312E81))

            val flicker = 1f + 0.25f * sin(p * 45f)
            val flame = Path().apply {
                moveTo(cx - 24.dp.toPx(), bodyBottomY + 18.dp.toPx())
                lineTo(cx + 24.dp.toPx(), bodyBottomY + 18.dp.toPx())
                lineTo(cx, bodyBottomY + 92.dp.toPx() * flicker)
                close()
            }
            drawPath(
                path = flame,
                brush = Brush.verticalGradient(listOf(Color.White, ZikuGold, ZikuAmber, ZikuRuby))
            )
        }
    }
}

@Composable
fun GiftCelebrationOverlay(
    event: GiftCelebrationEvent?,
    onFinished: () -> Unit
) {
    if (event == null) return

    val progress = remember(event.id) { Animatable(0f) }
    val popScale = remember(event.id) { Animatable(0.45f) }

    LaunchedEffect(event.id) {
        popScale.animateTo(1.12f, animationSpec = tween(220, easing = FastOutSlowInEasing))
        popScale.animateTo(1f, animationSpec = tween(160, easing = LinearEasing))
        progress.animateTo(1f, animationSpec = tween(1500, easing = LinearEasing))
        onFinished()
    }

    val p = progress.value
    val fade = (1f - ((p - 0.72f).coerceAtLeast(0f) / 0.28f)).coerceIn(0f, 1f)
    val gift = event.gift

    val accent = gift.accentColor
    val categoryParticles = when (gift.category) {
        GiftCategory.RELATIONSHIP -> listOf("💖", "🌹", "💍", "💕", "✨", "🦢")
        GiftCategory.FAMILY -> listOf("🛡️", "👑", "🏆", "⭐", "🔥", "🦁")
        GiftCategory.LUCKY_COMBO -> listOf("🪙", "🍀", "💎", "🔥", "✨", "🧧")
        GiftCategory.ROCKET_CLASSIC -> listOf("✨", "🎉", "🪙", "⭐", gift.emoji, "🌟")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(fade)
    ) {
        // Animated bursting particles around the stage
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.44f
            for (i in 0..17) {
                val angle = Math.toRadians(i * 20.0 + (p * 90.0))
                val dist = (35.dp.toPx() + size.width * 0.42f * p) * (0.7f + (i % 3) * 0.2f)
                val x = cx + (cos(angle) * dist).toFloat()
                val y = cy + (sin(angle) * dist).toFloat() - (p * 75.dp.toPx())
                val color = when (i % 3) {
                    0 -> accent
                    1 -> ZikuGold
                    else -> ZikuCyan
                }
                drawCircle(
                    color = color.copy(alpha = (0.85f * (1f - p)).coerceIn(0f, 0.85f)),
                    radius = (5 + (i % 4) * 2).dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }

        // Floating Emoji Ring for Relationship / Family / Lucky gifts
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-40 - (p * 55f)).dp)
                .scale(popScale.value)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(categoryParticles[0], fontSize = 26.sp)
                    Text(categoryParticles[1], fontSize = 30.sp)
                    Text(categoryParticles[2], fontSize = 26.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = gift.emoji,
                    fontSize = 72.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = Color(0xFF140A2E).copy(alpha = 0.92f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(2.dp, accent)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (gift.isCombo || event.comboCount > 1) {
                            Surface(
                                color = ZikuMagenta,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ZikuGold)
                            ) {
                                Text(
                                    text = "🔥 COMBO x${event.comboCount}!",
                                    color = ZikuGold,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Text(
                            text = "${event.senderName} ➜ ${event.recipientName}",
                            color = ZikuCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = gift.name,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• ${formatIndianCoins(gift.coins)}",
                                color = ZikuGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                        if (gift.category == GiftCategory.RELATIONSHIP) {
                            Text(
                                text = "💞 Relationship Gift Blessing",
                                color = Color(0xFFF472B6),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (gift.category == GiftCategory.FAMILY) {
                            Text(
                                text = "🛡️ Family Glory +${formatIndianCoins(gift.coins)}",
                                color = ZikuEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
