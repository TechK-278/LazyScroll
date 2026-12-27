package com.lazyscroll.app.ui.apps

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import com.lazyscroll.app.core.model.AppRule
import com.lazyscroll.app.core.model.InstalledAppInfo
import com.lazyscroll.app.core.model.OperatingMode
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

@Composable
fun AppManagerScreen(
    installedApps: List<InstalledAppInfo>,
    appRules: Map<String, AppRule>,
    isScanning: Boolean,
    loadIcon: (String) -> Drawable?,
    onToggleApp: (String, Boolean) -> Unit,
    onSelectAllSuggested: () -> Unit,
    onRefresh: () -> Unit,
    onOpenAppConfig: (String) -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    var query by remember { mutableStateOf("") }

    val filtered = remember(installedApps, query) {
        if (query.isBlank()) {
            installedApps
        } else {
            installedApps.filter {
                it.appName.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
        }
    }

    val selectedApps = remember(filtered, appRules) {
        filtered.filter { appRules[it.packageName]?.enabled == true }
    }
    val suggestedApps = remember(filtered, appRules) {
        filtered.filter { it.isSuggested && appRules[it.packageName]?.enabled != true }
    }
    val otherApps = remember(filtered, appRules) {
        filtered.filter { !it.isSuggested && appRules[it.packageName]?.enabled != true }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Apps",
            subtitle = "${appRules.values.count { it.enabled }} enabled for volume scrolling",
            actions = {
                IconButton(onClick = onRefresh, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh installed apps",
                        tint = colors.textPrimary
                    )
                }
            }
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search installed apps…", color = colors.textSecondary) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textSecondary)
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.divider,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (isScanning && installedApps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.accent)
            }
        } else if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (query.isBlank()) "No compatible apps found" else "No apps match \"$query\"",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Install Instagram, YouTube, or another short-video app and tap refresh.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedApps.isNotEmpty()) {
                    item(key = "header_selected") {
                        Text(
                            text = "Enabled apps (${selectedApps.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(selectedApps, key = { "sel_${it.packageName}" }) { app ->
                        AppRowCard(
                            app = app,
                            rule = appRules[app.packageName],
                            loadIcon = loadIcon,
                            onToggle = { onToggleApp(app.packageName, it) },
                            onConfigure = { onOpenAppConfig(app.packageName) }
                        )
                    }
                }

                if (suggestedApps.isNotEmpty()) {
                    item(key = "header_suggested") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Suggested video apps",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            TextButton(onClick = onSelectAllSuggested) {
                                Text("Select all", color = colors.accent)
                            }
                        }
                    }
                    items(suggestedApps, key = { "sug_${it.packageName}" }) { app ->
                        AppRowCard(
                            app = app,
                            rule = appRules[app.packageName],
                            loadIcon = loadIcon,
                            onToggle = { onToggleApp(app.packageName, it) },
                            onConfigure = { onOpenAppConfig(app.packageName) }
                        )
                    }
                }

                if (otherApps.isNotEmpty()) {
                    item(key = "header_other") {
                        Text(
                            text = "Other installed apps",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                        )
                    }
                    items(otherApps, key = { "oth_${it.packageName}" }) { app ->
                        AppRowCard(
                            app = app,
                            rule = appRules[app.packageName],
                            loadIcon = loadIcon,
                            onToggle = { onToggleApp(app.packageName, it) },
                            onConfigure = { onOpenAppConfig(app.packageName) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun AppRowCard(
    app: InstalledAppInfo,
    rule: AppRule?,
    loadIcon: (String) -> Drawable?,
    onToggle: (Boolean) -> Unit,
    onConfigure: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val enabled = rule?.enabled == true
    val modeLabel = when {
        !enabled -> app.compatibilityHint
        rule.mode == OperatingMode.SMART_MODE -> "${app.compatibilityHint} · Smart mode"
        else -> "${app.compatibilityHint} · App-wide"
    }

    SectionCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onConfigure),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconImage(packageName = app.packageName, appName = app.appName, loadIcon = loadIcon)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary
                )
                Text(
                    text = modeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (enabled) colors.secondaryAccent else colors.textSecondary
                )
            }
            if (enabled) {
                IconButton(onClick = onConfigure, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Configure ${app.appName}",
                        tint = colors.textSecondary
                    )
                }
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.background,
                    checkedTrackColor = colors.accent,
                    uncheckedThumbColor = colors.textSecondary,
                    uncheckedTrackColor = colors.surfaceElevated
                )
            )
        }
    }
}

@Composable
fun AppIconImage(
    packageName: String,
    appName: String,
    loadIcon: (String) -> Drawable?,
    modifier: Modifier = Modifier
) {
    val colors = LazyScrollThemeTokens.colors
    val bitmap = remember(packageName) {
        loadIcon(packageName)?.let { drawableToBitmap(it, 96) }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "$appName icon",
            modifier = modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
        )
    } else {
        Box(
            modifier = modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = appName.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleMedium,
                color = colors.accent
            )
        }
    }
}

private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap? {
    return runCatching {
        val bmp = createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bmp
    }.getOrNull()
}
