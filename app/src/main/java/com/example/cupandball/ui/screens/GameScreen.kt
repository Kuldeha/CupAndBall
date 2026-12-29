package com.example.cupandball.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.cupandball.model.CupItem
import com.example.cupandball.model.Difficulty
import com.example.cupandball.model.GamePhase
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun GameScreen(
    difficulty: Difficulty,
    onGameFinished: (score: Int, rounds: Int) -> Unit,
    onBackToMenu: () -> Unit
) {
    var currentRound by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf(GamePhase.SHOWING) }
    var selectedCupId by remember { mutableStateOf<Int?>(null) }
    var statusText by remember { mutableStateOf("Запомните, где шарик!") }
    var activeSwapIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    // cups[slotIndex] = CupItem в текущем слоте
    var cups by remember(currentRound, difficulty) {
        val ballIndex = Random.nextInt(difficulty.cupCount)
        mutableStateOf(
            List(difficulty.cupCount) { index ->
                CupItem(id = index, hasBall = index == ballIndex)
            }
        )
    }

    // Сценарий раунда: показ -> опускание -> перемешивание -> ожидание выбора
    LaunchedEffect(currentRound, difficulty) {
        phase = GamePhase.SHOWING
        selectedCupId = null
        activeSwapIds = emptySet()
        statusText = "Запомните, где шарик!"
        delay(1800L)

        phase = GamePhase.SHUFFLING
        statusText = "Следите за стаканчиками..."
        delay(450L)

        repeat(difficulty.shuffleMoves) {
            val first = Random.nextInt(difficulty.cupCount)
            var second = Random.nextInt(difficulty.cupCount)
            while (second == first) {
                second = Random.nextInt(difficulty.cupCount)
            }

            val firstCup = cups[first]
            val secondCup = cups[second]
            activeSwapIds = setOf(firstCup.id, secondCup.id)

            val updated = cups.toMutableList()
            updated[first] = secondCup
            updated[second] = firstCup
            cups = updated

            delay(difficulty.swapDurationMs.toLong())
            activeSwapIds = emptySet()
            delay(40L)
        }

        phase = GamePhase.PICKING
        statusText = "Где шарик? Нажмите на стаканчик!"
    }

    // Переход к следующему раунду после открытия результата
    LaunchedEffect(phase) {
        if (phase == GamePhase.REVEALING) {
            delay(1300L)
            if (currentRound < difficulty.rounds) {
                currentRound++
            } else {
                onGameFinished(score, difficulty.rounds)
            }
        }
    }

    val cupWidth = if (difficulty.cupCount == 3) 84.dp else 70.dp
    val cupHeight = 94.dp
    val ballSize = 30.dp
    val spacing = if (difficulty.cupCount == 3) 18.dp else 10.dp
    val baseCupY = 84.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackToMenu) {
                Text("← Меню")
            }
            Text(
                text = "Раунд $currentRound / ${difficulty.rounds}",
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Счёт: $score",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = statusText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.weight(1f))

        // Игровое поле со стаканчиками и шариком на «столе»
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
            contentAlignment = Alignment.TopStart
        ) {
            val totalWidth = cupWidth * difficulty.cupCount + spacing * (difficulty.cupCount - 1)
            val startX = (maxWidth - totalWidth) / 2
            val slotById = cups.withIndex().associate { it.value.id to it.index }
            val tableY = baseCupY + cupHeight - ballSize - 4.dp

            // Линия «стола» под стаканчиками
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = baseCupY + cupHeight)
                    .fillMaxWidth(0.9f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )

            cups.sortedBy { it.id }.forEach { cup ->
                key(cup.id) {
                    val slotIndex = slotById[cup.id] ?: 0
                    val targetX = startX + (cupWidth + spacing) * slotIndex

                    val animatedX by animateDpAsState(
                        targetValue = targetX,
                        animationSpec = tween(durationMillis = difficulty.swapDurationMs),
                        label = "cupX_${cup.id}"
                    )

                    val isRevealedLift = when (phase) {
                        GamePhase.SHOWING -> cup.hasBall
                        GamePhase.REVEALING -> cup.id == selectedCupId || cup.hasBall
                        else -> false
                    }
                    val isSwapLift = phase == GamePhase.SHUFFLING && cup.id in activeSwapIds

                    val liftOffsetY = when {
                        isRevealedLift -> (-58).dp
                        isSwapLift -> (-16).dp
                        else -> 0.dp
                    }

                    val animatedLiftY by animateDpAsState(
                        targetValue = liftOffsetY,
                        animationSpec = tween(durationMillis = 240),
                        label = "cupY_${cup.id}"
                    )

                    // Шарик лежит на столе под своим слотом
                    if (cup.hasBall) {
                        Canvas(
                            modifier = Modifier
                                .zIndex(0f)
                                .offset(
                                    x = animatedX + (cupWidth - ballSize) / 2,
                                    y = tableY
                                )
                                .size(ballSize)
                        ) {
                            drawCircle(color = Color(0xFFD32F2F))
                        }
                    }

                    // Стаканчик поднимается строго вверх от baseCupY
                    val cupColor = if (cup.id == selectedCupId && phase == GamePhase.REVEALING) {
                        if (cup.hasBall) Color(0xFF2E7D32) else Color(0xFFC62828)
                    } else {
                        Color(0xFF3F51B5)
                    }

                    Box(
                        modifier = Modifier
                            .zIndex(1f)
                            .offset(x = animatedX, y = baseCupY + animatedLiftY)
                            .width(cupWidth)
                            .height(cupHeight)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = 6.dp,
                                    bottomEnd = 6.dp
                                )
                            )
                            .background(cupColor)
                            .clickable(
                                enabled = phase == GamePhase.PICKING,
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                selectedCupId = cup.id
                                if (cup.hasBall) {
                                    score++
                                    statusText = "Верно! +1 очко"
                                } else {
                                    statusText = "Мимо!"
                                }
                                phase = GamePhase.REVEALING
                            }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Сложность: ${difficulty.title}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}