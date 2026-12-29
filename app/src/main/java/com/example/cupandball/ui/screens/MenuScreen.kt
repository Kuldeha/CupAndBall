package com.example.cupandball.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cupandball.model.Difficulty

@Composable
fun MenuScreen(
    onStartGame: (Difficulty) -> Unit,
    onOpenAuthors: () -> Unit,
    onOpenRecords: () -> Unit
) {
    var selectedDifficulty by remember { mutableStateOf(Difficulty.EASY) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Стаканчики и шарик",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Выберите уровень сложности",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Difficulty.entries.forEach { diff ->
            val isSelected = diff == selectedDifficulty
            OutlinedButton(
                onClick = { selectedDifficulty = diff },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = if (isSelected) {
                    ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                } else {
                    ButtonDefaults.outlinedButtonColors()
                }
            ) {
                Text(
                    text = "${diff.title} (${diff.cupCount} стак., ${diff.rounds} раунд.)",
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onStartGame(selectedDifficulty) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(text = "Начать игру", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = onOpenRecords,
                modifier = Modifier.weight(1f)
            ) {
                Text("Рекорды")
            }
            TextButton(
                onClick = onOpenAuthors,
                modifier = Modifier.weight(1f)
            ) {
                Text("Авторы")
            }
        }
    }
}