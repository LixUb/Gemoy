package com.rayy.gemoy.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.rayy.gemoy.R
import com.rayy.gemoy.ui.screens.FieldScreen
import com.rayy.gemoy.ui.screens.HomeScreen
import com.rayy.gemoy.ui.screens.MapScreen
import com.rayy.gemoy.ui.screens.MonitoringScreen
import com.rayy.gemoy.ui.screens.RecommendationScreen
import com.rayy.gemoy.ui.theme.Ink600
import com.rayy.gemoy.ui.theme.Outline
import com.rayy.gemoy.ui.theme.SoftBlue100
import com.rayy.gemoy.ui.theme.SoftBlue700
import com.rayy.gemoy.ui.theme.White

private enum class Tab(val label: String, @DrawableRes val icon: Int) {
    HOME("Beranda", R.drawable.ic_home),
    MONITORING("Monitoring", R.drawable.ic_chart),
    RECOMMENDATION("Saran", R.drawable.ic_bulb),
    MAP("Peta", R.drawable.ic_map),
    FIELD("Lahan", R.drawable.ic_field)
}

@Composable
fun GemoyApp(viewModel: GemoyViewModel) {
    val state by viewModel.state.collectAsState()
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabs = Tab.entries

    Scaffold(
        containerColor = White,
        bottomBar = {
            Column {
                HorizontalDivider(color = Outline)
                NavigationBar(containerColor = White, tonalElevation = 0.dp) {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = index == tabIndex,
                            onClick = { tabIndex = index },
                            icon = {
                                Icon(
                                    painterResource(tab.icon),
                                    contentDescription = null, // label teks sudah dibacakan oleh TalkBack
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SoftBlue700,
                                selectedTextColor = SoftBlue700,
                                indicatorColor = SoftBlue100,
                                unselectedIconColor = Ink600,
                                unselectedTextColor = Ink600
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        Crossfade(targetState = tabIndex, label = "tabs") { index ->
            when (tabs[index]) {
                Tab.HOME -> HomeScreen(
                    state = state,
                    onRefresh = viewModel::refresh,
                    onOpenAnalysis = { tabIndex = Tab.RECOMMENDATION.ordinal },
                    onOpenMap = { tabIndex = Tab.MAP.ordinal },
                    modifier = contentModifier
                )
                Tab.MONITORING -> MonitoringScreen(state, contentModifier)
                Tab.RECOMMENDATION -> RecommendationScreen(state, contentModifier)
                Tab.MAP -> MapScreen(state, contentModifier)
                Tab.FIELD -> FieldScreen(state, viewModel::selectScenario, contentModifier)
            }
        }
    }
}
