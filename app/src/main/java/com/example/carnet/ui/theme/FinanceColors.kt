package com.example.carnet.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun incomeColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFFA5D6A7) else Color(0xFF2E7D32)

@Composable
fun expenseColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFFEF9A9A) else Color(0xFFC62828)