package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoomSeat
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuRuby

/**
 * Clean 9-seat soft purple & champagne-gold medallion seat composable.
 * Removes heavy outer golden frames and replaces the '+' icon on empty seats
 * with a sculpted soft purple-gold seat/chair icon inside the medallion.
 */
@Composable
fun MaharajaThroneSeat(
    seat: RoomSeat,
    isHostThrone: Boolean,
    currentUid: String,
    activeSpeakers: Set<String>,
    onClick: (RoomSeat) -> Unit,
    modifier: Modifier = Modifier
) {
    val isOccupied = seat.occupantUid.isNotEmpty()
    val isMine = seat.occupantUid == currentUid
    val isSpeaking = isOccupied && !seat.muted &&
        (activeSpeakers.isEmpty() || activeSpeakers.contains(seat.occupantUid))

    val pulseAlpha: Float = if (isSpeaking) {
        val transition = rememberInfiniteTransition(label = "seat_speak_${seat.seatIndex}")
        val anim by transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(tween(750, easing = LinearEasing), RepeatMode.Reverse),
            label = "speak_aura"
        )
        anim
    } else {
        0f
    }

    // Soft Lavender-Purple + Champagne-Gold palette shared uniformly across all 9 seats
    val softPurpleLight = Color(0xFFB794F4)
    val softPurpleMid = Color(0xFF7C5AC2)
    val softPurpleDeep = Color(0xFF3E2473)
    val softGoldLight = Color(0xFFF6E3AE)
    val softGoldWarm = Color(0xFFD9B86C)

    val seatMedallionSize: Dp = if (isHostThrone) 60.dp else 54.dp
    val avatarSize: Dp = if (isHostThrone) 52.dp else 46.dp

    val seatDesc = when {
        isOccupied -> "Seat ${seat.seatIndex + 1}, ${seat.occupantName}"
        seat.locked -> "Locked seat ${seat.seatIndex + 1}"
        isHostThrone -> "Empty host seat"
        else -> "Take seat ${seat.seatIndex + 1}"
    }

    val ringBrush = remember(seat.locked, isSpeaking) {
        when {
            seat.locked -> Brush.linearGradient(listOf(ZikuRuby.copy(alpha = 0.85f), softGoldWarm.copy(alpha = 0.7f)))
            isSpeaking -> Brush.linearGradient(listOf(ZikuCyan, softGoldLight, softPurpleLight))
            else -> Brush.linearGradient(listOf(softGoldLight, softPurpleLight, softGoldWarm))
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .then(if (isHostThrone) Modifier.width(104.dp) else Modifier)
            .clickable { onClick(seat) }
            .semantics { contentDescription = seatDesc }
            .testTag("voice_seat_${seat.seatIndex}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(seatMedallionSize + 6.dp)
        ) {
            if (isSpeaking) {
                Box(
                    modifier = Modifier
                        .size(seatMedallionSize + 6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    softPurpleLight.copy(alpha = 0.35f * pulseAlpha),
                                    softGoldLight.copy(alpha = 0.22f * pulseAlpha),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            if (isOccupied) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(seatMedallionSize)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        softPurpleMid.copy(alpha = 0.42f),
                                        softGoldWarm.copy(alpha = 0.18f),
                                        softPurpleDeep.copy(alpha = 0.85f)
                                    )
                                )
                            )
                            .border(width = 1.6.dp, brush = ringBrush, shape = CircleShape)
                            .padding(2.dp)
                    ) {
                        FramedAvatar(
                            photoUrl = seat.occupantPhotoUrl,
                            displayName = seat.occupantName,
                            equippedFrame = seat.equippedFrame,
                            size = avatarSize,
                            isSpeaking = isSpeaking
                        )
                    }

                    // Compact Mic Status Pill on corner of seat
                    Box(
                        modifier = Modifier
                            .offset(x = 1.dp, y = 1.dp)
                            .size(17.dp)
                            .clip(CircleShape)
                            .background(if (seat.muted) ZikuRuby else ZikuEmerald)
                            .border(1.2.dp, softGoldLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (seat.muted) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(9.dp)
                        )
                    }
                }
            } else {
                // Clean soft purple + soft gold circular seat medallion with a sculpted Seat icon inside (no '+' icon, no outer frame)
                Box(
                    modifier = Modifier
                        .size(seatMedallionSize)
                        .clip(CircleShape)
                        .background(
                            brush = if (seat.locked) {
                                Brush.radialGradient(listOf(Color(0xFF4C142B), Color(0xFF281038)))
                            } else {
                                Brush.radialGradient(
                                    listOf(
                                        softGoldLight.copy(alpha = 0.28f),
                                        softPurpleLight.copy(alpha = 0.42f),
                                        softPurpleDeep.copy(alpha = 0.88f)
                                    )
                                )
                            }
                        )
                        .border(width = 1.6.dp, brush = ringBrush, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (seat.locked) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked Seat",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(if (isHostThrone) 22.dp else 18.dp)
                        )
                    } else {
                        SoftRoyalSeatGlyph(
                            isHost = isHostThrone,
                            softPurpleLight = softPurpleLight,
                            softPurpleDeep = softPurpleDeep,
                            softGoldLight = softGoldLight,
                            softGoldWarm = softGoldWarm,
                            modifier = Modifier.size(if (isHostThrone) 34.dp else 30.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        // Clean Soft Purple & Champagne Gold Nameplate Pill
        Surface(
            color = when {
                seat.locked -> Color(0xFF3E1228).copy(alpha = 0.85f)
                isOccupied -> Color(0xFF432578).copy(alpha = 0.90f)
                else -> Color(0xFF361D63).copy(alpha = 0.78f)
            },
            shape = RoundedCornerShape(50),
            border = BorderStroke(
                width = 0.8.dp,
                color = when {
                    seat.locked -> ZikuRuby.copy(alpha = 0.6f)
                    isOccupied || isHostThrone -> softGoldWarm.copy(alpha = 0.85f)
                    else -> softPurpleLight.copy(alpha = 0.55f)
                }
            )
        ) {
            Text(
                text = when {
                    isOccupied && isMine -> "${seat.occupantName} (You)"
                    isOccupied -> seat.occupantName
                    seat.locked -> "Locked"
                    isHostThrone -> "Host Seat"
                    else -> "Seat ${seat.seatIndex + 1}"
                },
                fontSize = if (isHostThrone) 10.sp else 9.sp,
                fontWeight = if (isOccupied || isHostThrone) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = when {
                    seat.locked -> Color(0xFFFCA5A5)
                    isOccupied -> softGoldLight
                    else -> Color(0xFFEDE2FF)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        if (isOccupied && (seat.vipLevel > 0 || seat.svipLevel > 0)) {
            Spacer(modifier = Modifier.height(2.dp))
            VipSvipBadgePill(vipLevel = seat.vipLevel, svipLevel = seat.svipLevel)
        }
    }
}

/**
 * Custom seat / lounge chair glyph in soft purple & champagne gold drawn inside each empty seat.
 */
@Composable
private fun SoftRoyalSeatGlyph(
    isHost: Boolean,
    softPurpleLight: Color,
    softPurpleDeep: Color,
    softGoldLight: Color,
    softGoldWarm: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        val goldStroke = Brush.linearGradient(listOf(softGoldLight, softGoldWarm))
        val cushionBrush = Brush.verticalGradient(
            listOf(
                softPurpleLight.copy(alpha = 0.92f),
                softPurpleDeep.copy(alpha = 0.95f)
            )
        )

        // Small subtle crown glint only for Host Seat
        if (isHost) {
            val crown = Path().apply {
                moveTo(cx - w * 0.16f, h * 0.16f)
                lineTo(cx - w * 0.20f, h * 0.06f)
                lineTo(cx - w * 0.07f, h * 0.11f)
                lineTo(cx, h * 0.03f)
                lineTo(cx + w * 0.07f, h * 0.11f)
                lineTo(cx + w * 0.20f, h * 0.06f)
                lineTo(cx + w * 0.16f, h * 0.16f)
                close()
            }
            drawPath(crown, brush = goldStroke)
        }

        // Seat backrest
        val backrestTop = if (isHost) h * 0.20f else h * 0.16f
        val backrest = Path().apply {
            moveTo(cx - w * 0.25f, h * 0.54f)
            lineTo(cx - w * 0.27f, backrestTop + h * 0.10f)
            quadraticTo(cx, backrestTop - h * 0.06f, cx + w * 0.27f, backrestTop + h * 0.10f)
            lineTo(cx + w * 0.25f, h * 0.54f)
            close()
        }
        drawPath(backrest, brush = cushionBrush)
        drawPath(
            backrest,
            brush = goldStroke,
            style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)
        )

        // Inner soft gold jewel accent on backrest
        drawCircle(
            color = softGoldLight.copy(alpha = 0.85f),
            radius = w * 0.045f,
            center = Offset(cx, backrestTop + h * 0.16f)
        )

        // Left & right curved armrests
        drawRoundRect(
            brush = goldStroke,
            topLeft = Offset(cx - w * 0.36f, h * 0.45f),
            size = Size(w * 0.11f, h * 0.26f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRoundRect(
            brush = goldStroke,
            topLeft = Offset(cx + w * 0.25f, h * 0.45f),
            size = Size(w * 0.11f, h * 0.26f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )

        // Plush Seat Cushion
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(softGoldWarm, softGoldLight, softGoldWarm)),
            topLeft = Offset(cx - w * 0.30f, h * 0.58f),
            size = Size(w * 0.60f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            color = softPurpleLight.copy(alpha = 0.65f),
            topLeft = Offset(cx - w * 0.25f, h * 0.56f),
            size = Size(w * 0.50f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )

        // Base legs / stand
        drawLine(
            brush = goldStroke,
            start = Offset(cx - w * 0.22f, h * 0.72f),
            end = Offset(cx - w * 0.26f, h * 0.86f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            brush = goldStroke,
            start = Offset(cx + w * 0.22f, h * 0.72f),
            end = Offset(cx + w * 0.26f, h * 0.86f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawRoundRect(
            brush = goldStroke,
            topLeft = Offset(cx - w * 0.30f, h * 0.84f),
            size = Size(w * 0.60f, h * 0.06f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
    }
}
