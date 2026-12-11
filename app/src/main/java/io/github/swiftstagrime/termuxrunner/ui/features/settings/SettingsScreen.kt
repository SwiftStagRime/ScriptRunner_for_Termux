package io.github.swiftstagrime.termuxrunner.ui.features.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.swiftstagrime.termuxrunner.R
import io.github.swiftstagrime.termuxrunner.ui.components.LanguageSelectorButton
import io.github.swiftstagrime.termuxrunner.ui.preview.DevicePreviews
import io.github.swiftstagrime.termuxrunner.ui.theme.AppTheme
import io.github.swiftstagrime.termuxrunner.ui.theme.ScriptRunnerForTermuxTheme
import io.github.swiftstagrime.termuxrunner.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    selectedAccent: AppTheme,
    selectedMode: ThemeMode,
    lineWrappingEnabled: Boolean,
    bannerEnabled: Boolean,
    dynamicShortcutsEnabled: Boolean,
    actions: SettingsActions,
) {
    val outerBackgroundColor = MaterialTheme.colorScheme.surface
    val sheetContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest

    Scaffold(
        containerColor = outerBackgroundColor,
        topBar = {
            SettingsTopBar(onBack = actions.onBack)
        },
    ) { padding ->
        Surface(
            modifier =
                Modifier
                    .padding(padding)
                    .padding(horizontal = 8.dp)
                    .padding(bottom = 8.dp)
                    .fillMaxSize(),
            color = sheetContainerColor,
            shape = RoundedCornerShape(32.dp),
            shadowElevation = 1.dp,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
            ) {
                AppearanceSection(selectedAccent, selectedMode, actions)

                Spacer(modifier = Modifier.height(24.dp))

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                )

                Spacer(modifier = Modifier.height(24.dp))

                HomeSection(bannerEnabled, dynamicShortcutsEnabled, actions)

                Spacer(modifier = Modifier.height(24.dp))

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                )

                Spacer(modifier = Modifier.height(24.dp))

                EditorSection(lineWrappingEnabled, actions)

                Spacer(modifier = Modifier.height(24.dp))

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                )

                Spacer(modifier = Modifier.height(24.dp))

                WebhookNavTile(actions)

                Spacer(modifier = Modifier.height(24.dp))

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                )

                Spacer(modifier = Modifier.height(24.dp))

                DataManagementSection(actions)

                Spacer(modifier = Modifier.height(24.dp))

                DeveloperCard(actions.onDeveloperClick)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = { Text(stringResource(R.string.settings_title)) },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_btn"),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back_description),
                )
            }
        },
    )
}

@Composable
private fun AppearanceSection(
    selectedAccent: AppTheme,
    selectedMode: ThemeMode,
    actions: SettingsActions,
) {
    Text(
        text = stringResource(R.string.appearance_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    LanguageRow()
    Spacer(modifier = Modifier.height(12.dp))

    Text(stringResource(R.string.accent_color_label), style = MaterialTheme.typography.labelLarge)

    LazyRow(
        modifier = Modifier.testTag("accent_theme_row"),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(AppTheme.entries) { accent ->
            ThemeSelectorItem(
                theme = accent,
                isSelected = selectedAccent == accent,
                onClick = { actions.onAccentChange(accent) },
            )
        }

        item {
            CustomThemeManagementItem(
                onClick = actions.onNavigateToCustomTheme,
            )
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(stringResource(R.string.display_mode_label), style = MaterialTheme.typography.labelLarge)
    DisplayModeSelector(selectedMode, actions.onModeChange)
}

@Composable
private fun HomeSection(
    bannerEnabled: Boolean,
    dynamicShortcutsEnabled: Boolean,
    actions: SettingsActions,
) {
    Text(
        text = stringResource(R.string.home_screen_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(8.dp))

    SwitchRow(
        title = stringResource(R.string.show_tiles_banner_label),
        description = stringResource(R.string.show_tiles_banner_desc),
        checked = bannerEnabled,
        onCheckedChange = actions.onBannerToggle,
    )

    SwitchRow(
        title = stringResource(R.string.dynamic_shortcuts_label),
        description = stringResource(R.string.dynamic_shortcuts_desc),
        checked = dynamicShortcutsEnabled,
        onCheckedChange = actions.onDynamicShortcutsToggle,
    )
}

@Composable
private fun CustomThemeManagementItem(onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(64.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .clickable { onClick() }
                    .testTag("settings_custom_theme_item")
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Palette,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.theme_edit_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun LanguageRow() {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.language_label),
            style = MaterialTheme.typography.titleMedium,
        )
        LanguageSelectorButton()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DisplayModeSelector(
    selectedMode: ThemeMode,
    onModeChange: (ThemeMode) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        ThemeMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = selectedMode == mode,
                onClick = { onModeChange(mode) },
                shape =
                    SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = ThemeMode.entries.size,
                    ),
            ) {
                Text(stringResource(mode.labelRes))
            }
        }
    }
}

@Composable
private fun EditorSection(
    lineWrappingEnabled: Boolean,
    actions: SettingsActions,
) {
    Text(
        text = stringResource(R.string.editor_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.wrap_lines_label),
            style = MaterialTheme.typography.titleMedium,
        )
        Switch(
            checked = lineWrappingEnabled,
            onCheckedChange = actions.onLineWrappingToggle,
        )
    }
}

@Composable
private fun WebhookNavTile(actions: SettingsActions) {
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { actions.onNavigateToWebhookSettings() }
                .testTag("settings_webhook_tile"),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Wifi,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.webhook_settings_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun DataManagementSection(actions: SettingsActions) {
    Text(
        text = stringResource(R.string.data_management_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ActionButton(
            onClick = actions.onTriggerImport,
            icon = Icons.Default.Download,
            label = stringResource(R.string.import_label),
            modifier = Modifier.weight(1f),
        )
        ActionButton(
            onClick = actions.onTriggerExport,
            icon = Icons.Default.Upload,
            label = stringResource(R.string.export_label),
            modifier = Modifier.weight(1f),
            isTonal = true,
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    ActionButton(
        onClick = actions.onTriggerScriptImport,
        icon = Icons.Default.Description,
        label = stringResource(R.string.import_script_from_file),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(8.dp))
    ActionButton(
        onClick = actions.onNavigateToExecutionHistory,
        icon = Icons.Default.History,
        label = stringResource(R.string.execution_history_label),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_history_row"),
    )
}

@Composable
private fun ActionButton(
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    isTonal: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = if (isTonal) ButtonDefaults.filledTonalButtonColors() else ButtonDefaults.buttonColors(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun DeveloperCard(onClick: () -> Unit) {
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onClick() },
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Code,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.developed_by),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                )
                Text(
                    text = "SwiftStagRime",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = stringResource(R.string.open_github_description),
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
fun ThemeSelectorItem(
    theme: AppTheme,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val circleColor =
        if (theme == AppTheme.DYNAMIC) MaterialTheme.colorScheme.primary else theme.primaryColor

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(64.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(circleColor)
                    .clickable { onClick() }
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            if (isSelected) {
                SelectionOverlay()
            }
            if (theme == AppTheme.DYNAMIC) {
                DynamicThemeIcon()
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(theme.labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SelectionOverlay() {
    Box(
        modifier =
            Modifier
                .size(28.dp)
                .background(color = Color.Black.copy(alpha = 0.4f), shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun BoxScope.DynamicThemeIcon() {
    Icon(
        imageVector = Icons.Default.AutoAwesome,
        contentDescription = null,
        tint = Color.White.copy(alpha = 0.6f),
        modifier =
            Modifier
                .size(16.dp)
                .align(Alignment.BottomEnd)
                .padding(bottom = 8.dp, end = 8.dp),
    )
}

@DevicePreviews
@Composable
fun PreviewSettingsScreen() {
    ScriptRunnerForTermuxTheme {
        SettingsScreen(
            selectedAccent = AppTheme.GREEN,
            selectedMode = ThemeMode.SYSTEM,
            lineWrappingEnabled = false,
            bannerEnabled = true,
            dynamicShortcutsEnabled = false,
            actions =
                SettingsActions(
                    onAccentChange = {},
                    onModeChange = {},
                    onLineWrappingToggle = {},
                    onBannerToggle = {},
                    onDynamicShortcutsToggle = {},
                    onTriggerExport = {},
                    onTriggerImport = {},
                    onTriggerScriptImport = {},
                    onDeveloperClick = {},
                    onBack = {},
                    onNavigateToCustomTheme = {},
                    onNavigateToExecutionHistory = {},
                    onNavigateToWebhookSettings = {},
                ),
        )
    }
}
