package com.example.domain.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class VibrationStrength(val scale: Float) {
    LIGHT(0.45f),
    MEDIUM(0.75f),
    STRONG(1.0f),
}

data class PlayerProgress(
    val currentLevel: Int = 1,
    val highestUnlockedLevel: Int = 1,
    val bestScore: Int = 0,
    val totalAttempts: Int = 0,
    val completedLevels: Set<Int> = emptySet(),
)

data class UserSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val vibrationStrength: VibrationStrength = VibrationStrength.MEDIUM,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)
