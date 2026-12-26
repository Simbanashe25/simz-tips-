package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.CrestStyle
import com.example.data.LeagueId
import com.example.data.Team
import com.example.ui.theme.VerdanaFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Loads real club logos from team.logoUrl (provided by PitchAPI) via Coil,
 * falling back seamlessly to a crisp geometric Canvas crest while loading
 * or when no image URL is available.
 */
@Composable
fun TeamCrestBadge(
    team: Team,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val logoUrl = team.logoUrl?.takeIf { it.isNotBlank() }
    val isPreview = LocalInspectionMode.current
    var logoLoaded by remember(logoUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (!logoLoaded) {
            VectorTeamCrest(team = team, size = size)
        }

        if (!isPreview && logoUrl != null) {
            val context = LocalContext.current
            val request = remember(logoUrl, context) {
                ImageRequest.Builder(context)
                    .data(logoUrl)
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = "${team.name} logo",
                contentScale = ContentScale.Fit,
                onSuccess = { logoLoaded = true },
                onError = { logoLoaded = false },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun VectorTeamCrest(
    team: Team,
    size: Dp
) {
    val labelColor = if (team.primaryColor.luminance() > 0.55f) Color(0xFF14171A) else Color.White
    val fontSize = (size.value * 0.28f).coerceIn(7.5f, 15f).sp

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val strokeW = (w * 0.06f).coerceAtLeast(1.2f)

            when (team.crestStyle) {
                CrestStyle.CIRCLE -> {
                    drawCircle(color = team.primaryColor, radius = w / 2f)
                    drawCircle(
                        color = team.secondaryColor,
                        radius = w * 0.42f,
                        style = Stroke(width = strokeW * 1.15f)
                    )
                }

                CrestStyle.SHIELD -> {
                    val path = Path().apply {
                        moveTo(w * 0.14f, h * 0.08f)
                        lineTo(w * 0.86f, h * 0.08f)
                        lineTo(w * 0.86f, h * 0.54f)
                        cubicTo(w * 0.86f, h * 0.78f, w * 0.65f, h * 0.90f, w * 0.50f, h * 0.96f)
                        cubicTo(w * 0.35f, h * 0.90f, w * 0.14f, h * 0.78f, w * 0.14f, h * 0.54f)
                        close()
                    }
                    drawPath(path, color = team.primaryColor)
                    drawPath(path, color = team.secondaryColor, style = Stroke(width = strokeW))
                }

                CrestStyle.HEXAGON -> {
                    val path = Path()
                    val r = w * 0.47f
                    val cx = w / 2f
                    val cy = h / 2f
                    for (i in 0 until 6) {
                        val angle = (PI / 3.0 * i - PI / 2.0)
                        val x = cx + (r * cos(angle)).toFloat()
                        val y = cy + (r * sin(angle)).toFloat()
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(path, color = team.primaryColor)
                    drawPath(path, color = team.secondaryColor, style = Stroke(width = strokeW * 1.3f))
                }

                CrestStyle.STRIPES -> {
                    val circlePath = Path().apply {
                        addOval(androidx.compose.ui.geometry.Rect(0f, 0f, w, h))
                    }
                    clipPath(circlePath) {
                        drawRect(color = team.primaryColor, size = Size(w, h))
                        val stripeW = w / 5f
                        drawRect(
                            color = team.secondaryColor.copy(alpha = 0.9f),
                            topLeft = Offset(stripeW, 0f),
                            size = Size(stripeW, h)
                        )
                        drawRect(
                            color = team.secondaryColor.copy(alpha = 0.9f),
                            topLeft = Offset(stripeW * 3f, 0f),
                            size = Size(stripeW, h)
                        )
                    }
                    drawCircle(
                        color = team.accentColor,
                        radius = w * 0.46f,
                        style = Stroke(width = strokeW)
                    )
                }

                CrestStyle.MONOGRAM -> {
                    drawCircle(color = Color(0xFFF3F4F6), radius = w * 0.46f)
                    drawCircle(
                        color = team.primaryColor,
                        radius = w * 0.45f,
                        style = Stroke(width = strokeW * 1.2f)
                    )
                }

                CrestStyle.DIAMOND -> {
                    val path = Path().apply {
                        moveTo(w / 2f, h * 0.04f)
                        lineTo(w * 0.96f, h / 2f)
                        lineTo(w / 2f, h * 0.96f)
                        lineTo(w * 0.04f, h / 2f)
                        close()
                    }
                    drawPath(path, color = team.primaryColor)
                    drawPath(path, color = team.secondaryColor, style = Stroke(width = strokeW))
                }
            }
        }

        val textColor = when (team.crestStyle) {
            CrestStyle.MONOGRAM -> team.primaryColor
            CrestStyle.STRIPES -> Color.White
            else -> labelColor
        }

        if (team.crestStyle == CrestStyle.STRIPES) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(team.primaryColor.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = team.code.take(2),
                    fontFamily = VerdanaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSize,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
            }
        } else {
            Text(
                text = team.code.take(3).let { if (size < 26.dp) it.take(2) else it },
                fontFamily = VerdanaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize,
                color = textColor,
                letterSpacing = (-0.4).sp
            )
        }
    }
}

val LocalLeagueLogos = androidx.compose.runtime.staticCompositionLocalOf<Map<LeagueId, String>> { emptyMap() }

@Composable
fun LeagueBadge(
    leagueId: LeagueId,
    size: Dp = 20.dp,
    logoUrl: String? = null,
    modifier: Modifier = Modifier
) {
    val resolvedLogoUrl = logoUrl?.takeIf { it.isNotBlank() }
        ?: LocalLeagueLogos.current[leagueId]?.takeIf { it.isNotBlank() }
    val isPreview = LocalInspectionMode.current
    var logoLoaded by remember(resolvedLogoUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (!logoLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(leagueId.accentColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = leagueId.badgeCode,
                    fontFamily = VerdanaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.42f).sp,
                    color = Color.White,
                    letterSpacing = (-0.3).sp
                )
            }
        }

        if (!isPreview && resolvedLogoUrl != null) {
            val context = LocalContext.current
            val request = remember(resolvedLogoUrl, context) {
                ImageRequest.Builder(context)
                    .data(resolvedLogoUrl)
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = "${leagueId.displayName} logo",
                contentScale = ContentScale.Fit,
                onSuccess = { logoLoaded = true },
                onError = { logoLoaded = false },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
