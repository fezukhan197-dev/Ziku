package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta

/**
 * Unique Royal Clasp Wallet icon with peeking golden coin and diamond fastener.
 */
@Composable
fun ZikuStyledWalletIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Wallet" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Peeking golden coin above wallet fold
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF3B0), ZikuGold, ZikuAmber)),
            radius = w * 0.16f,
            center = Offset(w * 0.62f, h * 0.24f)
        )
        drawCircle(
            color = Color(0xFF78350F),
            radius = w * 0.08f,
            center = Offset(w * 0.62f, h * 0.24f),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Back card / inner pocket lip
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF6D28D9), Color(0xFF4C1D95))),
            topLeft = Offset(w * 0.14f, h * 0.20f),
            size = Size(w * 0.68f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )

        // Main luxury wallet body
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFFFFE58F), Color(0xFFF59E0B), Color(0xFFB45309))
            ),
            topLeft = Offset(w * 0.09f, h * 0.29f),
            size = Size(w * 0.78f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = Offset(w * 0.11f, h * 0.31f),
            size = Size(w * 0.74f, h * 0.52f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = 1.dp.toPx())
        )

        // Curved stitch accent line
        drawLine(
            color = Color(0xFF78350F).copy(alpha = 0.5f),
            start = Offset(w * 0.17f, h * 0.40f),
            end = Offset(w * 0.56f, h * 0.40f),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Right-side royal clasp strap
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF2E1065), Color(0xFF581C87))),
            topLeft = Offset(w * 0.58f, h * 0.46f),
            size = Size(w * 0.34f, h * 0.23f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        drawRoundRect(
            color = ZikuGold,
            topLeft = Offset(w * 0.58f, h * 0.46f),
            size = Size(w * 0.34f, h * 0.23f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Glowing cyan jewel stud on clasp
        drawCircle(
            color = ZikuCyan,
            radius = w * 0.06f,
            center = Offset(w * 0.69f, h * 0.575f)
        )
    }
}

/**
 * Unique Royal Couture Party Gown icon for Dress Store.
 */
@Composable
fun ZikuStyledDressIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Dress Store" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Mini crown accent above neckline
        val crown = Path().apply {
            moveTo(w * 0.39f, h * 0.17f)
            lineTo(w * 0.42f, h * 0.09f)
            lineTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.58f, h * 0.09f)
            lineTo(w * 0.61f, h * 0.17f)
            close()
        }
        drawPath(crown, color = ZikuGold)

        // Shoulder straps
        drawLine(
            color = Color(0xFFFFD166),
            start = Offset(w * 0.36f, h * 0.20f),
            end = Offset(w * 0.39f, h * 0.30f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFFFD166),
            start = Offset(w * 0.64f, h * 0.20f),
            end = Offset(w * 0.61f, h * 0.30f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Sculpted sweetheart bodice
        val bodice = Path().apply {
            moveTo(w * 0.34f, h * 0.29f)
            quadraticTo(w * 0.42f, h * 0.24f, w * 0.50f, h * 0.30f)
            quadraticTo(w * 0.58f, h * 0.24f, w * 0.66f, h * 0.29f)
            lineTo(w * 0.60f, h * 0.47f)
            lineTo(w * 0.40f, h * 0.47f)
            close()
        }
        drawPath(
            path = bodice,
            brush = Brush.verticalGradient(listOf(Color(0xFFFF8FAB), Color(0xFFEC4899)))
        )

        // Flowing pleated ballroom skirt
        val skirt = Path().apply {
            moveTo(w * 0.39f, h * 0.47f)
            lineTo(w * 0.61f, h * 0.47f)
            quadraticTo(w * 0.80f, h * 0.68f, w * 0.85f, h * 0.86f)
            quadraticTo(w * 0.68f, h * 0.92f, w * 0.50f, h * 0.88f)
            quadraticTo(w * 0.32f, h * 0.92f, w * 0.15f, h * 0.86f)
            quadraticTo(w * 0.20f, h * 0.68f, w * 0.39f, h * 0.47f)
            close()
        }
        drawPath(
            path = skirt,
            brush = Brush.verticalGradient(
                listOf(Color(0xFFF43F5E), Color(0xFFBE185D), Color(0xFF701A75))
            )
        )
        drawPath(
            path = skirt,
            color = Color.White.copy(alpha = 0.5f),
            style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round)
        )

        // Dress pleat shimmer lines
        drawLine(
            color = Color.White.copy(alpha = 0.38f),
            start = Offset(w * 0.45f, h * 0.52f),
            end = Offset(w * 0.34f, h * 0.84f),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White.copy(alpha = 0.38f),
            start = Offset(w * 0.55f, h * 0.52f),
            end = Offset(w * 0.66f, h * 0.84f),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Golden waist sash + jewel
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(ZikuGold, Color.White, ZikuAmber)),
            topLeft = Offset(w * 0.37f, h * 0.45f),
            size = Size(w * 0.26f, h * 0.06f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawCircle(color = ZikuCyan, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.48f))

        // Twinkling sparkle accents
        drawCircle(color = Color.White, radius = w * 0.04f, center = Offset(w * 0.20f, h * 0.36f))
        drawCircle(color = ZikuGold, radius = w * 0.045f, center = Offset(w * 0.82f, h * 0.42f))
    }
}

/**
 * Unique Royal Treasure Satchel Bag icon for Inventory Bag.
 */
@Composable
fun ZikuStyledBagIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Bag" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Arched golden top carry handle
        val handle = Path().apply {
            moveTo(w * 0.34f, h * 0.29f)
            cubicTo(w * 0.34f, h * 0.11f, w * 0.66f, h * 0.11f, w * 0.66f, h * 0.29f)
        }
        drawPath(
            path = handle,
            brush = Brush.horizontalGradient(listOf(ZikuGold, Color.White, ZikuAmber)),
            style = Stroke(width = 2.3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Satchel main body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF06B6D4), Color(0xFF2563EB), Color(0xFF312E81))),
            topLeft = Offset(w * 0.13f, h * 0.27f),
            size = Size(w * 0.74f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.15f, w * 0.15f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = Offset(w * 0.13f, h * 0.27f),
            size = Size(w * 0.74f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.15f, w * 0.15f),
            style = Stroke(width = 1.1.dp.toPx())
        )

        // Royal V-curved top satchel flap
        val flap = Path().apply {
            moveTo(w * 0.14f, h * 0.29f)
            lineTo(w * 0.86f, h * 0.29f)
            lineTo(w * 0.84f, h * 0.49f)
            quadraticTo(w * 0.50f, h * 0.62f, w * 0.16f, h * 0.49f)
            close()
        }
        drawPath(
            path = flap,
            brush = Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF6366F1)))
        )
        drawPath(
            path = flap,
            color = ZikuGold.copy(alpha = 0.85f),
            style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round)
        )

        // Twin vertical golden buckle straps
        drawRoundRect(
            color = ZikuGold,
            topLeft = Offset(w * 0.29f, h * 0.41f),
            size = Size(w * 0.08f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = ZikuGold,
            topLeft = Offset(w * 0.63f, h * 0.41f),
            size = Size(w * 0.08f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )

        // Center diamond lock emblem
        val gem = Path().apply {
            moveTo(w * 0.50f, h * 0.47f)
            lineTo(w * 0.59f, h * 0.57f)
            lineTo(w * 0.50f, h * 0.68f)
            lineTo(w * 0.41f, h * 0.57f)
            close()
        }
        drawPath(gem, color = ZikuGold)
        drawCircle(color = Color.White, radius = w * 0.035f, center = Offset(w * 0.50f, h * 0.57f))
    }
}

/**
 * Unique Twin-Bond VIP Invite Friend icon with golden '+' burst badge.
 */
@Composable
fun ZikuStyledInviteFriendIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Invite Friends" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Secondary companion silhouette behind-right
        drawCircle(
            color = Color(0xFFA7F3D0).copy(alpha = 0.85f),
            radius = w * 0.11f,
            center = Offset(w * 0.62f, h * 0.34f)
        )
        val backShoulders = Path().apply {
            moveTo(w * 0.46f, h * 0.72f)
            quadraticTo(w * 0.62f, h * 0.49f, w * 0.78f, h * 0.72f)
            close()
        }
        drawPath(backShoulders, color = Color(0xFF6EE7B7).copy(alpha = 0.7f))

        // Primary friend silhouette (front-left)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, Color(0xFFD1FAE5))),
            radius = w * 0.155f,
            center = Offset(w * 0.37f, h * 0.33f)
        )
        val frontShoulders = Path().apply {
            moveTo(w * 0.13f, h * 0.82f)
            quadraticTo(w * 0.37f, h * 0.49f, w * 0.61f, h * 0.82f)
            quadraticTo(w * 0.37f, h * 0.88f, w * 0.13f, h * 0.82f)
            close()
        }
        drawPath(
            path = frontShoulders,
            brush = Brush.verticalGradient(listOf(Color.White, ZikuEmerald))
        )

        // Golden VIP '+' Invite Crest Badge (top-right)
        val badgeCenter = Offset(w * 0.76f, h * 0.25f)
        drawCircle(
            brush = Brush.linearGradient(listOf(ZikuGold, ZikuAmber)),
            radius = w * 0.18f,
            center = badgeCenter
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.18f,
            center = badgeCenter,
            style = Stroke(width = 1.1.dp.toPx())
        )
        val plusInk = Color(0xFF281800)
        drawLine(
            color = plusInk,
            start = Offset(badgeCenter.x - w * 0.085f, badgeCenter.y),
            end = Offset(badgeCenter.x + w * 0.085f, badgeCenter.y),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = plusInk,
            start = Offset(badgeCenter.x, badgeCenter.y - w * 0.085f),
            end = Offset(badgeCenter.x, badgeCenter.y + w * 0.085f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

/**
 * Unique Imperial Voice-Stage Room icon: crowned party archway with live equalizer bars,
 * plus optional '+' creation crest.
 */
@Composable
fun ZikuStyledRoomIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    showPlusBadge: Boolean = false,
    tintOverride: Color? = null
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = if (showPlusBadge) "Create voice room" else "Voice Room" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Mini royal crown peak above room stage
        val roofCrown = Path().apply {
            moveTo(w * 0.26f, h * 0.24f)
            lineTo(w * 0.34f, h * 0.12f)
            lineTo(w * 0.43f, h * 0.20f)
            lineTo(w * 0.50f, h * 0.09f)
            lineTo(w * 0.57f, h * 0.20f)
            lineTo(w * 0.66f, h * 0.12f)
            lineTo(w * 0.74f, h * 0.24f)
            close()
        }
        drawPath(
            path = roofCrown,
            color = tintOverride ?: Color(0xFF3A0F73)
        )

        // Room stage arch frame
        val archFrame = Path().apply {
            moveTo(w * 0.16f, h * 0.30f)
            quadraticTo(w * 0.50f, h * 0.20f, w * 0.84f, h * 0.30f)
            lineTo(w * 0.84f, h * 0.78f)
            quadraticTo(w * 0.84f, h * 0.88f, w * 0.72f, h * 0.88f)
            lineTo(w * 0.28f, h * 0.88f)
            quadraticTo(w * 0.16f, h * 0.88f, w * 0.16f, h * 0.78f)
            close()
        }
        if (tintOverride != null) {
            drawPath(
                path = archFrame,
                color = tintOverride.copy(alpha = 0.22f)
            )
            drawPath(
                path = archFrame,
                color = tintOverride,
                style = Stroke(width = 1.9.dp.toPx(), join = StrokeJoin.Round)
            )
        } else {
            drawPath(
                path = archFrame,
                brush = Brush.verticalGradient(listOf(Color(0xFF4C1D95), Color(0xFF1F0A3D)))
            )
            drawPath(
                path = archFrame,
                brush = Brush.horizontalGradient(listOf(ZikuMagenta, Color.White, ZikuCyan)),
                style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round)
            )
        }

        // Live voice-room equalizer bars inside the room portal
        val barColor1 = tintOverride ?: ZikuCyan
        val barColor2 = tintOverride ?: ZikuGold
        val barColor3 = tintOverride ?: ZikuMagenta
        drawLine(
            color = barColor1,
            start = Offset(w * 0.35f, h * 0.51f),
            end = Offset(w * 0.35f, h * 0.72f),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = barColor2,
            start = Offset(w * 0.50f, h * 0.40f),
            end = Offset(w * 0.50f, h * 0.75f),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = barColor3,
            start = Offset(w * 0.65f, h * 0.49f),
            end = Offset(w * 0.65f, h * 0.72f),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        if (showPlusBadge) {
            val badgeCenter = Offset(w * 0.80f, h * 0.24f)
            drawCircle(
                color = Color(0xFF280B4D),
                radius = w * 0.17f,
                center = badgeCenter
            )
            drawCircle(
                color = ZikuGold,
                radius = w * 0.17f,
                center = badgeCenter,
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawLine(
                color = Color.White,
                start = Offset(badgeCenter.x - w * 0.08f, badgeCenter.y),
                end = Offset(badgeCenter.x + w * 0.08f, badgeCenter.y),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(badgeCenter.x, badgeCenter.y - w * 0.08f),
                end = Offset(badgeCenter.x, badgeCenter.y + w * 0.08f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Custom Orbital Party Rocket icon used inside the Voice Room (event bar, launcher, and toolbox).
 */
@Composable
fun ZikuStyledRocketIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Room Rocket" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Exhaust plasma flame (bottom-left diagonal)
        val outerFlame = Path().apply {
            moveTo(w * 0.24f, h * 0.62f)
            lineTo(w * 0.08f, h * 0.92f)
            lineTo(w * 0.38f, h * 0.76f)
            close()
        }
        drawPath(
            path = outerFlame,
            brush = Brush.linearGradient(listOf(ZikuGold, ZikuMagenta, Color(0xFFFB7185)))
        )
        val innerFlame = Path().apply {
            moveTo(w * 0.26f, h * 0.66f)
            lineTo(w * 0.16f, h * 0.84f)
            lineTo(w * 0.34f, h * 0.74f)
            close()
        }
        drawPath(path = innerFlame, color = Color.White)

        // Swept booster wings
        val upperFin = Path().apply {
            moveTo(w * 0.42f, h * 0.36f)
            lineTo(w * 0.18f, h * 0.34f)
            lineTo(w * 0.30f, h * 0.56f)
            close()
        }
        val lowerFin = Path().apply {
            moveTo(w * 0.64f, h * 0.58f)
            lineTo(w * 0.66f, h * 0.82f)
            lineTo(w * 0.44f, h * 0.70f)
            close()
        }
        drawPath(upperFin, brush = Brush.linearGradient(listOf(ZikuMagenta, Color(0xFF7C3AED))))
        drawPath(lowerFin, brush = Brush.linearGradient(listOf(ZikuMagenta, Color(0xFF7C3AED))))

        // Sleek angled rocket fuselage (bottom-left to top-right)
        val hull = Path().apply {
            moveTo(w * 0.88f, h * 0.12f) // Nose tip
            cubicTo(w * 0.84f, h * 0.42f, w * 0.66f, h * 0.62f, w * 0.38f, h * 0.76f)
            lineTo(w * 0.24f, h * 0.62f)
            cubicTo(w * 0.38f, h * 0.34f, w * 0.58f, h * 0.16f, w * 0.88f, h * 0.12f)
            close()
        }
        drawPath(
            path = hull,
            brush = Brush.linearGradient(
                listOf(Color(0xFFFFF8E1), Color(0xFFF6E09E), ZikuGold, Color(0xFFD97706))
            )
        )
        drawPath(
            path = hull,
            color = Color.White.copy(alpha = 0.7f),
            style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round)
        )

        // Nose cone crimson-purple stripe
        val nose = Path().apply {
            moveTo(w * 0.88f, h * 0.12f)
            lineTo(w * 0.78f, h * 0.34f)
            lineTo(w * 0.66f, h * 0.22f)
            close()
        }
        drawPath(nose, brush = Brush.linearGradient(listOf(ZikuMagenta, Color(0xFF6D28D9))))

        // Luminous Cyan Cosmic Window
        drawCircle(
            color = Color(0xFF1E1B4B),
            radius = w * 0.12f,
            center = Offset(w * 0.56f, h * 0.44f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, ZikuCyan, Color(0xFF0284C7))),
            radius = w * 0.09f,
            center = Offset(w * 0.56f, h * 0.44f)
        )

        // Starlight glints
        drawCircle(color = ZikuCyan, radius = w * 0.04f, center = Offset(w * 0.24f, h * 0.18f))
        drawCircle(color = ZikuGold, radius = w * 0.035f, center = Offset(w * 0.84f, h * 0.68f))
    }
}

