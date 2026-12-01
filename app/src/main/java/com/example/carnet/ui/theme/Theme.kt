package com.example.carnet.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Couleurs métier : entrées, dépenses et dégradé de la carte Solde. */
@Immutable
data class FinanceColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val heroBrush: Brush,
    val onHero: Color
)

private val LightFinance = FinanceColors(
    income = Color(0xFF15803D),
    incomeContainer = Color(0xFFE3F6EA),
    expense = Color(0xFFDC2626),
    expenseContainer = Color(0xFFFDE8E8),
    heroBrush = Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF7C6FF0))),
    onHero = Color.White
)

private val DarkFinance = FinanceColors(
    income = Color(0xFF86EFAC),
    incomeContainer = Color(0xFF16352A),
    expense = Color(0xFFFCA5A5),
    expenseContainer = Color(0xFF3B1D1F),
    heroBrush = Brush.linearGradient(listOf(Color(0xFF3F37B8), Color(0xFF6256D6))),
    onHero = Color.White
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8E6FD),
    onPrimaryContainer = Color(0xFF1E1B6B),
    background = Color(0xFFF4F4FC),
    onBackground = Color(0xFF1B1B3A),
    surface = Color.White,
    onSurface = Color(0xFF1B1B3A),
    surfaceVariant = Color(0xFFEDEDF8),
    onSurfaceVariant = Color(0xFF5F6384),
    outlineVariant = Color(0xFFE2E2F0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB5AEFF),
    onPrimary = Color(0xFF1E1B6B),
    primaryContainer = Color(0xFF35308F),
    onPrimaryContainer = Color(0xFFE8E6FD),
    background = Color(0xFF11111F),
    onBackground = Color(0xFFEDEDF8),
    surface = Color(0xFF1B1B2E),
    onSurface = Color(0xFFEDEDF8),
    surfaceVariant = Color(0xFF27273D),
    onSurfaceVariant = Color(0xFFA7A9C7),
    outlineVariant = Color(0xFF34344D)
)

private val CarnetShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val LocalFinanceColors = staticCompositionLocalOf { LightFinance }

/** Accès : MaterialTheme.finance.income, MaterialTheme.finance.expense, etc. */
val MaterialTheme.finance: FinanceColors
    @Composable
    @ReadOnlyComposable
    get() = LocalFinanceColors.current

@Composable
fun CarnetDepensesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalFinanceColors provides if (darkTheme) DarkFinance else LightFinance
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            shapes = CarnetShapes,
            content = content
        )
    }
}
