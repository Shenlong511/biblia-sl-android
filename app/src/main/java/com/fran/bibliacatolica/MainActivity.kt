package com.fran.bibliacatolica

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

/** Color sólido del tema (no cambia con los colores personalizados): para ventanas y hojas. */
val LocalOpaqueSurface = staticCompositionLocalOf { Color.White }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Pantalla completa moderna: la app dibuja detrás de las barras del sistema.
        enableEdgeToEdge()
        val repo = BibleRepository(this)
        val userData = UserData(this)
        setContent {
            val themeMode by userData.themeModeFlow.collectAsState(initial = "system")
            val dynamic by userData.dynamicFlow.collectAsState(initial = false)
            val fontScale by userData.fontFlow.collectAsState(initial = 1.0f)
            val translation by userData.translationFlow.collectAsState(initial = "vbl")
            val bgColorName by userData.bgColorFlow.collectAsState(initial = "Original")
            val bgTransparency by userData.bgTransparencyFlow.collectAsState(initial = 0f)
            val cardColorName by userData.cardColorFlow.collectAsState(initial = "Original")
            val cardTransparency by userData.cardTransparencyFlow.collectAsState(initial = 0f)
            val textColorName by userData.textColorFlow.collectAsState(initial = "Original")
            val textTransparency by userData.textTransparencyFlow.collectAsState(initial = 0f)

            val systemDark = isSystemInDarkTheme()
            val dark = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }
            val baseScheme: ColorScheme =
                if (dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (dark) dynamicDarkColorScheme(this@MainActivity) else dynamicLightColorScheme(this@MainActivity)
                } else if (dark) darkColorScheme() else lightColorScheme()

            val bgColor = NeonColorOptions.firstOrNull { it.first == bgColorName }
                ?.second?.copy(alpha = 1f - bgTransparency)
            val cardColor = NeonColorOptions.firstOrNull { it.first == cardColorName }
                ?.second?.copy(alpha = 1f - cardTransparency)
            val textColor = NeonColorOptions.firstOrNull { it.first == textColorName }
                ?.second?.copy(alpha = 1f - textTransparency)

            val scheme = baseScheme.copy(
                // Con tema oscuro el color de fondo elegido se desactiva (igual que en 1.6).
                background = if (dark) baseScheme.background else (bgColor ?: baseScheme.background),
                surface = cardColor ?: baseScheme.surface,
                surfaceVariant = cardColor ?: baseScheme.surfaceVariant,
                surfaceContainerLow = cardColor ?: baseScheme.surfaceContainerLow,
                surfaceContainerHighest = cardColor ?: baseScheme.surfaceContainerHighest,
                onBackground = textColor ?: baseScheme.onBackground,
                onSurface = textColor ?: baseScheme.onSurface,
                onSurfaceVariant = textColor ?: baseScheme.onSurfaceVariant,
                primary = textColor ?: baseScheme.primary,
                onPrimary = textColor?.let {
                    if (it.luminance() > 0.5f) Color.Black else Color.White
                } ?: baseScheme.onPrimary
            )

            // Íconos de la barra de estado y de navegación legibles según el tema.
            val view = LocalView.current
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }

            CompositionLocalProvider(LocalOpaqueSurface provides baseScheme.surfaceContainerHigh) {
                MaterialTheme(colorScheme = scheme) {
                    BibliaApp(repo, userData, fontScale, translation)
                }
            }
        }
    }
}

fun appVersion(context: android.content.Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
        .getOrNull() ?: "1.7"

/** Estado de la búsqueda, guardado a nivel de la app para que al volver
 *  desde el lector los resultados sigan ahí. */
class SearchState {
    var query by mutableStateOf("")
    var results by mutableStateOf<List<VerseRef>>(emptyList())
    var searched by mutableStateOf(false)
    var searching by mutableStateOf(false)
}

/** Va a una pantalla principal sin apilar pantallas de más. */
fun NavHostController.goTop(route: String) {
    navigate(route) {
        popUpTo("home") { inclusive = false }
        launchSingleTop = true
    }
}

@Composable
fun BibliaApp(repo: BibleRepository, userData: UserData, fontScale: Float, translation: String) {
    val nav = rememberNavController()
    val context = LocalContext.current
    var showDonation by remember { mutableStateOf(false) }
    val searchState = remember { SearchState() }

    // Salir con dos toques en Atrás, solo en Inicio.
    val backStackEntry by nav.currentBackStackEntryAsState()
    val isHome = backStackEntry?.destination?.route == "home"
    var lastBackPress by remember { mutableStateOf(0L) }
    BackHandler(enabled = isHome) {
        val now = System.currentTimeMillis()
        if (now - lastBackPress < 2000) {
            (context as? Activity)?.finish()
        } else {
            lastBackPress = now
            Toast.makeText(context, "Presiona de nuevo para salir", Toast.LENGTH_SHORT).show()
        }
    }

    val onDonate = { showDonation = true }

    NavHost(
        navController = nav,
        startDestination = "home",
        // La pantalla nueva aparece con fundido sobre la anterior, que no se
        // mueve: así la barra de abajo no parpadea al cambiar de pestaña.
        enterTransition = { fadeIn(tween(180)) },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { fadeOut(tween(150)) }
    ) {
        composable("home") { HomeScreen(repo, userData, nav, translation, onDonate) }
        composable(
            "bible?t={t}",
            arguments = listOf(navArgument("t") { type = NavType.StringType; defaultValue = "AT" })
        ) { back ->
            BibleScreen(repo, nav, back.arguments?.getString("t") ?: "AT", onDonate)
        }
        composable(
            "chapters/{bookId}",
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { back ->
            ChapterListScreen(repo, userData, back.arguments?.getString("bookId") ?: "GEN", nav, translation)
        }
        composable(
            "reader/{bookId}/{chapter}?verse={verse}",
            arguments = listOf(
                navArgument("bookId") { type = NavType.StringType },
                navArgument("chapter") { type = NavType.IntType },
                navArgument("verse") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { back ->
            ReaderScreen(
                repo = repo,
                userData = userData,
                nav = nav,
                bookId = back.arguments?.getString("bookId") ?: "GEN",
                startChapter = back.arguments?.getInt("chapter") ?: 1,
                startVerse = back.arguments?.getInt("verse") ?: 0,
                fontScale = fontScale,
                translation = translation
            )
        }
        composable("search") { SearchScreen(repo, nav, translation, searchState, onDonate) }
        composable("favorites") { FavoritesScreen(repo, userData, nav, translation, onDonate) }
        composable("settings") { SettingsScreen(userData, nav, translation, onDonate) }
    }
    if (showDonation) DonationDialog(onClose = { showDonation = false })
}
