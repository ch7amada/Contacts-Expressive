package org.fossify.contacts.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MergeType
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.fossify.contacts.R
import org.fossify.contacts.ui.components.ExpressiveSectionHeader

data class SettingsUiState(
    val fontSizeText: String = "",
    val defaultTabText: String = "",
    val onContactClickText: String = "",
    val languageText: String = "",
    val showLanguagePicker: Boolean = false,
    val showUseEnglishToggle: Boolean = false,
    val useEnglish: Boolean = false,
    val showContactThumbnails: Boolean = true,
    val showPhoneNumbers: Boolean = false,
    val formatPhoneNumbers: Boolean = true,
    val showOnlyContactsWithNumbers: Boolean = false,
    val startNameWithSurname: Boolean = false,
    val mergeDuplicateContacts: Boolean = true,
    val showCallConfirmation: Boolean = false,
    val showDialpadButton: Boolean = true,
    val showPrivateContacts: Boolean = true,
    val showBackupSection: Boolean = false,
    val autoBackupEnabled: Boolean = false,
)

data class SettingsCallbacks(
    val onBack: () -> Unit,
    val onCustomizeColors: () -> Unit,
    val onFontSizeClick: () -> Unit,
    val onLanguageClick: () -> Unit,
    val onUseEnglishToggle: (Boolean) -> Unit,
    val onManageTabsClick: () -> Unit,
    val onDefaultTabClick: () -> Unit,
    val onShowDialpadToggle: (Boolean) -> Unit,
    val onContactClickBehavior: () -> Unit,
    val onManageFieldsClick: () -> Unit,
    val onShowThumbnailsToggle: (Boolean) -> Unit,
    val onShowPhoneNumbersToggle: (Boolean) -> Unit,
    val onFormatPhoneNumbersToggle: (Boolean) -> Unit,
    val onOnlyWithNumbersToggle: (Boolean) -> Unit,
    val onStartWithSurnameToggle: (Boolean) -> Unit,
    val onMergeDuplicatesToggle: (Boolean) -> Unit,
    val onCallConfirmationToggle: (Boolean) -> Unit,
    val onShowPrivateContactsToggle: (Boolean) -> Unit,
    val onAutoBackupToggle: (Boolean) -> Unit,
    val onManageAutoBackups: () -> Unit,
    val onImportContacts: () -> Unit,
    val onExportContacts: () -> Unit,
)

private sealed class SettingRow {
    data class Action(
        val icon: ImageVector,
        val title: String,
        val supporting: String? = null,
        val onClick: () -> Unit,
    ) : SettingRow()

    data class Toggle(
        val icon: ImageVector,
        val title: String,
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit,
    ) : SettingRow()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    callbacks: SettingsCallbacks,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val appearanceRows = buildList<SettingRow> {
        add(
            SettingRow.Action(
                icon = Icons.Rounded.Palette,
                title = stringResource(org.fossify.commons.R.string.customize_colors),
                onClick = callbacks.onCustomizeColors,
            ),
        )
        add(
            SettingRow.Action(
                icon = Icons.Rounded.FormatSize,
                title = stringResource(org.fossify.commons.R.string.font_size),
                supporting = state.fontSizeText,
                onClick = callbacks.onFontSizeClick,
            ),
        )
        if (state.showLanguagePicker) {
            add(
                SettingRow.Action(
                    icon = Icons.Rounded.Language,
                    title = stringResource(org.fossify.commons.R.string.language),
                    supporting = state.languageText,
                    onClick = callbacks.onLanguageClick,
                ),
            )
        }
        if (state.showUseEnglishToggle) {
            add(
                SettingRow.Toggle(
                    icon = Icons.Rounded.Language,
                    title = stringResource(org.fossify.commons.R.string.use_english_language),
                    checked = state.useEnglish,
                    onCheckedChange = callbacks.onUseEnglishToggle,
                ),
            )
        }
    }

    val mainScreenRows = listOf(
        SettingRow.Action(
            icon = Icons.Rounded.Tab,
            title = stringResource(org.fossify.commons.R.string.manage_shown_tabs),
            onClick = callbacks.onManageTabsClick,
        ),
        SettingRow.Action(
            icon = Icons.Rounded.Tab,
            title = stringResource(org.fossify.commons.R.string.default_tab_to_open),
            supporting = state.defaultTabText,
            onClick = callbacks.onDefaultTabClick,
        ),
        SettingRow.Action(
            icon = Icons.Rounded.TouchApp,
            title = stringResource(org.fossify.commons.R.string.on_contact_click),
            supporting = state.onContactClickText,
            onClick = callbacks.onContactClickBehavior,
        ),
        SettingRow.Toggle(
            icon = Icons.Rounded.Dialpad,
            title = stringResource(R.string.show_dialpad_button),
            checked = state.showDialpadButton,
            onCheckedChange = callbacks.onShowDialpadToggle,
        ),
    )

    val listViewRows = listOf(
        SettingRow.Action(
            icon = Icons.Rounded.Tune,
            title = stringResource(R.string.manage_shown_contact_fields),
            onClick = callbacks.onManageFieldsClick,
        ),
        SettingRow.Toggle(
            icon = Icons.Rounded.Image,
            title = stringResource(R.string.show_contact_thumbnails),
            checked = state.showContactThumbnails,
            onCheckedChange = callbacks.onShowThumbnailsToggle,
        ),
        SettingRow.Toggle(
            icon = Icons.Rounded.Phone,
            title = stringResource(R.string.show_phone_numbers),
            checked = state.showPhoneNumbers,
            onCheckedChange = callbacks.onShowPhoneNumbersToggle,
        ),
        SettingRow.Toggle(
            icon = Icons.Rounded.Phone,
            title = stringResource(R.string.format_phone_numbers),
            checked = state.formatPhoneNumbers,
            onCheckedChange = callbacks.onFormatPhoneNumbersToggle,
        ),
        SettingRow.Toggle(
            icon = Icons.Rounded.Phone,
            title = stringResource(R.string.show_only_contacts_with_numbers),
            checked = state.showOnlyContactsWithNumbers,
            onCheckedChange = callbacks.onOnlyWithNumbersToggle,
        ),
        SettingRow.Toggle(
            icon = Icons.Rounded.SortByAlpha,
            title = stringResource(org.fossify.commons.R.string.start_name_with_surname),
            checked = state.startNameWithSurname,
            onCheckedChange = callbacks.onStartWithSurnameToggle,
        ),
        SettingRow.Toggle(
            icon = Icons.AutoMirrored.Rounded.MergeType,
            title = stringResource(R.string.merge_duplicate_contacts),
            checked = state.mergeDuplicateContacts,
            onCheckedChange = callbacks.onMergeDuplicatesToggle,
        ),
        SettingRow.Toggle(
            icon = Icons.Rounded.Call,
            title = stringResource(org.fossify.commons.R.string.show_call_confirmation_dialog),
            checked = state.showCallConfirmation,
            onCheckedChange = callbacks.onCallConfirmationToggle,
        ),
        SettingRow.Toggle(
            icon = Icons.Rounded.Security,
            title = stringResource(R.string.show_private_contacts),
            checked = state.showPrivateContacts,
            onCheckedChange = callbacks.onShowPrivateContactsToggle,
        ),
    )

    val backupRows = buildList<SettingRow> {
        if (state.showBackupSection) {
            add(
                SettingRow.Toggle(
                    icon = Icons.Rounded.Backup,
                    title = stringResource(org.fossify.commons.R.string.enable_automatic_backups),
                    checked = state.autoBackupEnabled,
                    onCheckedChange = callbacks.onAutoBackupToggle,
                ),
            )
            if (state.autoBackupEnabled) {
                add(
                    SettingRow.Action(
                        icon = Icons.Rounded.Schedule,
                        title = stringResource(org.fossify.commons.R.string.manage_automatic_backups),
                        onClick = callbacks.onManageAutoBackups,
                    ),
                )
            }
        }
    }

    val migrationRows = listOf(
        SettingRow.Action(
            icon = Icons.Rounded.FileDownload,
            title = stringResource(R.string.import_contacts),
            supporting = stringResource(R.string.import_contacts_from_vcf),
            onClick = callbacks.onImportContacts,
        ),
        SettingRow.Action(
            icon = Icons.Rounded.FileUpload,
            title = stringResource(R.string.export_contacts),
            supporting = stringResource(R.string.export_contacts_to_vcf),
            onClick = callbacks.onExportContacts,
        ),
    )

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(org.fossify.commons.R.string.settings),
                        style = MaterialTheme.typography.headlineMediumEmphasized,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = callbacks.onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(org.fossify.commons.R.string.back),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "sec_appearance") {
                SettingsGroupBlock(
                    title = stringResource(org.fossify.commons.R.string.general_settings),
                    rows = appearanceRows,
                )
            }
            item(key = "sec_main") {
                SettingsGroupBlock(
                    title = stringResource(org.fossify.commons.R.string.main_screen),
                    rows = mainScreenRows,
                )
            }
            item(key = "sec_list") {
                SettingsGroupBlock(
                    title = stringResource(org.fossify.commons.R.string.list_view),
                    rows = listViewRows,
                )
            }
            if (backupRows.isNotEmpty()) {
                item(key = "sec_backups") {
                    SettingsGroupBlock(
                        title = stringResource(org.fossify.commons.R.string.backups),
                        rows = backupRows,
                    )
                }
            }
            item(key = "sec_migrating") {
                SettingsGroupBlock(
                    title = stringResource(org.fossify.commons.R.string.migrating),
                    rows = migrationRows,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsGroupBlock(
    title: String,
    rows: List<SettingRow>,
) {
    Column {
        ExpressiveSectionHeader(title = title)
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            rows.forEachIndexed { index, row ->
                val shapes = ListItemDefaults.segmentedShapes(index = index, count = rows.size)
                val colors = ListItemDefaults.segmentedColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                )
                when (row) {
                    is SettingRow.Action -> {
                        SegmentedListItem(
                            onClick = row.onClick,
                            shapes = shapes,
                            colors = colors,
                            leadingContent = {
                                Icon(
                                    imageVector = row.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            },
                            supportingContent = row.supporting?.let { { Text(it) } },
                            content = { Text(text = row.title, style = MaterialTheme.typography.titleMedium) },
                        )
                    }

                    is SettingRow.Toggle -> {
                        SegmentedListItem(
                            checked = row.checked,
                            onCheckedChange = row.onCheckedChange,
                            shapes = shapes,
                            colors = colors,
                            leadingContent = {
                                Icon(
                                    imageVector = row.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            },
                            trailingContent = {
                                Switch(
                                    checked = row.checked,
                                    onCheckedChange = null,
                                )
                            },
                            content = { Text(text = row.title, style = MaterialTheme.typography.titleMedium) },
                        )
                    }
                }
            }
        }
    }
}
