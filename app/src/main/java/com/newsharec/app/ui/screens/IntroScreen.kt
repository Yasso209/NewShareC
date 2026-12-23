package com.newsharec.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newsharec.app.R
import kotlinx.coroutines.delay

private val Bg = Color(0xFF0A0E13)
private val Fg = Color(0xFFF3F6F8)
private val Muted = Color(0xFF7C8A9A)
private val Accent = Color(0xFF2EE6C8)

@Composable
fun IntroScreen(onFinished: () -> Unit, onSkip: () -> Unit) {
    val letters = listOf("e", "w", "S", "h", "a", "r", "e")
    val visible = remember { mutableStateListOf<Boolean>().apply { repeat(letters.size) { add(false) } } }
    var showC by remember { mutableStateOf(false) }
    var showF by remember { mutableStateOf(false) }
    var rings by remember { mutableStateOf(false) }
    var tagline by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        letters.indices.forEach { delay(68); visible[it] = true }
        delay(68); showC = true
        delay(920)
        letters.indices.forEach { delay(48); visible[it] = false }
        delay(110); showF = true
        delay(310); rings = true; tagline = true
        delay(2350); onFinished()
    }

    Box(Modifier.fillMaxSize().background(
        Brush.radialGradient(listOf(Color(0xFF103B39), Bg), radius = 980f)
    )) {
        if (rings) SignalRings(Modifier.align(Alignment.Center).size(300.dp))
        TextButton(onClick = onSkip, modifier = Modifier.align(Alignment.TopEnd).padding(top = 20.dp, end = 18.dp)) {
            Text(stringResource(R.string.skip), color = Muted)
        }
        Column(Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    AnimatedVisibility(true, enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 3 }) {
                        Letter("N", Fg)
                    }
                    letters.forEachIndexed { i, letter ->
                        AnimatedVisibility(visible[i],
                            enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 3 },
                            exit = fadeOut(tween(360)) + shrinkHorizontally(tween(360)) + slideOutVertically(tween(360)) { it / 3 }
                        ) { Letter(letter, Muted) }
                    }
                    AnimatedVisibility(showF,
                        enter = fadeIn(tween(120)) + slideInVertically(
                            initialOffsetY = { -it * 3 },
                            animationSpec = spring(dampingRatio = 0.48f, stiffness = 520f)
                        )
                    ) { Letter("F", Accent, true) }
                    AnimatedVisibility(showC, enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 3 }) {
                        Letter("C", Fg)
                    }
                }
            }
            Spacer(Modifier.height(27.dp))
            AnimatedVisibility(tagline, enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 3 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.intro_tagline), color = Muted, fontSize = 16.sp,
                        fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp)
                    Spacer(Modifier.height(9.dp))
                    Text(stringResource(R.string.intro_description), color = Fg.copy(alpha = .76f),
                        fontSize = 12.sp, letterSpacing = .65.sp)
                }
            }
        }
        Text(stringResource(R.string.brand_tagline), Modifier.align(Alignment.BottomCenter).padding(bottom = 34.dp),
            color = Muted.copy(alpha = .55f), fontSize = 10.sp, letterSpacing = 2.sp)
    }
}

@Composable
private fun Letter(value: String, color: Color, glow: Boolean = false) {
    Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 52.sp,
        letterSpacing = (-1.5).sp,
        modifier = if (glow) Modifier.drawWithContent {
            drawCircle(Accent.copy(alpha = .10f), size.maxDimension * .8f,
                Offset(size.width / 2f, size.height / 2f))
            drawContent()
        } else Modifier)
}

@Composable
private fun SignalRings(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "signal-rings")
    val phase by transition.animateFloat(0f, 1f,
        infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing)), label = "ring-phase")
    Canvas(modifier) {
        val maxRadius = size.minDimension * .46f
        repeat(3) { index ->
            val progress = (phase + index / 3f) % 1f
            drawCircle(Accent.copy(alpha = (1f - progress) * .34f),
                radius = maxRadius * progress, style = Stroke(width = 1.3.dp.toPx()))
        }
    }
}
