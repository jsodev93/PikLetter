
package pe.codelab.pikletter

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import pe.codelab.pikletter.platform.PixelRushAudio
import pe.codelab.pikletter.presentation.game.GameControllerFactory
import pe.codelab.pikletter.presentation.game.GameScreen
import pe.codelab.pikletter.presentation.splash.SplashScreen
import pe.codelab.pikletter.presentation.theme.PixelRushTheme

private const val SPLASH_DURATION_MS = 5000L

@Composable
fun App() {
    val scope = rememberCoroutineScope()

    val controller = remember(scope) {
        GameControllerFactory.create(scope)
    }

    val state by controller.state.collectAsState()

    var showSplash by remember {
        mutableStateOf(true)
    }

    // Start the application while the splash screen is visible.
    LaunchedEffect(controller) {
        PixelRushAudio.startMusic()
        controller.start()

        delay(SPLASH_DURATION_MS)

        showSplash = false
    }

    // Release resources when the application leaves composition.
    DisposableEffect(controller) {
        onDispose {
            PixelRushAudio.stopMusic()
            controller.close()
        }
    }

    PixelRushTheme(darkTheme = state.isDarkTheme) {
        Crossfade(
            targetState = showSplash,
            animationSpec = tween(durationMillis = 1200),
            label = "pixel_rush_launch_transition"
        ) { splashVisible ->
            if (splashVisible) {
                SplashScreen()
            } else {
                GameScreen(
                    state = state,
                    controller = controller
                )
            }
        }
    }
}
