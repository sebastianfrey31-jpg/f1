package de.cuzimlion.f1.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.cuzimlion.f1.data.F1Store
import de.cuzimlion.f1.live.LiveService

enum class Tab(val label: String, val icon: ImageVector) {
    HOME("Start", Icons.Filled.Home),
    CALENDAR("Kalender", Icons.Filled.CalendarMonth),
    STANDINGS("WM", Icons.Filled.EmojiEvents),
    LIVE("Live", Icons.Filled.Sensors),
    NEWS("News", Icons.Filled.Newspaper),
}

/** Einfache Navigation: Reiter + darüber gelegte Seiten. */
class Nav {
    var tab by mutableStateOf(Tab.HOME)
    var race by mutableStateOf<Pair<String, Int>?>(null)
    var settings by mutableStateOf(false)
    val bottomBarHeight = 96.dp

    fun back(): Boolean = when {
        settings -> { settings = false; true }
        race != null -> { race = null; true }
        tab != Tab.HOME -> { tab = Tab.HOME; true }
        else -> false
    }
}

val LocalNav = staticCompositionLocalOf<Nav> { error("Nav fehlt") }

@Composable
fun F1Root(requested: MutableState<String?>) {
    val context = LocalContext.current
    val store = remember { F1Store.get(context) }
    val nav = remember { Nav() }
    val liveRunning by LiveService.running.collectAsState()

    LaunchedEffect(requested.value) {
        when (requested.value) {
            "live" -> { nav.race = null; nav.settings = false; nav.tab = Tab.LIVE }
            "home" -> { nav.race = null; nav.settings = false; nav.tab = Tab.HOME }
        }
        requested.value = null
    }
    LaunchedEffect(Unit) {
        store.refreshSeason()
        de.cuzimlion.f1.live.Scheduler.schedule(context)
        runCatching { de.cuzimlion.f1.widget.F1Widget.updateNow(context) }
    }

    F1Theme {
        androidx.compose.runtime.CompositionLocalProvider(LocalNav provides nav) {
            BackHandler(enabled = nav.settings || nav.race != null || nav.tab != Tab.HOME) { nav.back() }
            Box(Modifier.fillMaxSize().statusBarsPadding()) {
                when {
                    nav.settings -> SettingsScreen()
                    nav.race != null -> RaceScreen(nav.race!!.first, nav.race!!.second)
                    else -> when (nav.tab) {
                        Tab.HOME -> HomeScreen()
                        Tab.CALENDAR -> CalendarScreen()
                        Tab.STANDINGS -> StandingsScreen()
                        Tab.LIVE -> LiveScreen()
                        Tab.NEWS -> NewsScreen()
                    }
                }
                if (!nav.settings && nav.race == null) {
                    BottomBar(nav, liveRunning, Modifier.align(Alignment.BottomCenter))
                }
            }
        }
    }
}

@Composable
private fun BottomBar(nav: Nav, liveRunning: Boolean, modifier: Modifier) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier
            .navigationBarsPadding()
            .padding(bottom = 14.dp)
            .shadow(16.dp, shape)
            .background(Gray.bar, shape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tab.entries.forEach { t ->
            val selected = nav.tab == t
            Box(
                Modifier
                    .size(52.dp, 44.dp)
                    .background(if (selected) Color.White else Color.Transparent, RoundedCornerShape(50))
                    .clickable { nav.tab = t }
                    .semantics { contentDescription = t.label },
                contentAlignment = Alignment.Center,
            ) {
                Icon(t.icon, null, tint = if (selected) Gray.bar else Gray.textMuted, modifier = Modifier.size(22.dp))
                if (t == Tab.LIVE && liveRunning) {
                    Box(Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 12.dp).size(8.dp).background(LiveRed, CircleShape))
                }
            }
        }
    }
}

