package org.fossify.contacts.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.fossify.contacts.R
import org.fossify.contacts.helpers.ContactsAppearance
import org.fossify.contacts.helpers.ContactsPalette
import org.fossify.contacts.helpers.ContactsThemeMode
import org.fossify.contacts.ui.components.ExpressiveSwitch
import org.fossify.contacts.ui.components.ExpressiveTopBar
import org.fossify.contacts.ui.theme.LocalContactsAppearance
import org.fossify.contacts.ui.theme.connectedRowShape
import org.fossify.contacts.ui.theme.contactsColorScheme
import org.fossify.commons.R as CommonsR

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
    val onThemeClick: () -> Unit,
    val onPaletteClick: () -> Unit,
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

internal val ContactsThemeMode.labelRes: Int
    get() = when (this) {
        ContactsThemeMode.System -> R.string.appearance_follow_system
        ContactsThemeMode.Dark -> CommonsR.string.dark_theme
        ContactsThemeMode.Light -> CommonsR.string.light_theme
    }

internal val ContactsPalette.labelRes: Int
    get() = when (this) {
        ContactsPalette.System -> R.string.appearance_follow_system
        ContactsPalette.Indigo -> R.string.appearance_palette_indigo
        ContactsPalette.Teal -> R.string.appearance_palette_teal
        ContactsPalette.Violet -> R.string.appearance_palette_violet
        ContactsPalette.Plum -> R.string.appearance_palette_plum
    }

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    callbacks: SettingsCallbacks,
    modifier: Modifier = Modifier,
) {
    val appearance = LocalContactsAppearance.current
    val colors = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.surface,
        contentWindowInsets = WindowInsets.navigationBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
        topBar = { ExpressiveTopBar(CommonsR.string.settings, callbacks.onBack) },
    ) { contentPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val gutter = if (maxWidth < 360.dp) 16.dp else 24.dp
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = gutter, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                AppearancePanel(
                    appearance = appearance,
                    onChooseTheme = callbacks.onThemeClick,
                    onChoosePalette = callbacks.onPaletteClick,
                )

                val generalRows = buildList<@Composable () -> Unit> {
                    add {
                        SettingsAction(
                            label = CommonsR.string.font_size,
                            summary = state.fontSizeText,
                            onClick = callbacks.onFontSizeClick,
                        )
                    }
                    if (state.showLanguagePicker) {
                        add {
                            SettingsAction(
                                label = CommonsR.string.language,
                                summary = state.languageText,
                                onClick = callbacks.onLanguageClick,
                            )
                        }
                    }
                    if (state.showUseEnglishToggle) {
                        add {
                            SettingsToggle(
                                label = CommonsR.string.use_english_language,
                                checked = state.useEnglish,
                                onCheckedChange = callbacks.onUseEnglishToggle,
                            )
                        }
                    }
                }
                SettingsConnectedSection(
                    title = CommonsR.string.general_settings,
                    headingColor = colors.onSurfaceVariant,
                    containerColor = colors.surfaceContainerLow,
                    contentColor = colors.onSurface,
                    rows = generalRows,
                )

                SettingsConnectedSection(
                    title = CommonsR.string.main_screen,
                    headingColor = colors.secondary,
                    emphasizedHeading = true,
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                    rows = listOf(
                        {
                            SettingsAction(
                                label = CommonsR.string.manage_shown_tabs,
                                summaryColor = colors.onSecondaryContainer.copy(alpha = 0.82f),
                                onClick = callbacks.onManageTabsClick,
                            )
                        },
                        {
                            SettingsAction(
                                label = CommonsR.string.default_tab_to_open,
                                summary = state.defaultTabText,
                                summaryColor = colors.onSecondaryContainer.copy(alpha = 0.82f),
                                onClick = callbacks.onDefaultTabClick,
                            )
                        },
                        {
                            SettingsAction(
                                label = CommonsR.string.on_contact_click,
                                summary = state.onContactClickText,
                                summaryColor = colors.onSecondaryContainer.copy(alpha = 0.82f),
                                onClick = callbacks.onContactClickBehavior,
                            )
                        },
                        {
                            SettingsToggle(
                                label = R.string.show_dialpad_button,
                                checked = state.showDialpadButton,
                                onCheckedChange = callbacks.onShowDialpadToggle,
                            )
                        },
                    ),
                )

                SettingsConnectedSection(
                    title = CommonsR.string.list_view,
                    headingColor = colors.onSurfaceVariant,
                    containerColor = colors.surfaceContainerLow,
                    contentColor = colors.onSurface,
                    rows = listOf(
                        {
                            SettingsAction(
                                label = R.string.manage_shown_contact_fields,
                                onClick = callbacks.onManageFieldsClick,
                            )
                        },
                        {
                            SettingsToggle(
                                label = R.string.show_contact_thumbnails,
                                checked = state.showContactThumbnails,
                                onCheckedChange = callbacks.onShowThumbnailsToggle,
                            )
                        },
                        {
                            SettingsToggle(
                                label = R.string.show_phone_numbers,
                                checked = state.showPhoneNumbers,
                                onCheckedChange = callbacks.onShowPhoneNumbersToggle,
                            )
                        },
                        {
                            SettingsToggle(
                                label = R.string.format_phone_numbers,
                                checked = state.formatPhoneNumbers,
                                onCheckedChange = callbacks.onFormatPhoneNumbersToggle,
                            )
                        },
                        {
                            SettingsToggle(
                                label = R.string.show_only_contacts_with_numbers,
                                checked = state.showOnlyContactsWithNumbers,
                                onCheckedChange = callbacks.onOnlyWithNumbersToggle,
                            )
                        },
                        {
                            SettingsToggle(
                                label = CommonsR.string.start_name_with_surname,
                                checked = state.startNameWithSurname,
                                onCheckedChange = callbacks.onStartWithSurnameToggle,
                            )
                        },
                        {
                            SettingsToggle(
                                label = R.string.merge_duplicate_contacts,
                                checked = state.mergeDuplicateContacts,
                                onCheckedChange = callbacks.onMergeDuplicatesToggle,
                            )
                        },
                        {
                            SettingsToggle(
                                label = CommonsR.string.show_call_confirmation_dialog,
                                checked = state.showCallConfirmation,
                                onCheckedChange = callbacks.onCallConfirmationToggle,
                            )
                        },
                        {
                            SettingsToggle(
                                label = R.string.show_private_contacts,
                                checked = state.showPrivateContacts,
                                onCheckedChange = callbacks.onShowPrivateContactsToggle,
                            )
                        },
                    ),
                )

                if (state.showBackupSection) {
                    val backupRows = buildList<@Composable () -> Unit> {
                        add {
                            SettingsToggle(
                                label = CommonsR.string.enable_automatic_backups,
                                checked = state.autoBackupEnabled,
                                onCheckedChange = callbacks.onAutoBackupToggle,
                            )
                        }
                        if (state.autoBackupEnabled) {
                            add {
                                SettingsAction(
                                    label = CommonsR.string.manage_automatic_backups,
                                    summaryColor = colors.onTertiaryContainer.copy(alpha = 0.82f),
                                    onClick = callbacks.onManageAutoBackups,
                                )
                            }
                        }
                    }
                    SettingsConnectedSection(
                        title = CommonsR.string.backups,
                        headingColor = colors.tertiary,
                        emphasizedHeading = true,
                        containerColor = colors.tertiaryContainer,
                        contentColor = colors.onTertiaryContainer,
                        rows = backupRows,
                    )
                }

                SettingsConnectedSection(
                    title = CommonsR.string.migrating,
                    headingColor = colors.onSurfaceVariant,
                    containerColor = colors.surfaceContainerLow,
                    contentColor = colors.onSurface,
                    rows = listOf(
                        {
                            SettingsAction(
                                label = R.string.import_contacts,
                                summary = stringResource(R.string.import_contacts_from_vcf),
                                onClick = callbacks.onImportContacts,
                            )
                        },
                        {
                            SettingsAction(
                                label = R.string.export_contacts,
                                summary = stringResource(R.string.export_contacts_to_vcf),
                                onClick = callbacks.onExportContacts,
                            )
                        },
                    ),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppearancePanel(
    appearance: ContactsAppearance,
    onChooseTheme: () -> Unit,
    onChoosePalette: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 44.dp, topEnd = 44.dp, bottomStart = 28.dp, bottomEnd = 28.dp),
        color = colors.primary,
        contentColor = colors.onPrimary,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(CommonsR.string.color_customization),
                    modifier = Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                )
                Surface(
                    shape = MaterialShapes.Cookie6Sided.toShape(),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Icon(painterResource(CommonsR.drawable.ic_edit_vector), contentDescription = null)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsConnectedRow(colors.surfaceContainerLow, colors.onSurface, first = true) {
                    SettingsAction(
                        label = R.string.appearance_theme,
                        summary = stringResource(appearance.mode.labelRes),
                        onClick = onChooseTheme,
                    )
                }
                SettingsConnectedRow(colors.surfaceContainerLow, colors.onSurface, last = true) {
                    SettingsAction(
                        label = R.string.appearance_color_palette,
                        summary = stringResource(appearance.palette.labelRes),
                        trailingContent = { PaletteSwatches(appearance.palette) },
                        onClick = onChoosePalette,
                    )
                }
            }
        }
    }
}

@Composable
internal fun PaletteSwatches(palette: ContactsPalette) {
    val mode = LocalContactsAppearance.current.mode
    val scheme = LocalContext.current.contactsColorScheme(palette, mode.isDark(isSystemInDarkTheme()))
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(14.dp).background(scheme.primary, CircleShape))
        Box(Modifier.size(14.dp).background(scheme.secondary, CircleShape))
        Box(Modifier.size(14.dp).background(scheme.tertiary, CircleShape))
    }
}

@Composable
private fun SettingsConnectedSection(
    @StringRes title: Int,
    headingColor: Color,
    containerColor: Color,
    contentColor: Color,
    rows: List<@Composable () -> Unit>,
    emphasizedHeading: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsHeading(title, headingColor, emphasized = emphasizedHeading)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            rows.forEachIndexed { index, row ->
                SettingsConnectedRow(
                    color = containerColor,
                    contentColor = contentColor,
                    first = index == 0,
                    last = index == rows.lastIndex,
                    content = row,
                )
            }
        }
    }
}

@Composable
private fun SettingsHeading(@StringRes title: Int, color: Color, emphasized: Boolean = false) {
    Text(
        text = stringResource(title),
        modifier = Modifier.padding(horizontal = 20.dp).semantics { heading() },
        style = if (emphasized) {
            MaterialTheme.typography.titleLargeEmphasized
        } else {
            MaterialTheme.typography.titleMediumEmphasized
        },
        color = color,
    )
}

@Composable
private fun SettingsConnectedRow(
    color: Color,
    contentColor: Color,
    first: Boolean = false,
    last: Boolean = false,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = connectedRowShape(first = first, last = last),
        color = color,
        contentColor = contentColor,
        content = content,
    )
}

private val SettingsRowModifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)

@Composable
private fun SettingsAction(
    @StringRes label: Int,
    summary: String? = null,
    summaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = SettingsRowModifier
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(label), style = MaterialTheme.typography.titleMedium)
            summary?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = summaryColor,
                )
            }
        }
        trailingContent?.invoke()
        Icon(
            painter = painterResource(CommonsR.drawable.ic_chevron_right_vector),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = LocalContentColor.current.copy(alpha = 0.54f),
        )
    }
}

@Composable
private fun SettingsToggle(
    @StringRes label: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = SettingsRowModifier
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(label), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        ExpressiveSwitch(checked = checked, onCheckedChange = null)
    }
}
