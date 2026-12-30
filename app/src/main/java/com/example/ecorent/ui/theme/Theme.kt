package com.example.ecorent.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Warna = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = HijauMuda,
    onPrimaryContainer = ForestGreen,
    secondary = SageGreen,
    onSecondary = Color.White,
    secondaryContainer = HijauMuda,
    onSecondaryContainer = ForestGreen,
    background = LatarBersih,
    surface = LatarBersih
)

@Composable
fun EcoRentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Warna,
        typography = Typography,
        shapes = Shapes(
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(24.dp)
        ),
        content = content
    )
}
