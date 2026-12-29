package com.example.cupandball.model

enum class Difficulty(
    val title: String,
    val cupCount: Int,
    val shuffleMoves: Int,
    val swapDurationMs: Int,
    val rounds: Int
) {
    EASY(
        title = "Лёгкий",
        cupCount = 3,
        shuffleMoves = 5,
        swapDurationMs = 520,
        rounds = 3
    ),
    MEDIUM(
        title = "Средний",
        cupCount = 3,
        shuffleMoves = 9,
        swapDurationMs = 340,
        rounds = 4
    ),
    HARD(
        title = "Сложный",
        cupCount = 4,
        shuffleMoves = 14,
        swapDurationMs = 230,
        rounds = 5
    )
}

enum class GamePhase {
    SHOWING,    // Показываем шарик под стаканчиком
    SHUFFLING,  // Перемешиваем (клики заблокированы)
    PICKING,    // Игрок выбирает стаканчик
    REVEALING   // Открываем результат раунда
}

data class CupItem(
    val id: Int,
    val hasBall: Boolean
)