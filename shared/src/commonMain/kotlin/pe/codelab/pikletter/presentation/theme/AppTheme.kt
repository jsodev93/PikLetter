package pe.codelab.pikletter.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PixelPurple = Color(0xFF7657F6)
private val PixelTeal = Color(0xFF16BFA5)

@Composable
fun PixelRushTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = PixelPurple,
            secondary = PixelTeal,
            background = Color(0xFF0B1020),
            surface = Color(0xFF151D32),
            onBackground = Color.White,
            onSurface = Color.White
        )
    } else {
        lightColorScheme(
            primary = PixelPurple,
            secondary = PixelTeal,
            background = Color(0xFFF4F6FC),
            surface = Color.White,
            onBackground = Color(0xFF182033),
            onSurface = Color(0xFF182033)
        )
    }
    MaterialTheme(colorScheme = colors, content = content)
}
