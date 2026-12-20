package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.data.ZikuCatalog
import com.example.ui.theme.ZikuCardElevated
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FramedAvatar(
    photoUrl: String,
    displayName: String,
    equippedFrame: String,
    size: Dp = 64.dp,
    isSpeaking: Boolean = false,
    animateFrame: Boolean = true
) {
    val frameSpec = ZikuCatalog.findFrameSpec(equippedFrame)
    val shouldAnimate = animateFrame && (frameSpec != null || isSpeaking)

    val spin: Float
    val pulse: Float
    if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "frame_anim")
        val animSpin by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
            label = "spin"
        )
        val animPulse by transition.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
            label = "pulse"
        )
        spin = animSpin
        pulse = animPulse
    } else {
        spin = 0f
        pulse = 1f
    }

    val sweepBrush = androidx.compose.runtime.remember(frameSpec?.code) {
        frameSpec?.let {
            Brush.sweepGradient(
                listOf(it.primaryColor, it.secondaryColor, it.accentColor, it.primaryColor)
            )
        }
    }
    val spikePath = androidx.compose.runtime.remember { Path() }
    val outerSize = size + 18.dp

    Box(
        modifier = Modifier.size(outerSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = (size.toPx() / 2f) + 3.dp.toPx()

            if (isSpeaking) {
                drawCircle(
                    color = ZikuCyan.copy(alpha = 0.28f),
                    radius = radius * pulse + 4.dp.toPx(),
                    center = center
                )
            }

            if (frameSpec != null && sweepBrush != null) {
                // Fierce outer rotating aura
                rotate(degrees = spin, pivot = center) {
                    drawCircle(
                        brush = sweepBrush,
                        radius = radius + 2.dp.toPx(),
                        center = center,
                        style = Stroke(width = if (frameSpec.isSvip) 4.5.dp.toPx() else 3.2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Draw sharp crown/dragon spikes around the frame based on tier
                    val spikeCount = if (frameSpec.isSvip) 8 + (frameSpec.level / 2) else 4 + (frameSpec.level / 2)
                    val innerR = radius + 1.dp.toPx()
                    val outerR = radius + if (frameSpec.isSvip) 8.dp.toPx() else 5.dp.toPx()
                    val spikeColor = frameSpec.accentColor.copy(alpha = 0.9f)
                    for (i in 0 until spikeCount) {
                        val angleRad = Math.toRadians((360.0 / spikeCount) * i)
                        val tipX = center.x + (cos(angleRad) * outerR).toFloat()
                        val tipY = center.y + (sin(angleRad) * outerR).toFloat()
                        val leftX = center.x + (cos(angleRad - 0.14) * innerR).toFloat()
                        val leftY = center.y + (sin(angleRad - 0.14) * innerR).toFloat()
                        val rightX = center.x + (cos(angleRad + 0.14) * innerR).toFloat()
                        val rightY = center.y + (sin(angleRad + 0.14) * innerR).toFloat()
                        spikePath.reset()
                        spikePath.moveTo(leftX, leftY)
                        spikePath.lineTo(tipX, tipY)
                        spikePath.lineTo(rightX, rightY)
                        spikePath.close()
                        drawPath(spikePath, color = spikeColor)
                    }
                }

                // SVIP Wing flares on left and right
                if (frameSpec.isSvip) {
                    val wingColor = frameSpec.primaryColor.copy(alpha = 0.85f)
                    spikePath.reset()
                    spikePath.moveTo(center.x - radius, center.y)
                    spikePath.lineTo(center.x - radius - 9.dp.toPx(), center.y - 8.dp.toPx())
                    spikePath.lineTo(center.x - radius - 5.dp.toPx(), center.y + 5.dp.toPx())
                    spikePath.close()
                    drawPath(spikePath, color = wingColor)

                    spikePath.reset()
                    spikePath.moveTo(center.x + radius, center.y)
                    spikePath.lineTo(center.x + radius + 9.dp.toPx(), center.y - 8.dp.toPx())
                    spikePath.lineTo(center.x + radius + 5.dp.toPx(), center.y + 5.dp.toPx())
                    spikePath.close()
                    drawPath(spikePath, color = wingColor)
                }
            } else {
                drawCircle(
                    color = Color.White.copy(alpha = 0.25f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(ZikuCardElevated),
            contentAlignment = Alignment.Center
        ) {
            if (photoUrl.isNotBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(model = photoUrl),
                    contentDescription = displayName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                val initials = displayName.trim().take(1).uppercase().ifEmpty { "Z" }
                if (displayName.isBlank()) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
                } else {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleLarge,
                        color = frameSpec?.accentColor ?: ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun VipSvipBadgePill(
    vipLevel: Int,
    svipLevel: Int,
    modifier: Modifier = Modifier
) {
    if (svipLevel > 0) {
        val spec = ZikuCatalog.findFrameSpec("SVIP_$svipLevel")
        val primary = spec?.primaryColor ?: ZikuMagenta
        val secondary = spec?.secondaryColor ?: ZikuGold
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.horizontalGradient(listOf(primary, secondary)))
                .border(1.dp, ZikuGold.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                .padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "SVIP $svipLevel",
                tint = ZikuGold,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "SVIP $svipLevel",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    } else if (vipLevel > 0) {
        val spec = ZikuCatalog.findFrameSpec("VIP_$vipLevel")
        val primary = spec?.primaryColor ?: ZikuCyan
        val secondary = spec?.secondaryColor ?: ZikuMagenta
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.horizontalGradient(listOf(primary, secondary)))
                .padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = "VIP $vipLevel",
                tint = Color.White,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "VIP $vipLevel",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
