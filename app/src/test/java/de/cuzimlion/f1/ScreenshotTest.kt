package de.cuzimlion.f1

import android.app.Application
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.compose
import de.cuzimlion.f1.data.F1Store
import de.cuzimlion.f1.data.LiveConnection
import de.cuzimlion.f1.data.LiveHub
import de.cuzimlion.f1.ui.F1Root
import de.cuzimlion.f1.widget.F1Widget
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Klickt einmal durch die ganze App (lädt echte Daten, wenn Internet da ist)
 * und macht Bilder zur Kontrolle des Designs.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w400dp-h860dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val dir = File("../app/build/screens").apply { mkdirs() }

    private fun shot(name: String) {
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { view.draw(android.graphics.Canvas(bmp)) }
        File(dir, "f1-$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 90, it) }
    }

    @OptIn(androidx.glance.ExperimentalGlanceApi::class)
    private fun widgetShot(name: String, wDp: Int, hDp: Int) {
        val ctx = rule.activity
        val rv = runBlocking { F1Widget().compose(ctx, size = DpSize(wDp.dp, hDp.dp)) }
        assertNotNull(rv)
        val density = ctx.resources.displayMetrics.density
        val w = (wDp * density).toInt(); val h = (hDp * density).toInt()
        val pad = (24 * density).toInt()
        val bmp = Bitmap.createBitmap(w + 2 * pad, h + 2 * pad, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        val paint = android.graphics.Paint().apply {
            shader = android.graphics.LinearGradient(0f, 0f, bmp.width.toFloat(), bmp.height.toFloat(),
                intArrayOf(0xFF0F766E.toInt(), 0xFF1E40AF.toInt(), 0xFF7C2D12.toInt()), null, android.graphics.Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, bmp.width.toFloat(), bmp.height.toFloat(), paint)
        rule.runOnUiThread {
            val v = rv.apply(ctx, android.widget.FrameLayout(ctx))
            v.measure(android.view.View.MeasureSpec.makeMeasureSpec(w, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(h, android.view.View.MeasureSpec.EXACTLY))
            v.layout(0, 0, w, h)
            canvas.translate(pad.toFloat(), pad.toFloat())
            v.draw(canvas)
        }
        File(dir, "f1-$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 90, it) }
    }

    private fun clickText(text: String) {
        rule.onAllNodesWithText(text).onFirst().performClick()
        rule.waitForIdle()
    }

    private fun clickDesc(desc: String) {
        rule.onAllNodesWithContentDescription(desc).onFirst().performClick()
        rule.waitForIdle()
    }

    private fun waitFor(text: String, ms: Long = 25_000): Boolean = runCatching {
        rule.waitUntil(ms) { rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }
    }.isSuccess

    @Test
    fun clickThroughAndShoot() {
        val store = F1Store.get(rule.activity)
        runBlocking { store.refreshSeason(force = true); store.refreshNews(force = true) }
        val req = mutableStateOf<String?>(null)
        rule.setContent { F1Root(req) }
        waitFor("Saison")
        shot("1-start")

        clickDesc("Kalender"); shot("2-kalender")
        // Ein Rennen mit Ergebnissen öffnen (das letzte gefahrene)
        val last = store.season.value.lastRace
        if (last != null) {
            rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(last.name))
            rule.waitForIdle()
            rule.onAllNodesWithText(last.name).onFirst().performClick()
            waitFor("Start ", 15_000)
            shot("3-rennen")
            rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        }
        clickDesc("WM"); shot("4-wm")
        clickDesc("News"); waitFor(" · "); shot("5-news")

        // Live: echte Verbindung probieren und Ergebnis notieren
        clickDesc("Live")
        runCatching { rule.waitUntil(20_000) { LiveHub.connection.value == LiveConnection.CONNECTED && LiveHub.view.value != null } }
        val probe = LiveHub.view.value
        File(dir, "f1-live-probe.txt").writeText(
            "Verbindung: ${LiveHub.connection.value}\nFehler: ${LiveHub.error.value}\n" +
                "Session: ${probe?.meeting} / ${probe?.session} / Status ${probe?.status}\n" +
                "Fahrer: ${probe?.drivers?.size} -> ${probe?.drivers?.take(5)?.joinToString { it.tla + " " + it.gap }}\n" +
                "Meldungen: ${probe?.messages?.size}\n\nAblauf:\n" + LiveHub.log.joinToString("\n")
        )
        shot("6-live-echt")
        // Danach mit Beispiel-Daten (Rennen mit Safety Car)
        rule.runOnUiThread {
            LiveHub.release("screen") // echte Verbindung trennen, damit nichts dazwischenfunkt
            LiveHub.resetForTest()
            LiveHub.handle(Samples.subscribeResult); Samples.updates.forEach { LiveHub.handle(it) }
        }
        rule.waitForIdle()
        shot("7-live-beispiel")

        clickDesc("Start")
        clickDesc("Einstellungen"); shot("8-einstellungen")
        rule.onRoot().performTouchInput { swipeUp() }; rule.waitForIdle(); shot("8b-einstellungen-unten")
        rule.onRoot().performTouchInput { swipeUp() }; rule.waitForIdle()
        clickText("Hell"); shot("8c-hell")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }; rule.waitForIdle()
        shot("8d-start-hell")
        clickDesc("Kalender"); shot("8e-kalender-hell")
        store.updateSettings { it.copy(theme = "dark") }; rule.waitForIdle()
        clickDesc("Start")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()

        // Widget: Countdown (2 Größen) und Live-Ticker
        widgetShot("9-widget-countdown", 150, 300)
        widgetShot("9-widget-breit", 330, 190)
        F1Widget.preview = LiveHub.view.value
        widgetShot("9-widget-live", 150, 300)
        F1Widget.preview = null

    }
}
