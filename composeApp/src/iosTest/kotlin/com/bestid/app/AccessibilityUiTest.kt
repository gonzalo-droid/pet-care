package com.bestid.app

import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onAllNodesWithText
import org.koin.mp.KoinPlatform
import kotlinx.coroutines.runBlocking
import com.bestid.core.domain.port.LanguageChoice
import com.bestid.core.domain.port.AppearanceStore
import com.bestid.core.domain.port.Appearance
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bestid.app.di.appModules
import com.bestid.core.data.db.BestIdDatabase
import com.bestid.core.domain.FakeAccounts
import com.bestid.core.domain.FakeIdentitySource
import com.bestid.core.domain.port.Accounts
import com.bestid.core.domain.port.NotificationPermission
import com.bestid.core.domain.port.NotificationScheduler
import com.bestid.core.domain.reminder.PlannedReminder
import com.bestid.core.platform.account.LocalIdentitySourceOverride
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Accesibilidad (regla 2, sección 15) con el texto al 200 %: en cada pantalla principal ningún texto
 * se corta y todo lo que se toca mide al menos 48 × 48 dp.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalForeignApi::class)
class AccessibilityUiTest {
    private val accounts = FakeAccounts()
    private val dir = NSTemporaryDirectory() + NSUUID().UUIDString

    @BeforeTest
    fun startApp() {
        NSFileManager.defaultManager.createDirectoryAtPath(dir, true, null, null)
        startKoin {
            allowOverride(true)
            modules(
                appModules + module {
                    single<RoomDatabase.Builder<BestIdDatabase>> { Room.inMemoryDatabaseBuilder<BestIdDatabase>() }
                    single { PreferenceDataStoreFactory.createWithPath { "$dir/prefs.preferences_pb".toPath() } }
                    single<Accounts> { accounts }
                    single<NotificationScheduler> {
                        object : NotificationScheduler {
                            override suspend fun permission() = NotificationPermission.DENIED
                            override suspend fun schedule(reminders: List<PlannedReminder>) = Unit
                            override suspend fun cancel(ids: List<String>) = Unit
                        }
                    }
                },
            )
        }
        // Los textos que buscan las pruebas están en español, sea cual sea el idioma del simulador.
        runBlocking { KoinPlatform.getKoin().get<AppearanceStore>().set(Appearance(language = LanguageChoice.SPANISH)) }
    }

    @AfterTest
    fun stop() = stopKoin()

    @Test
    fun largeTextDoesNotCutAndTouchTargetsAreBigEnough() = runComposeUiTest {
        setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(base.density, fontScale = 2f),
                LocalIdentitySourceOverride provides FakeIdentitySource(),
            ) { App() }
        }

        waitForText("La cartilla de tu mascota")
        checkScreen("Bienvenida 1")
        onNodeWithText("Siguiente").performScrollTo().performClick()
        waitForText("Todo su historial en tu teléfono")
        checkScreen("Bienvenida 2")
        onNodeWithText("Siguiente").performScrollTo().performClick()
        waitForText("Te avisamos cuándo le toca")
        checkScreen("Bienvenida 3")
        onNodeWithText("Empezar").performScrollTo().performClick()
        waitForText("Entra a BestID")
        checkScreen("Entrar")
        accounts.failure = IllegalStateException("sin internet")
        onNodeWithText("Continuar con Google").performScrollTo().performClick()
        waitForText("No pudimos entrar")
        checkScreen("Entrar, con error")
        accounts.failure = null
        onNodeWithText("Entrar como invitado").performScrollTo().performClick()
        waitForText("Empieza con tu mascota")
        checkScreen("Empieza con tu mascota")

        onNodeWithText("Agregar mascota").performScrollTo().performClick()
        waitForText("Nueva mascota")
        checkScreen("Nueva mascota")
        onNode(hasSetTextAction() and hasContentDescription("Nombre")).performTextInput("Lilith")
        onNodeWithText("Gato").performScrollTo().performClick()
        onNodeWithText("Guardar mascota").performClick()

        waitForText("Inicio")
        checkScreen("Inicio")
        for (tab in listOf("Cartilla", "Salud", "Mascota")) {
            onNodeWithText(tab).performClick()
            waitForIdle()
            checkScreen(tab)
        }
        checkNewScreens()

        onNode(hasContentDescription("Ajustes")).performClick()
        waitForText("Hora de los avisos")
        checkScreen("Ajustes")
        onNodeWithText("Continuar con Google").performScrollTo().performClick()
        waitForText("Carla Mendoza")
        onNodeWithText("Carla Mendoza").performClick()
        waitForText("Entraste con Google")
        checkScreen("Tu cuenta")
        onNode(hasContentDescription("Volver")).performClick()
        waitForText("Hora de los avisos")
        onNodeWithText("Aún no exportaste un respaldo").performScrollTo().performClick()
        waitForText("Exportar respaldo")
        checkScreen("Respaldo")
    }

    /** Lo que se abre desde "Agregar" y desde las filas de Salud y Mascota. Empieza y termina en Mascota. */
    private fun ComposeUiTest.checkNewScreens() {
        for ((option, title) in listOf("Medicina" to "Nueva medicina", "Peso" to "Guardar peso", "Visita" to "Esterilización", "Papeles" to "Nuevo documento")) {
            onNode(hasContentDescription("Agregar")).performClick()
            waitForText("¿Qué anotamos de Lilith?")
            checkScreen("Agregar")
            onNodeWithText(option).performScrollTo().performClick()
            waitForText(title)
            checkScreen(title)
            onNode(hasContentDescription("Cerrar")).performClick()
            waitForText("Su carnet")
        }
        for ((tab, row, body) in listOf(
            Triple("Salud", "Historial médico", "Agregar al historial"),
            Triple("Salud", "Peso", "Agregar peso"),
            Triple("Mascota", "Comida", "Guardar comida"),
            Triple("Mascota", "Documentos", "Agregar documento"),
        )) {
            // En Salud el título de la pantalla dice lo mismo que la pestaña, que va al final.
            onAllNodesWithText(tab).onLast().performClick()
            waitForIdle()
            onNodeWithText(row).performScrollTo().performClick()
            waitForText(body)
            checkScreen(row)
            onNode(hasContentDescription("Volver") or hasContentDescription("Cerrar")).performClick()
            waitForIdle()
        }
    }

    private fun ComposeUiTest.waitForText(text: String) {
        waitUntil(timeoutMillis = 10_000) { onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }
    }

    /**
     * Corte real: se sale en alto, alguna línea lleva elipsis o el texto sin salto de línea es más ancho que su caja.
     * No basta `hasVisualOverflow`: con `TextAlign.Center` y ancho ajustado al contenido (los botones),
     * el párrafo se arma al ancho máximo y queda "más ancho" que el texto aunque se vea completo.
     */
    private fun TextLayoutResult.isCut(): Boolean =
        didOverflowHeight ||
            (0 until lineCount).any { isLineEllipsized(it) } ||
            (!layoutInput.softWrap && multiParagraph.intrinsics.maxIntrinsicWidth > size.width)

    private fun ComposeUiTest.checkScreen(screen: String) {
        waitForIdle()
        val problems = mutableListOf<String>()

        // Textos cortados: con elipsis o recortados por falta de espacio.
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)).fetchSemanticsNodes().forEach { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
            layouts.filter { it.isCut() }.forEach {
                problems += "texto cortado: \"${it.layoutInput.text}\""
            }
        }

        // Toques de 48 dp o más (cuenta el área táctil ampliada, no solo lo que se dibuja).
        onAllNodes(hasClickAction()).fetchSemanticsNodes().forEach { node ->
            // Un elemento a medio salir de la pantalla se ve recortado: vale su tamaño real.
            val bounds = node.touchBoundsInRoot
            val width = maxOf(bounds.width, node.size.width.toFloat())
            val height = maxOf(bounds.height, node.size.height.toFloat())
            val minPx = 48 * density.density - 1
            if (width < minPx || height < minPx) {
                val label = node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()
                    ?: node.config.getOrNull(SemanticsProperties.Text)?.joinToString()
                    ?: "sin nombre"
                problems += "toque chico (${(width / density.density).toInt()}×${(height / density.density).toInt()} dp): $label"
            }
        }
        check(problems.isEmpty()) { "$screen:\n" + problems.joinToString("\n") }
    }
}
