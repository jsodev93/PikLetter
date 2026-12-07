
package pe.codelab.pikletter.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.codelab.pikletter.core.AppConfig
import pe.codelab.pikletter.domain.model.GameUiState
import pe.codelab.pikletter.platform.PixelRushAudio
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin


@Composable
internal fun LobbySection(state: GameUiState, controller: GameController) {
    val colors = MaterialTheme.colorScheme
    val muted = colors.onSurface.copy(alpha = 0.58f)

    Spacer(Modifier.height(20.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "MULTIPLAYER ARENA",
                color = colors.secondary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "Challenge players around the world",
                color = muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = state.nickname,
                onValueChange = controller::setNickname,
                enabled = !state.isSearching,
                singleLine = true,
                label = { Text("Your nickname") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = controller::joinQueue,
                enabled = state.connection.isConnected &&
                        !state.isSearching &&
                        state.nickname.trim().length >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (state.isSearching) "SEARCHING..." else "FIND A MATCH",
                    fontWeight = FontWeight.Black
                )
            }

            if (state.isSearching) {
                Spacer(Modifier.height(20.dp))

                Text(
                    "PLAYERS IN QUEUE",
                    color = muted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${state.playersInQueue} / ${AppConfig.MAX_PLAYERS}",
                    color = colors.onSurface,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    if (state.playersInQueue < AppConfig.MIN_PLAYERS)
                        "Waiting for another player..."
                    else
                        "MATCH STARTS IN",
                    color = muted,
                    fontSize = 12.sp
                )

                if (state.playersInQueue >= AppConfig.MIN_PLAYERS) {
                    Text(
                        "${state.queueSecondsLeft} s",
                        color = colors.secondary,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        "The match may start earlier when the room is full.",
                        color = muted,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(onClick = controller::leaveQueue) {
                    Text("CANCEL SEARCH")
                }
            }
        }
    }
}

@Composable
internal fun GamePlaySection(state: GameUiState, controller: GameController) {
    val colors = MaterialTheme.colorScheme
    val muted = colors.onSurface.copy(alpha = 0.58f)

    Spacer(Modifier.height(18.dp))

    Text(
        "ROUND ${state.round} / ${state.totalRounds}",
        color = colors.secondary,
        fontSize = 20.sp,
        fontWeight = FontWeight.Black
    )

    Spacer(Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "TIME LEFT",
                color = muted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "${state.roundSecondsLeft}s",
                color = if (state.roundSecondsLeft <= 5)
                    Color(0xFFE56D75)
                else
                    colors.secondary,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                "YOUR SCORE",
                color = muted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "${state.score} pts",
                color = colors.onSurface,
                fontSize = 23.sp,
                fontWeight = FontWeight.Black
            )
        }
    }

    Spacer(Modifier.height(14.dp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(state.challenge.image, fontSize = 76.sp)

            Spacer(Modifier.height(8.dp))

            Text(
                state.challenge.hint,
                color = muted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }

    Spacer(Modifier.height(18.dp))

    Text(
        "UNSCRAMBLE THE WORD",
        color = colors.onSurface,
        fontWeight = FontWeight.Black,
        fontSize = 15.sp
    )

    Spacer(Modifier.height(12.dp))

    // SELECTED LETTERS: ALWAYS ONE ROW, NO SCROLL
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        contentAlignment = Alignment.Center
    ) {
        val count = state.selectedLetterIndexes.size
        val spacing = 3.dp

        if (count == 0) {
            Text(
                "TAP LETTERS TO BUILD YOUR WORD",
                color = muted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        } else {
            val tileWidth = ((maxWidth - spacing * (count - 1)) / count)
                .coerceAtMost(48.dp)

            val tileHeight = tileWidth.coerceIn(26.dp, 48.dp)
            val fontSize = responsiveLetterFont(tileWidth)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tileHeight),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        spacing,
                        Alignment.CenterHorizontally
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    state.selectedLetterIndexes.forEachIndexed { selectedPosition, letterIndex ->
                        key(letterIndex) {
                            val scale = remember { Animatable(0.68f) }

                            LaunchedEffect(Unit) {
                                scale.animateTo(
                                    1f,
                                    spring(
                                        dampingRatio = 0.48f,
                                        stiffness = 420f
                                    )
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    if (state.isSoundEnabled) {
                                        PixelRushAudio.playEffect()
                                    }
                                    controller.removeSelectedLetter(selectedPosition)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(tileHeight)
                                    .graphicsLayer {
                                        scaleX = scale.value
                                        scaleY = scale.value
                                    }
                                    .defaultMinSize(
                                        minWidth = 0.dp,
                                        minHeight = 0.dp
                                    ),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(9.dp)
                            ) {
                                Text(
                                    state.challenge.letters.getOrElse(letterIndex) { "" },
                                    fontSize = fontSize,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                AnswerExplosion(
                    trigger = state.answerCelebrationId,
                    modifier = Modifier.matchParentSize()
                )
            }

        }
    }

    Spacer(Modifier.height(10.dp))

    // AVAILABLE LETTERS: AUTOMATICALLY WRAP INTO 2 OR 3 ROWS
    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun AvailableLetters() {
        val availableLetters = state.challenge.letters.indices.filter {
            it !in state.selectedLetterIndexes
        }

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.spacedBy(7.dp),
            maxItemsInEachRow = 7
        ) {
            availableLetters.forEach { index ->
                key(index) {
                    AnimatedVisibility(
                        visible = true,
                        enter = scaleIn(initialScale = 0.72f) + fadeIn(),
                        exit = scaleOut(targetScale = 0.72f) + fadeOut()
                    ) {
                        val tileSize = 43.dp

                        Button(
                            onClick = {
                                if (state.isSoundEnabled) {
                                    PixelRushAudio.playEffect()
                                }
                                controller.selectLetter(index)
                            },
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(tileSize)
                                .defaultMinSize(
                                    minWidth = 0.dp,
                                    minHeight = 0.dp
                                ),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.isDarkTheme)
                                    Color(0xFF202B45)
                                else
                                    Color(0xFFE9ECF7),
                                contentColor = colors.onSurface
                            ),
                            shape = RoundedCornerShape(9.dp)
                        ) {
                            Text(
                                state.challenge.letters[index],
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    AvailableLetters()

    Spacer(Modifier.height(14.dp))

    Button(
        onClick = controller::submitAnswer,
        enabled = state.connection.isConnected &&
                state.selectedLetterIndexes.size == state.challenge.letters.size &&
                state.selectedWord.isNotEmpty(),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text("SUBMIT ANSWER", fontWeight = FontWeight.Black)
    }

    OutlinedButton(
        onClick = {
            if (state.isSoundEnabled && state.selectedLetterIndexes.isNotEmpty()) {
                PixelRushAudio.playEffect()
            }
            controller.clearSelection()
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("CLEAR SELECTION")
    }

    Text(
        state.feedback,
        color = colors.secondary,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.Bold
    )
}

private fun responsiveLetterFont(width: Dp) = when {
    width < 27.dp -> 11.sp
    width < 32.dp -> 13.sp
    width < 38.dp -> 15.sp
    width < 44.dp -> 17.sp
    else -> 19.sp
}

@Composable
internal fun MatchResultsSection(state: GameUiState, controller: GameController) {
    val colors = MaterialTheme.colorScheme

    Spacer(Modifier.height(24.dp))

    Text(
        "🏆 MATCH RESULTS",
        color = colors.secondary,
        fontSize = 22.sp,
        fontWeight = FontWeight.Black
    )

    state.standings.forEach { player ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.surface
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${player.position}. ${player.nickname}",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${player.score} pts",
                    color = colors.secondary,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }

    Spacer(Modifier.height(14.dp))

    Button(
        onClick = controller::backToHomeAfterMatch,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary
        )
    ) {
        Text("BACK TO HOME")
    }
}



@Composable
private fun AnswerExplosion(
    trigger: Int,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(1f) }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 1100,
                    easing = androidx.compose.animation.core.FastOutSlowInEasing
                )
            )
        }
    }

    if (trigger <= 0) return

    Canvas(modifier = modifier) {
        val p = progress.value
        if (p >= 1f) return@Canvas

        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = kotlin.math.sqrt(
            size.width * size.width + size.height * size.height
        ) * 0.55f

        val gold = Color(0xFFFFD740)
        val orange = Color(0xFFFF8A00)
        val cyan = Color(0xFF40E0FF)
        val pink = Color(0xFFFF4FD8)
        val white = Color.White

        // Transparencia progresiva
        val alpha = (1f - p).coerceIn(0f, 1f)

        // Anillos expansivos
        for (ring in 0..2) {
            val ringProgress = (p - ring * 0.12f).coerceIn(0f, 1f)
            val radius = ringProgress * maxRadius * 0.75f
            val ringAlpha = (1f - ringProgress) * 0.75f

            drawCircle(
                color = listOf(gold, cyan, pink)[ring].copy(alpha = ringAlpha),
                radius = radius,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = (5f - ringProgress * 3f).coerceAtLeast(1f)
                )
            )
        }

        // Destello central
        val flashAlpha = ((1f - p) * 0.8f).coerceIn(0f, 1f)

        drawCircle(
            color = gold.copy(alpha = flashAlpha * 0.35f),
            radius = 48.dp.toPx() * (1f + p),
            center = center
        )

        drawCircle(
            color = white.copy(alpha = flashAlpha),
            radius = 18.dp.toPx() * (1f - p * 0.7f),
            center = center
        )

        // Explosión de estrellas grandes
        val starColors = listOf(gold, orange, cyan, pink, white)

        for (i in 0 until 24) {
            val angle = (2.0 * PI * i / 24.0) - PI / 2.0
            val variation = 0.72f + (i % 4) * 0.10f
            val distance = maxRadius * p * variation

            val x = center.x + cos(angle).toFloat() * distance
            val y = center.y + sin(angle).toFloat() * distance

            val starSize = (9f + (i % 4) * 4f) *
                    (1f - p * 0.45f)

            val starCenter = Offset(x, y)
            val color = starColors[i % starColors.size]

            drawStar(
                center = starCenter,
                outerRadius = starSize.dp.toPx(),
                innerRadius = starSize.dp.toPx() * 0.42f,
                color = color.copy(alpha = alpha)
            )
        }

        // Pequeñas partículas adicionales
        for (i in 0 until 36) {
            val angle = (2.0 * PI * i / 36.0) + 0.35
            val variation = 0.55f + (i % 5) * 0.09f
            val distance = maxRadius * p * variation

            val x = center.x + cos(angle).toFloat() * distance
            val y = center.y + sin(angle).toFloat() * distance

            val particleRadius = (2f + (i % 3) * 1.5f) *
                    (1f - p * 0.65f)

            drawCircle(
                color = starColors[(i + 2) % starColors.size].copy(
                    alpha = alpha
                ),
                radius = particleRadius.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = androidx.compose.ui.graphics.Path()

    for (i in 0 until 10) {
        val angle = -PI / 2.0 + i * PI / 5.0
        val radius = if (i % 2 == 0) outerRadius else innerRadius

        val x = center.x + cos(angle).toFloat() * radius
        val y = center.y + sin(angle).toFloat() * radius

        if (i == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }

    path.close()
    drawPath(path = path, color = color)
}
