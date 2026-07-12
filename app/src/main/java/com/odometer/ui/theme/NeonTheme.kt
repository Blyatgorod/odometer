package com.odometer.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

// ──────────────────────────────────────────────────────────────────────────────
// NEON COLOR PALETTE
// ──────────────────────────────────────────────────────────────────────────────

@Immutable
data class NeonColors(
    val background: Color,
    val surface: Color,
    val primary: Color,
    val primaryVariant: Color,
    val secondary: Color,
    val secondaryVariant: Color,
    val accent: Color,
    val accentVariant: Color,
    val onBackground: Color,
    val onSurface: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val glowAccent: Color,
    val gridLine: Color,
    val scanline: Color
)

val NeonDarkColors = NeonColors(
    background = Color(0xFF0A0A0F),
    surface = Color(0xFF12121A),
    primary = Color(0xFF00FFFF),           // Cyan
    primaryVariant = Color(0xFF00CCCC),    // Dimmed Cyan
    secondary = Color(0xFFFF00FF),         // Magenta
    secondaryVariant = Color(0xFFCC00CC),  // Dimmed Magenta
    accent = Color(0xFF0066FF),            // Electric Blue
    accentVariant = Color(0xFF0044CC),     // Dimmed Electric Blue
    onBackground = Color(0xFFE0E0FF),
    onSurface = Color(0xFFC0C0E0),
    glowPrimary = Color(0x6600FFFF),       // 40% alpha Cyan
    glowSecondary = Color(0x66FF00FF),     // 40% alpha Magenta
    glowAccent = Color(0x660066FF),        // 40% alpha Electric Blue
    gridLine = Color(0xFF1A1A2E),
    scanline = Color(0x0D000000)           // ~5% alpha black
)

// ──────────────────────────────────────────────────────────────────────────────
// NEON TYPOGRAPHY
// ──────────────────────────────────────────────────────────────────────────────

object NeonTypography {

    private val neonFontFamily = FontFamily.Monospace

    private fun neonStyle(
        color: Color,
        fontSize: androidx.compose.ui.unit.TextUnit,
        glowColor: Color,
        glowRadius: Float = 16f
    ): TextStyle = TextStyle(
        fontFamily = neonFontFamily,
        fontWeight = FontWeight.Bold,
        color = color,
        fontSize = fontSize,
        shadow = Shadow(
            color = glowColor,
            offset = Offset.Zero,
            blurRadius = glowRadius
        ),
        letterSpacing = 2.sp
    )

    fun headline(color: Color = NeonDarkColors.primary) = neonStyle(
        color = color,
        fontSize = 48.sp,
        glowColor = NeonDarkColors.glowPrimary,
        glowRadius = 24f
    )

    fun title(color: Color = NeonDarkColors.primary) = neonStyle(
        color = color,
        fontSize = 32.sp,
        glowColor = NeonDarkColors.glowPrimary,
        glowRadius = 20f
    )

    fun subtitle(color: Color = NeonDarkColors.secondary) = neonStyle(
        color = color,
        fontSize = 24.sp,
        glowColor = NeonDarkColors.glowSecondary,
        glowRadius = 16f
    )

    fun body(color: Color = NeonDarkColors.onBackground) = neonStyle(
        color = color,
        fontSize = 16.sp,
        glowColor = NeonDarkColors.glowAccent,
        glowRadius = 8f
    )

    fun digit(color: Color = NeonDarkColors.primary) = neonStyle(
        color = color,
        fontSize = 64.sp,
        glowColor = NeonDarkColors.glowPrimary,
        glowRadius = 32f
    )
}

// ──────────────────────────────────────────────────────────────────────────────
// NEON THEME COMPOSABLE
// ──────────────────────────────────────────────────────────────────────────────

@Stable
object NeonTheme {
    val colors: NeonColors = NeonDarkColors
    val typography: NeonTypography = NeonTypography
}

/**
 * Wraps content in the neon theme with dark background and optional CRT overlay.
 */
@Composable
fun NeonTheme(
    showScanlines: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonDarkColors.background)
    ) {
        // Grid background for cyberpunk effect
        NeonGridBackground()

        // Main content
        content()

        // CRT scanline overlay
        if (showScanlines) {
            ScanlineOverlay()
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// NEON TEXT WITH GLOW
// ──────────────────────────────────────────────────────────────────────────────

/**
 * Text composable with neon glow effect. The text appears to emit light.
 */
@Composable
fun NeonText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = NeonDarkColors.primary,
    glowColor: Color = NeonDarkColors.glowPrimary,
    fontSize: androidx.compose.ui.unit.TextUnit = 24.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign? = null,
    letterSpacing: androidx.compose.ui.unit.TextUnit = 2.sp,
    glowRadius: Float = 16f,
    pulseAnimation: Boolean = false
) {
    val animatedGlowRadius = if (pulseAnimation) {
        val infiniteTransition = rememberInfiniteTransition(label = "neon_pulse")
        val pulse by infiniteTransition.animateFloat(
            initialValue = glowRadius * 0.6f,
            targetValue = glowRadius * 1.4f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glow_pulse"
        )
        pulse
    } else {
        glowRadius
    }

    androidx.compose.material3.Text(
        text = text,
        modifier = modifier.graphicsLayer {
            // Enable shadow for glow
            this.shadowElevation = animatedGlowRadius.dp.toPx()
        },
        style = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = fontWeight,
            color = color,
            fontSize = fontSize,
            shadow = Shadow(
                color = glowColor,
                offset = Offset.Zero,
                blurRadius = animatedGlowRadius
            ),
            letterSpacing = letterSpacing
        ),
        textAlign = textAlign
    )
}

/**
 * Neon text with multi-layered glow for extra intensity.
 */
@Composable
fun NeonTextIntense(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = NeonDarkColors.primary,
    glowColor: Color = NeonDarkColors.glowPrimary,
    fontSize: androidx.compose.ui.unit.TextUnit = 36.sp,
    textAlign: TextAlign? = null
) {
    Box(modifier = modifier) {
        // Outer glow layer (blurred)
        NeonText(
            text = text,
            color = glowColor.copy(alpha = 0.3f),
            glowColor = glowColor,
            fontSize = fontSize,
            glowRadius = 40f,
            textAlign = textAlign
        )

        // Inner glow layer
        NeonText(
            text = text,
            color = color.copy(alpha = 0.8f),
            glowColor = glowColor,
            fontSize = fontSize,
            glowRadius = 20f,
            textAlign = textAlign
        )

        // Core bright text
        NeonText(
            text = text,
            color = color,
            glowColor = Color.White.copy(alpha = 0.5f),
            fontSize = fontSize,
            glowRadius = 8f,
            textAlign = textAlign
        )
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// SCANLINE OVERLAY (CRT EFFECT)
// ──────────────────────────────────────────────────────────────────────────────

/**
 * CRT-style scanline overlay for that retro monitor feel.
 * Creates horizontal lines that flicker subtly.
 */
@Composable
fun ScanlineOverlay(
    modifier: Modifier = Modifier,
    lineSpacing: Int = 4,
    lineAlpha: Float = 0.08f,
    flickerAnimation: Boolean = true
) {
    val flickerAlpha: Float = if (flickerAnimation) {
        val infiniteTransition = rememberInfiniteTransition(label = "scanline_flicker")
        val pulse by infiniteTransition.animateFloat(
            initialValue = lineAlpha * 0.7f,
            targetValue = lineAlpha * 1.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(100),
                repeatMode = RepeatMode.Restart
            ),
            label = "flicker"
        )
        pulse
    } else {
        lineAlpha
    }

    val scanlineColor = NeonDarkColors.scanline.copy(alpha = flickerAlpha)

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawScanlines(lineSpacing, scanlineColor)
            }
    )
}

private fun DrawScope.drawScanlines(lineSpacing: Int, color: Color) {
    val height = size.height
    val width = size.width
    var y = 0f
    while (y < height) {
        drawRect(
            color = color,
            topLeft = Offset(0f, y),
            size = androidx.compose.ui.geometry.Size(width, 1f)
        )
        y += lineSpacing.toFloat()
    }
}

/**
 * Full CRT screen effect with scanlines, vignette, and subtle curvature.
 */
@Composable
fun CRTOverlay(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        // Scanlines
        ScanlineOverlay()

        // Vignette effect (dark corners)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.4f)
                        ),
                        center = Offset(size.width / 2, size.height / 2),
                        radius = size.width.coerceAtLeast(size.height) * 0.7f
                    )
                    drawRect(brush = brush)
                }
        )

        // Subtle RGB color fringe
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        color = Color(0x05FF0000),
                        topLeft = Offset(-2f, 0f),
                        size = size
                    )
                    drawRect(
                        color = Color(0x050000FF),
                        topLeft = Offset(2f, 0f),
                        size = size
                    )
                }
        )
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// NEON DECORATIVE ELEMENTS
// ──────────────────────────────────────────────────────────────────────────────

/**
 * Neon horizontal divider line with glow.
 */
@Composable
fun NeonDivider(
    modifier: Modifier = Modifier,
    color: Color = NeonDarkColors.primary,
    thickness: Dp = 2.dp,
    glowRadius: Float = 12f
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness + (glowRadius * 2).dp)
            .drawBehind {
                val centerY = size.height / 2
                // Glow
                drawRect(
                    color = color.copy(alpha = 0.3f),
                    topLeft = Offset(0f, centerY - glowRadius),
                    size = androidx.compose.ui.geometry.Size(size.width, glowRadius * 2)
                )
                // Core line
                drawRect(
                    color = color,
                    topLeft = Offset(0f, centerY - thickness.toPx() / 2),
                    size = androidx.compose.ui.geometry.Size(size.width, thickness.toPx())
                )
            }
    )
}

/**
 * Pulsing neon dot - useful as an indicator.
 */
@Composable
fun NeonDot(
    modifier: Modifier = Modifier,
    color: Color = NeonDarkColors.primary,
    dotSize: Dp = 8.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "neon_dot")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_pulse"
    )

    Box(
        modifier = modifier
            .size(dotSize)
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
                alpha = pulse
            }
            .drawBehind {
                val radius = this.size.minDimension / 2
                // Outer glow
                drawCircle(
                    color = color.copy(alpha = 0.3f),
                    radius = radius * 2f
                )
                // Inner glow
                drawCircle(
                    color = color.copy(alpha = 0.6f),
                    radius = radius * 1.3f
                )
                // Core
                drawCircle(
                    color = color,
                    radius = radius
                )
            }
    )
}

// ──────────────────────────────────────────────────────────────────────────────
// CYBERPUNK GRID BACKGROUND
// ──────────────────────────────────────────────────────────────────────────────

@Composable
private fun NeonGridBackground(
    modifier: Modifier = Modifier,
    gridSpacing: Float = 40f,
    gridColor: Color = NeonDarkColors.gridLine
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawGrid(gridSpacing, gridColor)
            }
    )
}

private fun DrawScope.drawGrid(spacing: Float, color: Color) {
    val width = size.width
    val height = size.height

    // Vertical lines
    var x = 0f
    while (x < width) {
        drawLine(
            color = color,
            start = Offset(x, 0f),
            end = Offset(x, height),
            strokeWidth = 0.5f
        )
        x += spacing
    }

    // Horizontal lines
    var y = 0f
    while (y < height) {
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(width, y),
            strokeWidth = 0.5f
        )
        y += spacing
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// NEON GRADIENT BRUSHES
// ──────────────────────────────────────────────────────────────────────────────

object NeonBrushes {
    val cyanMagenta = Brush.horizontalGradient(
        colors = listOf(
            NeonDarkColors.primary,     // Cyan
            NeonDarkColors.secondary    // Magenta
        )
    )

    val cyanBlue = Brush.horizontalGradient(
        colors = listOf(
            NeonDarkColors.primary,     // Cyan
            NeonDarkColors.accent       // Electric Blue
        )
    )

    val magentaBlue = Brush.horizontalGradient(
        colors = listOf(
            NeonDarkColors.secondary,   // Magenta
            NeonDarkColors.accent       // Electric Blue
        )
    )

    val synthwave = Brush.verticalGradient(
        colors = listOf(
            NeonDarkColors.background,
            NeonDarkColors.secondary.copy(alpha = 0.1f),
            NeonDarkColors.primary.copy(alpha = 0.05f),
            NeonDarkColors.background
        )
    )

    val horizon = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            NeonDarkColors.primary.copy(alpha = 0.03f),
            NeonDarkColors.accent.copy(alpha = 0.08f)
        )
    )
}

// ──────────────────────────────────────────────────────────────────────────────
// NEON SHADOW MODIFIER
// ──────────────────────────────────────────────────────────────────────────────

/**
 * Modifier extension that adds a neon glow shadow effect to any composable.
 */
fun Modifier.neonGlow(
    color: Color = NeonDarkColors.primary,
    radius: Dp = 16.dp,
    spread: Dp = 0.dp
): Modifier = this.graphicsLayer {
    shadowElevation = radius.toPx()
    ambientShadowColor = color
    spotShadowColor = color
}

/**
 * Modifier for a subtle flicker animation effect.
 */
@Composable
fun Modifier.neonFlicker(
    minAlpha: Float = 0.85f,
    maxAlpha: Float = 1f
): Modifier {
    val infiniteTransition = rememberInfiniteTransition(label = "neon_flicker")
    val alpha by infiniteTransition.animateFloat(
        initialValue = maxAlpha,
        targetValue = minAlpha,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 50,
                delayMillis = 2000
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flicker_alpha"
    )
    return this.graphicsLayer { this.alpha = alpha }
}
