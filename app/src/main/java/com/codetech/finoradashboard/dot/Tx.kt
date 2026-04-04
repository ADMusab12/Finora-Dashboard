package com.codetech.finoradashboard.dot

import androidx.compose.ui.graphics.Color

data class Tx(
    val name: String,
    val date: String,
    val category: String,
    val amount: String,
    val positive: Boolean,
    val emoji: String,
    val bg: Color
)
