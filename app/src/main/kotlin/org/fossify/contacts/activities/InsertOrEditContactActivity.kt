package org.fossify.contacts.activities

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Phone
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarArrangement
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.fossify.commons.extensions.checkAppSideloading
import org.fossify.commons.extensions.getContactPublicUri
import org.fossify.commons.extensions.getVisibleContactSources
import org.fossify.commons.extensions.hideKeyboard
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.helpers.ContactsHelper
import org.fossify.commons.helpers.IS_PRIVATE
import org.fossify.commons.helpers.KEY_PHONE
import org.fossify.commons.helpers.PERMISSION_GET_ACCOUNTS
import org.fossify.commons.helpers.PERMISSION_READ_CONTACTS
import org.fossify.commons.helpers.PERMISSION_WRITE_CONTACTS
import org.fossify.commons.helpers.TAB_FAVORITES
import org.fossify.commons.models.contacts.Contact
import org.fossify.contacts.R
import org.fossify.contacts.extensions.config
import org.fossify.contacts.helpers.ADD_NEW_CONTACT_NUMBER
import org.fossify.contacts.helpers.KEY_EMAIL
import org.fossify.contacts.helpers.KEY_NAME
import org.fossify.contacts.interfaces.RefreshContactsListener
import org.fossify.contacts.ui.components.ExpressiveDockedSearchBar
import org.fossify.contacts.ui.components.ExpressiveEmptyState
import org.fossify.contacts.ui.components.ExpressiveLoadingState
import org.fossify.contacts.ui.components.ExpressiveSectionHeader
import org.fossify.contacts.ui.dialogs.ExpressiveFilterSourcesDialog
import org.fossify.contacts.ui.dialogs.ExpressiveSortDialog
import org.fossify.contacts.ui.screens.ContactSegmentedRow
import org.fossify.contacts.ui.screens.filterContactsByQuery
import org.fossify.contacts.ui.theme.ContactsExpressiveTheme

class InsertOrEditContactActivity : SimpleActivity(), RefreshContactsListener {
    companion object {
        private const val START_INSERT_ACTIVITY = 1
        private const val START_EDIT_ACTIVITY = 2
    }

    private var isSelectContactIntent = false
    private var specialMimeType: String? = null

    private var isLoading by mutableStateOf(true)
    private var contacts by mutableStateOf<List<Contact>>(emptyList())
    private var searchQuery by mutableStateOf("")
    private var selectedTab by mutableIntStateOf(0)
    private var showSortDialog by mutableStateOf(false)
    private var isFilterDialogOpen by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        isSelectContactIntent = intent.action == Intent.ACTION_PICK
        if (isSelectContactIntent) {
            specialMimeType = when (intent.data) {
                Email.CONTENT_URI -> Email.CONTENT_ITEM_TYPE
                Phone.CONTENT_URI -> Phone.CONTENT_ITEM_TYPE
                else -> null
            }
        }

        if (checkAppSideloading()) return

        setContent {
            ContactsExpressiveTheme {
                InsertOrEditScreen()
                if (showSortDialog) {
                    ExpressiveSortDialog(
                        showCustomSorting = false,
                        onConfirmed = { refreshContacts(0) },
                        onDismiss = { showSortDialog = false },
                    )
                }
                if (isFilterDialogOpen) {
                    ExpressiveFilterSourcesDialog(
                        onConfirmed = { refreshContacts(0) },
                        onDismiss = { isFilterDialogOpen = false },
                    )
                }
            }
        }

        handlePermission(PERMISSION_READ_CONTACTS) { granted ->
            if (granted) {
                handlePermission(PERMISSION_WRITE_CONTACTS) {
                    handlePermission(PERMISSION_GET_ACCOUNTS) {
                        refreshContacts(0)
                    }
                }
            } else {
                refreshContacts(0)
            }
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    private fun InsertOrEditScreen() {
        val showFavoritesTab = config.showTabs and TAB_FAVORITES != 0
        val tabContacts = remember(contacts, selectedTab) {
            if (selectedTab == 1) contacts.filter { it.starred == 1 } else contacts
        }
        val filtered = remember(tabContacts, searchQuery) {
            filterContactsByQuery(tabContacts, searchQuery)
        }
        val emptyText = when (specialMimeType) {
            Email.CONTENT_ITEM_TYPE -> stringResource(R.string.no_contacts_with_emails)
            Phone.CONTENT_ITEM_TYPE -> stringResource(R.string.no_contacts_with_phone_numbers)
            else -> stringResource(org.fossify.commons.R.string.no_contacts_found)
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    ExpressiveDockedSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = stringResource(R.string.select_contact),
                        leadingContent = {
                            IconButton(onClick = { finish() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(org.fossify.commons.R.string.back),
                                )
                            }
                        },
                        trailingActions = {
                            IconButton(onClick = { showSortDialog = true }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = stringResource(org.fossify.commons.R.string.sort_by),
                                )
                            }
                            IconButton(onClick = { isFilterDialogOpen = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.FilterList,
                                    contentDescription = stringResource(org.fossify.commons.R.string.filter),
                                )
                            }
                        },
                    )
                }
            },
            bottomBar = {
                if (showFavoritesTab) {
                    val colors = MaterialTheme.colorScheme
                    val bottomInsets = WindowInsets.navigationBars.union(WindowInsets.ime)
                        .union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(bottomInsets)
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ShortNavigationBar(
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxWidth()
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .border(BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.24f)), CircleShape)
                                .wrapContentWidth(),
                            containerColor = colors.surfaceContainerHighest,
                            contentColor = colors.onSurface,
                            windowInsets = WindowInsets(0),
                            arrangement = ShortNavigationBarArrangement.EqualWeight,
                        ) {
                            ShortNavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 0) Icons.Rounded.Person else Icons.Outlined.Person,
                                        contentDescription = null,
                                    )
                                },
                                label = { Text(stringResource(org.fossify.commons.R.string.contacts_tab)) },
                                colors = ShortNavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.onPrimary,
                                    selectedTextColorTopIconPosition = colors.onSurface,
                                    selectedIndicatorColor = colors.primary,
                                    unselectedIconColor = colors.onSurfaceVariant,
                                    unselectedTextColor = colors.onSurfaceVariant,
                                ),
                            )
                            ShortNavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 1) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                        contentDescription = null,
                                    )
                                },
                                label = { Text(stringResource(org.fossify.commons.R.string.favorites_tab)) },
                                colors = ShortNavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.onSecondary,
                                    selectedTextColorTopIconPosition = colors.onSurface,
                                    selectedIndicatorColor = colors.secondary,
                                    unselectedIconColor = colors.onSurfaceVariant,
                                    unselectedTextColor = colors.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (!isSelectContactIntent) {
                    Surface(
                        onClick = { createNewContact() },
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonAdd,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = stringResource(R.string.new_contact),
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    ExpressiveSectionHeader(title = stringResource(R.string.select_contact))
                }

                if (isLoading) {
                    ExpressiveLoadingState(modifier = Modifier.fillMaxSize())
                } else if (filtered.isEmpty()) {
                    ExpressiveEmptyState(
                        icon = Icons.Rounded.Person,
                        title = emptyText,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        itemsIndexed(filtered, key = { _, c -> "pick_${c.id}" }) { index, contact ->
                            ContactSegmentedRow(
                                contact = contact,
                                index = index,
                                count = filtered.size,
                                selected = false,
                                isSelectionMode = false,
                                query = searchQuery,
                                showAvatar = config.showContactThumbnails,
                                showPhoneNumber = config.showPhoneNumbers,
                                formatPhoneNumbers = config.formatPhoneNumbers,
                                onClick = { contactClicked(contact) },
                                onLongClick = null,
                                onAvatarClick = { contactClicked(contact) },
                            )
                        }
                    }
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        if (resultCode == Activity.RESULT_OK) {
            hideKeyboard()
            finish()
        }
    }

    fun showFilterDialog() {
        isFilterDialogOpen = true
    }

    override fun refreshContacts(refreshTabsMask: Int) {
        if (isDestroyed || isFinishing) return
        ContactsHelper(this).getContacts { all ->
            if (isDestroyed || isFinishing) return@getContacts
            val visibleSources = getVisibleContactSources()
            val filtered = all.filter { contact ->
                val sourceOk = visibleSources.contains(contact.source)
                if (!sourceOk) return@filter false
                if (specialMimeType != null) {
                    val hasValues = when (specialMimeType) {
                        Email.CONTENT_ITEM_TYPE -> contact.emails.isNotEmpty()
                        Phone.CONTENT_ITEM_TYPE -> contact.phoneNumbers.isNotEmpty()
                        else -> true
                    }
                    !contact.isPrivate() && hasValues
                } else {
                    true
                }
            }
            runOnUiThread {
                contacts = filtered
                isLoading = false
            }
        }
    }

    override fun contactClicked(contact: Contact) {
        hideKeyboard()
        if (isSelectContactIntent) {
            Intent().apply {
                data = getResultUri(contact)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                setResult(RESULT_OK, this)
            }
            finish()
        } else {
            val phoneNumber = getPhoneNumberFromIntent(intent) ?: ""
            val email = getEmailFromIntent(intent) ?: ""
            Intent(applicationContext, EditContactActivity::class.java).apply {
                data = getContactPublicUri(contact)
                action = ADD_NEW_CONTACT_NUMBER
                if (phoneNumber.isNotEmpty()) putExtra(KEY_PHONE, phoneNumber)
                if (email.isNotEmpty()) putExtra(KEY_EMAIL, email)
                putExtra(IS_PRIVATE, contact.isPrivate())
                startActivityForResult(this, START_EDIT_ACTIVITY)
            }
        }
    }

    private fun getResultUri(contact: Contact): Uri = when {
        specialMimeType != null -> {
            val contactId = ContactsHelper(this).getContactMimeTypeId(contact.id.toString(), specialMimeType!!)
            Uri.withAppendedPath(ContactsContract.Data.CONTENT_URI, contactId)
        }
        else -> getContactPublicUri(contact)
    }

    private fun createNewContact() {
        val name = intent.getStringExtra(KEY_NAME) ?: ""
        val phoneNumber = getPhoneNumberFromIntent(intent) ?: ""
        val email = getEmailFromIntent(intent) ?: ""
        Intent().apply {
            action = Intent.ACTION_INSERT
            data = ContactsContract.Contacts.CONTENT_URI
            if (phoneNumber.isNotEmpty()) putExtra(KEY_PHONE, phoneNumber)
            if (name.isNotEmpty()) putExtra(KEY_NAME, name)
            if (email.isNotEmpty()) putExtra(KEY_EMAIL, email)
            try {
                startActivityForResult(this, START_INSERT_ACTIVITY)
            } catch (_: ActivityNotFoundException) {
                toast(org.fossify.commons.R.string.no_app_found)
            } catch (e: Exception) {
                showErrorToast(e)
            }
        }
    }
}
