package com.odometer.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round

/**
 * Retro neon odometer display that shows distance with rolling digit animations.
 *
 * @param distance The current distance value to display
 * @param modifier Modifier for the composable
 * @param digits Total number of digits (including decimal places)
 * @param decimalPlaces Number of decimal places to show
 */
@Composable
fun OdometerDisplay(
    distance: Float,
    modifier: Modifier = Modifier,
    digits: Int = 6,
    decimalPlaces: Int = 2
) {
    val integerDigits = digits - decimalPlaces
    val totalDigits = digits

    // Extract individual digits from the distance
    val digitValues = remember(distance, totalDigits, decimalPlaces) {
        extractDigits(distance, integerDigits, decimalPlaces)
    }

    // Track previous digits for animation
    var previousDigits by remember { mutableStateOf(digitValues) }

    // Background panel
    Box(
        modifier = modifier
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Draw the dark panel with border glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawOdometerPanel(size)
        }

        // Digit row
        Row(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until totalDigits) {
                // Add decimal separator before decimal places
                if (i == integerDigits) {
                    DecimalSeparator()
                    Spacer(modifier = Modifier.width(4.dp))
                }

                OdometerDigit(
                    currentDigit = digitValues[i],
                    previousDigit = previousDigits[i],
                    isDecimal = i >= integerDigits
                )

                // Add thousands separators
                if (i < integerDigits - 1 && (integerDigits - i - 1) % 3 == 0 && i != integerDigits - 1) {
                    Spacer(modifier = Modifier.width(2.dp))
                }
            }
        }
    }

    // Update previous digits after composition
    LaunchedEffect(digitValues) {
        previousDigits = digitValues
    }
}

/**
 * Individual digit display with rolling animation and neon glow.
 */
@Composable
private fun OdometerDigit(
    currentDigit: Int,
    previousDigit: Int,
    isDecimal: Boolean
) {
    val animatable = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    // Animate when digit changes
    LaunchedEffect(currentDigit) {
        if (currentDigit != previousDigit) {
            // Determine direction for rolling effect
            val target = if (currentDigit > previousDigit) {
                1f
            } else {
                -1f
            }

            animatable.snapTo(0f)
            animatable.animateTo(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            animatable.snapTo(0f)
        }
    }

    val offsetY = animatable.value
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = Modifier
            .width(if (isDecimal) 28.dp else 36.dp)
            .height(56.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawDigitCell(
                textMeasurer = textMeasurer,
                currentDigit = currentDigit,
                offsetY = offsetY,
                isDecimal = isDecimal
            )
        }
    }
}

/**
 * Draws a single digit cell with neon effects.
 */
private fun DrawScope.drawDigitCell(
    textMeasurer: TextMeasurer,
    currentDigit: Int,
    offsetY: Float,
    isDecimal: Boolean
) {
    val width = size.width
    val height = size.height
    val cornerRadius = 8.dp.toPx()

    // Dark cell background
    drawRoundRect(
        color = Color(0xFF0A0A0F),
        cornerRadius = CornerRadius(cornerRadius),
        size = Size(width, height)
    )

    // Inner shadow for depth
    drawRoundRect(
        color = Color(0xFF151520),
        cornerRadius = CornerRadius(cornerRadius - 2.dp.toPx()),
        topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
        size = Size(width - 4.dp.toPx(), height - 4.dp.toPx())
    )

    // Perspective/3D tilt effect using transform
    val perspective = 0.002f
    val tiltX = 5f // Slight X rotation

    // Draw the digit with rolling animation
    val digitToDraw = currentDigit
    val digitChar = digitToDraw.toString().first()

    // Neon glow layers (from outer to inner)
    val glowColors = listOf(
        NeonColor.copy(alpha = 0.1f),
        NeonColor.copy(alpha = 0.3f),
        NeonColor.copy(alpha = 0.6f)
    )
    val blurRadiuses = listOf(20f, 12f, 6f)

    // Draw glow layers
    glowColors.forEachIndexed { index, color ->
        val textLayoutResult = textMeasurer.measure(
            text = AnnotatedString(digitChar.toString()),
            style = TextStyle(
                fontSize = if (isDecimal) 24.sp else 32.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = color
            )
        )

        val textOffset = Offset(
            x = (width - textLayoutResult.size.width) / 2,
            y = (height - textLayoutResult.size.height) / 2 + offsetY * height * 0.3f
        )

        translate(left = textOffset.x, top = textOffset.y) {
            drawText(
                textLayoutResult = textLayoutResult,
                color = color,
                shadow = Shadow(
                    color = color,
                    offset = Offset.Zero,
                    blurRadius = blurRadiuses[index]
                )
            )
        }
    }

    // Main bright digit
    val mainTextLayout = textMeasurer.measure(
        text = AnnotatedString(digitChar.toString()),
        style = TextStyle(
            fontSize = if (isDecimal) 24.sp else 32.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = NeonColor
        )
    )

    val mainTextOffset = Offset(
        x = (width - mainTextLayout.size.width) / 2,
        y = (height - mainTextLayout.size.height) / 2 + offsetY * height * 0.3f
    )

    translate(left = mainTextOffset.x, top = mainTextOffset.y) {
        drawText(
            textLayoutResult = mainTextLayout,
            color = NeonColor
        )
    }

    // Show ghost of previous digit during animation
    if (abs(offsetY) > 0.01f) {
        val prevDigit = if (offsetY > 0) {
            (currentDigit - 1 + 10) % 10
        } else {
            (currentDigit + 1) % 10
        }

        val prevTextLayout = textMeasurer.measure(
            text = AnnotatedString(prevDigit.toString()),
            style = TextStyle(
                fontSize = if (isDecimal) 24.sp else 32.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = NeonColor.copy(alpha = 0.3f)
            )
        )

        val prevOffset = Offset(
            x = (width - prevTextLayout.size.width) / 2,
            y = (height - prevTextLayout.size.height) / 2 + (offsetY - 1f.sign()) * height * 0.3f
        )

        translate(left = prevOffset.x, top = prevOffset.y) {
            drawText(
                textLayoutResult = prevTextLayout,
                color = NeonColor.copy(alpha = 0.3f)
            )
        }
    }

    // Top/bottom highlight for 3D effect
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.15f),
                Color.Transparent,
                Color.Transparent,
                Color.Black.copy(alpha = 0.3f)
            )
        ),
        topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
        size = Size(width - 4.dp.toPx(), height - 4.dp.toPx())
    )

    // Cell border glow
    drawRoundRect(
        color = NeonColor.copy(alpha = 0.3f),
        cornerRadius = CornerRadius(cornerRadius),
        size = size,
        style = Stroke(width = 1.5f)
    )
}

/**
 * Decimal point separator with neon glow.
 */
@Composable
private fun DecimalSeparator() {
    Canvas(
        modifier = Modifier
            .size(12.dp, 56.dp)
    ) {
        val dotSize = 6.dp.toPx()
        val centerX = size.width / 2
        val centerY = size.height - 12.dp.toPx()

        // Glow
        drawCircle(
            color = NeonColor.copy(alpha = 0.3f),
            radius = dotSize,
            center = Offset(centerX, centerY)
        )

        // Bright center
        drawCircle(
            color = NeonColor,
            radius = dotSize / 2,
            center = Offset(centerX, centerY)
        )
    }
}

/**
 * Draws the main odometer panel background.
 */
private fun DrawScope.drawOdometerPanel(size: Size) {
    val cornerRadius = 16.dp.toPx()

    // Outer glow
    drawRoundRect(
        color = NeonColor.copy(alpha = 0.1f),
        cornerRadius = CornerRadius(cornerRadius + 4.dp.toPx()),
        topLeft = Offset(-4.dp.toPx(), -4.dp.toPx()),
        size = Size(size.width + 8.dp.toPx(), size.height + 8.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
    )

    // Dark background
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0D0D15),
                Color(0xFF080810),
                Color(0xFF0D0D15)
            )
        ),
        cornerRadius = CornerRadius(cornerRadius),
        size = size
    )

    // Inner border
    drawRoundRect(
        color = NeonColor.copy(alpha = 0.2f),
        cornerRadius = CornerRadius(cornerRadius - 2.dp.toPx()),
        topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
        size = Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()),
        style = Stroke(width = 1.dp.toPx())
    )

    // Top highlight for 3D depth
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.08f),
                Color.Transparent
            )
        ),
        cornerRadius = CornerRadius(cornerRadius),
        size = Size(size.width, size.height / 2)
    )
}

/**
 * Extracts individual digits from a float value.
 */
private fun extractDigits(value: Float, integerDigits: Int, decimalPlaces: Int): List<Int> {
    val totalDigits = integerDigits + decimalPlaces
    val result = mutableListOf<Int>()

    // Scale and round to avoid floating point issues
    val scaledValue = round(value * 10f.pow(decimalPlaces)) / 10f.pow(decimalPlaces)

    // Extract integer part
    val intValue = floor(scaledValue).toLong()
    for (i in integerDigits - 1 downTo 0) {
        val digit = ((intValue / 10f.pow(i).toLong()) % 10).toInt()
        result.add(digit.coerceIn(0, 9))
    }

    // Extract decimal part
    var decimalPart = scaledValue - floor(scaledValue)
    for (i in 0 until decimalPlaces) {
        decimalPart *= 10
        val digit = floor(decimalPart).toInt()
        result.add(digit.coerceIn(0, 9))
        decimalPart -= floor(decimalPart)
    }

    return result
}

/**
 * Extension to get the sign of a float.
 */
private fun Float.sign(): Float = if (this >= 0) 1f else -1f

// Neon color constants
private val NeonColor = Color(0xFF00FF88) // Neon green
private val NeonColorDim = Color(0xFF00AA55) // Dimmer neon

/**
 * Preview composable for OdometerDisplay.
 */
@Composable
fun OdometerDisplayPreview() {
    var distance by remember { mutableStateOf(420.69f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OdometerDisplay(
            distance = distance,
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Test button to animate
        androidx.compose.material3.Button(
            onClick = {
                distance += 100.50f
            }
        ) {
            androidx.compose.material3.Text("Add Distance")
        }
    }
}
