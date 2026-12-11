package org.fossify.contacts.activities

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract.CommonDataKinds
import android.provider.ContactsContract.CommonDataKinds.Im
import android.provider.ContactsContract.CommonDataKinds.Note
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.CommonDataKinds.StructuredName
import android.provider.ContactsContract.CommonDataKinds.StructuredPostal
import android.provider.ContactsContract.CommonDataKinds.Website
import android.provider.MediaStore
import android.telephony.PhoneNumberUtils
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import org.fossify.commons.dialogs.SelectAlarmSoundDialog
import org.fossify.commons.extensions.checkAppSideloading
import org.fossify.commons.extensions.getCachePhoto
import org.fossify.commons.extensions.getContactPublicUri
import org.fossify.commons.extensions.getContactUriRawId
import org.fossify.commons.extensions.getDateTimeFromDateString
import org.fossify.commons.extensions.getDefaultAlarmSound
import org.fossify.commons.extensions.getEmptyContact
import org.fossify.commons.extensions.getFilenameFromPath
import org.fossify.commons.extensions.getLookupUriRawId
import org.fossify.commons.extensions.getPhoneNumberTypeText
import org.fossify.commons.extensions.getPublicContactSource
import org.fossify.commons.extensions.getVisibleContactSources
import org.fossify.commons.extensions.hasContactPermissions
import org.fossify.commons.extensions.hideKeyboard
import org.fossify.commons.extensions.launchActivityIntent
import org.fossify.commons.extensions.normalizePhoneNumber
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.helpers.CONTACT_ID
import org.fossify.commons.helpers.ContactsHelper
import org.fossify.commons.helpers.DEFAULT_ADDRESS_TYPE
import org.fossify.commons.helpers.DEFAULT_EMAIL_TYPE
import org.fossify.commons.helpers.DEFAULT_EVENT_TYPE
import org.fossify.commons.helpers.DEFAULT_IM_TYPE
import org.fossify.commons.helpers.DEFAULT_PHONE_NUMBER_TYPE
import org.fossify.commons.helpers.IS_PRIVATE
import org.fossify.commons.helpers.PERMISSION_READ_CONTACTS
import org.fossify.commons.helpers.PERMISSION_WRITE_CONTACTS
import org.fossify.commons.helpers.PHOTO_ADDED
import org.fossify.commons.helpers.PHOTO_CHANGED
import org.fossify.commons.helpers.PHOTO_REMOVED
import org.fossify.commons.helpers.PHOTO_UNCHANGED
import org.fossify.commons.helpers.SHOW_STRUCTURED_ADDRESSES_FIELD
import org.fossify.commons.helpers.SILENT
import org.fossify.commons.helpers.SMT_PRIVATE
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.models.PhoneNumber
import org.fossify.commons.models.contacts.Address
import org.fossify.commons.models.contacts.Contact
import org.fossify.commons.models.contacts.ContactSource
import org.fossify.commons.models.contacts.Email
import org.fossify.commons.models.contacts.Event
import org.fossify.commons.models.contacts.Group
import org.fossify.commons.models.contacts.IM
import org.fossify.commons.models.contacts.Organization
import org.fossify.contacts.R
import org.fossify.contacts.extensions.config
import org.fossify.contacts.extensions.getCachePhotoUri
import org.fossify.contacts.helpers.ADD_NEW_CONTACT_NUMBER
import org.fossify.contacts.helpers.IS_FROM_SIMPLE_CONTACTS
import org.fossify.contacts.helpers.KEY_EMAIL
import org.fossify.contacts.helpers.KEY_NAME
import org.fossify.contacts.ui.dialogs.ExpressiveConfirmationDialog
import org.fossify.contacts.ui.dialogs.ExpressiveRadioDialog
import org.fossify.contacts.ui.dialogs.ExpressiveSelectGroupsDialog
import org.fossify.contacts.ui.dialogs.ExpressiveTextInputDialog
import org.fossify.contacts.ui.dialogs.ExpressiveVisibleFieldsDialog
import org.fossify.contacts.ui.dialogs.RadioOption
import org.fossify.contacts.ui.screens.EditContactCallbacks
import org.fossify.contacts.ui.screens.EditContactScreen
import org.fossify.contacts.ui.screens.EditContactUiState
import org.fossify.contacts.ui.screens.EditableAddressItem
import org.fossify.contacts.ui.screens.EditableEventItem
import org.fossify.contacts.ui.screens.EditablePhoneItem
import org.fossify.contacts.ui.screens.EditableTypedItem
import org.fossify.contacts.ui.screens.EditableWebsiteItem
import org.fossify.contacts.ui.theme.ContactsExpressiveTheme
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import java.util.LinkedList
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

class EditContactActivity : ContactActivity() {
    companion object {
        private const val INTENT_TAKE_PHOTO = 1
        private const val INTENT_CHOOSE_PHOTO = 2
        private const val INTENT_CROP_PHOTO = 3

        private const val TAKE_PHOTO = 1
        private const val CHOOSE_PHOTO = 2
        private const val REMOVE_PHOTO = 3
    }

    private enum class PrimaryNumberStatus { UNCHANGED, STARRED, UNSTARRED }
    private sealed class TypePickerTarget {
        data class PhoneTarget(val id: Long) : TypePickerTarget()
        data class EmailTarget(val id: Long) : TypePickerTarget()
        data class AddressTarget(val id: Long) : TypePickerTarget()
        data class ImTarget(val id: Long) : TypePickerTarget()
        data class EventTarget(val id: Long) : TypePickerTarget()
    }

    private val idGen = AtomicLong(1L)
    private var lastPhotoIntentUri: Uri? = null
    private var originalContactSource = ""
    private var isThirdPartyIntent = false

    private var uiState by mutableStateOf(EditContactUiState())

    // Dialog states
    private var showUnsavedDialog by mutableStateOf(false)
    private var showDeleteDialog by mutableStateOf(false)
    private var showVisibleFieldsDialog by mutableStateOf(false)
    private var showPhotoOptionsDialog by mutableStateOf(false)
    private var typePickerTarget by mutableStateOf<TypePickerTarget?>(null)
    private var customLabelTarget by mutableStateOf<TypePickerTarget?>(null)
    private var datePickerEventId by mutableStateOf<Long?>(null)
    private var showGroupsDialog by mutableStateOf(false)
    private var storedGroups by mutableStateOf<List<Group>>(emptyList())
    private var showCreateGroupDialog by mutableStateOf(false)
    private var showSourcePickerDialog by mutableStateOf(false)
    private var saveableSources by mutableStateOf<List<ContactSource>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (checkAppSideloading()) return

        setContent {
            ContactsExpressiveTheme {
                EditContactScreen(
                    state = uiState,
                    callbacks = buildCallbacks(),
                )
                RenderEditDialogs()
            }
        }

        val action = intent.action
        isThirdPartyIntent = action == Intent.ACTION_EDIT || action == Intent.ACTION_INSERT || action == ADD_NEW_CONTACT_NUMBER
        val isFromSimpleContacts = intent.getBooleanExtra(IS_FROM_SIMPLE_CONTACTS, false)
        if (isThirdPartyIntent && !isFromSimpleContacts) {
            handlePermission(PERMISSION_READ_CONTACTS) { readOk ->
                if (readOk) {
                    handlePermission(PERMISSION_WRITE_CONTACTS) { writeOk ->
                        if (writeOk) {
                            initContact()
                        } else {
                            toast(org.fossify.commons.R.string.no_contacts_permission)
                            finish()
                        }
                    }
                } else {
                    toast(org.fossify.commons.R.string.no_contacts_permission)
                    finish()
                }
            }
        } else {
            initContact()
        }
    }

    private fun buildCallbacks() = EditContactCallbacks(
        onClose = {
            if (hasContactChanged()) {
                showUnsavedDialog = true
            } else {
                hideKeyboard()
                finish()
            }
        },
        onSave = { saveContact() },
        onToggleFavorite = { uiState = uiState.copy(isStarred = !uiState.isStarred) },
        onChangePhoto = { showPhotoOptionsDialog = true },
        onShare = { contact?.let { shareContact(it) } },
        onOpenWith = {
            contact?.let { c ->
                Intent().apply {
                    action = Intent.ACTION_EDIT
                    data = getContactPublicUri(c)
                    launchActivityIntent(this)
                }
            }
        },
        onDelete = { showDeleteDialog = true },
        onManageFields = { showVisibleFieldsDialog = true },
        onPrefixChange = { uiState = uiState.copy(prefix = it) },
        onFirstNameChange = { uiState = uiState.copy(firstName = it) },
        onMiddleNameChange = { uiState = uiState.copy(middleName = it) },
        onSurnameChange = { uiState = uiState.copy(surname = it) },
        onSuffixChange = { uiState = uiState.copy(suffix = it) },
        onNicknameChange = { uiState = uiState.copy(nickname = it) },
        onCompanyChange = { uiState = uiState.copy(company = it) },
        onJobPositionChange = { uiState = uiState.copy(jobPosition = it) },
        onPhoneValueChange = { id, value ->
            uiState = uiState.copy(
                phoneNumbers = uiState.phoneNumbers.map { if (it.id == id) it.copy(value = value) else it },
            )
        },
        onPhoneTypeClick = { id -> typePickerTarget = TypePickerTarget.PhoneTarget(id) },
        onPhonePrimaryToggle = { id ->
            uiState = uiState.copy(
                phoneNumbers = uiState.phoneNumbers.map { item ->
                    if (item.id == id) item.copy(isPrimary = !item.isPrimary) else item.copy(isPrimary = false)
                },
            )
        },
        onPhoneRemove = { id ->
            uiState = uiState.copy(phoneNumbers = uiState.phoneNumbers.filterNot { it.id == id })
        },
        onAddPhone = {
            uiState = uiState.copy(
                phoneNumbers = uiState.phoneNumbers + EditablePhoneItem(
                    id = idGen.getAndIncrement(),
                    value = "",
                    type = DEFAULT_PHONE_NUMBER_TYPE,
                    label = "",
                    typeDisplay = getPhoneNumberTypeText(DEFAULT_PHONE_NUMBER_TYPE, ""),
                ),
            )
        },
        onEmailValueChange = { id, value ->
            uiState = uiState.copy(emails = uiState.emails.map { if (it.id == id) it.copy(value = value) else it })
        },
        onEmailTypeClick = { id -> typePickerTarget = TypePickerTarget.EmailTarget(id) },
        onEmailRemove = { id -> uiState = uiState.copy(emails = uiState.emails.filterNot { it.id == id }) },
        onAddEmail = {
            uiState = uiState.copy(
                emails = uiState.emails + EditableTypedItem(
                    id = idGen.getAndIncrement(),
                    value = "",
                    type = DEFAULT_EMAIL_TYPE,
                    label = "",
                    typeDisplay = getEmailTypeText(DEFAULT_EMAIL_TYPE, ""),
                ),
            )
        },
        onAddressChange = { id, updated ->
            uiState = uiState.copy(addresses = uiState.addresses.map { if (it.id == id) updated else it })
        },
        onAddressTypeClick = { id -> typePickerTarget = TypePickerTarget.AddressTarget(id) },
        onAddressRemove = { id -> uiState = uiState.copy(addresses = uiState.addresses.filterNot { it.id == id }) },
        onAddAddress = {
            uiState = uiState.copy(
                addresses = uiState.addresses + EditableAddressItem(
                    id = idGen.getAndIncrement(),
                    value = "",
                    type = DEFAULT_ADDRESS_TYPE,
                    label = "",
                    typeDisplay = getAddressTypeText(DEFAULT_ADDRESS_TYPE, ""),
                ),
            )
        },
        onImValueChange = { id, value ->
            uiState = uiState.copy(ims = uiState.ims.map { if (it.id == id) it.copy(value = value) else it })
        },
        onImTypeClick = { id -> typePickerTarget = TypePickerTarget.ImTarget(id) },
        onImRemove = { id -> uiState = uiState.copy(ims = uiState.ims.filterNot { it.id == id }) },
        onAddIm = {
            uiState = uiState.copy(
                ims = uiState.ims + EditableTypedItem(
                    id = idGen.getAndIncrement(),
                    value = "",
                    type = DEFAULT_IM_TYPE,
                    label = "",
                    typeDisplay = getIMTypeText(DEFAULT_IM_TYPE, ""),
                ),
            )
        },
        onEventDateClick = { id -> datePickerEventId = id },
        onEventTypeClick = { id -> typePickerTarget = TypePickerTarget.EventTarget(id) },
        onEventRemove = { id ->
            if (uiState.events.size > 1) {
                uiState = uiState.copy(events = uiState.events.filterNot { it.id == id })
            } else {
                uiState = uiState.copy(
                    events = uiState.events.map {
                        if (it.id == id) it.copy(rawDate = "", formattedDate = "") else it
                    },
                )
            }
        },
        onAddEvent = {
            uiState = uiState.copy(
                events = uiState.events + EditableEventItem(
                    id = idGen.getAndIncrement(),
                    rawDate = "",
                    formattedDate = "",
                    type = DEFAULT_EVENT_TYPE,
                    typeDisplay = getString(getEventTextId(DEFAULT_EVENT_TYPE)),
                ),
            )
        },
        onWebsiteChange = { id, value ->
            uiState = uiState.copy(websites = uiState.websites.map { if (it.id == id) it.copy(value = value) else it })
        },
        onWebsiteRemove = { id -> uiState = uiState.copy(websites = uiState.websites.filterNot { it.id == id }) },
        onAddWebsite = {
            uiState = uiState.copy(
                websites = uiState.websites + EditableWebsiteItem(id = idGen.getAndIncrement(), value = ""),
            )
        },
        onSelectGroupsClick = {
            ContactsHelper(this).getStoredGroups { loaded ->
                runOnUiThread {
                    storedGroups = loaded
                    showGroupsDialog = true
                }
            }
        },
        onRemoveGroup = { gid ->
            uiState = uiState.copy(groups = uiState.groups.filterNot { it.id == gid })
        },
        onNotesChange = { uiState = uiState.copy(notes = it) },
        onRingtoneClick = { launchRingtonePicker() },
        onSourceClick = {
            ContactsHelper(this).getSaveableContactSources { sources ->
                runOnUiThread {
                    saveableSources = sources
                    showSourcePickerDialog = true
                }
            }
        },
    )

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun RenderEditDialogs() {
        if (showUnsavedDialog) {
            ExpressiveConfirmationDialog(
                title = stringResource(org.fossify.commons.R.string.save),
                message = stringResource(org.fossify.commons.R.string.save_before_closing),
                confirmLabel = stringResource(org.fossify.commons.R.string.save),
                dismissLabel = stringResource(org.fossify.commons.R.string.discard),
                icon = Icons.Rounded.Save,
                onConfirm = {
                    showUnsavedDialog = false
                    saveContact()
                },
                onDismiss = {
                    showUnsavedDialog = false
                    hideKeyboard()
                    finish()
                },
            )
        }

        if (showDeleteDialog) {
            ExpressiveConfirmationDialog(
                title = stringResource(org.fossify.commons.R.string.delete),
                message = stringResource(org.fossify.commons.R.string.proceed_with_deletion),
                confirmLabel = stringResource(org.fossify.commons.R.string.delete),
                icon = Icons.Rounded.Delete,
                isDestructive = true,
                onConfirm = {
                    showDeleteDialog = false
                    contact?.let { c ->
                        ContactsHelper(this).deleteContact(c, false) { finish() }
                    }
                },
                onDismiss = { showDeleteDialog = false },
            )
        }

        if (showVisibleFieldsDialog) {
            ExpressiveVisibleFieldsDialog(
                onConfirmed = {
                    uiState = uiState.copy(showFields = config.showContactFields)
                },
                onDismiss = { showVisibleFieldsDialog = false },
            )
        }

        if (showPhotoOptionsDialog) {
            val options = buildList {
                add(RadioOption(TAKE_PHOTO, stringResource(org.fossify.commons.R.string.take_photo)))
                add(RadioOption(CHOOSE_PHOTO, stringResource(org.fossify.commons.R.string.choose_photo)))
                if (uiState.photoUri.isNotEmpty() || uiState.photoBitmap != null) {
                    add(RadioOption(REMOVE_PHOTO, stringResource(R.string.remove_photo)))
                }
            }
            ExpressiveRadioDialog(
                title = stringResource(R.string.change_photo),
                options = options,
                selectedValue = null,
                onSelect = { chosen ->
                    when (chosen) {
                        TAKE_PHOTO -> startTakePhotoIntent()
                        CHOOSE_PHOTO -> startChoosePhotoIntent()
                        REMOVE_PHOTO -> {
                            currentContactPhotoPath = ""
                            contact?.photo = null
                            uiState = uiState.copy(photoUri = "", photoBitmap = null)
                        }
                    }
                },
                onDismiss = { showPhotoOptionsDialog = false },
            )
        }

        typePickerTarget?.let { target ->
            RenderTypePickerDialog(target)
        }

        customLabelTarget?.let { target ->
            ExpressiveTextInputDialog(
                title = stringResource(org.fossify.commons.R.string.custom),
                label = stringResource(org.fossify.commons.R.string.label),
                initialValue = "",
                confirmLabel = stringResource(org.fossify.commons.R.string.ok),
                onConfirm = { customLabel ->
                    applyCustomLabel(target, customLabel)
                    customLabelTarget = null
                },
                onDismiss = { customLabelTarget = null },
            )
        }

        datePickerEventId?.let { eventId ->
            val currentItem = uiState.events.find { it.id == eventId }
            val initialMillis = currentItem?.rawDate?.takeIf { it.isNotEmpty() }
                ?.getDateTimeFromDateString(false)?.millis
            val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
            DatePickerDialog(
                onDismissRequest = { datePickerEventId = null },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pickerState.selectedDateMillis?.let { millis ->
                                val dt = DateTime(millis, DateTimeZone.UTC)
                                val raw = dt.toString("yyyy-MM-dd")
                                val formatted = dt.toString(config.dateFormat)
                                uiState = uiState.copy(
                                    events = uiState.events.map {
                                        if (it.id == eventId) it.copy(rawDate = raw, formattedDate = formatted) else it
                                    },
                                )
                            }
                            datePickerEventId = null
                        },
                    ) {
                        Text(stringResource(org.fossify.commons.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { datePickerEventId = null }) {
                        Text(stringResource(org.fossify.commons.R.string.cancel))
                    }
                },
            ) {
                DatePicker(state = pickerState)
            }
        }

        if (showGroupsDialog) {
            ExpressiveSelectGroupsDialog(
                groups = storedGroups,
                initiallySelected = uiState.groups,
                onCreateNewGroupClick = {
                    showGroupsDialog = false
                    showCreateGroupDialog = true
                },
                onConfirm = { selected ->
                    uiState = uiState.copy(groups = selected)
                },
                onDismiss = { showGroupsDialog = false },
            )
        }

        if (showCreateGroupDialog) {
            ExpressiveTextInputDialog(
                title = stringResource(R.string.create_new_group),
                label = stringResource(org.fossify.commons.R.string.title),
                initialValue = "",
                confirmLabel = stringResource(org.fossify.commons.R.string.ok),
                onConfirm = { name ->
                    showCreateGroupDialog = false
                    ensureBackgroundThread {
                        ContactsHelper(this).getContactSources { sources ->
                            val src = sources.firstOrNull() ?: return@getContactSources
                            val newGroup = ContactsHelper(this).createNewGroup(name, src.name, src.type)
                            if (newGroup != null) {
                                runOnUiThread {
                                    uiState = uiState.copy(groups = uiState.groups + newGroup)
                                }
                            }
                        }
                    }
                },
                onDismiss = { showCreateGroupDialog = false },
            )
        }

        if (showSourcePickerDialog) {
            val options = saveableSources.map { src ->
                val label = src.publicName.ifBlank { getString(R.string.phone_storage) }
                RadioOption(src.name, label)
            }
            ExpressiveRadioDialog(
                title = stringResource(R.string.contact_source),
                options = options,
                selectedValue = contact?.source,
                onSelect = { newSource ->
                    val resolved = if (newSource == getString(R.string.phone_storage_hidden)) SMT_PRIVATE else newSource
                    contact?.source = resolved
                    getPublicContactSource(resolved) { pub ->
                        runOnUiThread {
                            uiState = uiState.copy(sourceLabel = pub.ifEmpty { getString(R.string.phone_storage) })
                        }
                    }
                },
                onDismiss = { showSourcePickerDialog = false },
            )
        }
    }

    @Composable
    private fun RenderTypePickerDialog(target: TypePickerTarget) {
        when (target) {
            is TypePickerTarget.PhoneTarget -> {
                val options = listOf(
                    RadioOption(Phone.TYPE_MOBILE, stringResource(org.fossify.commons.R.string.mobile)),
                    RadioOption(Phone.TYPE_HOME, stringResource(org.fossify.commons.R.string.home)),
                    RadioOption(Phone.TYPE_WORK, stringResource(org.fossify.commons.R.string.work)),
                    RadioOption(Phone.TYPE_MAIN, stringResource(org.fossify.commons.R.string.main_number)),
                    RadioOption(Phone.TYPE_FAX_WORK, stringResource(org.fossify.commons.R.string.work_fax)),
                    RadioOption(Phone.TYPE_FAX_HOME, stringResource(org.fossify.commons.R.string.home_fax)),
                    RadioOption(Phone.TYPE_PAGER, stringResource(org.fossify.commons.R.string.pager)),
                    RadioOption(Phone.TYPE_OTHER, stringResource(org.fossify.commons.R.string.other)),
                    RadioOption(Phone.TYPE_CUSTOM, stringResource(org.fossify.commons.R.string.custom)),
                )
                val current = uiState.phoneNumbers.find { it.id == target.id }?.type
                ExpressiveRadioDialog(
                    title = stringResource(org.fossify.commons.R.string.label),
                    options = options,
                    selectedValue = current,
                    onSelect = { type ->
                        typePickerTarget = null
                        if (type == Phone.TYPE_CUSTOM) {
                            customLabelTarget = target
                        } else {
                            uiState = uiState.copy(
                                phoneNumbers = uiState.phoneNumbers.map {
                                    if (it.id == target.id) {
                                        it.copy(type = type, label = "", typeDisplay = getPhoneNumberTypeText(type, ""))
                                    } else {
                                        it
                                    }
                                },
                            )
                        }
                    },
                    onDismiss = { typePickerTarget = null },
                )
            }

            is TypePickerTarget.EmailTarget -> {
                val options = listOf(
                    RadioOption(CommonDataKinds.Email.TYPE_HOME, stringResource(org.fossify.commons.R.string.home)),
                    RadioOption(CommonDataKinds.Email.TYPE_WORK, stringResource(org.fossify.commons.R.string.work)),
                    RadioOption(CommonDataKinds.Email.TYPE_MOBILE, stringResource(org.fossify.commons.R.string.mobile)),
                    RadioOption(CommonDataKinds.Email.TYPE_OTHER, stringResource(org.fossify.commons.R.string.other)),
                    RadioOption(CommonDataKinds.Email.TYPE_CUSTOM, stringResource(org.fossify.commons.R.string.custom)),
                )
                val current = uiState.emails.find { it.id == target.id }?.type
                ExpressiveRadioDialog(
                    title = stringResource(org.fossify.commons.R.string.label),
                    options = options,
                    selectedValue = current,
                    onSelect = { type ->
                        typePickerTarget = null
                        if (type == CommonDataKinds.Email.TYPE_CUSTOM) {
                            customLabelTarget = target
                        } else {
                            uiState = uiState.copy(
                                emails = uiState.emails.map {
                                    if (it.id == target.id) {
                                        it.copy(type = type, label = "", typeDisplay = getEmailTypeText(type, ""))
                                    } else {
                                        it
                                    }
                                },
                            )
                        }
                    },
                    onDismiss = { typePickerTarget = null },
                )
            }

            is TypePickerTarget.AddressTarget -> {
                val options = listOf(
                    RadioOption(StructuredPostal.TYPE_HOME, stringResource(org.fossify.commons.R.string.home)),
                    RadioOption(StructuredPostal.TYPE_WORK, stringResource(org.fossify.commons.R.string.work)),
                    RadioOption(StructuredPostal.TYPE_OTHER, stringResource(org.fossify.commons.R.string.other)),
                    RadioOption(StructuredPostal.TYPE_CUSTOM, stringResource(org.fossify.commons.R.string.custom)),
                )
                val current = uiState.addresses.find { it.id == target.id }?.type
                ExpressiveRadioDialog(
                    title = stringResource(org.fossify.commons.R.string.label),
                    options = options,
                    selectedValue = current,
                    onSelect = { type ->
                        typePickerTarget = null
                        if (type == StructuredPostal.TYPE_CUSTOM) {
                            customLabelTarget = target
                        } else {
                            uiState = uiState.copy(
                                addresses = uiState.addresses.map {
                                    if (it.id == target.id) {
                                        it.copy(type = type, label = "", typeDisplay = getAddressTypeText(type, ""))
                                    } else {
                                        it
                                    }
                                },
                            )
                        }
                    },
                    onDismiss = { typePickerTarget = null },
                )
            }

            is TypePickerTarget.ImTarget -> {
                val options = listOf(
                    RadioOption(Im.PROTOCOL_AIM, stringResource(R.string.aim)),
                    RadioOption(Im.PROTOCOL_MSN, stringResource(R.string.windows_live)),
                    RadioOption(Im.PROTOCOL_YAHOO, stringResource(R.string.yahoo)),
                    RadioOption(Im.PROTOCOL_SKYPE, stringResource(R.string.skype)),
                    RadioOption(Im.PROTOCOL_QQ, stringResource(R.string.qq)),
                    RadioOption(Im.PROTOCOL_GOOGLE_TALK, stringResource(R.string.hangouts)),
                    RadioOption(Im.PROTOCOL_ICQ, stringResource(R.string.icq)),
                    RadioOption(Im.PROTOCOL_JABBER, stringResource(R.string.jabber)),
                    RadioOption(Im.PROTOCOL_CUSTOM, stringResource(org.fossify.commons.R.string.custom)),
                )
                val current = uiState.ims.find { it.id == target.id }?.type
                ExpressiveRadioDialog(
                    title = stringResource(org.fossify.commons.R.string.label),
                    options = options,
                    selectedValue = current,
                    onSelect = { type ->
                        typePickerTarget = null
                        if (type == Im.PROTOCOL_CUSTOM) {
                            customLabelTarget = target
                        } else {
                            uiState = uiState.copy(
                                ims = uiState.ims.map {
                                    if (it.id == target.id) {
                                        it.copy(type = type, label = "", typeDisplay = getIMTypeText(type, ""))
                                    } else {
                                        it
                                    }
                                },
                            )
                        }
                    },
                    onDismiss = { typePickerTarget = null },
                )
            }

            is TypePickerTarget.EventTarget -> {
                val options = listOf(
                    RadioOption(CommonDataKinds.Event.TYPE_ANNIVERSARY, stringResource(org.fossify.commons.R.string.anniversary)),
                    RadioOption(CommonDataKinds.Event.TYPE_BIRTHDAY, stringResource(org.fossify.commons.R.string.birthday)),
                    RadioOption(CommonDataKinds.Event.TYPE_OTHER, stringResource(org.fossify.commons.R.string.other)),
                )
                val current = uiState.events.find { it.id == target.id }?.type
                ExpressiveRadioDialog(
                    title = stringResource(org.fossify.commons.R.string.label),
                    options = options,
                    selectedValue = current,
                    onSelect = { type ->
                        typePickerTarget = null
                        uiState = uiState.copy(
                            events = uiState.events.map {
                                if (it.id == target.id) {
                                    it.copy(type = type, typeDisplay = getString(getEventTextId(type)))
                                } else {
                                    it
                                }
                            },
                        )
                    },
                    onDismiss = { typePickerTarget = null },
                )
            }
        }
    }

    private fun applyCustomLabel(target: TypePickerTarget, customLabel: String) {
        when (target) {
            is TypePickerTarget.PhoneTarget -> {
                uiState = uiState.copy(
                    phoneNumbers = uiState.phoneNumbers.map {
                        if (it.id == target.id) it.copy(type = Phone.TYPE_CUSTOM, label = customLabel, typeDisplay = customLabel) else it
                    },
                )
            }
            is TypePickerTarget.EmailTarget -> {
                uiState = uiState.copy(
                    emails = uiState.emails.map {
                        if (it.id == target.id) it.copy(type = CommonDataKinds.Email.TYPE_CUSTOM, label = customLabel, typeDisplay = customLabel) else it
                    },
                )
            }
            is TypePickerTarget.AddressTarget -> {
                uiState = uiState.copy(
                    addresses = uiState.addresses.map {
                        if (it.id == target.id) it.copy(type = StructuredPostal.TYPE_CUSTOM, label = customLabel, typeDisplay = customLabel) else it
                    },
                )
            }
            is TypePickerTarget.ImTarget -> {
                uiState = uiState.copy(
                    ims = uiState.ims.map {
                        if (it.id == target.id) it.copy(type = Im.PROTOCOL_CUSTOM, label = customLabel, typeDisplay = customLabel) else it
                    },
                )
            }
            is TypePickerTarget.EventTarget -> Unit
        }
    }

    private fun initContact() {
        var contactId = intent.getIntExtra(CONTACT_ID, 0)
        val action = intent.action
        if (contactId == 0 && (action == Intent.ACTION_EDIT || action == ADD_NEW_CONTACT_NUMBER)) {
            val data = intent.data
            if (data != null && data.path != null) {
                val rawId = if (data.path!!.contains("lookup")) {
                    if (data.pathSegments.last().startsWith("local_")) {
                        data.path!!.substringAfter("local_").toInt()
                    } else {
                        getLookupUriRawId(data)
                    }
                } else {
                    getContactUriRawId(data)
                }
                if (rawId != -1) contactId = rawId
            }
        }

        if (contactId != 0) {
            ensureBackgroundThread {
                contact = ContactsHelper(this).getContactWithId(contactId, intent.getBooleanExtra(IS_PRIVATE, false))
                if (contact == null) {
                    toast(org.fossify.commons.R.string.unknown_error_occurred)
                    finish()
                } else {
                    runOnUiThread { populateFromContact() }
                }
            }
        } else {
            populateFromContact()
        }
    }

    private fun populateFromContact() {
        if (contact == null) {
            originalContactSource = if (hasContactPermissions()) config.lastUsedContactSource else SMT_PRIVATE
            contact = getEmptyContact()
            ContactsHelper(this).getSaveableContactSources { sources ->
                val names = sources.map { it.name }
                if (names.isNotEmpty() && !names.contains(originalContactSource)) {
                    originalContactSource = names.first()
                    contact?.source = originalContactSource
                    getPublicContactSource(originalContactSource) { pub ->
                        runOnUiThread {
                            uiState = uiState.copy(sourceLabel = pub.ifEmpty { getString(R.string.phone_storage) })
                        }
                    }
                }
            }
        } else {
            originalContactSource = contact!!.source
            originalRingtone = contact?.ringtone
        }

        val c = contact!!
        val action = intent.action
        if (((c.id == 0 && action == Intent.ACTION_INSERT) || action == ADD_NEW_CONTACT_NUMBER) && intent.extras != null) {
            getPhoneNumberFromIntent(intent)?.let { phoneNumber ->
                c.phoneNumbers.add(PhoneNumber(phoneNumber, DEFAULT_PHONE_NUMBER_TYPE, "", phoneNumber.normalizePhoneNumber()))
            }
            intent.getStringExtra(KEY_EMAIL)?.let { email ->
                c.emails.add(Email(email, DEFAULT_EMAIL_TYPE, ""))
            }
            @Suppress("DEPRECATION")
            intent.extras?.get(KEY_NAME)?.let { name -> c.firstName = name.toString() }
            @Suppress("DEPRECATION")
            intent.extras?.getParcelableArrayList<ContentValues>("data")?.let { parseIntentData(it) }
        }

        currentContactPhotoPath = c.photoUri

        val phones = c.phoneNumbers.map { p ->
            EditablePhoneItem(
                id = idGen.getAndIncrement(),
                value = p.value,
                type = p.type,
                label = p.label,
                typeDisplay = getPhoneNumberTypeText(p.type, p.label),
                normalizedNumber = p.normalizedNumber,
                isPrimary = p.isPrimary,
            )
        }.ifEmpty {
            listOf(
                EditablePhoneItem(
                    id = idGen.getAndIncrement(),
                    value = "",
                    type = DEFAULT_PHONE_NUMBER_TYPE,
                    label = "",
                    typeDisplay = getPhoneNumberTypeText(DEFAULT_PHONE_NUMBER_TYPE, ""),
                ),
            )
        }

        val emails = c.emails.map { e ->
            EditableTypedItem(
                id = idGen.getAndIncrement(),
                value = e.value,
                type = e.type,
                label = e.label,
                typeDisplay = getEmailTypeText(e.type, e.label),
            )
        }.ifEmpty {
            listOf(
                EditableTypedItem(
                    id = idGen.getAndIncrement(),
                    value = "",
                    type = DEFAULT_EMAIL_TYPE,
                    label = "",
                    typeDisplay = getEmailTypeText(DEFAULT_EMAIL_TYPE, ""),
                ),
            )
        }

        val addresses = c.addresses.map { a ->
            EditableAddressItem(
                id = idGen.getAndIncrement(),
                value = a.value,
                street = a.street,
                neighborhood = a.neighborhood,
                city = a.city,
                postcode = a.postcode,
                pobox = a.pobox,
                region = a.region,
                country = a.country,
                type = a.type,
                label = a.label,
                typeDisplay = getAddressTypeText(a.type, a.label),
            )
        }.ifEmpty {
            listOf(
                EditableAddressItem(
                    id = idGen.getAndIncrement(),
                    value = "",
                    type = DEFAULT_ADDRESS_TYPE,
                    label = "",
                    typeDisplay = getAddressTypeText(DEFAULT_ADDRESS_TYPE, ""),
                ),
            )
        }

        val ims = c.IMs.map { im ->
            EditableTypedItem(
                id = idGen.getAndIncrement(),
                value = im.value,
                type = im.type,
                label = im.label,
                typeDisplay = getIMTypeText(im.type, im.label),
            )
        }.ifEmpty {
            listOf(
                EditableTypedItem(
                    id = idGen.getAndIncrement(),
                    value = "",
                    type = DEFAULT_IM_TYPE,
                    label = "",
                    typeDisplay = getIMTypeText(DEFAULT_IM_TYPE, ""),
                ),
            )
        }

        val events = c.events.map { ev ->
            val formatted = ev.value.getDateTimeFromDateString(false)?.toString(config.dateFormat) ?: ev.value
            EditableEventItem(
                id = idGen.getAndIncrement(),
                rawDate = ev.value,
                formattedDate = formatted,
                type = ev.type,
                typeDisplay = getString(getEventTextId(ev.type)),
            )
        }.ifEmpty {
            listOf(
                EditableEventItem(
                    id = idGen.getAndIncrement(),
                    rawDate = "",
                    formattedDate = "",
                    type = DEFAULT_EVENT_TYPE,
                    typeDisplay = getString(getEventTextId(DEFAULT_EVENT_TYPE)),
                ),
            )
        }

        val websites = c.websites.map { url ->
            EditableWebsiteItem(id = idGen.getAndIncrement(), value = url)
        }.ifEmpty {
            listOf(EditableWebsiteItem(id = idGen.getAndIncrement(), value = ""))
        }

        val ringtoneLabel = resolveInitialRingtoneLabel(c.ringtone)

        uiState = EditContactUiState(
            isLoading = false,
            isNewContact = c.id == 0,
            isPrivate = c.isPrivate(),
            showFields = config.showContactFields,
            photoUri = c.photoUri,
            photoBitmap = c.photo,
            isStarred = c.starred == 1,
            prefix = c.prefix,
            firstName = c.firstName,
            middleName = c.middleName,
            surname = c.surname,
            suffix = c.suffix,
            nickname = c.nickname,
            company = c.organization.company,
            jobPosition = c.organization.jobPosition,
            phoneNumbers = phones,
            emails = emails,
            addresses = addresses,
            ims = ims,
            events = events,
            websites = websites,
            groups = c.groups.toList(),
            notes = c.notes,
            ringtoneLabel = ringtoneLabel,
            sourceLabel = getString(R.string.phone_storage),
        )

        getPublicContactSource(c.source) { pub ->
            runOnUiThread {
                uiState = uiState.copy(sourceLabel = pub.ifEmpty { getString(R.string.phone_storage) })
            }
        }
    }

    private fun resolveInitialRingtoneLabel(ringtone: String?): String = when {
        ringtone == null -> getDefaultAlarmSound(RingtoneManager.TYPE_RINGTONE).title
        ringtone.isEmpty() || ringtone == SILENT -> getString(org.fossify.commons.R.string.no_sound)
        else -> try {
            RingtoneManager.getRingtone(this, Uri.parse(ringtone))?.getTitle(this)
                ?: ringtone.getFilenameFromPath()
        } catch (_: Exception) {
            ringtone.getFilenameFromPath()
        }
    }

    private fun buildContactFromForm(): Contact {
        val base = contact!!
        val filledPhones = ArrayList<PhoneNumber>()
        uiState.phoneNumbers.forEach { item ->
            val trimmed = item.value.trim()
            if (trimmed.isNotEmpty()) {
                var norm = trimmed.normalizePhoneNumber()
                if (item.normalizedNumber.isNotEmpty() && PhoneNumberUtils.compare(norm, item.normalizedNumber)) {
                    norm = item.normalizedNumber
                }
                filledPhones.add(PhoneNumber(trimmed, item.type, item.label, norm, item.isPrimary))
            }
        }

        val filledEmails = ArrayList(
            uiState.emails.mapNotNull { item ->
                val v = item.value.trim()
                if (v.isNotEmpty()) Email(v, item.type, item.label) else null
            },
        )

        val structured = uiState.showFields and SHOW_STRUCTURED_ADDRESSES_FIELD != 0
        val filledAddresses = ArrayList<Address>()
        uiState.addresses.forEach { item ->
            if (structured) {
                val lineStreet = arrayOf(item.street.trim(), item.pobox.trim(), item.neighborhood.trim())
                    .filter { it.isNotEmpty() }.joinToString(" ")
                val lineLocality = arrayOf(item.postcode.trim(), item.city.trim())
                    .filter { it.isNotEmpty() }.joinToString(" ")
                val lines = LinkedList<String>()
                if (lineStreet.isNotEmpty()) lines += lineStreet
                if (lineLocality.isNotEmpty()) lines += lineLocality
                if (item.region.trim().isNotEmpty()) lines += item.region.trim()
                if (item.country.trim().isNotEmpty()) lines += item.country.trim().uppercase(Locale.getDefault())
                val formatted = lines.joinToString("\n")
                if (formatted.isNotEmpty()) {
                    filledAddresses.add(
                        Address(
                            formatted, item.type, item.label,
                            item.country.trim(), item.region.trim(), item.city.trim(),
                            item.postcode.trim(), item.pobox.trim(), item.street.trim(), item.neighborhood.trim(),
                        ),
                    )
                }
            } else {
                val v = item.value.trim()
                if (v.isNotEmpty()) {
                    filledAddresses.add(Address(v, item.type, item.label, "", "", "", "", "", "", ""))
                }
            }
        }

        val filledIms = ArrayList(
            uiState.ims.mapNotNull { item ->
                val v = item.value.trim()
                if (v.isNotEmpty()) IM(v, item.type, item.label) else null
            },
        )

        val filledEvents = ArrayList(
            uiState.events.mapNotNull { item ->
                if (item.rawDate.isNotEmpty()) Event(item.rawDate, item.type) else null
            },
        )

        val filledWebsites = ArrayList(
            uiState.websites.mapNotNull { it.value.trim().takeIf { v -> v.isNotEmpty() } },
        )

        val updated = base.copy(
            prefix = uiState.prefix.trim(),
            firstName = uiState.firstName.trim(),
            middleName = uiState.middleName.trim(),
            surname = uiState.surname.trim(),
            suffix = uiState.suffix.trim(),
            nickname = uiState.nickname.trim(),
            photoUri = currentContactPhotoPath,
            phoneNumbers = filledPhones,
            emails = filledEmails,
            addresses = filledAddresses,
            IMs = filledIms,
            events = filledEvents,
            starred = if (uiState.isStarred) 1 else 0,
            notes = uiState.notes.trim(),
            websites = filledWebsites,
            groups = ArrayList(uiState.groups),
        )
        updated.organization = Organization(uiState.company.trim(), uiState.jobPosition.trim())
        return updated
    }

    private fun hasContactChanged(): Boolean {
        val c = contact ?: return false
        return c != buildContactFromForm() || originalRingtone != c.ringtone
    }

    private fun saveContact() {
        if (uiState.isSaving || contact == null) return
        val contactValues = buildContactFromForm()

        val hasAnyText = listOf(
            contactValues.prefix, contactValues.firstName, contactValues.middleName,
            contactValues.surname, contactValues.suffix, contactValues.nickname,
            contactValues.notes, contactValues.organization.company, contactValues.organization.jobPosition,
        ).any { it.isNotEmpty() }

        val hasAnyCollection = contactValues.photoUri.isNotEmpty() ||
            contactValues.phoneNumbers.isNotEmpty() ||
            contactValues.emails.isNotEmpty() ||
            contactValues.addresses.isNotEmpty() ||
            contactValues.IMs.isNotEmpty() ||
            contactValues.events.isNotEmpty() ||
            contactValues.websites.isNotEmpty()

        if (!hasAnyText && !hasAnyCollection) {
            toast(R.string.fields_empty)
            return
        }

        val oldPhotoUri = contact!!.photoUri
        val oldPrimary = contact!!.phoneNumbers.find { it.isPrimary }
        val newPrimary = contactValues.phoneNumbers.find { it.isPrimary }
        val primaryState = Pair(oldPrimary, newPrimary)

        contact = contactValues
        uiState = uiState.copy(isSaving = true)

        ensureBackgroundThread {
            config.lastUsedContactSource = contact!!.source
            when {
                contact!!.id == 0 -> insertNewContact(false)
                originalContactSource != contact!!.source -> insertNewContact(true)
                else -> {
                    val photoUpdateStatus = getPhotoUpdateStatus(oldPhotoUri, contact!!.photoUri)
                    updateContact(photoUpdateStatus, primaryState)
                }
            }
        }
    }

    private fun insertNewContact(deleteCurrentContact: Boolean) {
        if (!deleteCurrentContact) toast(R.string.inserting)
        if (ContactsHelper(this).insertContact(contact!!)) {
            if (deleteCurrentContact) {
                contact!!.source = originalContactSource
                ContactsHelper(this).deleteContact(contact!!, false) {
                    setResult(Activity.RESULT_OK)
                    hideKeyboard()
                    finish()
                }
            } else {
                setResult(Activity.RESULT_OK)
                hideKeyboard()
                finish()
            }
        } else {
            runOnUiThread { uiState = uiState.copy(isSaving = false) }
            toast(org.fossify.commons.R.string.unknown_error_occurred)
        }
    }

    private fun updateContact(photoUpdateStatus: Int, primaryState: Pair<PhoneNumber?, PhoneNumber?>) {
        if (ContactsHelper(this).updateContact(contact!!, photoUpdateStatus)) {
            val status = getPrimaryNumberStatus(primaryState.first, primaryState.second)
            if (status != PrimaryNumberStatus.UNCHANGED) {
                updateDefaultNumberForDuplicateContacts(primaryState, status) {
                    setResult(Activity.RESULT_OK)
                    hideKeyboard()
                    finish()
                }
            } else {
                setResult(Activity.RESULT_OK)
                hideKeyboard()
                finish()
            }
        } else {
            runOnUiThread { uiState = uiState.copy(isSaving = false) }
            toast(org.fossify.commons.R.string.unknown_error_occurred)
        }
    }

    private fun updateDefaultNumberForDuplicateContacts(
        toggleState: Pair<PhoneNumber?, PhoneNumber?>,
        primaryStatus: PrimaryNumberStatus,
        callback: () -> Unit,
    ) {
        val contactsHelper = ContactsHelper(this)
        contactsHelper.getDuplicatesOfContact(contact!!, false) { contacts ->
            ensureBackgroundThread {
                val visible = getVisibleContactSources()
                contacts.filter { visible.contains(it.source) }.forEach { dupSummary ->
                    val duplicate = contactsHelper.getContactWithId(dupSummary.id, dupSummary.isPrivate())
                    if (duplicate != null) {
                        if (primaryStatus == PrimaryNumberStatus.UNSTARRED) {
                            duplicate.phoneNumbers.find {
                                it.normalizedNumber == toggleState.first!!.normalizedNumber
                            }?.isPrimary = false
                        } else if (primaryStatus == PrimaryNumberStatus.STARRED) {
                            val match = duplicate.phoneNumbers.find {
                                it.normalizedNumber == toggleState.second!!.normalizedNumber
                            }
                            if (match != null) {
                                duplicate.phoneNumbers.forEach { it.isPrimary = false }
                                match.isPrimary = true
                            }
                        }
                        contactsHelper.updateContact(duplicate, PHOTO_UNCHANGED)
                    }
                }
                runOnUiThread(callback)
            }
        }
    }

    private fun getPrimaryNumberStatus(oldPrimary: PhoneNumber?, newPrimary: PhoneNumber?): PrimaryNumberStatus = when {
        oldPrimary != null && newPrimary != null && oldPrimary != newPrimary -> PrimaryNumberStatus.STARRED
        oldPrimary == null && newPrimary != null -> PrimaryNumberStatus.STARRED
        oldPrimary != null && newPrimary == null -> PrimaryNumberStatus.UNSTARRED
        else -> PrimaryNumberStatus.UNCHANGED
    }

    private fun getPhotoUpdateStatus(oldUri: String, newUri: String): Int = when {
        oldUri.isEmpty() && newUri.isNotEmpty() -> PHOTO_ADDED
        oldUri.isNotEmpty() && newUri.isEmpty() -> PHOTO_REMOVED
        oldUri != newUri -> PHOTO_CHANGED
        else -> PHOTO_UNCHANGED
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        if (resultCode == RESULT_OK) {
            when (requestCode) {
                INTENT_TAKE_PHOTO, INTENT_CHOOSE_PHOTO -> startCropPhotoIntent(lastPhotoIntentUri, resultData?.data)
                INTENT_CROP_PHOTO -> {
                    val uriStr = lastPhotoIntentUri?.toString().orEmpty()
                    currentContactPhotoPath = uriStr
                    uiState = uiState.copy(photoUri = uriStr, photoBitmap = null)
                }
            }
        }
    }

    private fun startTakePhotoIntent() {
        hideKeyboard()
        val uri = getCachePhotoUri()
        lastPhotoIntentUri = uri
        Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, uri)
            try {
                @Suppress("DEPRECATION")
                startActivityForResult(this, INTENT_TAKE_PHOTO)
            } catch (_: ActivityNotFoundException) {
                toast(org.fossify.commons.R.string.no_app_found)
            } catch (e: Exception) {
                showErrorToast(e)
            }
        }
    }

    private fun startChoosePhotoIntent() {
        hideKeyboard()
        val uri = getCachePhotoUri()
        lastPhotoIntentUri = uri
        Intent(Intent.ACTION_PICK).apply {
            type = "image/*"
            clipData = ClipData("Attachment", arrayOf("text/uri-list"), ClipData.Item(uri))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            putExtra(MediaStore.EXTRA_OUTPUT, uri)
            try {
                @Suppress("DEPRECATION")
                startActivityForResult(this, INTENT_CHOOSE_PHOTO)
            } catch (_: ActivityNotFoundException) {
                toast(org.fossify.commons.R.string.no_app_found)
            } catch (e: Exception) {
                showErrorToast(e)
            }
        }
    }

    private fun startCropPhotoIntent(primaryUri: Uri?, backupUri: Uri?) {
        if (primaryUri == null) {
            toast(org.fossify.commons.R.string.unknown_error_occurred)
            return
        }
        var imageUri = primaryUri
        @Suppress("DEPRECATION")
        var bitmap = try {
            MediaStore.Images.Media.getBitmap(contentResolver, primaryUri)
        } catch (_: Exception) {
            null
        }
        if (bitmap == null) {
            imageUri = backupUri ?: return
            try {
                @Suppress("DEPRECATION")
                bitmap = MediaStore.Images.Media.getBitmap(contentResolver, backupUri) ?: return
            } catch (e: Exception) {
                showErrorToast(e)
                return
            }
            val newFile = getCachePhoto()
            newFile.outputStream().use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos)
            }
            imageUri = getCachePhotoUri(newFile)
        }

        hideKeyboard()
        lastPhotoIntentUri = getCachePhotoUri()
        Intent("com.android.camera.action.CROP").apply {
            setDataAndType(imageUri, "image/*")
            putExtra(MediaStore.EXTRA_OUTPUT, lastPhotoIntentUri)
            putExtra("outputX", 512)
            putExtra("outputY", 512)
            putExtra("aspectX", 1)
            putExtra("aspectY", 1)
            putExtra("crop", "true")
            putExtra("scale", "true")
            putExtra("scaleUpIfNeeded", "true")
            clipData = ClipData("Attachment", arrayOf("text/primaryUri-list"), ClipData.Item(lastPhotoIntentUri))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            try {
                @Suppress("DEPRECATION")
                startActivityForResult(this, INTENT_CROP_PHOTO)
            } catch (_: ActivityNotFoundException) {
                // Fallback: use the picked image directly if no crop app exists
                val directUri = imageUri.toString()
                currentContactPhotoPath = directUri
                uiState = uiState.copy(photoUri = directUri, photoBitmap = null)
            } catch (e: Exception) {
                showErrorToast(e)
            }
        }
    }

    private fun launchRingtonePicker() {
        hideKeyboard()
        val ringtonePickerIntent = getRingtonePickerIntent()
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(ringtonePickerIntent, INTENT_SELECT_RINGTONE)
        } catch (_: Exception) {
            val currentRingtone = contact!!.ringtone ?: getDefaultAlarmSound(RingtoneManager.TYPE_RINGTONE).uri
            SelectAlarmSoundDialog(
                activity = this,
                currentUri = currentRingtone,
                audioStream = AudioManager.STREAM_RING,
                pickAudioIntentId = PICK_RINGTONE_INTENT_ID,
                type = RingtoneManager.TYPE_RINGTONE,
                loopAudio = true,
                onAlarmPicked = { sound ->
                    contact!!.ringtone = sound?.uri
                    uiState = uiState.copy(ringtoneLabel = sound?.title.orEmpty())
                },
                onAlarmSoundDeleted = {},
            )
        }
    }

    override fun customRingtoneSelected(ringtonePath: String) {
        contact?.ringtone = ringtonePath
        uiState = uiState.copy(ringtoneLabel = ringtonePath.getFilenameFromPath())
    }

    override fun systemRingtoneSelected(uri: Uri?) {
        contact?.ringtone = uri?.toString() ?: ""
        val title = if (uri == null) {
            getString(org.fossify.commons.R.string.no_sound)
        } else {
            RingtoneManager.getRingtone(this, uri)?.getTitle(this).orEmpty()
        }
        uiState = uiState.copy(ringtoneLabel = title)
    }

    private fun parseIntentData(data: ArrayList<ContentValues>) {
        data.forEach { cv ->
            when (cv.get(StructuredName.MIMETYPE)) {
                CommonDataKinds.Email.CONTENT_ITEM_TYPE -> {
                    val type = cv.getAsInteger(CommonDataKinds.Email.DATA2) ?: DEFAULT_EMAIL_TYPE
                    cv.getAsString(CommonDataKinds.Email.DATA1)?.let { contact!!.emails.add(Email(it, type, "")) }
                }
                StructuredPostal.CONTENT_ITEM_TYPE -> {
                    val type = cv.getAsInteger(StructuredPostal.DATA2) ?: DEFAULT_ADDRESS_TYPE
                    val addressValue = cv.getAsString(StructuredPostal.DATA4) ?: cv.getAsString(StructuredPostal.DATA1) ?: return@forEach
                    contact!!.addresses.add(
                        Address(
                            addressValue, type, "",
                            cv.getAsString(StructuredPostal.COUNTRY).orEmpty(),
                            cv.getAsString(StructuredPostal.REGION).orEmpty(),
                            cv.getAsString(StructuredPostal.CITY).orEmpty(),
                            cv.getAsString(StructuredPostal.POSTCODE).orEmpty(),
                            cv.getAsString(StructuredPostal.POBOX).orEmpty(),
                            cv.getAsString(StructuredPostal.STREET).orEmpty(),
                            cv.getAsString(StructuredPostal.NEIGHBORHOOD).orEmpty(),
                        ),
                    )
                }
                CommonDataKinds.Organization.CONTENT_ITEM_TYPE -> {
                    contact!!.organization = Organization(
                        cv.getAsString(CommonDataKinds.Organization.DATA1).orEmpty(),
                        cv.getAsString(CommonDataKinds.Organization.DATA4).orEmpty(),
                    )
                }
                CommonDataKinds.Event.CONTENT_ITEM_TYPE -> {
                    val type = cv.getAsInteger(CommonDataKinds.Event.DATA2) ?: DEFAULT_EVENT_TYPE
                    cv.getAsString(CommonDataKinds.Event.DATA1)?.let { contact!!.events.add(Event(it, type)) }
                }
                Website.CONTENT_ITEM_TYPE -> {
                    cv.getAsString(Website.DATA1)?.let { contact!!.websites.add(it) }
                }
                Note.CONTENT_ITEM_TYPE -> {
                    cv.getAsString(Note.DATA1)?.let { contact!!.notes = it }
                }
            }
        }
    }
}
