package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.models.DrawerConfig
import com.example.models.InstalledApp
import com.example.models.SearchEngine
import com.example.ui.PrismLockViewModel
import com.example.ui.theme.LocalMoodTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class QuickContactHit(val name: String, val lookupUri: Uri)

/**
 * Slim one-hand-reachable Home Search pill matching the active Theme / Monet palette.
 */
@Composable
fun HomeSearchPill(
    engine: SearchEngine,
    isPaperInk: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glassOpacity: Float = 0.86f,
    cornerDp: Float = 26f,
    glow: Boolean = true,
    typingGlow: Boolean = false,
) {
    val mood = LocalMoodTheme.current
    val bg = if (isPaperInk) {
        mood.surface.copy(alpha = glassOpacity)
    } else {
        Color.Black.copy(alpha = (glassOpacity * 0.45f).coerceIn(0.10f, 0.55f))
    }
    val ink = if (isPaperInk) mood.onSurface else Color.White
    val glowAlpha = if (typingGlow) 0.85f else if (glow) 0.42f else 0.20f

    Surface(
        shape = RoundedCornerShape(cornerDp.dp),
        color = bg,
        border = BorderStroke(if (typingGlow) 1.5.dp else 1.dp, MaterialTheme.colorScheme.primary.copy(alpha = glowAlpha)),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag("home_search_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(
                text = "Search apps, contacts or ${engine.displayName}...",
                style = MaterialTheme.typography.bodyMedium,
                color = ink.copy(alpha = 0.80f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)) {
                Text(
                    text = engine.displayName.take(1),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

/**
 * Instant multi-engine + local apps + opt-in local contacts search sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalSearchSheet(
    allApps: List<InstalledApp>,
    drawerConfig: DrawerConfig,
    engine: SearchEngine,
    contactsEnabled: Boolean,
    glassOpacity: Float = 0.86f,
    cornerDp: Float = 26f,
    glow: Boolean = true,
    viewModel: PrismLockViewModel,
    onEngineSelected: (SearchEngine) -> Unit,
    onContactsToggle: (Boolean) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val mood = LocalMoodTheme.current
    var query by remember { mutableStateOf("") }
    var contacts by remember { mutableStateOf<List<QuickContactHit>>(emptyList()) }

    val contactsPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onContactsToggle(granted)
    }

    val hasContactsPerm = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_CONTACTS
    ) == PackageManager.PERMISSION_GRANTED

    val matchedApps = remember(allApps, query) {
        if (query.isBlank()) allApps.filter { !it.isHidden }.take(8)
        else allApps.filter { !it.isHidden && it.label.contains(query, ignoreCase = true) }.take(12)
    }

    LaunchedEffect(query, contactsEnabled, hasContactsPerm) {
        if (contactsEnabled && hasContactsPerm && query.length >= 2) {
            contacts = queryContacts(context, query)
        } else {
            contacts = emptyList()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = mood.surface.copy(alpha = glassOpacity.coerceIn(0.55f, 1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Universal Search", style = MaterialTheme.typography.headlineSmall, color = mood.onSurface, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close search", tint = mood.onSurfaceMuted)
                }
            }

            StableOutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Type app, contact or web query...",
                maxLength = 80,
                shape = RoundedCornerShape(cornerDp.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (glow && query.isNotBlank()) {
                            Modifier.border(
                                width = 1.5.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(cornerDp.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .testTag("universal_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SearchEngine.entries) { e ->
                    GlassChip(
                        label = e.displayName,
                        selected = e == engine,
                        onClick = { onEngineSelected(e) }
                    )
                }
            }

            if (query.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val url = engine.urlPrefix + Uri.encode(query.trim())
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                            onDismiss()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Search \"$query\" on ${engine.displayName}", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Contacts, contentDescription = null, tint = mood.onSurfaceMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Search local contacts", style = MaterialTheme.typography.bodyMedium, color = mood.onSurface)
                }
                Switch(
                    checked = contactsEnabled && hasContactsPerm,
                    onCheckedChange = { wantOn ->
                        if (wantOn && !hasContactsPerm) {
                            contactsPermLauncher.launch(Manifest.permission.READ_CONTACTS)
                        } else {
                            onContactsToggle(wantOn)
                        }
                    }
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(matchedApps, key = { "app_${it.packageName}" }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onDismiss()
                                onLaunchApp(app)
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconTile(
                            app = app,
                            shapeType = drawerConfig.iconShape,
                            packStyle = drawerConfig.iconPackStyle,
                            uniformBacking = drawerConfig.uniformIconBacking,
                            uniformBgHex = drawerConfig.uniformIconBgHex,
                            size = 40.dp,
                            loadSystemIcon = { viewModel.loadAppIcon(it) },
                            loadCustomFile = { viewModel.loadCustomIconFile(it) }
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(app.label, style = MaterialTheme.typography.bodyLarge, color = mood.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                if (contacts.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text("Contacts", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    items(contacts, key = { "c_${it.lookupUri}" }) { hit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, hit.lookupUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                    onDismiss()
                                }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(hit.name.take(1).uppercase(), color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(hit.name, style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                        }
                    }
                }
            }
        }
    }
}

private suspend fun queryContacts(context: Context, query: String): List<QuickContactHit> = withContext(Dispatchers.IO) {
    runCatching {
        val list = mutableListOf<QuickContactHit>()
        val uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_FILTER_URI, Uri.encode(query))
        context.contentResolver.query(
            uri,
            arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.LOOKUP_KEY, ContactsContract.Contacts.DISPLAY_NAME_PRIMARY),
            null, null, null
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
            val keyIdx = cursor.getColumnIndex(ContactsContract.Contacts.LOOKUP_KEY)
            val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
            while (cursor.moveToNext() && list.size < 6) {
                val id = cursor.getLong(idIdx)
                val key = cursor.getString(keyIdx) ?: continue
                val name = cursor.getString(nameIdx) ?: continue
                list.add(QuickContactHit(name, ContactsContract.Contacts.getLookupUri(id, key)))
            }
        }
        list
    }.getOrDefault(emptyList())
}
