package com.fran.bibliacatolica

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

// Paleta 1.7: azul cielo (como el banner) con dorado de acento.
val BibliaLight = lightColorScheme(
    primary = Color(0xFF2F4FA8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE4FF),
    onPrimaryContainer = Color(0xFF0A1B4D),
    secondary = Color(0xFF8A6A12),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEFC2),
    onSecondaryContainer = Color(0xFF2B1F00),
    background = Color(0xFFF8F9FE),
    onBackground = Color(0xFF1A1C22),
    surface = Color(0xFFF8F9FE),
    onSurface = Color(0xFF1A1C22),
    surfaceVariant = Color(0xFFE6E9F4),
    onSurfaceVariant = Color(0xFF44474F),
    outline = Color(0xFF757780),
    outlineVariant = Color(0xFFC5C7D0)
)

val BibliaDark = darkColorScheme(
    primary = Color(0xFFB4C5FF),
    onPrimary = Color(0xFF002A78),
    primaryContainer = Color(0xFF1F3C8C),
    onPrimaryContainer = Color(0xFFDCE4FF),
    secondary = Color(0xFFE6C36A),
    onSecondary = Color(0xFF3F2E00),
    secondaryContainer = Color(0xFF5B4300),
    onSecondaryContainer = Color(0xFFFFE08B),
    background = Color(0xFF101319),
    onBackground = Color(0xFFE2E2EA),
    surface = Color(0xFF101319),
    onSurface = Color(0xFFE2E2EA),
    surfaceVariant = Color(0xFF1E2330),
    onSurfaceVariant = Color(0xFFC5C7D0),
    outline = Color(0xFF8F919A),
    outlineVariant = Color(0xFF44474F)
)

val BibliaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// Colores para fondo, tarjetas y letras: los 14 neón de antes más 16
// clásicos (rojo, negro, azul y otros, aunque no sean neón), 30 en total.
// "Original" no es un color: es no cambiar nada y quedarse con el color
// del tema.
val NeonColorOptions: List<Pair<String, Color>> = listOf(
    "Azul neón" to Color(0xFF2196F3),
    "Celeste" to Color(0xFF4FC3F7),
    "Turquesa" to Color(0xFF00BCD4),
    "Verde neón" to Color(0xFF4CAF50),
    "Esmeralda" to Color(0xFF00C853),
    "Amarillo neón" to Color(0xFFCCFF00),
    "Amarillo" to Color(0xFFFFC107),
    "Dorado" to Color(0xFFFFD700),
    "Naranja neón" to Color(0xFFFF9800),
    "Rojo neón" to Color(0xFFF44336),
    "Rosa neón" to Color(0xFFFF2E9A),
    "Rosa" to Color(0xFFE91E63),
    "Fucsia" to Color(0xFFE040FB),
    "Morado neón" to Color(0xFF9C27B0),
    "Rojo" to Color(0xFFD32F2F),
    "Negro" to Color(0xFF000000),
    "Azul" to Color(0xFF1565C0),
    "Azul marino" to Color(0xFF0D47A1),
    "Índigo" to Color(0xFF3F51B5),
    "Violeta" to Color(0xFF7C4DFF),
    "Morado" to Color(0xFF6A1B9A),
    "Blanco" to Color(0xFFFFFFFF),
    "Gris" to Color(0xFF9E9E9E),
    "Gris oscuro" to Color(0xFF424242),
    "Café" to Color(0xFF795548),
    "Verde" to Color(0xFF2E7D32),
    "Lima" to Color(0xFFCDDC39),
    "Naranja" to Color(0xFFEF6C00),
    "Coral" to Color(0xFFFF7043),
    "Rosa claro" to Color(0xFFF8BBD0)
)

/**
 * Arma el esquema de colores con lo elegido en Ajustes. Misma lógica que
 * la 1.6: con el modo oscuro activo manda el fondo oscuro del tema; el
 * color de letras también tiñe los botones (color primario).
 */
fun buildColorScheme(
    dark: Boolean,
    bgName: String, bgTransparency: Float,
    cardName: String, cardTransparency: Float,
    textName: String, textTransparency: Float
): ColorScheme {
    val base = if (dark) BibliaDark else BibliaLight
    val bg = NeonColorOptions.firstOrNull { it.first == bgName }
        ?.second?.copy(alpha = 1f - bgTransparency)
    val card = NeonColorOptions.firstOrNull { it.first == cardName }
        ?.second?.copy(alpha = 1f - cardTransparency)
    val text = NeonColorOptions.firstOrNull { it.first == textName }
        ?.second?.copy(alpha = 1f - textTransparency)
    return base.copy(
        background = if (dark) base.background else (bg ?: base.background),
        surface = card ?: base.surface,
        surfaceVariant = card ?: base.surfaceVariant,
        onBackground = text ?: base.onBackground,
        onSurface = text ?: base.onSurface,
        onSurfaceVariant = text ?: base.onSurfaceVariant,
        primary = text ?: base.primary,
        onPrimary = text?.let {
            if (it.luminance() > 0.5f) Color.Black else Color.White
        } ?: base.onPrimary
    )
}
