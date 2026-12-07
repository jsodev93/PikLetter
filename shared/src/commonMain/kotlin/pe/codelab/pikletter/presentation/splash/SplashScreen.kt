package pe.codelab.pikletter.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import pikletter.shared.generated.resources.Res
import pikletter.shared.generated.resources.icon

private val NeonPurple = Color(0xFF8967FF)
private val NeonBlue = Color(0xFF526DFF)
private val NeonTeal = Color(0xFF19E0C0)

@Composable
fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "splash_animation")

    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1400,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_pulse"
    )

    val rotation by transition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2600,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_rotation"
    )

    val progress by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1700,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loading_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF080B18),
                        Color(0xFF11112A),
                        Color(0xFF0A1727),
                        Color(0xFF080B18)
                    ),
                    start = Offset.Zero,
                    end = Offset(1200f, 1800f)
                )
            )
    ) {

        // Background ambient lighting
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = NeonPurple.copy(alpha = 0.13f),
                radius = size.width * 0.38f,
                center = Offset(size.width * 0.08f, size.height * 0.24f)
            )

            drawCircle(
                color = NeonTeal.copy(alpha = 0.09f),
                radius = size.width * 0.34f,
                center = Offset(size.width * 0.94f, size.height * 0.76f)
            )

            drawCircle(
                color = NeonBlue.copy(alpha = 0.08f),
                radius = size.width * 0.25f,
                center = Offset(size.width * 0.86f, size.height * 0.18f)
            )

            // Decorative pixel particles
            val particles = listOf(
                Offset(0.12f, 0.42f),
                Offset(0.84f, 0.36f),
                Offset(0.19f, 0.73f),
                Offset(0.78f, 0.68f),
                Offset(0.50f, 0.18f),
                Offset(0.91f, 0.52f),
                Offset(0.07f, 0.59f)
            )

            particles.forEachIndexed { index, point ->
                val color = if (index % 2 == 0) NeonTeal else NeonPurple

                drawCircle(
                    color = color.copy(alpha = 0.45f),
                    radius = if (index % 2 == 0) 3.dp.toPx() else 2.dp.toPx(),
                    center = Offset(
                        size.width * point.x,
                        size.height * point.y
                    )
                )
            }
        }

        // Main content
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

        // ========================================
        // ANIMATED MULTIPLATFORM IMAGE LOGO
        // ========================================

            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {

                // Outer animated glow ring
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                            rotationZ = rotation
                        }
                        .border(
                            width = 1.5.dp,
                            color = NeonPurple.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                )

                // Gradient background
                Box(
                    modifier = Modifier
                        .size(158.dp)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                        }
                        .clip(RoundedCornerShape(42.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF9B5CFF),
                                    Color(0xFF5945E8),
                                    Color(0xFF236DEB),
                                    Color(0xFF12CDB5)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(500f, 500f)
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            color = Color.White.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(42.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    // Inner subtle gradient glow
                    Box(
                        modifier = Modifier
                            .size(138.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.20f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Your real multiplatform image
                    Image(
                        painter = painterResource(Res.drawable.icon),
                        contentDescription = "Pixel Rush Game Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(128.dp)
                            .graphicsLayer {
                                scaleX = 1.04f
                                scaleY = 1.04f
                            }
                    )
                }

                // Decorative neon particles
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 15.dp, end = 12.dp)
                        .size(12.dp)
                        .background(NeonTeal, CircleShape)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 17.dp, start = 12.dp)
                        .size(9.dp)
                        .background(NeonPurple, CircleShape)
                )
            }


            Spacer(Modifier.height(24.dp))

            Text(
                text = "PIK",
                color = Color.White,
                fontSize = 49.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 8.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "LETTER",
                color = NeonTeal,
                fontSize = 49.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 11.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(13.dp))

            Text(
                text = "THINK FAST. WIN FIRST.",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.5.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(29.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FeatureTag("⚡", "SPEED")
                Spacer(Modifier.width(9.dp))
                FeatureTag("🎮", "MULTIPLAYER")
                Spacer(Modifier.width(9.dp))
                FeatureTag("🏆", "RANKING")
            }
        }

        // Bottom loading section
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 42.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PREPARING YOUR ARENA",
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .width(190.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(NeonPurple, NeonBlue, NeonTeal)
                            )
                        )
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "© 2026 CODELAB TECH E.I.R.L.",
                color = Color.White.copy(alpha = 0.36f),
                fontSize = 9.sp,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun FeatureTag(
    emoji: String,
    label: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.07f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 11.sp)
        Spacer(Modifier.width(5.dp))
        Text(
            label,
            color = Color.White.copy(alpha = 0.82f),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}
