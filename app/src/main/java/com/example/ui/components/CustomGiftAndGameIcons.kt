package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.GiftItem
import com.example.data.ZikuRoomGameId
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuRuby
import com.example.ui.theme.ZikuViolet

/**
 * Custom Royal Jeweled Gift Chest icon for the Voice Room Dock & Toolbox.
 */
@Composable
fun ZikuStyledGiftBoxIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Open Gift Box" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Ribbon bow loops
        drawOval(
            color = ZikuGold,
            topLeft = Offset(w * 0.24f, h * 0.08f),
            size = Size(w * 0.25f, h * 0.20f),
            style = Stroke(width = 2.dp.toPx())
        )
        drawOval(
            color = ZikuGold,
            topLeft = Offset(w * 0.51f, h * 0.08f),
            size = Size(w * 0.25f, h * 0.20f),
            style = Stroke(width = 2.dp.toPx())
        )
        // Box Lid
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFD166), Color(0xFFFFF3B0), Color(0xFFFF9F1C))),
            topLeft = Offset(w * 0.12f, h * 0.26f),
            size = Size(w * 0.76f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        // Box Base
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFBCFE8))),
            topLeft = Offset(w * 0.17f, h * 0.45f),
            size = Size(w * 0.66f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        // Center Vertical Golden Ribbon & Clasp Diamond
        drawRect(
            color = ZikuMagenta,
            topLeft = Offset(w * 0.44f, h * 0.26f),
            size = Size(w * 0.12f, h * 0.63f)
        )
        drawCircle(
            color = ZikuGold,
            radius = w * 0.08f,
            center = Offset(w * 0.50f, h * 0.36f)
        )
        // Sparkle star top-right
        drawCircle(color = Color.White, radius = w * 0.05f, center = Offset(w * 0.86f, h * 0.16f))
    }
}

/**
 * Custom Holographic Crystal Neon Arcade Shield + Joypad icon for Voice Room Dock & Toolbox.
 */
@Composable
fun ZikuStyledGamePadIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Open Room Games" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        // Outer neon hexagonal arcade crest
        val shield = Path().apply {
            moveTo(cx, h * 0.06f)
            lineTo(w * 0.90f, h * 0.28f)
            lineTo(w * 0.84f, h * 0.74f)
            lineTo(cx, h * 0.94f)
            lineTo(w * 0.16f, h * 0.74f)
            lineTo(w * 0.10f, h * 0.28f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.linearGradient(
                listOf(Color(0xFF6D28D9), Color(0xFFDB2777), Color(0xFF06B6D4))
            )
        )
        drawPath(
            path = shield,
            color = ZikuGold,
            style = Stroke(width = 1.35.dp.toPx(), join = StrokeJoin.Round)
        )

        // Sleek sculpted futuristic visor pad inside
        val pad = Path().apply {
            moveTo(w * 0.27f, h * 0.36f)
            lineTo(w * 0.73f, h * 0.36f)
            quadraticTo(w * 0.84f, h * 0.40f, w * 0.80f, h * 0.64f)
            quadraticTo(w * 0.76f, h * 0.75f, w * 0.65f, h * 0.68f)
            lineTo(w * 0.58f, h * 0.60f)
            lineTo(w * 0.42f, h * 0.60f)
            lineTo(w * 0.35f, h * 0.68f)
            quadraticTo(w * 0.24f, h * 0.75f, w * 0.20f, h * 0.64f)
            quadraticTo(w * 0.16f, h * 0.40f, w * 0.27f, h * 0.36f)
            close()
        }
        drawPath(pad, color = Color(0xFF130826))
        drawPath(pad, color = Color.White.copy(alpha = 0.8f), style = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round))

        // Glowing cyan D-pad
        drawLine(ZikuCyan, Offset(w * 0.27f, h * 0.49f), Offset(w * 0.40f, h * 0.49f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
        drawLine(ZikuCyan, Offset(w * 0.335f, h * 0.42f), Offset(w * 0.335f, h * 0.56f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)

        // Gold & Magenta action gems + top crown dot
        drawCircle(ZikuGold, radius = w * 0.055f, center = Offset(w * 0.63f, h * 0.45f))
        drawCircle(ZikuMagenta, radius = w * 0.055f, center = Offset(w * 0.71f, h * 0.53f))
        drawCircle(ZikuGold, radius = w * 0.045f, center = Offset(cx, h * 0.20f))
    }
}

/**
 * Renders 9 bespoke custom vector medallions — one unique icon for every room game.
 */
@Composable
fun ZikuUniqueGameIcon(
    gameId: ZikuRoomGameId,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = gameId.name }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        when (gameId) {
            // 1. Lucky Fruit — Glowing Emerald & Ruby Twin Cherries + Gold Jackpot Star
            ZikuRoomGameId.SOLID_LUCKY_FRUIT -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(ZikuEmerald.copy(alpha = 0.38f), Color.Transparent)),
                    radius = w * 0.48f,
                    center = Offset(cx, cy)
                )
                // Curved golden stems
                val stemL = Path().apply {
                    moveTo(w * 0.34f, h * 0.56f)
                    quadraticTo(w * 0.44f, h * 0.22f, w * 0.56f, h * 0.16f)
                }
                val stemR = Path().apply {
                    moveTo(w * 0.66f, h * 0.58f)
                    quadraticTo(w * 0.62f, h * 0.28f, w * 0.56f, h * 0.16f)
                }
                drawPath(stemL, ZikuGold, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
                drawPath(stemR, ZikuGold, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
                // Leaf
                val leaf = Path().apply {
                    moveTo(w * 0.56f, h * 0.16f)
                    quadraticTo(w * 0.76f, h * 0.12f, w * 0.74f, h * 0.28f)
                    quadraticTo(w * 0.62f, h * 0.28f, w * 0.56f, h * 0.16f)
                    close()
                }
                drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF86EFAC), ZikuEmerald)))
                // Twin crystal cherries
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFB4C2), ZikuRuby, Color(0xFF881337))),
                    radius = w * 0.17f,
                    center = Offset(w * 0.34f, h * 0.67f)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFD6A5), Color(0xFFFF6D00), ZikuRuby)),
                    radius = w * 0.17f,
                    center = Offset(w * 0.66f, h * 0.70f)
                )
                drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.045f, center = Offset(w * 0.28f, h * 0.61f))
                drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.045f, center = Offset(w * 0.60f, h * 0.64f))
            }

            // 2. Royal 777 Slots — Golden Vegas Crown + Triple Neon Reel Bars
            ZikuRoomGameId.SOLID_ROYAL_777 -> {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF7C3AED), Color(0xFF3B0764))),
                    topLeft = Offset(w * 0.12f, h * 0.26f),
                    size = Size(w * 0.76f, h * 0.60f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                )
                drawRoundRect(
                    color = ZikuGold,
                    topLeft = Offset(w * 0.12f, h * 0.26f),
                    size = Size(w * 0.76f, h * 0.60f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = Stroke(width = 2.dp.toPx())
                )
                // Royal 3-peak crown above slot box
                val crown = Path().apply {
                    moveTo(w * 0.26f, h * 0.28f)
                    lineTo(w * 0.22f, h * 0.12f)
                    lineTo(w * 0.39f, h * 0.20f)
                    lineTo(cx, h * 0.08f)
                    lineTo(w * 0.61f, h * 0.20f)
                    lineTo(w * 0.78f, h * 0.12f)
                    lineTo(w * 0.74f, h * 0.28f)
                    close()
                }
                drawPath(crown, Brush.verticalGradient(listOf(Color.White, ZikuGold, ZikuAmber)))
                // Three stylized neon '7' strokes inside 3 reel windows
                listOf(0.28f, 0.50f, 0.72f).forEach { rx ->
                    drawRoundRect(
                        color = Color(0xFF14052E),
                        topLeft = Offset(w * (rx - 0.09f), h * 0.36f),
                        size = Size(w * 0.18f, h * 0.40f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                    )
                    val seven = Path().apply {
                        moveTo(w * (rx - 0.055f), h * 0.44f)
                        lineTo(w * (rx + 0.055f), h * 0.44f)
                        lineTo(w * (rx - 0.02f), h * 0.68f)
                    }
                    drawPath(seven, ZikuGold, style = Stroke(width = 2.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }

            // 3. Dragon Vault — Mystic Jade 3x3 Shield + Fiery Amber Dragon Core
            ZikuRoomGameId.SOLID_DRAGON_VAULT -> {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF064E3B))),
                    topLeft = Offset(w * 0.14f, h * 0.14f),
                    size = Size(w * 0.72f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
                drawRoundRect(
                    color = ZikuGold,
                    topLeft = Offset(w * 0.14f, h * 0.14f),
                    size = Size(w * 0.72f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                    style = Stroke(width = 2.dp.toPx())
                )
                // 3x3 mini vault studs
                for (r in 0 until 3) {
                    for (c in 0 until 3) {
                        val isCenter = r == 1 && c == 1
                        drawCircle(
                            color = if (isCenter) ZikuGold else ZikuEmerald.copy(alpha = 0.7f),
                            radius = if (isCenter) w * 0.11f else w * 0.06f,
                            center = Offset(w * (0.31f + c * 0.19f), h * (0.31f + r * 0.19f))
                        )
                    }
                }
                // Slit dragon pupil in center orb
                drawLine(Color(0xFF7F1D1D), Offset(cx, h * 0.43f), Offset(cx, h * 0.57f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }

            // 4. Ziku Rocket Crash — Curved Neon Ascent Trajectory + Plasma Rocket
            ZikuRoomGameId.CRASH_ZIKU_ORBIT -> {
                drawCircle(
                    color = ZikuMagenta.copy(alpha = 0.25f),
                    radius = w * 0.44f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = ZikuCyan.copy(alpha = 0.55f),
                    radius = w * 0.44f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                // Ascending trajectory arc
                val curve = Path().apply {
                    moveTo(w * 0.18f, h * 0.78f)
                    quadraticTo(w * 0.52f, h * 0.70f, w * 0.76f, h * 0.24f)
                }
                drawPath(
                    curve,
                    brush = Brush.linearGradient(listOf(ZikuMagenta, ZikuGold)),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                // Sleek angled rocket nose at tip
                val nose = Path().apply {
                    moveTo(w * 0.84f, h * 0.16f)
                    lineTo(w * 0.79f, h * 0.36f)
                    lineTo(w * 0.64f, h * 0.23f)
                    close()
                }
                drawPath(nose, Color.White)
                drawCircle(ZikuCyan, radius = w * 0.06f, center = Offset(w * 0.74f, h * 0.26f))
                drawCircle(ZikuGold, radius = w * 0.055f, center = Offset(w * 0.18f, h * 0.78f))
            }

            // 5. HyperNova Jet — Mach Speedometer Arc + Delta Fighter Jet
            ZikuRoomGameId.CRASH_HYPER_JET -> {
                drawArc(
                    brush = Brush.sweepGradient(listOf(ZikuCyan, ZikuMagenta, ZikuGold)),
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.12f),
                    size = Size(w * 0.76f, h * 0.76f),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )
                // Supersonic delta fighter wing silhouette
                val jet = Path().apply {
                    moveTo(cx, h * 0.18f)
                    lineTo(w * 0.78f, h * 0.68f)
                    lineTo(w * 0.57f, h * 0.60f)
                    lineTo(cx, h * 0.78f)
                    lineTo(w * 0.43f, h * 0.60f)
                    lineTo(w * 0.22f, h * 0.68f)
                    close()
                }
                drawPath(jet, Brush.verticalGradient(listOf(Color.White, ZikuCyan)))
                drawCircle(ZikuGold, radius = w * 0.06f, center = Offset(cx, h * 0.44f))
            }

            // 6. Greedy Ferris Wheel — Golden 8-Spoke Ferris Wheel + Gem Pods
            ZikuRoomGameId.GREEDY_FERRIS -> {
                val r = w * 0.36f
                drawCircle(ZikuGold, radius = r, center = Offset(cx, cy), style = Stroke(width = 2.4.dp.toPx()))
                for (i in 0 until 8) {
                    val a = (i * 45.0) * kotlin.math.PI / 180.0
                    val px = cx + (r * kotlin.math.cos(a)).toFloat()
                    val py = cy + (r * kotlin.math.sin(a)).toFloat()
                    drawLine(Color(0xFFFFD54F).copy(alpha = 0.75f), Offset(cx, cy), Offset(px, py), strokeWidth = 1.4.dp.toPx())
                    drawCircle(
                        color = if (i % 2 == 0) ZikuGold else ZikuCyan,
                        radius = w * 0.075f,
                        center = Offset(px, py)
                    )
                }
                drawCircle(ZikuRuby, radius = w * 0.12f, center = Offset(cx, cy))
                drawCircle(ZikuGold, radius = w * 0.055f, center = Offset(cx, cy))
            }

            // 7. Royal Banquet — Crimson Velvet Cloche Dome + Imperial Gem Chalice
            ZikuRoomGameId.GREEDY_BANQUET -> {
                // Serving platter rim
                drawRoundRect(
                    color = ZikuGold,
                    topLeft = Offset(w * 0.12f, h * 0.70f),
                    size = Size(w * 0.76f, h * 0.12f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                // Royal cloche dome
                drawArc(
                    brush = Brush.verticalGradient(listOf(Color(0xFFF43F5E), Color(0xFF9F1239))),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.18f, h * 0.32f),
                    size = Size(w * 0.64f, h * 0.76f)
                )
                drawArc(
                    color = ZikuGold,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.32f),
                    size = Size(w * 0.64f, h * 0.76f),
                    style = Stroke(width = 2.dp.toPx())
                )
                // Crown knob on top
                drawCircle(ZikuGold, radius = w * 0.08f, center = Offset(cx, h * 0.24f))
                drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.36f, h * 0.48f))
            }

            // 8. Cyber Spin — Electric Octagon Holo-Radar + Laser Target Sweep
            ZikuRoomGameId.GREEDY_CYBER -> {
                val oct = Path().apply {
                    for (i in 0 until 8) {
                        val a = (-22.5 + i * 45.0) * kotlin.math.PI / 180.0
                        val x = cx + (w * 0.40f * kotlin.math.cos(a)).toFloat()
                        val y = cy + (h * 0.40f * kotlin.math.sin(a)).toFloat()
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                drawPath(oct, ZikuMidnight)
                drawPath(oct, ZikuCyan, style = Stroke(width = 2.2.dp.toPx()))
                drawCircle(Color(0xFFE879F9), radius = w * 0.24f, center = Offset(cx, cy), style = Stroke(width = 1.6.dp.toPx()))
                drawLine(ZikuCyan, Offset(cx, cy), Offset(w * 0.76f, h * 0.24f), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(ZikuGold, radius = w * 0.09f, center = Offset(cx, cy))
            }

            // 9. Jungle Totem — Golden Tribal Totem Shield + Emerald Leaves
            ZikuRoomGameId.GREEDY_SAFARI -> {
                // Carved stone totem plaque
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFB45309))),
                    topLeft = Offset(w * 0.24f, h * 0.14f),
                    size = Size(w * 0.52f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                )
                drawRoundRect(
                    color = Color(0xFF22C55E),
                    topLeft = Offset(w * 0.24f, h * 0.14f),
                    size = Size(w * 0.52f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = Stroke(width = 2.dp.toPx())
                )
                // Glowing emerald eyes & sun crest
                drawCircle(Color(0xFF052E16), radius = w * 0.07f, center = Offset(w * 0.40f, h * 0.42f))
                drawCircle(Color(0xFF052E16), radius = w * 0.07f, center = Offset(w * 0.60f, h * 0.42f))
                drawCircle(Color(0xFF4ADE80), radius = w * 0.035f, center = Offset(w * 0.40f, h * 0.42f))
                drawCircle(Color(0xFF4ADE80), radius = w * 0.035f, center = Offset(w * 0.60f, h * 0.42f))
                drawRoundRect(
                    color = Color(0xFF451A03),
                    topLeft = Offset(w * 0.36f, h * 0.60f),
                    size = Size(w * 0.28f, h * 0.12f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
            }
        }
    }
}

/**
 * Renders a bespoke custom-drawn vector emblem on a glowing jewel pedestal
 * for every single gift inside the Gift Box.
 */
@Composable
fun ZikuCustomGiftEmblem(
    gift: GiftItem,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        gift.accentColor.copy(alpha = 0.38f),
                        Color(0xFF281054),
                        Color(0xFF150730)
                    )
                )
            )
            .border(1.5.dp, gift.accentColor.copy(alpha = 0.75f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawGiftVectorArtwork(gift.id, gift.accentColor)
        }
    }
}

private fun DrawScope.drawGiftVectorArtwork(giftId: String, accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f

    // Subtle sparkle stars on every pedestal
    drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.025f, center = Offset(w * 0.22f, h * 0.22f))
    drawCircle(ZikuGold.copy(alpha = 0.9f), radius = w * 0.022f, center = Offset(w * 0.80f, h * 0.25f))

    when (giftId) {
        // 1. Lucky 777 — Emerald 4-leaf lucky clover + golden core
        "lucky_777" -> {
            val r = w * 0.14f
            val offsets = listOf(
                Offset(cx - r * 0.75f, cy - r * 0.75f),
                Offset(cx + r * 0.75f, cy - r * 0.75f),
                Offset(cx - r * 0.75f, cy + r * 0.55f),
                Offset(cx + r * 0.75f, cy + r * 0.55f)
            )
            offsets.forEach { pt ->
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF86EFAC), ZikuEmerald)),
                    radius = r,
                    center = pt
                )
            }
            drawLine(ZikuEmerald, Offset(cx, cy + r * 0.4f), Offset(cx, h * 0.84f), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(ZikuGold, radius = w * 0.08f, center = Offset(cx, cy - h * 0.02f))
        }

        // 2. Lucky Diamond — Faceted multi-prism gem
        "lucky_gem" -> {
            val outer = Path().apply {
                moveTo(w * 0.30f, h * 0.24f)
                lineTo(w * 0.70f, h * 0.24f)
                lineTo(w * 0.84f, h * 0.44f)
                lineTo(cx, h * 0.82f)
                lineTo(w * 0.16f, h * 0.44f)
                close()
            }
            drawPath(outer, Brush.verticalGradient(listOf(Color.White, ZikuCyan, Color(0xFF0284C7))))
            drawLine(Color.White, Offset(w * 0.16f, h * 0.44f), Offset(w * 0.84f, h * 0.44f), strokeWidth = 1.4.dp.toPx())
            drawLine(Color.White.copy(alpha = 0.8f), Offset(w * 0.30f, h * 0.24f), Offset(cx, h * 0.82f), strokeWidth = 1.2.dp.toPx())
            drawLine(Color.White.copy(alpha = 0.8f), Offset(w * 0.70f, h * 0.24f), Offset(cx, h * 0.82f), strokeWidth = 1.2.dp.toPx())
        }

        // 3. Lucky Coin Pot — Glowing Gold Cauldron + Stacked Coins
        "lucky_rain" -> {
            // Coins peeking out top
            drawCircle(ZikuGold, radius = w * 0.11f, center = Offset(w * 0.38f, h * 0.34f))
            drawCircle(Color(0xFFFFF59D), radius = w * 0.11f, center = Offset(w * 0.62f, h * 0.34f))
            drawCircle(ZikuAmber, radius = w * 0.12f, center = Offset(cx, h * 0.29f))
            // Pot body
            drawOval(
                brush = Brush.verticalGradient(listOf(ZikuGold, Color(0xFFB45309))),
                topLeft = Offset(w * 0.22f, h * 0.38f),
                size = Size(w * 0.56f, h * 0.44f)
            )
            // Rim
            drawRoundRect(
                color = Color(0xFFFFF3B0),
                topLeft = Offset(w * 0.20f, h * 0.36f),
                size = Size(w * 0.60f, h * 0.10f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
        }

        // 4. Lucky Crown — 5-peak jeweled sovereign crown
        "lucky_crown" -> {
            val crown = Path().apply {
                moveTo(w * 0.18f, h * 0.70f)
                lineTo(w * 0.14f, h * 0.30f)
                lineTo(w * 0.35f, h * 0.48f)
                lineTo(cx, h * 0.22f)
                lineTo(w * 0.65f, h * 0.48f)
                lineTo(w * 0.86f, h * 0.30f)
                lineTo(w * 0.82f, h * 0.70f)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(Color.White, ZikuGold, ZikuAmber)))
            drawCircle(ZikuRuby, radius = w * 0.055f, center = Offset(cx, h * 0.54f))
            drawCircle(ZikuCyan, radius = w * 0.04f, center = Offset(w * 0.32f, h * 0.58f))
            drawCircle(ZikuCyan, radius = w * 0.04f, center = Offset(w * 0.68f, h * 0.58f))
        }

        // 10. Family Lion Crest — Heraldic Shield with Golden Mane Sunburst
        "fam_lion" -> {
            val shield = Path().apply {
                moveTo(w * 0.22f, h * 0.20f)
                lineTo(w * 0.78f, h * 0.20f)
                lineTo(w * 0.78f, h * 0.55f)
                quadraticTo(cx, h * 0.85f, cx, h * 0.85f)
                quadraticTo(cx, h * 0.85f, w * 0.22f, h * 0.55f)
                close()
            }
            drawPath(shield, Brush.verticalGradient(listOf(Color(0xFF581C87), Color(0xFF2E1065))))
            drawPath(shield, ZikuGold, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
            // Lion Mane Crown
            drawCircle(ZikuAmber, radius = w * 0.19f, center = Offset(cx, h * 0.48f))
            drawCircle(ZikuGold, radius = w * 0.12f, center = Offset(cx, h * 0.48f))
            drawCircle(Color(0xFF3B0764), radius = w * 0.025f, center = Offset(w * 0.45f, h * 0.46f))
            drawCircle(Color(0xFF3B0764), radius = w * 0.025f, center = Offset(w * 0.55f, h * 0.46f))
            drawCircle(ZikuRuby, radius = w * 0.03f, center = Offset(cx, h * 0.52f))
        }

        // 5. Super Lucky Bag — Crimson Silk Fortune Pouch
        "lucky_bag" -> {
            drawOval(
                brush = Brush.verticalGradient(listOf(ZikuMagenta, Color(0xFF9D174D))),
                topLeft = Offset(w * 0.22f, h * 0.36f),
                size = Size(w * 0.56f, h * 0.48f)
            )
            val neck = Path().apply {
                moveTo(w * 0.34f, h * 0.22f)
                lineTo(w * 0.66f, h * 0.22f)
                lineTo(w * 0.58f, h * 0.40f)
                lineTo(w * 0.42f, h * 0.40f)
                close()
            }
            drawPath(neck, ZikuMagenta)
            drawRoundRect(
                color = ZikuGold,
                topLeft = Offset(w * 0.36f, h * 0.35f),
                size = Size(w * 0.28f, h * 0.07f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
            drawCircle(ZikuGold, radius = w * 0.11f, center = Offset(cx, h * 0.62f))
        }

        // 6. Eternal Rose Heart — Double Jeweled Love Heart
        "rel_rose_heart" -> {
            val heart = Path().apply {
                moveTo(cx, h * 0.78f)
                cubicTo(w * 0.12f, h * 0.56f, w * 0.14f, h * 0.22f, cx, h * 0.36f)
                cubicTo(w * 0.86f, h * 0.22f, w * 0.88f, h * 0.56f, cx, h * 0.78f)
                close()
            }
            drawPath(heart, Brush.verticalGradient(listOf(ZikuMagenta, ZikuRuby)))
            drawPath(heart, ZikuGold.copy(alpha = 0.9f), style = Stroke(width = 1.6.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.55f), radius = w * 0.07f, center = Offset(w * 0.36f, h * 0.38f))
        }

        // 13. Crystal Rose — Sculpted Velvet Rose Blossom + Emerald Stem
        "rose" -> {
            // Stem & leaves
            drawLine(ZikuEmerald, Offset(cx, h * 0.54f), Offset(cx, h * 0.84f), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
            val leafL = Path().apply {
                moveTo(cx, h * 0.70f); quadraticTo(w * 0.28f, h * 0.60f, w * 0.26f, h * 0.72f); quadraticTo(w * 0.36f, h * 0.78f, cx, h * 0.70f); close()
            }
            val leafR = Path().apply {
                moveTo(cx, h * 0.66f); quadraticTo(w * 0.72f, h * 0.56f, w * 0.74f, h * 0.68f); quadraticTo(w * 0.64f, h * 0.74f, cx, h * 0.66f); close()
            }
            drawPath(leafL, ZikuEmerald)
            drawPath(leafR, ZikuEmerald)
            // Rose petals
            drawCircle(Color(0xFFBE123C), radius = w * 0.20f, center = Offset(cx, h * 0.38f))
            drawCircle(Color(0xFFFB7185), radius = w * 0.14f, center = Offset(w * 0.45f, h * 0.35f))
            drawCircle(Color(0xFFFDA4AF), radius = w * 0.11f, center = Offset(w * 0.55f, h * 0.36f))
            drawCircle(Color(0xFFFFE4E6), radius = w * 0.06f, center = Offset(cx, h * 0.37f))
        }

        // 7. Starlight Ring — Platinum Ring + Giant Starburst Diamond
        "rel_proposal" -> {
            drawCircle(
                brush = Brush.sweepGradient(listOf(ZikuGold, Color.White, ZikuCyan, ZikuGold)),
                radius = w * 0.24f,
                center = Offset(cx, h * 0.60f),
                style = Stroke(width = 3.8.dp.toPx())
            )
            val gem = Path().apply {
                moveTo(w * 0.36f, h * 0.22f)
                lineTo(w * 0.64f, h * 0.22f)
                lineTo(w * 0.72f, h * 0.34f)
                lineTo(cx, h * 0.46f)
                lineTo(w * 0.28f, h * 0.34f)
                close()
            }
            drawPath(gem, Brush.verticalGradient(listOf(Color.White, ZikuCyan)))
        }

        // 8. True Love Swan — Pearl-Pink Love Arch Ribbon
        "rel_swan" -> {
            drawOval(
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF472B6))),
                topLeft = Offset(w * 0.22f, h * 0.50f),
                size = Size(w * 0.56f, h * 0.28f)
            )
            val neck = Path().apply {
                moveTo(w * 0.36f, h * 0.58f)
                cubicTo(w * 0.22f, h * 0.34f, w * 0.42f, h * 0.18f, cx, h * 0.34f)
                cubicTo(w * 0.58f, h * 0.18f, w * 0.78f, h * 0.34f, w * 0.64f, h * 0.58f)
            }
            drawPath(neck, Color.White, style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(ZikuMagenta, radius = w * 0.07f, center = Offset(cx, h * 0.44f))
        }

        // 9. Couple Sky Castle — Pink Romantic Dome Pavilion + Heart Arch
        "rel_castle" -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFF472B6), Color(0xFFBE185D))),
                topLeft = Offset(w * 0.24f, h * 0.44f),
                size = Size(w * 0.52f, h * 0.36f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
            )
            // Twin romantic domes
            drawCircle(Color(0xFFFBCFE8), radius = w * 0.13f, center = Offset(w * 0.36f, h * 0.42f))
            drawCircle(Color(0xFFFBCFE8), radius = w * 0.13f, center = Offset(w * 0.64f, h * 0.42f))
            // Heart crest above
            val miniHeart = Path().apply {
                moveTo(cx, h * 0.36f)
                cubicTo(w * 0.36f, h * 0.26f, w * 0.38f, h * 0.16f, cx, h * 0.22f)
                cubicTo(w * 0.62f, h * 0.16f, w * 0.64f, h * 0.26f, cx, h * 0.36f)
                close()
            }
            drawPath(miniHeart, ZikuGold)
            drawRoundRect(Color.White, topLeft = Offset(w * 0.42f, h * 0.58f), size = Size(w * 0.16f, h * 0.22f), cornerRadius = CornerRadius(14f, 14f))
        }

        // 17. Sky Citadel — Royal Violet & Gold Fortress
        "castle" -> {
            drawRect(ZikuViolet, topLeft = Offset(w * 0.36f, h * 0.38f), size = Size(w * 0.28f, h * 0.42f))
            drawRect(accent, topLeft = Offset(w * 0.20f, h * 0.48f), size = Size(w * 0.16f, h * 0.32f))
            drawRect(accent, topLeft = Offset(w * 0.64f, h * 0.48f), size = Size(w * 0.16f, h * 0.32f))
            val spire = Path().apply {
                moveTo(w * 0.34f, h * 0.38f); lineTo(cx, h * 0.16f); lineTo(w * 0.66f, h * 0.38f); close()
            }
            drawPath(spire, ZikuGold)
            val leftSpire = Path().apply {
                moveTo(w * 0.18f, h * 0.48f); lineTo(w * 0.28f, h * 0.30f); lineTo(w * 0.38f, h * 0.48f); close()
            }
            drawPath(leftSpire, ZikuGold)
            val rightSpire = Path().apply {
                moveTo(w * 0.62f, h * 0.48f); lineTo(w * 0.72f, h * 0.30f); lineTo(w * 0.82f, h * 0.48f); close()
            }
            drawPath(rightSpire, ZikuGold)
            drawRoundRect(ZikuGold, topLeft = Offset(w * 0.44f, h * 0.62f), size = Size(w * 0.12f, h * 0.18f), cornerRadius = CornerRadius(8f, 8f))
        }

        // 11. Squad Victory Cup — Winged Golden Trophy
        "fam_trophy" -> {
            drawOval(
                color = ZikuGold,
                topLeft = Offset(w * 0.18f, h * 0.28f),
                size = Size(w * 0.64f, h * 0.26f),
                style = Stroke(width = 2.4.dp.toPx())
            )
            val cup = Path().apply {
                moveTo(w * 0.28f, h * 0.22f)
                lineTo(w * 0.72f, h * 0.22f)
                quadraticTo(w * 0.70f, h * 0.56f, cx, h * 0.60f)
                quadraticTo(w * 0.30f, h * 0.56f, w * 0.28f, h * 0.22f)
                close()
            }
            drawPath(cup, Brush.verticalGradient(listOf(Color.White, ZikuGold, ZikuAmber)))
            drawRect(ZikuGold, topLeft = Offset(w * 0.45f, h * 0.58f), size = Size(w * 0.10f, h * 0.14f))
            drawRoundRect(ZikuAmber, topLeft = Offset(w * 0.32f, h * 0.72f), size = Size(w * 0.36f, h * 0.10f), cornerRadius = CornerRadius(6f, 6f))
        }

        // 12. Imperial Family Yacht
        "fam_yacht" -> {
            val cabin = Path().apply {
                moveTo(w * 0.30f, h * 0.52f); lineTo(w * 0.38f, h * 0.34f); lineTo(w * 0.66f, h * 0.34f); lineTo(w * 0.74f, h * 0.52f); close()
            }
            drawPath(cabin, Color.White)
            val hull = Path().apply {
                moveTo(w * 0.14f, h * 0.52f); lineTo(w * 0.86f, h * 0.52f); lineTo(w * 0.76f, h * 0.68f); lineTo(w * 0.20f, h * 0.68f); close()
            }
            drawPath(hull, Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), ZikuCyan)))
            drawLine(ZikuCyan, Offset(w * 0.16f, h * 0.76f), Offset(w * 0.84f, h * 0.76f), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
        }

        // 14. Neon Mic — Golden Studio Mic with Cyan Sonic Arcs
        "mic" -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(ZikuGold, ZikuCyan)),
                topLeft = Offset(w * 0.37f, h * 0.20f),
                size = Size(w * 0.26f, h * 0.38f),
                cornerRadius = CornerRadius(w * 0.13f, w * 0.13f)
            )
            drawArc(
                color = Color.White,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.30f, h * 0.32f),
                size = Size(w * 0.40f, h * 0.34f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawLine(Color.White, Offset(cx, h * 0.66f), Offset(cx, h * 0.80f), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(ZikuCyan, Offset(w * 0.36f, h * 0.80f), Offset(w * 0.64f, h * 0.80f), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
        }

        // 15. Cyber Drift — Futuristic Supercar Silhouette
        "car" -> {
            val body = Path().apply {
                moveTo(w * 0.14f, h * 0.60f)
                lineTo(w * 0.26f, h * 0.44f)
                lineTo(w * 0.56f, h * 0.38f)
                lineTo(w * 0.84f, h * 0.52f)
                lineTo(w * 0.86f, h * 0.62f)
                lineTo(w * 0.14f, h * 0.62f)
                close()
            }
            drawPath(body, Brush.horizontalGradient(listOf(Color(0xFF2563EB), ZikuCyan)))
            drawCircle(ZikuGold, radius = w * 0.08f, center = Offset(w * 0.30f, h * 0.64f))
            drawCircle(ZikuGold, radius = w * 0.08f, center = Offset(w * 0.72f, h * 0.64f))
            drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.30f, h * 0.64f))
            drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.72f, h * 0.64f))
        }

        // 16. Ziku Rocket — Chrome-Gold Starliner with Plasma Flames
        "rocket" -> {
            val flame = Path().apply {
                moveTo(w * 0.42f, h * 0.64f); lineTo(cx, h * 0.86f); lineTo(w * 0.58f, h * 0.64f); close()
            }
            drawPath(flame, Brush.verticalGradient(listOf(ZikuGold, ZikuMagenta)))
            val body = Path().apply {
                moveTo(cx, h * 0.16f)
                quadraticTo(w * 0.70f, h * 0.38f, w * 0.62f, h * 0.66f)
                lineTo(w * 0.38f, h * 0.66f)
                quadraticTo(w * 0.30f, h * 0.38f, cx, h * 0.16f)
                close()
            }
            drawPath(body, Brush.verticalGradient(listOf(Color.White, ZikuGold)))
            drawCircle(ZikuCyan, radius = w * 0.07f, center = Offset(cx, h * 0.44f))
        }

        // 18. Inferno Dragon — Crimson-Gold Winged Dragon Crest
        else -> {
            val wingL = Path().apply {
                moveTo(cx, h * 0.54f); lineTo(w * 0.14f, h * 0.28f); lineTo(w * 0.24f, h * 0.62f); close()
            }
            val wingR = Path().apply {
                moveTo(cx, h * 0.54f); lineTo(w * 0.86f, h * 0.28f); lineTo(w * 0.76f, h * 0.62f); close()
            }
            drawPath(wingL, Brush.verticalGradient(listOf(ZikuGold, ZikuRuby)))
            drawPath(wingR, Brush.verticalGradient(listOf(ZikuGold, ZikuRuby)))
            val core = Path().apply {
                moveTo(cx, h * 0.20f); lineTo(w * 0.64f, h * 0.50f); lineTo(cx, h * 0.82f); lineTo(w * 0.36f, h * 0.50f); close()
            }
            drawPath(core, Brush.verticalGradient(listOf(ZikuGold, ZikuMagenta)))
        }
    }
}
