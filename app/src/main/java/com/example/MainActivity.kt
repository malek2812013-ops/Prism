package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.models.InstalledApp
import com.example.ui.PrismLockViewModel
import com.example.ui.screens.AiIconGeneratorScreen
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.ClockCreatorScreen
import com.example.ui.screens.CompanionStudioScreen
import com.example.ui.screens.HandwritingFontScreen
import com.example.ui.screens.HomeLauncherScreen
import com.example.ui.screens.LockScreenStudioScreen
import com.example.ui.screens.MoodThemeScreen
import com.example.ui.screens.StudioDestination
import com.example.ui.screens.StudioHubScreen
import com.example.ui.screens.WidgetCustomizerScreen
import com.example.ui.theme.LocalMoodTheme
import com.example.ui.theme.PrismLockTheme

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    DRAWER("Drawer", Icons.Filled.GridView, Icons.Outlined.GridView, "nav_drawer"),
    LOCK("Lock", Icons.Filled.Lock, Icons.Outlined.Lock, "nav_lock"),
    STUDIO("Studio", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_studio")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: PrismLockViewModel = viewModel()
            val moodTheme by viewModel.moodTheme.collectAsStateWithLifecycle()

            PrismLockTheme(moodTheme = moodTheme) {
                PrismLockRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun PrismLockRoot(viewModel: PrismLockViewModel) {
    val mood = LocalMoodTheme.current
    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var activeSubScreen by remember { mutableStateOf<StudioDestination?>(null) }
    var aiIconTargetApp by remember { mutableStateOf<InstalledApp?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    // Back handling returns cleanly from any Studio sub-screen before exiting
    BackHandler(enabled = activeSubScreen != null) {
        activeSubScreen = null
        aiIconTargetApp = null
    }
    BackHandler(enabled = activeSubScreen == null && activeTab != MainTab.HOME) {
        activeTab = MainTab.HOME
    }

    Scaffold(
        containerColor = mood.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = if (activeSubScreen == null) 88.dp else 16.dp)
            )
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = activeSubScreen to activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screenSwitch"
            ) { (sub, tab) ->
                if (sub != null) {
                    when (sub) {
                        StudioDestination.AI_ICONS -> AiIconGeneratorScreen(
                            viewModel = viewModel,
                            initialTargetApp = aiIconTargetApp,
                            onBack = { activeSubScreen = null; aiIconTargetApp = null }
                        )
                        StudioDestination.MOOD_THEMES -> MoodThemeScreen(
                            viewModel = viewModel,
                            onBack = { activeSubScreen = null }
                        )
                        StudioDestination.HANDWRITING_FONT -> HandwritingFontScreen(
                            viewModel = viewModel,
                            onBack = { activeSubScreen = null }
                        )
                        StudioDestination.CLOCK_CREATOR -> ClockCreatorScreen(
                            viewModel = viewModel,
                            onBack = { activeSubScreen = null }
                        )
                        StudioDestination.WIDGET_CUSTOMIZER -> WidgetCustomizerScreen(
                            viewModel = viewModel,
                            onBack = { activeSubScreen = null }
                        )
                        StudioDestination.COMPANION_STUDIO -> CompanionStudioScreen(
                            viewModel = viewModel,
                            onBack = { activeSubScreen = null }
                        )
                    }
                } else {
                    when (tab) {
                        MainTab.HOME -> HomeLauncherScreen(
                            viewModel = viewModel,
                            onOpenDrawer = { activeTab = MainTab.DRAWER },
                            onOpenClockCreator = { activeSubScreen = StudioDestination.CLOCK_CREATOR },
                            onOpenWidgetCustomizer = { activeSubScreen = StudioDestination.WIDGET_CUSTOMIZER },
                            onOpenCompanionStudio = { activeSubScreen = StudioDestination.COMPANION_STUDIO },
                            onOpenMoodThemes = { activeSubScreen = StudioDestination.MOOD_THEMES },
                            onOpenAiIcons = {
                                aiIconTargetApp = null
                                activeSubScreen = StudioDestination.AI_ICONS
                            }
                        )
                        MainTab.DRAWER -> AppDrawerScreen(
                            viewModel = viewModel,
                            onCreateAiIconForApp = { app ->
                                aiIconTargetApp = app
                                activeSubScreen = StudioDestination.AI_ICONS
                            }
                        )
                        MainTab.LOCK -> LockScreenStudioScreen(viewModel = viewModel)
                        MainTab.STUDIO -> StudioHubScreen(
                            viewModel = viewModel,
                            onOpenDestination = { dest ->
                                aiIconTargetApp = null
                                activeSubScreen = dest
                            }
                        )
                    }
                }
            }

            // Floating frosted glass navigation bar respecting bottom system insets
            if (activeSubScreen == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                        .widthIn(max = 460.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = mood.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.14f)),
                        tonalElevation = 8.dp,
                        shadowElevation = 12.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(
                                            if (selected) mood.primary.copy(alpha = 0.16f) else Color.Transparent
                                        )
                                        .clickable { activeTab = tab }
                                        .padding(vertical = 8.dp)
                                        .testTag(tab.tag),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        tint = if (selected) mood.primary else mood.onSurfaceMuted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) mood.primary else mood.onSurfaceMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
