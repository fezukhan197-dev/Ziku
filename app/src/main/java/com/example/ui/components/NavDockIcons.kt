package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuViolet

private val UnselectedLilac = Color(0xFFC4B5FD)

/**
 * Custom Royal Sound-Villa Home icon: pitched roof, rounded villa body,
 * and glowing live sound-equalizer bars inside the doorway.
 */
@Composable
fun ZikuStyledHomeIcon(
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 0.96f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "homeIconScale"
    )
    Canvas(
        modifier = modifier
            .size(26.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { contentDescription = "Home" }
    ) {
        val w = size.width
        val h = size.height
        val strokePx = 1.9.dp.toPx()

        val houseBody = Path().apply {
            moveTo(w * 0.17f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.83f, h * 0.44f)
            lineTo(w * 0.83f, h * 0.78f)
            quadraticTo(w * 0.83f, h * 0.88f, w * 0.71f, h * 0.88f)
            lineTo(w * 0.29f, h * 0.88f)
            quadraticTo(w * 0.17f, h * 0.88f, w * 0.17f, h * 0.78f)
            close()
        }

        if (selected) {
            drawPath(
                path = houseBody,
                brush = Brush.verticalGradient(listOf(ZikuGold, ZikuAmber))
            )
            // Outer royal roof eaves accent
            val roofPath = Path().apply {
                moveTo(w * 0.08f, h * 0.48f)
                lineTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.92f, h * 0.48f)
            }
            drawPath(
                path = roofPath,
                brush = Brush.horizontalGradient(listOf(ZikuMagenta, Color.White, ZikuGold)),
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Glowing 3-bar soundwave doorway inside villa
            val darkInk = Color(0xFF280B4D)
            drawLine(darkInk, Offset(w * 0.38f, h * 0.58f), Offset(w * 0.38f, h * 0.74f), strokeWidth = 2.1.dp.toPx(), cap = StrokeCap.Round)
            drawLine(darkInk, Offset(w * 0.50f, h * 0.49f), Offset(w * 0.50f, h * 0.74f), strokeWidth = 2.3.dp.toPx(), cap = StrokeCap.Round)
            drawLine(darkInk, Offset(w * 0.62f, h * 0.58f), Offset(w * 0.62f, h * 0.74f), strokeWidth = 2.1.dp.toPx(), cap = StrokeCap.Round)
        } else {
            drawPath(
                path = houseBody,
                color = UnselectedLilac.copy(alpha = 0.12f)
            )
            drawPath(
                path = houseBody,
                color = UnselectedLilac,
                style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Minimal arch + wave inside
            drawLine(UnselectedLilac, Offset(w * 0.41f, h * 0.60f), Offset(w * 0.41f, h * 0.73f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
            drawLine(UnselectedLilac, Offset(w * 0.50f, h * 0.53f), Offset(w * 0.50f, h * 0.73f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
            drawLine(UnselectedLilac, Offset(w * 0.59f, h * 0.60f), Offset(w * 0.59f, h * 0.73f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

/**
 * Unique Royal Neon Message-Envelope Crest icon: winged speech-card with V-fold seal,
 * audio-chat pulse line, and floating star accent.
 */
@Composable
fun ZikuStyledMessageIcon(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 26.dp
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 0.96f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "msgIconScale"
    )
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { contentDescription = "Message" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = 1.85.dp.toPx()

        // Left & right sleek neon speed-wings behind chat envelope
        val wingLeft = Path().apply {
            moveTo(w * 0.16f, h * 0.38f)
            lineTo(w * 0.04f, h * 0.30f)
            lineTo(w * 0.12f, h * 0.48f)
        }
        val wingRight = Path().apply {
            moveTo(w * 0.84f, h * 0.38f)
            lineTo(w * 0.96f, h * 0.30f)
            lineTo(w * 0.88f, h * 0.48f)
        }
        drawPath(
            path = wingLeft,
            color = if (selected) ZikuGold else UnselectedLilac.copy(alpha = 0.7f),
            style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = wingRight,
            color = if (selected) ZikuCyan else UnselectedLilac.copy(alpha = 0.7f),
            style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Primary rounded hexagonal chat-envelope body with corner speech pointer
        val msgBody = Path().apply {
            moveTo(w * 0.22f, h * 0.20f)
            lineTo(w * 0.78f, h * 0.20f)
            quadraticTo(w * 0.88f, h * 0.20f, w * 0.88f, h * 0.33f)
            lineTo(w * 0.88f, h * 0.64f)
            quadraticTo(w * 0.88f, h * 0.76f, w * 0.76f, h * 0.76f)
            lineTo(w * 0.38f, h * 0.76f)
            lineTo(w * 0.21f, h * 0.90f)
            lineTo(w * 0.24f, h * 0.75f)
            quadraticTo(w * 0.12f, h * 0.73f, w * 0.12f, h * 0.62f)
            lineTo(w * 0.12f, h * 0.33f)
            quadraticTo(w * 0.12f, h * 0.20f, w * 0.22f, h * 0.20f)
            close()
        }

        // Inner envelope V-fold + seal heart/gem
        val flapFold = Path().apply {
            moveTo(w * 0.20f, h * 0.30f)
            lineTo(w * 0.50f, h * 0.53f)
            lineTo(w * 0.80f, h * 0.30f)
        }

        if (selected) {
            drawPath(
                path = msgBody,
                brush = Brush.linearGradient(listOf(ZikuMagenta, ZikuViolet, ZikuCyan))
            )
            drawPath(
                path = msgBody,
                color = ZikuGold,
                style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)
            )
            drawPath(
                path = flapFold,
                color = Color.White,
                style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(
                color = ZikuGold,
                radius = w * 0.065f,
                center = Offset(w * 0.50f, h * 0.53f)
            )
            // Tiny golden star spark top-right
            drawCircle(
                color = Color.White,
                radius = w * 0.045f,
                center = Offset(w * 0.84f, h * 0.16f)
            )
        } else {
            drawPath(
                path = msgBody,
                color = Color(0xFF1D0A3E)
            )
            drawPath(
                path = msgBody,
                color = UnselectedLilac,
                style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = flapFold,
                color = UnselectedLilac.copy(alpha = 0.85f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(
                color = ZikuCyan.copy(alpha = 0.8f),
                radius = w * 0.045f,
                center = Offset(w * 0.50f, h * 0.53f)
            )
        }
    }
}

/**
 * Custom VIP Crowned Crest Profile icon: royal shield halo around a crisp bust silhouette
 * topped by a 3-peak golden crown.
 */
@Composable
fun ZikuStyledProfileIcon(
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 0.96f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "profileIconScale"
    )
    Canvas(
        modifier = modifier
            .size(26.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { contentDescription = "Profile" }
    ) {
        val w = size.width
        val h = size.height
        val strokePx = 1.85.dp.toPx()

        // Mini 3-point Royal Crown floating above medallion
        val crown = Path().apply {
            moveTo(w * 0.31f, h * 0.25f)
            lineTo(w * 0.34f, h * 0.11f)
            lineTo(w * 0.43f, h * 0.19f)
            lineTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.57f, h * 0.19f)
            lineTo(w * 0.66f, h * 0.11f)
            lineTo(w * 0.69f, h * 0.25f)
            close()
        }

        // Crest circle halo
        val crestCenter = Offset(w * 0.50f, h * 0.58f)
        val crestRadius = w * 0.33f

        if (selected) {
            drawPath(
                path = crown,
                brush = Brush.horizontalGradient(listOf(ZikuGold, Color.White, ZikuAmber))
            )
            drawCircle(
                brush = Brush.linearGradient(listOf(ZikuViolet, ZikuMagenta)),
                radius = crestRadius,
                center = crestCenter
            )
            drawCircle(
                color = ZikuGold,
                radius = crestRadius,
                center = crestCenter,
                style = Stroke(width = 1.9.dp.toPx())
            )
            // Head & shoulders inside golden crest
            drawCircle(
                color = ZikuGold,
                radius = w * 0.105f,
                center = Offset(w * 0.50f, h * 0.48f)
            )
            val shoulders = Path().apply {
                moveTo(w * 0.31f, h * 0.77f)
                quadraticTo(w * 0.50f, h * 0.59f, w * 0.69f, h * 0.77f)
            }
            drawPath(
                path = shoulders,
                color = ZikuGold,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
        } else {
            drawPath(
                path = crown,
                color = UnselectedLilac.copy(alpha = 0.85f),
                style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)
            )
            drawCircle(
                color = UnselectedLilac,
                radius = crestRadius,
                center = crestCenter,
                style = Stroke(width = strokePx)
            )
            drawCircle(
                color = UnselectedLilac,
                radius = w * 0.095f,
                center = Offset(w * 0.50f, h * 0.49f),
                style = Stroke(width = 1.6.dp.toPx())
            )
            val shoulders = Path().apply {
                moveTo(w * 0.33f, h * 0.76f)
                quadraticTo(w * 0.50f, h * 0.60f, w * 0.67f, h * 0.76f)
            }
            drawPath(
                path = shoulders,
                color = UnselectedLilac,
                style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
