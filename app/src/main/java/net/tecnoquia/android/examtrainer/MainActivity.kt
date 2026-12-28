package net.tecnoquia.android.examtrainer

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import net.tecnoquia.android.examtrainer.domain.model.ThemeMode
import net.tecnoquia.android.examtrainer.ui.navigation.ExamTrainerApp
import net.tecnoquia.android.examtrainer.ui.splash.SplashScreen
import net.tecnoquia.android.examtrainer.ui.theme.ExamTrainerTheme
import net.tecnoquia.android.examtrainer.ui.theme.ThemeViewModel

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Valores por defecto para el primer fotograma; el efecto de abajo los ajusta al tema.
        enableEdgeToEdge()
        setContent {
            val themeMode by themeViewModel.themeMode.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM, null -> systemDark
            }

            // Los iconos de las barras del sistema deben contrastar con el tema de la app, no
            // con el del dispositivo: se recalculan cada vez que cambia `darkTheme`.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { darkTheme },
                )
                onDispose {}
            }

            ExamTrainerTheme(darkTheme = darkTheme) {
                var splashFinished by rememberSaveable { mutableStateOf(false) }
                // La app no se muestra hasta que la bienvenida termina y el tema está leído,
                // para que nunca se vea un instante el tema equivocado.
                if (!splashFinished || themeMode == null) {
                    SplashScreen(onFinished = { splashFinished = true })
                } else {
                    ExamTrainerApp(widthSizeClass = calculateWindowSizeClass(this@MainActivity).widthSizeClass)
                }
            }
        }
    }

    private companion object {
        // Mismos valores que usa `enableEdgeToEdge()` por defecto.
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
