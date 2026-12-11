package org.fossify.contacts.activities

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import org.fossify.commons.dialogs.FilePickerDialog
import org.fossify.commons.extensions.baseConfig
import org.fossify.commons.extensions.getFileOutputStream
import org.fossify.commons.extensions.getFontSizeText
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toFileDirItem
import org.fossify.commons.extensions.toast
import org.fossify.commons.helpers.ContactsHelper
import org.fossify.commons.helpers.FONT_SIZE_EXTRA_LARGE
import org.fossify.commons.helpers.FONT_SIZE_LARGE
import org.fossify.commons.helpers.FONT_SIZE_MEDIUM
import org.fossify.commons.helpers.FONT_SIZE_SMALL
import org.fossify.commons.helpers.ON_CLICK_CALL_CONTACT
import org.fossify.commons.helpers.ON_CLICK_EDIT_CONTACT
import org.fossify.commons.helpers.ON_CLICK_VIEW_CONTACT
import org.fossify.commons.helpers.PERMISSION_READ_STORAGE
import org.fossify.commons.helpers.PERMISSION_WRITE_STORAGE
import org.fossify.commons.helpers.TAB_CONTACTS
import org.fossify.commons.helpers.TAB_FAVORITES
import org.fossify.commons.helpers.TAB_GROUPS
import org.fossify.commons.helpers.TAB_LAST_USED
import org.fossify.commons.helpers.isQPlus
import org.fossify.commons.helpers.isRPlus
import org.fossify.commons.helpers.isTiramisuPlus
import org.fossify.contacts.R
import org.fossify.contacts.dialogs.ExportContactsDialog
import org.fossify.contacts.dialogs.ManageAutoBackupsDialog
import org.fossify.contacts.extensions.cancelScheduledAutomaticBackup
import org.fossify.contacts.extensions.config
import org.fossify.contacts.extensions.scheduleNextAutomaticBackup
import org.fossify.contacts.extensions.showImportContactsDialog
import org.fossify.contacts.extensions.tryImportContactsFromFile
import org.fossify.contacts.helpers.ContactsPalette
import org.fossify.contacts.helpers.ContactsThemeMode
import org.fossify.contacts.helpers.VcfExporter
import org.fossify.contacts.ui.dialogs.ExpressiveRadioDialog
import org.fossify.contacts.ui.dialogs.ExpressiveVisibleFieldsDialog
import org.fossify.contacts.ui.dialogs.ExpressiveVisibleTabsDialog
import org.fossify.contacts.ui.dialogs.RadioOption
import org.fossify.contacts.ui.screens.PaletteSwatches
import org.fossify.contacts.ui.screens.SettingsCallbacks
import org.fossify.contacts.ui.screens.SettingsScreen
import org.fossify.contacts.ui.screens.SettingsUiState
import org.fossify.contacts.ui.screens.labelRes
import org.fossify.contacts.ui.theme.ContactsExpressiveTheme
import java.io.OutputStream
import java.util.Locale
import kotlin.system.exitProcess

class SettingsActivity : SimpleActivity() {
    companion object {
        private const val PICK_IMPORT_SOURCE_INTENT = 1
        private const val PICK_EXPORT_FILE_INTENT = 2
    }

    private var ignoredExportContactSources = HashSet<String>()
    private var uiState by mutableStateOf(SettingsUiState())

    private var showThemeDialog by mutableStateOf(false)
    private var showPaletteDialog by mutableStateOf(false)
    private var showFontSizeDialog by mutableStateOf(false)
    private var showDefaultTabDialog by mutableStateOf(false)
    private var showOnContactClickDialog by mutableStateOf(false)
    private var showVisibleFieldsDialog by mutableStateOf(false)
    private var showVisibleTabsDialog by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refreshState()

        setContent {
            ContactsExpressiveTheme(window = window) {
                SettingsScreen(
                    state = uiState,
                    callbacks = buildCallbacks(),
                )

                if (showThemeDialog) {
                    val options = ContactsThemeMode.entries.map { mode ->
                        RadioOption(mode, stringResource(mode.labelRes))
                    }
                    ExpressiveRadioDialog(
                        title = stringResource(R.string.appearance_theme),
                        options = options,
                        selectedValue = config.themeMode,
                        onSelect = { mode -> config.themeMode = mode },
                        onDismiss = { showThemeDialog = false },
                    )
                }

                if (showPaletteDialog) {
                    val options = ContactsPalette.entries.map { palette ->
                        RadioOption(palette, stringResource(palette.labelRes))
                    }
                    ExpressiveRadioDialog(
                        title = stringResource(R.string.appearance_color_palette),
                        options = options,
                        selectedValue = config.colorPalette,
                        onSelect = { palette -> config.colorPalette = palette },
                        onDismiss = { showPaletteDialog = false },
                        trailingContent = { palette -> PaletteSwatches(palette) },
                    )
                }

                if (showFontSizeDialog) {
                    val options = listOf(
                        RadioOption(FONT_SIZE_SMALL, stringResource(org.fossify.commons.R.string.small)),
                        RadioOption(FONT_SIZE_MEDIUM, stringResource(org.fossify.commons.R.string.medium)),
                        RadioOption(FONT_SIZE_LARGE, stringResource(org.fossify.commons.R.string.large)),
                        RadioOption(FONT_SIZE_EXTRA_LARGE, stringResource(org.fossify.commons.R.string.extra_large)),
                    )
                    ExpressiveRadioDialog(
                        title = stringResource(org.fossify.commons.R.string.font_size),
                        options = options,
                        selectedValue = config.fontSize,
                        onSelect = { size ->
                            config.fontSize = size
                            refreshState()
                        },
                        onDismiss = { showFontSizeDialog = false },
                    )
                }

                if (showDefaultTabDialog) {
                    val options = listOf(
                        RadioOption(TAB_CONTACTS, stringResource(org.fossify.commons.R.string.contacts_tab)),
                        RadioOption(TAB_FAVORITES, stringResource(org.fossify.commons.R.string.favorites_tab)),
                        RadioOption(TAB_GROUPS, stringResource(org.fossify.commons.R.string.groups_tab)),
                        RadioOption(TAB_LAST_USED, stringResource(org.fossify.commons.R.string.last_used_tab)),
                    )
                    ExpressiveRadioDialog(
                        title = stringResource(org.fossify.commons.R.string.default_tab_to_open),
                        options = options,
                        selectedValue = config.defaultTab,
                        onSelect = { tab ->
                            config.defaultTab = tab
                            refreshState()
                        },
                        onDismiss = { showDefaultTabDialog = false },
                    )
                }

                if (showOnContactClickDialog) {
                    val options = listOf(
                        RadioOption(ON_CLICK_CALL_CONTACT, stringResource(org.fossify.commons.R.string.call_contact)),
                        RadioOption(ON_CLICK_VIEW_CONTACT, stringResource(org.fossify.commons.R.string.view_contact)),
                        RadioOption(ON_CLICK_EDIT_CONTACT, stringResource(org.fossify.commons.R.string.edit_contact)),
                    )
                    ExpressiveRadioDialog(
                        title = stringResource(org.fossify.commons.R.string.on_contact_click),
                        options = options,
                        selectedValue = config.onContactClick,
                        onSelect = { action ->
                            config.onContactClick = action
                            refreshState()
                        },
                        onDismiss = { showOnContactClickDialog = false },
                    )
                }

                if (showVisibleFieldsDialog) {
                    ExpressiveVisibleFieldsDialog(
                        onConfirmed = {},
                        onDismiss = { showVisibleFieldsDialog = false },
                    )
                }

                if (showVisibleTabsDialog) {
                    ExpressiveVisibleTabsDialog(
                        onConfirmed = { refreshState() },
                        onDismiss = { showVisibleTabsDialog = false },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshState()
    }

    private fun refreshState() {
        uiState = SettingsUiState(
            fontSizeText = getFontSizeText(),
            defaultTabText = getDefaultTabText(),
            onContactClickText = getOnContactClickText(),
            languageText = Locale.getDefault().displayLanguage,
            showLanguagePicker = isTiramisuPlus(),
            showUseEnglishToggle = (config.wasUseEnglishToggled || Locale.getDefault().language != "en") && !isTiramisuPlus(),
            useEnglish = config.useEnglish,
            showContactThumbnails = config.showContactThumbnails,
            showPhoneNumbers = config.showPhoneNumbers,
            formatPhoneNumbers = config.formatPhoneNumbers,
            showOnlyContactsWithNumbers = config.showOnlyContactsWithNumbers,
            startNameWithSurname = config.startNameWithSurname,
            mergeDuplicateContacts = config.mergeDuplicateContacts,
            showCallConfirmation = config.showCallConfirmation,
            showDialpadButton = config.showDialpadButton,
            showPrivateContacts = config.showPrivateContacts,
            showBackupSection = isRPlus(),
            autoBackupEnabled = config.autoBackup,
        )
    }

    private fun buildCallbacks() = SettingsCallbacks(
        onBack = { finish() },
        onThemeClick = { showThemeDialog = true },
        onPaletteClick = { showPaletteDialog = true },
        onFontSizeClick = { showFontSizeDialog = true },
        onLanguageClick = { launchChangeAppLanguageIntent() },
        onUseEnglishToggle = { enabled ->
            config.useEnglish = enabled
            exitProcess(0)
        },
        onManageTabsClick = { showVisibleTabsDialog = true },
        onDefaultTabClick = { showDefaultTabDialog = true },
        onShowDialpadToggle = { enabled ->
            config.showDialpadButton = enabled
            refreshState()
        },
        onContactClickBehavior = { showOnContactClickDialog = true },
        onManageFieldsClick = { showVisibleFieldsDialog = true },
        onShowThumbnailsToggle = { enabled ->
            config.showContactThumbnails = enabled
            refreshState()
        },
        onShowPhoneNumbersToggle = { enabled ->
            config.showPhoneNumbers = enabled
            refreshState()
        },
        onFormatPhoneNumbersToggle = { enabled ->
            config.formatPhoneNumbers = enabled
            refreshState()
        },
        onOnlyWithNumbersToggle = { enabled ->
            config.showOnlyContactsWithNumbers = enabled
            refreshState()
        },
        onStartWithSurnameToggle = { enabled ->
            config.startNameWithSurname = enabled
            refreshState()
        },
        onMergeDuplicatesToggle = { enabled ->
            config.mergeDuplicateContacts = enabled
            refreshState()
        },
        onCallConfirmationToggle = { enabled ->
            config.showCallConfirmation = enabled
            refreshState()
        },
        onShowPrivateContactsToggle = { enabled ->
            config.showPrivateContacts = enabled
            refreshState()
        },
        onAutoBackupToggle = { enable ->
            if (enable) {
                ManageAutoBackupsDialog(
                    activity = this,
                    onSuccess = {
                        config.autoBackup = true
                        scheduleNextAutomaticBackup()
                        refreshState()
                    },
                )
            } else {
                cancelScheduledAutomaticBackup()
                config.autoBackup = false
                refreshState()
            }
        },
        onManageAutoBackups = {
            ManageAutoBackupsDialog(
                activity = this,
                onSuccess = { scheduleNextAutomaticBackup() },
            )
        },
        onImportContacts = { tryImportContacts() },
        onExportContacts = { tryExportContacts() },
    )

    private fun getDefaultTabText() = getString(
        when (baseConfig.defaultTab) {
            TAB_CONTACTS -> org.fossify.commons.R.string.contacts_tab
            TAB_FAVORITES -> org.fossify.commons.R.string.favorites_tab
            TAB_GROUPS -> org.fossify.commons.R.string.groups_tab
            else -> org.fossify.commons.R.string.last_used_tab
        },
    )

    private fun getOnContactClickText() = getString(
        when (config.onContactClick) {
            ON_CLICK_CALL_CONTACT -> org.fossify.commons.R.string.call_contact
            ON_CLICK_VIEW_CONTACT -> org.fossify.commons.R.string.view_contact
            else -> org.fossify.commons.R.string.edit_contact
        },
    )

    private fun tryImportContacts() {
        if (isQPlus()) {
            Intent(Intent.ACTION_GET_CONTENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "text/x-vcard"
                try {
                    @Suppress("DEPRECATION")
                    startActivityForResult(this, PICK_IMPORT_SOURCE_INTENT)
                } catch (_: ActivityNotFoundException) {
                    toast(org.fossify.commons.R.string.system_service_disabled, Toast.LENGTH_LONG)
                } catch (e: Exception) {
                    showErrorToast(e)
                }
            }
        } else {
            handlePermission(PERMISSION_READ_STORAGE) { granted ->
                if (granted) {
                    FilePickerDialog(this) { path -> showImportContactsDialog(path) {} }
                }
            }
        }
    }

    private fun tryExportContacts() {
        if (isQPlus()) {
            ExportContactsDialog(this, config.lastExportPath, true) { file, ignored ->
                ignoredExportContactSources = ignored
                Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    type = "text/x-vcard"
                    putExtra(Intent.EXTRA_TITLE, file.name)
                    addCategory(Intent.CATEGORY_OPENABLE)
                    try {
                        @Suppress("DEPRECATION")
                        startActivityForResult(this, PICK_EXPORT_FILE_INTENT)
                    } catch (_: ActivityNotFoundException) {
                        toast(org.fossify.commons.R.string.no_app_found, Toast.LENGTH_LONG)
                    } catch (e: Exception) {
                        showErrorToast(e)
                    }
                }
            }
        } else {
            handlePermission(PERMISSION_WRITE_STORAGE) { granted ->
                if (granted) {
                    ExportContactsDialog(this, config.lastExportPath, false) { file, ignored ->
                        getFileOutputStream(file.toFileDirItem(this), true) { stream ->
                            exportContactsTo(ignored, stream)
                        }
                    }
                }
            }
        }
    }

    private fun exportContactsTo(ignoredContactSources: HashSet<String>, outputStream: OutputStream?) {
        ContactsHelper(this).getContacts(true, false, ignoredContactSources) { contacts ->
            if (contacts.isEmpty()) {
                toast(org.fossify.commons.R.string.no_entries_for_exporting)
            } else {
                VcfExporter().exportContacts(
                    context = this,
                    outputStream = outputStream,
                    contacts = contacts,
                    showExportingToast = true,
                ) { result ->
                    toast(
                        when (result) {
                            VcfExporter.ExportResult.EXPORT_OK -> org.fossify.commons.R.string.exporting_successful
                            VcfExporter.ExportResult.EXPORT_PARTIAL -> org.fossify.commons.R.string.exporting_some_entries_failed
                            else -> org.fossify.commons.R.string.exporting_failed
                        },
                    )
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        if (requestCode == PICK_IMPORT_SOURCE_INTENT && resultCode == Activity.RESULT_OK && resultData?.data != null) {
            tryImportContactsFromFile(resultData.data!!) {}
        } else if (requestCode == PICK_EXPORT_FILE_INTENT && resultCode == Activity.RESULT_OK && resultData?.data != null) {
            try {
                val outputStream = contentResolver.openOutputStream(resultData.data!!)
                exportContactsTo(ignoredExportContactSources, outputStream)
            } catch (e: Exception) {
                showErrorToast(e)
            }
        }
    }
}
