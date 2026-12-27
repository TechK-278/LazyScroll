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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import com.lazyscroll.app.core.model.AppRule
import com.lazyscroll.app.core.model.InstalledAppInfo
import com.lazyscroll.app.core.model.OperatingMode
import com.lazyscroll.app.ui.components.EmptyState
import com.lazyscroll.app.ui.components.LoadingIndicator
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionHeader
import com.lazyscroll.app.ui.theme.LazyScrollSpacing
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

/**
 * Native Android Settings-style application selector.
 * Uses flat grouped rows instead of wrapping every single app inside a separate card.
 */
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
            subtitle = "${appRules.values.count { it.enabled }} enabled",
            actions = {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(LazyScrollSpacing.MinTouchTarget)
                ) {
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
            placeholder = { Text("Search apps", color = colors.textSecondary) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textSecondary)
            },
            singleLine = true,
            shape = RoundedCornerShape(999.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainer,
                unfocusedContainerColor = colors.surfaceContainer,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outline.copy(alpha = 0f),
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LazyScrollSpacing.ScreenHorizontal)
        )

        Spacer(modifier = Modifier.height(8.dp))

        when {
            isScanning && installedApps.isEmpty() -> {
                LoadingIndicator(modifier = Modifier.fillMaxSize())
            }

            filtered.isEmpty() -> {
                EmptyState(
                    icon = Icons.Rounded.Apps,
                    title = if (query.isBlank()) "No compatible apps found" else "No matches for \"$query\"",
                    subtitle = "Install a short-video app and tap refresh.",
                    modifier = Modifier.padding(top = 40.dp)
                )
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = LazyScrollSpacing.ScreenHorizontal, vertical = 4.dp)
                ) {
                    if (selectedApps.isNotEmpty()) {
                        item(key = "header_selected") {
                            SectionHeader("Selected (${selectedApps.size})")
                        }
                        itemsIndexed(selectedApps, key = { _, it -> "sel_${it.packageName}" }) { idx, app ->
                            GroupedAppRow(
                                app = app,
                                rule = appRules[app.packageName],
                                isFirst = idx == 0,
                                isLast = idx == selectedApps.lastIndex,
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
                                    .padding(top = 12.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Suggested",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.primary,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                                TextButton(onClick = onSelectAllSuggested) {
                                    Text("Select all", color = colors.primary)
                                }
                            }
                        }
                        itemsIndexed(suggestedApps, key = { _, it -> "sug_${it.packageName}" }) { idx, app ->
                            GroupedAppRow(
                                app = app,
                                rule = appRules[app.packageName],
                                isFirst = idx == 0,
                                isLast = idx == suggestedApps.lastIndex,
                                loadIcon = loadIcon,
                                onToggle = { onToggleApp(app.packageName, it) },
                                onConfigure = { onOpenAppConfig(app.packageName) }
                            )
                        }
                    }

                    if (otherApps.isNotEmpty()) {
                        item(key = "header_other") {
                            SectionHeader("Available apps")
                        }
                        itemsIndexed(otherApps, key = { _, it -> "oth_${it.packageName}" }) { idx, app ->
                            GroupedAppRow(
                                app = app,
                                rule = appRules[app.packageName],
                                isFirst = idx == 0,
                                isLast = idx == otherApps.lastIndex,
                                loadIcon = loadIcon,
                                onToggle = { onToggleApp(app.packageName, it) },
                                onConfigure = { onOpenAppConfig(app.packageName) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun GroupedAppRow(
    app: InstalledAppInfo,
    rule: AppRule?,
    isFirst: Boolean,
    isLast: Boolean,
    loadIcon: (String) -> Drawable?,
    onToggle: (Boolean) -> Unit,
    onConfigure: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val enabled = rule?.enabled == true
    val shape = RoundedCornerShape(
        topStart = if (isFirst) LazyScrollSpacing.RadiusMedium else 0.dp,
        topEnd = if (isFirst) LazyScrollSpacing.RadiusMedium else 0.dp,
        bottomStart = if (isLast) LazyScrollSpacing.RadiusMedium else 0.dp,
        bottomEnd = if (isLast) LazyScrollSpacing.RadiusMedium else 0.dp
    )
    val stateLabel = when {
        !enabled -> "Off · ${app.compatibilityHint}"
        rule.mode == OperatingMode.SMART_MODE -> "Enabled · Smart mode"
        else -> "Enabled · App-wide"
    }

    Surface(
        shape = shape,
        color = colors.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 64.dp)
                    .clickable(role = Role.Button, onClick = onConfigure)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconImage(packageName = app.packageName, appName = app.appName, loadIcon = loadIcon)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = stateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (enabled) colors.primary else colors.textSecondary
                    )
                }
                if (enabled) {
                    IconButton(
                        onClick = onConfigure,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Configure ${app.appName}",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.onPrimary,
                        checkedTrackColor = colors.primary,
                        uncheckedThumbColor = colors.textSecondary,
                        uncheckedTrackColor = colors.surfaceVariant,
                        uncheckedBorderColor = colors.outline
                    )
                )
            }
            if (!isLast) {
                HorizontalDivider(
                    color = colors.outline.copy(alpha = 0.45f),
                    modifier = Modifier.padding(start = 70.dp, end = 16.dp)
                )
            }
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
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
        )
    } else {
        Box(
            modifier = modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = appName.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleSmall,
                color = colors.primary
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
