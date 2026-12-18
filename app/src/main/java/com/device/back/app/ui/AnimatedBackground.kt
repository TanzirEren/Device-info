package com.device.back.app.ui

import androidx.compose.animation.core.FloatSpring
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun AnimatedBackground(content: @Composable () -> Unit) {
    val transition = rememberInfiniteTransition(label = "bg")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shift"
    )

    Box(
        modifier = Modifier
            .background(Color(0xFF0A0A0F))
    ) {
        BackgroundBlob(
            color = Color(0xFFFFC9A3).copy(alpha = 0.35f),
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopStart)
                .offset(x = (-60 + shift * 40).dp, y = (-40).dp)
        )
        BackgroundBlob(
            color = Color(0xFF9FC3FF).copy(alpha = 0.3f),
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomEnd)
                .offset(x = (40 - shift * 30).dp, y = (60).dp)
        )
        BackgroundBlob(
            color = Color(0xFFB8F2D9).copy(alpha = 0.22f),
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.Center)
                .offset(x = (shift * 50 - 25).dp, y = (shift * -30).dp)
        )
        content()
    }
}
