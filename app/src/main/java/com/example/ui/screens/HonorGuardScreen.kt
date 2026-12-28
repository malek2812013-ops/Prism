package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HonorCompatHelper
import com.example.ui.PrismLockViewModel
import com.example.ui.theme.LocalMoodTheme
import kotlin.math.roundToInt

/**
 * MagicOS Compatibility & Restrictions Guard — detects real Honor phone info, checks live
 * Android restrictions (Default Home, Battery Optimization, Autostart, Overlays, Notifications),
 * and provides safe 1-tap Honor System Manager shortcuts with graceful fallbacks.
 */
@Composable
fun HonorGuardScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val mood = LocalMoodTheme.current
    val health by viewModel.honorHealth.collectAsStateWithLifecycle()
    val homeUp by viewModel.homeUpConfig.collectAsStateWithLifecycle()
    val device = viewModel.honorDeviceInfo

    LifecycleResumeEffect(Unit) {
        viewModel.refreshHonorHealth()
        onPauseOrDispose {}
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize().background(mood.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(top = statusPadding + 8.dp, bottom = navPadding + 28.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("honor_guard_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("MagicOS Guard", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("Honor restrictions, stability & safe area tuning", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
            }

            // Device Identity Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).background(mood.primary.copy(alpha = 0.16f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Smartphone, contentDescription = null, tint = mood.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${device.manufacturer} ${device.model}",
                            style = MaterialTheme.typography.titleMedium,
                            color = mood.onSurface
                        )
                        Text(
                            text = buildString {
                                append(device.androidVersion)
                                device.magicOsVersion?.let { append(" · MagicOS $it") }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = mood.onSurfaceMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (device.isHonorOrHuawei) {
                                "Honor MagicOS profile active — System Manager shortcuts enabled"
                            } else {
                                "Standard Android device — using universal safe fallbacks"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = mood.primary
                        )
                    }
                }
            }

            Text("System Restrictions Checklist", style = MaterialTheme.typography.titleLarge, color = mood.onSurface)

            GuardCheckCard(
                icon = Icons.Default.Home,
                title = "Default Home Launcher",
                subtitle = if (health.isDefaultHome) "PrismLock is set as your default launcher" else "Required so Home button & MagicOS gestures return here",
                ok = health.isDefaultHome,
                buttonLabel = if (health.isDefaultHome) "Manage" else "Set Default",
                onClick = { HonorCompatHelper.openDefaultHomeSettings(context) },
                testTag = "guard_default_home"
            )

            GuardCheckCard(
                icon = Icons.Default.BatteryChargingFull,
                title = "Unrestricted Battery",
                subtitle = if (health.isBatteryUnrestricted) "Protected from MagicOS aggressive task killing" else "Disable optimization so widgets & sensors stay smooth",
                ok = health.isBatteryUnrestricted,
                buttonLabel = if (health.isBatteryUnrestricted) "Review" else "Allow",
                onClick = { HonorCompatHelper.openBatteryOptimizationSettings(context) },
                testTag = "guard_battery"
            )

            GuardCheckCard(
                icon = Icons.Default.RocketLaunch,
                title = "Honor App Launch / Autostart",
                subtitle = "Set Manage Manually (Auto-launch, Secondary launch & Run in background ON) in System Manager",
                ok = null,
                buttonLabel = "Open Manager",
                onClick = { HonorCompatHelper.openHonorAppLaunchManager(context) },
                testTag = "guard_autostart"
            )

            GuardCheckCard(
                icon = Icons.Default.Layers,
                title = "Display Over Other Apps",
                subtitle = if (health.canDrawOverlays) "Overlay permission granted" else "Optional — allows floating helper compatibility",
                ok = health.canDrawOverlays,
                buttonLabel = if (health.canDrawOverlays) "Manage" else "Grant",
                onClick = { HonorCompatHelper.openOverlayPermissionSettings(context) },
                testTag = "guard_overlay"
            )

            GuardCheckCard(
                icon = Icons.Default.NotificationsActive,
                title = "Notifications & Status",
                subtitle = if (health.notificationsEnabled) "Notifications enabled cleanly" else "Enable if you want launcher alerts",
                ok = health.notificationsEnabled,
                buttonLabel = "Settings",
                onClick = { HonorCompatHelper.openNotificationSettings(context) },
                testTag = "guard_notifications"
            )

            // Magic Capsule / Camera Cutout Extra Padding
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Magic Capsule / Notch Padding", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                        Text("+${homeUp.extraMagicCapsuleTopDp.roundToInt()} dp", style = MaterialTheme.typography.labelLarge, color = mood.primary)
                    }
                    Text(
                        "Push top launcher icons slightly lower if your Honor pill cutout sits close to them.",
                        style = MaterialTheme.typography.bodySmall,
                        color = mood.onSurfaceMuted
                    )
                    Slider(
                        value = homeUp.extraMagicCapsuleTopDp,
                        onValueChange = { v -> viewModel.updateHomeUpConfig { it.copy(extraMagicCapsuleTopDp = v) } },
                        valueRange = 0f..36f
                    )
                }
            }

            // Display / Navigation helper
            OutlinedButton(
                onClick = { HonorCompatHelper.openDisplaySettings(context) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open Display & Refresh Rate Settings")
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = mood.surfaceElevated.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Honest MagicOS Limits Note", style = MaterialTheme.typography.titleSmall, color = mood.onSurface)
                    Text(
                        "MagicOS restricts third-party apps from directly modifying the protected system lock screen clock or recents task switcher. PrismLock handles this cleanly by letting you preview 3D behind-subject clocks live, apply downsampled wallpapers safely (Lock/Home/Both), and run native split-screen pairs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = mood.onSurfaceMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun GuardCheckCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    ok: Boolean?,
    buttonLabel: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val mood = LocalMoodTheme.current
    val statusColor = when (ok) {
        true -> Color(0xFF34D399)
        false -> Color(0xFFF59E0B)
        null -> mood.primary
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = mood.surface,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(42.dp).background(statusColor.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = mood.onSurface)
                    if (ok != null) {
                        Icon(
                            if (ok) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = if (ok) "Ready" else "Needs setup",
                            tint = statusColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
            }
            Button(onClick = onClick) {
                Text(buttonLabel, maxLines = 1)
            }
        }
    }
}
