package org.fossify.contacts.activities

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.GroupRemove
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import org.fossify.commons.extensions.addContactsToGroup
import org.fossify.commons.extensions.removeContactsFromGroup
import org.fossify.commons.extensions.sendEmailToContacts
import org.fossify.commons.extensions.sendSMSToContacts
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.helpers.ContactsHelper
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.models.contacts.Contact
import org.fossify.commons.models.contacts.Group
import org.fossify.contacts.R
import org.fossify.contacts.extensions.config
import org.fossify.contacts.extensions.handleGenericContactClick
import org.fossify.contacts.extensions.shareContacts
import org.fossify.contacts.extensions.viewContact
import org.fossify.contacts.helpers.GROUP
import org.fossify.contacts.interfaces.RefreshContactsListener
import org.fossify.contacts.interfaces.RemoveFromGroupListener
import org.fossify.contacts.ui.components.ExpressiveEmptyState
import org.fossify.contacts.ui.components.ExpressiveLoadingState
import org.fossify.contacts.ui.dialogs.ExpressiveConfirmationDialog
import org.fossify.contacts.ui.dialogs.ExpressiveSelectContactsDialog
import org.fossify.contacts.ui.screens.ContactSegmentedRow
import org.fossify.contacts.ui.theme.ContactsExpressiveTheme

class GroupContactsActivity : SimpleActivity(), RemoveFromGroupListener, RefreshContactsListener {
    companion object {
        private const val INTENT_SELECT_RINGTONE = 600
    }

    lateinit var group: Group
    private var allContacts by mutableStateOf<List<Contact>>(emptyList())
    private var groupContacts by mutableStateOf<List<Contact>>(emptyList())
    private var selectedIds by mutableStateOf<Set<Int>>(emptySet())
    private var isLoading by mutableStateOf(true)
    private var showSelectContactsDialog by mutableStateOf(false)
    private var deleteTarget by mutableStateOf<List<Contact>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        @Suppress("DEPRECATION")
        group = intent.extras?.getSerializable(GROUP) as Group

        setContent {
            ContactsExpressiveTheme {
                GroupContactsScreen()
                if (showSelectContactsDialog) {
                    ExpressiveSelectContactsDialog(
                        title = stringResource(R.string.add_contacts),
                        allContacts = allContacts,
                        initiallySelectedIds = groupContacts.map { it.id }.toSet(),
                        onConfirm = { added, removed ->
                            ensureBackgroundThread {
                                addContactsToGroup(added, group.id!!)
                                removeContactsFromGroup(removed, group.id!!)
                                refreshContacts()
                            }
                        },
                        onDismiss = { showSelectContactsDialog = false },
                    )
                }
                deleteTarget?.let { targets ->
                    val itemsText = if (targets.size == 1) {
                        "\"${targets.first().getNameToDisplay()}\""
                    } else {
                        resources.getQuantityString(org.fossify.commons.R.plurals.delete_contacts, targets.size, targets.size)
                    }
                    val message = String.format(getString(org.fossify.commons.R.string.deletion_confirmation), itemsText)
                    ExpressiveConfirmationDialog(
                        title = stringResource(org.fossify.commons.R.string.delete),
                        message = message,
                        confirmLabel = stringResource(org.fossify.commons.R.string.delete),
                        icon = Icons.Rounded.Delete,
                        isDestructive = true,
                        onConfirm = {
                            deleteTarget = null
                            selectedIds = emptySet()
                            ensureBackgroundThread {
                                ContactsHelper(this).deleteContacts(ArrayList(targets))
                                refreshContacts()
                            }
                        },
                        onDismiss = { deleteTarget = null },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshContacts()
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    private fun GroupContactsScreen() {
        val isSelecting = selectedIds.isNotEmpty()
        var overflowExpanded by remember { mutableStateOf(false) }

        BackHandler(enabled = isSelecting) {
            selectedIds = emptySet()
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isSelecting) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                if (isSelecting) selectedIds = emptySet() else finish()
                            },
                        ) {
                            Icon(
                                imageVector = if (isSelecting) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(org.fossify.commons.R.string.back),
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = if (isSelecting) selectedIds.size.toString() else group.title,
                                style = MaterialTheme.typography.titleLargeEmphasized,
                            )
                            if (!isSelecting && !isLoading) {
                                Text(
                                    text = "${groupContacts.size} ${stringResource(R.string.contacts)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                    actions = {
                        if (isSelecting) {
                            IconButton(
                                onClick = {
                                    selectedIds = if (selectedIds.size == groupContacts.size) {
                                        emptySet()
                                    } else {
                                        groupContacts.map { it.id }.toSet()
                                    }
                                },
                            ) {
                                Icon(Icons.Rounded.SelectAll, stringResource(org.fossify.commons.R.string.select_all))
                            }
                        } else {
                            IconButton(onClick = { sendSMSToGroup() }) {
                                Icon(Icons.Rounded.Sms, stringResource(R.string.send_sms_to_group))
                            }
                            IconButton(onClick = { sendEmailToGroup() }) {
                                Icon(Icons.Rounded.Email, stringResource(R.string.send_email_to_group))
                            }
                            Box {
                                IconButton(onClick = { overflowExpanded = true }) {
                                    Icon(Icons.Rounded.MoreVert, stringResource(org.fossify.commons.R.string.more_info))
                                }
                                DropdownMenu(
                                    expanded = overflowExpanded,
                                    onDismissRequest = { overflowExpanded = false },
                                    modifier = Modifier.widthIn(min = 200.dp),
                                    offset = DpOffset(0.dp, 12.dp),
                                    shape = MaterialTheme.shapes.extraLarge,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ) {
                                    DropdownMenuItem(
                                        modifier = Modifier.heightIn(min = 56.dp),
                                        contentPadding = PaddingValues(horizontal = 20.dp),
                                        text = { Text(stringResource(R.string.ringtone)) },
                                        leadingIcon = { Icon(Icons.Rounded.NotificationsActive, null) },
                                        onClick = {
                                            overflowExpanded = false
                                            assignRingtoneToGroup()
                                        },
                                    )
                                }
                            }
                        }
                    },
                )
            },
            floatingActionButton = {
                if (!isSelecting) {
                    MediumFloatingActionButton(
                        onClick = { if (!isLoading) showSelectContactsDialog = true },
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = stringResource(R.string.add_contacts),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when {
                    isLoading -> ExpressiveLoadingState(modifier = Modifier.fillMaxSize())
                    groupContacts.isEmpty() -> ExpressiveEmptyState(
                        icon = Icons.Rounded.Group,
                        title = stringResource(R.string.no_group_participants),
                        actionLabel = stringResource(R.string.add_contacts),
                        onAction = { showSelectContactsDialog = true },
                        modifier = Modifier.fillMaxSize(),
                    )
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 104.dp),
                            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxSize()
                                .align(Alignment.TopCenter),
                        ) {
                            itemsIndexed(groupContacts, key = { _, c -> "grp_c_${c.id}" }) { index, contact ->
                                val isSelected = contact.id in selectedIds
                                ContactSegmentedRow(
                                    contact = contact,
                                    index = index,
                                    count = groupContacts.size,
                                    selected = isSelected,
                                    isSelectionMode = isSelecting,
                                    query = "",
                                    showAvatar = config.showContactThumbnails,
                                    showPhoneNumber = config.showPhoneNumbers,
                                    formatPhoneNumbers = config.formatPhoneNumbers,
                                    onClick = {
                                        if (isSelecting) {
                                            toggleSelection(contact.id)
                                        } else {
                                            contactClicked(contact)
                                        }
                                    },
                                    onLongClick = { toggleSelection(contact.id) },
                                    onAvatarClick = {
                                        if (isSelecting) toggleSelection(contact.id) else viewContact(contact)
                                    },
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isSelecting,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                ) {
                    val selected = groupContacts.filter { it.id in selectedIds }
                    HorizontalFloatingToolbar(
                        expanded = true,
                        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
                    ) {
                        IconButton(
                            onClick = {
                                selectedIds = emptySet()
                                removeFromGroup(ArrayList(selected))
                            },
                        ) {
                            Icon(Icons.Rounded.GroupRemove, stringResource(R.string.remove_from_group))
                        }
                        IconButton(
                            onClick = {
                                selectedIds = emptySet()
                                ensureBackgroundThread {
                                    ContactsHelper(this@GroupContactsActivity).addFavorites(ArrayList(selected))
                                    refreshContacts()
                                }
                            },
                        ) {
                            Icon(Icons.Rounded.Star, stringResource(org.fossify.commons.R.string.add_to_favorites))
                        }
                        IconButton(
                            onClick = {
                                selectedIds = emptySet()
                                shareContacts(ArrayList(selected))
                            },
                        ) {
                            Icon(Icons.Rounded.Share, stringResource(org.fossify.commons.R.string.share))
                        }
                        IconButton(
                            onClick = {
                                selectedIds = emptySet()
                                sendSMSToContacts(ArrayList(selected))
                            },
                        ) {
                            Icon(Icons.Rounded.Sms, stringResource(R.string.send_sms_to_contacts))
                        }
                        IconButton(onClick = { deleteTarget = selected }) {
                            Icon(Icons.Rounded.Delete, stringResource(org.fossify.commons.R.string.delete))
                        }
                    }
                }
            }
        }
    }

    private fun toggleSelection(id: Int) {
        val next = selectedIds.toMutableSet()
        if (!next.add(id)) next.remove(id)
        selectedIds = next
    }

    private fun refreshContacts() {
        ContactsHelper(this).getContacts { loaded ->
            val members = loaded.filter { contact -> contact.groups.any { it.id == group.id } }
            runOnUiThread {
                allContacts = loaded
                groupContacts = members
                isLoading = false
            }
        }
    }

    private fun sendSMSToGroup() {
        if (groupContacts.isEmpty()) {
            toast(org.fossify.commons.R.string.no_contacts_found)
        } else {
            sendSMSToContacts(ArrayList(groupContacts))
        }
    }

    private fun sendEmailToGroup() {
        if (groupContacts.isEmpty()) {
            toast(org.fossify.commons.R.string.no_contacts_found)
        } else {
            sendEmailToContacts(ArrayList(groupContacts))
        }
    }

    private fun assignRingtoneToGroup() {
        val defaultUri = RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_RINGTONE)
        val pickerIntent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE)
            putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, defaultUri)
            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, defaultUri)
        }
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(pickerIntent, INTENT_SELECT_RINGTONE)
        } catch (e: Exception) {
            showErrorToast(e)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        if (requestCode == INTENT_SELECT_RINGTONE && resultCode == Activity.RESULT_OK && resultData != null) {
            @Suppress("DEPRECATION")
            val uri = resultData.extras?.getParcelable<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI) ?: return
            ensureBackgroundThread {
                groupContacts.forEach {
                    ContactsHelper(this).updateRingtone(it.contactId.toString(), uri.toString())
                }
            }
        }
    }

    override fun refreshContacts(refreshTabsMask: Int) {
        refreshContacts()
    }

    override fun contactClicked(contact: Contact) {
        handleGenericContactClick(contact)
    }

    override fun removeFromGroup(contacts: ArrayList<Contact>) {
        ensureBackgroundThread {
            removeContactsFromGroup(contacts, group.id!!)
            refreshContacts()
        }
    }
}
