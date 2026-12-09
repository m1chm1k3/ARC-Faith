package com.arc.faith

import android.graphics.Color as AColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class Tab(val ic: Ic, val idn: String, val en: String, val key: String) {
    HOME(Ic.HOME, "Beranda", "Home", "home"),
    FAITH(Ic.BIBLE, "Sabda", "Word", "faith"),
    CALENDAR(Ic.CALENDAR, "Kalender", "Calendar", "calendar"),
    QUEST(Ic.QUEST, "Quest", "Quests", "quest"),
    SETTINGS(Ic.SETTINGS, "Atur", "Settings", "settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Cal.init(this)
        val st = Store(this)
        Reminder.apply(this, st)
        FaithWidgets.updateAll(this)
        val start = Tab.values().firstOrNull { it.key == intent.getStringExtra("tab") } ?: Tab.HOME
        setContent { AppRoot(st, start) }
    }
}

@Composable
fun AppRoot(st: Store, start: Tab) {
    var splash by remember { mutableStateOf(true) }
    var tab by remember { mutableStateOf(start) }
    val act = LocalContext.current as ComponentActivity
    val ctx = LocalContext.current
    SideEffect {
        act.enableEdgeToEdge(
            statusBarStyle = if (L.light) SystemBarStyle.light(AColor.TRANSPARENT, AColor.TRANSPARENT) else SystemBarStyle.dark(AColor.TRANSPARENT),
            navigationBarStyle = if (L.light) SystemBarStyle.light(AColor.TRANSPARENT, AColor.TRANSPARENT) else SystemBarStyle.dark(AColor.TRANSPARENT)
        )
    }
    LaunchedEffect(Unit) {
        Repo.prefetch(ctx)
        st.rev.intValue++
    }
    ArcTheme {
        Crossfade(targetState = splash, animationSpec = tween(450), label = "splash") { s ->
            if (s) {
                SplashScreen { splash = false }
            } else {
                BackHandler(enabled = tab != Tab.HOME) { tab = Tab.HOME }
                Column(Modifier.fillMaxSize().systemBarsPadding()) {
                    Box(Modifier.weight(1f)) {
                        Crossfade(targetState = tab, animationSpec = tween(250), label = "tab") { t ->
                            when (t) {
                                Tab.HOME -> HomeScreen(st) { tab = it }
                                Tab.FAITH -> FaithScreen(st)
                                Tab.CALENDAR -> CalendarScreen(st) { d -> st.readDate = d; tab = Tab.FAITH }
                                Tab.QUEST -> QuestScreen(st)
                                Tab.SETTINGS -> SettingsScreen(st)
                            }
                        }
                    }
                    BottomBar(tab) { tab = it }
                }
            }
        }
    }
}

@Composable
fun BottomBar(tab: Tab, onTab: (Tab) -> Unit) {
    val p = LocalPal.current
    NavigationBar(containerColor = p.card, contentColor = p.text, windowInsets = WindowInsets(0, 0, 0, 0)) {
        Tab.values().forEach { t ->
            NavigationBarItem(
                selected = tab == t, onClick = { onTab(t) },
                icon = { Icon(t.ic, if (tab == t) p.accent else p.sub, 24.dp) },
                label = { Text(L.t(t.idn, t.en), fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedTextColor = p.accent, unselectedTextColor = p.sub, indicatorColor = p.cardHi
                )
            )
        }
    }
}
