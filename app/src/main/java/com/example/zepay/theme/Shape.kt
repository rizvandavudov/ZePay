package com.example.zepay.theme

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    small = RoundedCornerShape(8.dp),    // Məsələn: düymələr üçün
    medium = RoundedCornerShape(12.dp),  // Kartlar üçün
    large = RoundedCornerShape(0.dp)     // Lazım olmayan yerlər üçün düz künc
)
