package com.odometer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odometer.ui.components.OdometerDisplay
import com.odometer.ui.theme.NeonDarkColors
import com.odometer.ui.theme.NeonTheme
import com.odometer.ui.theme.ScanlineOverlay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NeonTheme {
                OdometerScreen()
            }
        }
    }
}

/**
 * Main odometer screen with neon retro aesthetic.
 */
@Composable
fun OdometerScreen() {
    // State for the distance value
    var distance by remember { mutableFloatStateOf(0f) }

    // Track if FAB is pressed for visual feedback
    var fabPressed by remember { mutableStateOf(false) }

    // Increment amount per press
    val incrementAmount = 42.50f

    // Pulsing glow animation for title
    val infiniteTransition = rememberInfiniteTransition(label = "title_pulse")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    // Subtle background gradient animation
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient_shift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NeonDarkColors.background,
                        NeonDarkColors.background.copy(
                            red = NeonDarkColors.background.red * 1.05f,
                            green = NeonDarkColors.background.green * 1.05f,
                            blue = NeonDarkColors.background.blue * 1.15f
                        ),
                        NeonDarkColors.background
                    ),
                    startY = 0f,
                    endY = Float.MAX_VALUE
                )
            )
    ) {
        // Subtle radial glow in background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val brush = Brush.radialGradient(
                        colors = listOf(
                            NeonDarkColors.primary.copy(alpha = 0.03f * gradientOffset),
                            NeonDarkColors.accent.copy(alpha = 0.02f * gradientOffset),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2, size.height * 0.4f),
                        radius = size.width * 0.6f
                    )
                    drawRect(brush = brush)
                }
        )

        // Main content column
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Title: ODOMETER with pulsing neon glow
            NeonTitle(
                text = "ODOMETER",
                glowRadius = glowPulse
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Odometer display
            OdometerDisplay(
                distance = distance,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Subtitle: DISTANCE TRAVELED
            NeonSubtitle(text = "DISTANCE TRAVELED")
        }

        // Scanline overlay for CRT effect (positioned absolutely over everything)
        ScanlineOverlay(
            modifier = Modifier.fillMaxSize()
        )

        // Floating Action Button at bottom center
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 48.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            NeonFloatingActionButton(
                onClick = {
                    distance += incrementAmount
                    fabPressed = true
                },
                pressed = fabPressed
            )
        }
    }

    // Reset FAB pressed state
    LaunchedEffect(fabPressed) {
        if (fabPressed) {
            kotlinx.coroutines.delay(150)
            fabPressed = false
        }
    }
}

/**
 * Title text with multi-layered neon glow and pulsing animation.
 */
@Composable
private fun NeonTitle(
    text: String,
    glowRadius: Float
) {
    Box(
        contentAlignment = Alignment.Center
    ) {
        // Outer glow layer (blurred)
        Text(
            text = text,
            color = NeonDarkColors.primary.copy(alpha = 0.15f),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 8.sp,
            modifier = Modifier
                .graphicsLayer {
                    shadowElevation = glowRadius * 2f
                    ambientShadowColor = NeonDarkColors.primary
                    spotShadowColor = NeonDarkColors.primary
                }
                .blur(glowRadius.dp * 0.3f)
        )

        // Middle glow layer
        Text(
            text = text,
            color = NeonDarkColors.primary.copy(alpha = 0.4f),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 8.sp,
            style = TextStyle(
                shadow = Shadow(
                    color = NeonDarkColors.glowPrimary,
                    offset = Offset.Zero,
                    blurRadius = glowRadius
                )
            )
        )

        // Core bright text
        Text(
            text = text,
            color = NeonDarkColors.primary,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 8.sp,
            style = TextStyle(
                shadow = Shadow(
                    color = Color.White.copy(alpha = 0.3f),
                    offset = Offset.Zero,
                    blurRadius = glowRadius * 0.5f
                )
            )
        )
    }
}

/**
 * Subtitle text with neon glow styling.
 */
@Composable
private fun NeonSubtitle(text: String) {
    Box(
        contentAlignment = Alignment.Center
    ) {
        // Glow layer
        Text(
            text = text,
            color = NeonDarkColors.secondary.copy(alpha = 0.2f),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 6.sp,
            style = TextStyle(
                shadow = Shadow(
                    color = NeonDarkColors.glowSecondary,
                    offset = Offset.Zero,
                    blurRadius = 12f
                )
            ),
            modifier = Modifier.blur(2.dp)
        )

        // Core text
        Text(
            text = text,
            color = NeonDarkColors.secondary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 6.sp,
            style = TextStyle(
                shadow = Shadow(
                    color = NeonDarkColors.glowSecondary,
                    offset = Offset.Zero,
                    blurRadius = 8f
                )
            )
        )
    }
}

/**
 * Neon-styled Floating Action Button with glow effects.
 */
@Composable
private fun NeonFloatingActionButton(
    onClick: () -> Unit,
    pressed: Boolean
) {
    // Scale animation on press
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "fab_scale"
    )

    // Pulsing glow for FAB
    val infiniteTransition = rememberInfiniteTransition(label = "fab_glow")
    val fabGlow by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fab_glow_pulse"
    )

    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
        containerColor = NeonDarkColors.surface,
        contentColor = NeonDarkColors.primary,
        modifier = Modifier
            .size(72.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                shadowElevation = fabGlow.dp.toPx()
                ambientShadowColor = NeonDarkColors.primary
                spotShadowColor = NeonDarkColors.primary
            }
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            // Glow ring behind icon
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add Distance",
                tint = NeonDarkColors.primary,
                modifier = Modifier.size(32.dp)
            )

            // Subtle glow overlay
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .drawBehind {
                        drawCircle(
                            color = NeonDarkColors.primary.copy(alpha = 0.15f),
                            radius = size.minDimension / 2
                        )
                    }
            )
        }
    }

    // Outer glow ring
    Box(
        modifier = Modifier
            .size(80.dp)
            .graphicsLayer {
                alpha = 0.3f
            }
            .drawBehind {
                drawCircle(
                    color = NeonDarkColors.primary.copy(alpha = 0.2f),
                    radius = size.minDimension / 2,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                )
            }
    )
}
