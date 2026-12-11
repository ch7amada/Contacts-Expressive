package org.fossify.contacts.activities

import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Intent
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import org.fossify.commons.dialogs.CallConfirmationDialog
import org.fossify.commons.dialogs.SelectAlarmSoundDialog
import org.fossify.commons.extensions.checkAppSideloading
import org.fossify.commons.extensions.copyToClipboard
import org.fossify.commons.extensions.formatPhoneNumber
import org.fossify.commons.extensions.getContactPublicUri
import org.fossify.commons.extensions.getContactUriRawId
import org.fossify.commons.extensions.getDateTimeFromDateString
import org.fossify.commons.extensions.getDefaultAlarmSound
import org.fossify.commons.extensions.getFilenameFromPath
import org.fossify.commons.extensions.getLookupKeyFromUri
import org.fossify.commons.extensions.getLookupUriRawId
import org.fossify.commons.extensions.getPhoneNumberTypeText
import org.fossify.commons.extensions.getPublicContactSourceSync
import org.fossify.commons.extensions.getSocialActions
import org.fossify.commons.extensions.launchSendSMSIntent
import org.fossify.commons.extensions.launchViewContactIntent
import org.fossify.commons.extensions.openWebsiteIntent
import org.fossify.commons.extensions.sendAddressIntent
import org.fossify.commons.extensions.sendEmailIntent
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.tryInitiateCall
import org.fossify.commons.helpers.CONTACT_ID
import org.fossify.commons.helpers.ContactsHelper
import org.fossify.commons.helpers.IS_PRIVATE
import org.fossify.commons.helpers.LocalContactsHelper
import org.fossify.commons.helpers.PERMISSION_CALL_PHONE
import org.fossify.commons.helpers.PERMISSION_READ_CONTACTS
import org.fossify.commons.helpers.SHOW_ADDRESSES_FIELD
import org.fossify.commons.helpers.SHOW_CONTACT_SOURCE_FIELD
import org.fossify.commons.helpers.SHOW_EMAILS_FIELD
import org.fossify.commons.helpers.SHOW_EVENTS_FIELD
import org.fossify.commons.helpers.SHOW_FIRST_NAME_FIELD
import org.fossify.commons.helpers.SHOW_GROUPS_FIELD
import org.fossify.commons.helpers.SHOW_IMS_FIELD
import org.fossify.commons.helpers.SHOW_MIDDLE_NAME_FIELD
import org.fossify.commons.helpers.SHOW_NOTES_FIELD
import org.fossify.commons.helpers.SHOW_ORGANIZATION_FIELD
import org.fossify.commons.helpers.SHOW_PHONE_NUMBERS_FIELD
import org.fossify.commons.helpers.SHOW_PREFIX_FIELD
import org.fossify.commons.helpers.SHOW_RINGTONE_FIELD
import org.fossify.commons.helpers.SHOW_SUFFIX_FIELD
import org.fossify.commons.helpers.SHOW_SURNAME_FIELD
import org.fossify.commons.helpers.SHOW_WEBSITES_FIELD
import org.fossify.commons.helpers.SILENT
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.models.PhoneNumber
import org.fossify.commons.models.contacts.Address
import org.fossify.commons.models.contacts.Contact
import org.fossify.commons.models.contacts.ContactSource
import org.fossify.commons.models.contacts.Event
import org.fossify.commons.models.contacts.Group
import org.fossify.commons.models.contacts.IM
import org.fossify.commons.models.contacts.SocialAction
import org.fossify.contacts.R
import org.fossify.contacts.extensions.config
import org.fossify.contacts.extensions.editContact
import org.fossify.contacts.extensions.getDuplicateContacts
import org.fossify.contacts.extensions.startCallIntent
import org.fossify.contacts.helpers.SIGNAL
import org.fossify.contacts.helpers.TELEGRAM
import org.fossify.contacts.helpers.THREEMA
import org.fossify.contacts.helpers.VIBER
import org.fossify.contacts.helpers.WHATSAPP
import org.fossify.contacts.ui.dialogs.ExpressiveChooseSocialDialog
import org.fossify.contacts.ui.dialogs.ExpressiveConfirmationDialog
import org.fossify.contacts.ui.dialogs.ExpressiveVisibleFieldsDialog
import org.fossify.contacts.ui.screens.ViewContactCallbacks
import org.fossify.contacts.ui.screens.ViewContactScreen
import org.fossify.contacts.ui.screens.ViewContactUiState
import org.fossify.contacts.ui.screens.ViewPhoneRow
import org.fossify.contacts.ui.screens.ViewSourceRow
import org.fossify.contacts.ui.screens.ViewTypedRow
import org.fossify.contacts.ui.theme.ContactsExpressiveTheme
import java.util.Locale

class ViewContactActivity : ContactActivity() {
    companion object {
        private const val COMPARABLE_PHONE_NUMBER_LENGTH = 9
        private val SOCIAL_SOURCES = setOf(WHATSAPP, SIGNAL, VIBER, TELEGRAM, THREEMA)
    }

    private var isViewIntent = false
    private var wasEditLaunched = false
    private var duplicateContacts = ArrayList<Contact>()
    private var contactSources = ArrayList<ContactSource>()
    private var fullContact: Contact? = null
    private var duplicateInitialized = false
    private val mergeDuplicate: Boolean get() = config.mergeDuplicateContacts

    private var uiState by mutableStateOf(ViewContactUiState())
    private var showDeleteDialog by mutableStateOf(false)
    private var showVisibleFieldsDialog by mutableStateOf(false)
    private var socialActionsDialogItems by mutableStateOf<List<SocialAction>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (checkAppSideloading()) return

        setContent {
            ContactsExpressiveTheme {
                ViewContactScreen(
                    state = uiState,
                    callbacks = buildCallbacks(),
                )

                if (showDeleteDialog) {
                    val addition = if (uiState.sources.size > 1 && mergeDuplicate) {
                        "\n\n${stringResource(R.string.delete_from_all_sources)}"
                    } else {
                        ""
                    }
                    val message = "${stringResource(org.fossify.commons.R.string.proceed_with_deletion)}$addition"
                    ExpressiveConfirmationDialog(
                        title = stringResource(org.fossify.commons.R.string.delete),
                        message = message,
                        confirmLabel = stringResource(org.fossify.commons.R.string.delete),
                        icon = Icons.Rounded.Delete,
                        isDestructive = true,
                        onConfirm = {
                            showDeleteDialog = false
                            contact?.let { c ->
                                ContactsHelper(this).deleteContact(c, mergeDuplicate) {
                                    finish()
                                }
                            }
                        },
                        onDismiss = { showDeleteDialog = false },
                    )
                }

                if (showVisibleFieldsDialog) {
                    ExpressiveVisibleFieldsDialog(
                        onConfirmed = {
                            ensureBackgroundThread { initContact() }
                        },
                        onDismiss = { showVisibleFieldsDialog = false },
                    )
                }

                socialActionsDialogItems?.let { actions ->
                    ExpressiveChooseSocialDialog(
                        actions = actions,
                        onActionSelected = { action ->
                            socialActionsDialogItems = null
                            launchSocialAction(action)
                        },
                        onDismiss = { socialActionsDialogItems = null },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isViewIntent = intent.action == ContactsContract.QuickContact.ACTION_QUICK_CONTACT ||
            intent.action == Intent.ACTION_VIEW
        if (isViewIntent) {
            handlePermission(PERMISSION_READ_CONTACTS) { granted ->
                if (granted) {
                    ensureBackgroundThread { initContact() }
                } else {
                    toast(org.fossify.commons.R.string.no_contacts_permission)
                    finish()
                }
            }
        } else {
            ensureBackgroundThread { initContact() }
        }
    }

    private fun buildCallbacks() = ViewContactCallbacks(
        onBack = { finish() },
        onEdit = {
            contact?.let { launchEditContact(it, false) }
        },
        onShare = {
            fullContact?.let { shareContact(it) }
        },
        onOpenWith = {
            contact?.let { launchViewContactIntent(getContactPublicUri(it)) }
        },
        onDelete = { showDeleteDialog = true },
        onManageFields = { showVisibleFieldsDialog = true },
        onToggleFavorite = { toggleFavorite() },
        onCallPrimary = {
            fullContact?.let { c ->
                tryInitiateCall(c) { startCallIntent(it) }
            }
        },
        onSmsPrimary = {
            if (fullContact != null) {
                contact = fullContact
                trySendSMS()
            }
        },
        onEmailPrimary = {
            if (contact != null) trySendEmail()
        },
        onPhoneClick = { number ->
            if (config.showCallConfirmation) {
                CallConfirmationDialog(this, number) { startCallIntent(number) }
            } else {
                startCallIntent(number)
            }
        },
        onPhoneSmsClick = { number -> launchSendSMSIntent(number) },
        onEmailClick = { email -> sendEmailIntent(email) },
        onAddressClick = { address -> sendAddressIntent(address) },
        onWebsiteClick = { url -> openWebsiteIntent(url) },
        onRingtoneClick = { launchRingtonePicker() },
        onSourceClick = { targetContact -> launchEditContact(targetContact, true) },
        onSocialActionsClick = { cid -> loadSocialActions(cid) },
        onCopyText = { value -> copyToClipboard(value) },
    )

    private fun initContact() {
        var wasLookupKeyUsed = false
        var contactId = try {
            intent.getIntExtra(CONTACT_ID, 0)
        } catch (_: Exception) {
            return
        }

        if (contactId == 0 && isViewIntent) {
            val data = intent.data
            if (data != null) {
                val rawId = if (data.path?.contains("lookup") == true) {
                    val lookupKey = getLookupKeyFromUri(data)
                    if (lookupKey != null) {
                        contact = ContactsHelper(this).getContactWithLookupKey(lookupKey)
                        fullContact = contact
                        wasLookupKeyUsed = true
                    }
                    getLookupUriRawId(data)
                } else {
                    getContactUriRawId(data)
                }
                if (rawId != -1) contactId = rawId
            }
        }

        if (contactId != 0 && !wasLookupKeyUsed) {
            contact = ContactsHelper(this).getContactWithId(contactId, intent.getBooleanExtra(IS_PRIVATE, false))
            fullContact = contact
            if (contact == null) {
                if (!wasEditLaunched) toast(org.fossify.commons.R.string.unknown_error_occurred)
                finish()
                return
            }
        } else if (contact == null) {
            finish()
            return
        }

        ContactsHelper(this).getContactSources { sources ->
            contactSources = sources
            runOnUiThread { rebuildUiState() }
        }

        getDuplicateContacts(contact!!, false) { duplicates ->
            duplicateContacts = duplicates
            duplicateInitialized = true
            runOnUiThread { rebuildUiState() }
        }
    }

    private fun rebuildUiState() {
        val c = contact ?: return
        if (isFinishing || isDestroyed) return
        val showFields = config.showContactFields

        val phones = collectMergedPhones(c)
        fullContact?.phoneNumbers = ArrayList(phones)
        val phoneRows = if (showFields and SHOW_PHONE_NUMBERS_FIELD != 0) {
            phones.map { p ->
                ViewPhoneRow(
                    displayValue = if (config.formatPhoneNumbers) p.value.formatPhoneNumber() else p.value,
                    rawValue = p.value,
                    typeLabel = getPhoneNumberTypeText(p.type, p.label),
                    isPrimary = p.isPrimary,
                )
            }
        } else {
            emptyList()
        }

        val emailRows = if (showFields and SHOW_EMAILS_FIELD != 0) {
            c.emails.map { e -> ViewTypedRow(e.value, getEmailTypeText(e.type, e.label)) }
        } else {
            emptyList()
        }

        val mergedAddresses = LinkedHashSet<Address>().apply {
            addAll(c.addresses)
            if (mergeDuplicate) duplicateContacts.forEach { addAll(it.addresses) }
        }.sortedBy { it.type }
        fullContact?.addresses = ArrayList(mergedAddresses)
        val addressRows = if (showFields and SHOW_ADDRESSES_FIELD != 0) {
            mergedAddresses.map { a -> ViewTypedRow(a.value, getAddressTypeText(a.type, a.label)) }
        } else {
            emptyList()
        }

        val mergedIms = LinkedHashSet<IM>().apply {
            addAll(c.IMs)
            if (mergeDuplicate) duplicateContacts.forEach { addAll(it.IMs) }
        }.sortedBy { it.type }
        fullContact?.IMs = ArrayList(mergedIms)
        val imRows = if (showFields and SHOW_IMS_FIELD != 0) {
            mergedIms.map { im -> ViewTypedRow(im.value, getIMTypeText(im.type, im.label)) }
        } else {
            emptyList()
        }

        val mergedEvents = LinkedHashSet<Event>().apply {
            addAll(c.events)
            if (mergeDuplicate) duplicateContacts.forEach { addAll(it.events) }
        }.sortedBy { it.type }
        fullContact?.events = ArrayList(mergedEvents)
        val eventRows = if (showFields and SHOW_EVENTS_FIELD != 0) {
            mergedEvents.map { ev ->
                val formatted = ev.value.getDateTimeFromDateString(false)?.toString(config.dateFormat) ?: ev.value
                ViewTypedRow(formatted, getString(getEventTextId(ev.type)))
            }
        } else {
            emptyList()
        }

        val mergedWebsites = LinkedHashSet<String>().apply {
            addAll(c.websites)
            if (mergeDuplicate) duplicateContacts.forEach { addAll(it.websites) }
        }.sorted()
        fullContact?.websites = ArrayList(mergedWebsites)
        val websiteRows = if (showFields and SHOW_WEBSITES_FIELD != 0) mergedWebsites else emptyList()

        val mergedGroups = LinkedHashSet<Group>().apply {
            addAll(c.groups)
            if (mergeDuplicate) duplicateContacts.forEach { addAll(it.groups) }
        }.sortedBy { it.title }
        fullContact?.groups = ArrayList(mergedGroups)
        val groupRows = if (showFields and SHOW_GROUPS_FIELD != 0) mergedGroups else emptyList()

        val sourceRows = if (showFields and SHOW_CONTACT_SOURCE_FIELD != 0) {
            val map = LinkedHashMap<Contact, String>()
            map[c] = getPublicContactSourceSync(c.source, contactSources)
            if (mergeDuplicate) {
                duplicateContacts.forEach { dup ->
                    map[dup] = getPublicContactSourceSync(dup.source, contactSources)
                }
            }
            map.entries
                .sortedBy { it.value.lowercase(Locale.getDefault()) }
                .map { (srcContact, srcName) ->
                    val display = srcName.ifEmpty { getString(R.string.phone_storage) }
                    ViewSourceRow(
                        contact = srcContact,
                        label = display,
                        hasSocialActions = srcName.lowercase(Locale.getDefault()) in SOCIAL_SOURCES,
                    )
                }
        } else {
            emptyList()
        }

        val ringtoneLabel = resolveRingtoneLabel(c, showFields)
        val showNameFields = showFields and (
            SHOW_PREFIX_FIELD or SHOW_FIRST_NAME_FIELD or SHOW_MIDDLE_NAME_FIELD or
                SHOW_SURNAME_FIELD or SHOW_SUFFIX_FIELD
            ) != 0

        val orgVisible = showFields and SHOW_ORGANIZATION_FIELD != 0
        val notesVisible = showFields and SHOW_NOTES_FIELD != 0

        uiState = ViewContactUiState(
            isLoading = false,
            contactId = c.id,
            displayName = c.getNameToDisplay(),
            showName = showNameFields && !c.isABusinessContact(),
            nickname = c.nickname,
            photoUri = c.photoUri,
            photoBitmap = c.photo,
            isStarred = c.starred == 1,
            isPrivate = c.isPrivate(),
            organizationCompany = if (orgVisible) c.organization.company else "",
            organizationJobPosition = if (orgVisible) c.organization.jobPosition else "",
            phoneNumbers = phoneRows,
            emails = emailRows,
            addresses = addressRows,
            ims = imRows,
            events = eventRows,
            websites = websiteRows,
            groups = groupRows,
            sources = sourceRows,
            ringtoneLabel = ringtoneLabel,
            notes = if (notesVisible) c.notes else "",
        )
    }

    private fun collectMergedPhones(c: Contact): List<PhoneNumber> {
        val phoneNumbers = LinkedHashSet<PhoneNumber>(c.phoneNumbers)
        if (mergeDuplicate) {
            duplicateContacts.forEach { phoneNumbers.addAll(it.phoneNumbers) }
        }
        if (duplicateInitialized) {
            val contactDefaults = c.phoneNumbers.filter { it.isPrimary }
            val dupDefaults = duplicateContacts.flatMap { it.phoneNumbers }.filter { it.isPrimary }
            val allDefaults = (contactDefaults + dupDefaults).toSet()
            if (allDefaults.size > 1 && allDefaults.distinctBy { it.normalizedNumber }.size > 1) {
                phoneNumbers.forEach { it.isPrimary = false }
            } else if (allDefaults.size == 1) {
                val def = allDefaults.first()
                phoneNumbers.find { it.normalizedNumber == def.normalizedNumber && !it.isPrimary }?.isPrimary = true
            }
        }
        return phoneNumbers
            .distinctBy {
                if (it.normalizedNumber.length >= COMPARABLE_PHONE_NUMBER_LENGTH) {
                    it.normalizedNumber.substring(it.normalizedNumber.length - COMPARABLE_PHONE_NUMBER_LENGTH)
                } else {
                    it.normalizedNumber
                }
            }
            .sortedBy { it.type }
    }

    private fun resolveRingtoneLabel(c: Contact, showFields: Int): String? {
        if (showFields and SHOW_RINGTONE_FIELD == 0) return null
        val ringtone = c.ringtone ?: return null
        return when {
            ringtone.isEmpty() || ringtone == SILENT -> getString(org.fossify.commons.R.string.no_sound)
            ringtone == getDefaultRingtoneUri()?.toString() -> null
            else -> try {
                RingtoneManager.getRingtone(this, Uri.parse(ringtone))?.getTitle(this)
                    ?: ringtone.getFilenameFromPath()
            } catch (_: Exception) {
                ringtone.getFilenameFromPath()
            }
        }
    }

    private fun toggleFavorite() {
        val c = contact ?: return
        val newStarred = if (c.starred == 1) 0 else 1
        c.starred = newStarred
        uiState = uiState.copy(isStarred = newStarred == 1)
        ensureBackgroundThread {
            val list = arrayListOf(c)
            if (newStarred == 1) ContactsHelper(this).addFavorites(list) else ContactsHelper(this).removeFavorites(list)
        }
    }

    private fun launchEditContact(target: Contact, editExactContact: Boolean) {
        wasEditLaunched = true
        duplicateInitialized = false
        if (editExactContact) editContact(target) else editContact(target, config.mergeDuplicateContacts)
    }

    private fun launchRingtonePicker() {
        val c = contact ?: return
        val ringtonePickerIntent = getRingtonePickerIntent()
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(ringtonePickerIntent, INTENT_SELECT_RINGTONE)
        } catch (_: Exception) {
            val currentRingtone = c.ringtone ?: getDefaultAlarmSound(RingtoneManager.TYPE_RINGTONE).uri
            SelectAlarmSoundDialog(
                activity = this,
                currentUri = currentRingtone,
                audioStream = AudioManager.STREAM_RING,
                pickAudioIntentId = PICK_RINGTONE_INTENT_ID,
                type = RingtoneManager.TYPE_RINGTONE,
                loopAudio = true,
                onAlarmPicked = { sound ->
                    ringtoneUpdated(sound?.uri)
                    rebuildUiState()
                },
                onAlarmSoundDeleted = {},
            )
        }
    }

    override fun customRingtoneSelected(ringtonePath: String) {
        ringtoneUpdated(ringtonePath)
        rebuildUiState()
    }

    override fun systemRingtoneSelected(uri: Uri?) {
        ringtoneUpdated(uri?.toString() ?: "")
        rebuildUiState()
    }

    private fun ringtoneUpdated(path: String?) {
        val c = contact ?: return
        c.ringtone = path
        ensureBackgroundThread {
            if (c.isPrivate()) {
                LocalContactsHelper(this).updateRingtone(c.contactId, path ?: "")
            } else {
                ContactsHelper(this).updateRingtone(c.contactId.toString(), path ?: "")
            }
        }
    }

    private fun loadSocialActions(contactId: Int) {
        ensureBackgroundThread {
            val actions = getSocialActions(contactId)
            runOnUiThread {
                if (!isDestroyed && !isFinishing && actions.isNotEmpty()) {
                    socialActionsDialogItems = actions
                }
            }
        }
    }

    private fun launchSocialAction(action: SocialAction) {
        Intent(Intent.ACTION_VIEW).apply {
            val uri = ContentUris.withAppendedId(ContactsContract.Data.CONTENT_URI, action.dataId)
            setDataAndType(uri, action.mimetype)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
            try {
                startActivity(this)
            } catch (_: SecurityException) {
                handlePermission(PERMISSION_CALL_PHONE) { success ->
                    if (success) startActivity(this) else toast(org.fossify.commons.R.string.no_phone_call_permission)
                }
            } catch (_: ActivityNotFoundException) {
                toast(org.fossify.commons.R.string.no_app_found)
            } catch (e: Exception) {
                showErrorToast(e)
            }
        }
    }
}
