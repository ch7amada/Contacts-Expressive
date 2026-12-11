package org.fossify.contacts.activities

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.signature.ObjectKey
import org.fossify.commons.databases.ContactsDatabase
import org.fossify.commons.extensions.addContactsToGroup
import org.fossify.commons.extensions.appLaunched
import org.fossify.commons.extensions.applyColorFilter
import org.fossify.commons.extensions.checkWhatsNew
import org.fossify.commons.extensions.convertToBitmap
import org.fossify.commons.extensions.getVisibleContactSources
import org.fossify.commons.extensions.groupsDB
import org.fossify.commons.extensions.hasPermission
import org.fossify.commons.extensions.hideKeyboard
import org.fossify.commons.extensions.launchMoreAppsFromUsIntent
import org.fossify.commons.extensions.sendEmailToContacts
import org.fossify.commons.extensions.sendSMSToContacts
import org.fossify.commons.extensions.shortcutManager
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.helpers.CONTACTS_GRID_MAX_COLUMNS_COUNT
import org.fossify.commons.helpers.CONTACT_ID
import org.fossify.commons.helpers.ContactsHelper
import org.fossify.commons.helpers.Converters
import org.fossify.commons.helpers.IS_PRIVATE
import org.fossify.commons.helpers.LICENSE_AUTOFITTEXTVIEW
import org.fossify.commons.helpers.LICENSE_GLIDE
import org.fossify.commons.helpers.LICENSE_GSON
import org.fossify.commons.helpers.LICENSE_INDICATOR_FAST_SCROLL
import org.fossify.commons.helpers.LICENSE_JODA
import org.fossify.commons.helpers.PERMISSION_GET_ACCOUNTS
import org.fossify.commons.helpers.PERMISSION_READ_CONTACTS
import org.fossify.commons.helpers.PERMISSION_WRITE_CONTACTS
import org.fossify.commons.helpers.SimpleContactsHelper
import org.fossify.commons.helpers.TAB_CONTACTS
import org.fossify.commons.helpers.TAB_FAVORITES
import org.fossify.commons.helpers.TAB_GROUPS
import org.fossify.commons.helpers.TAB_LAST_USED
import org.fossify.commons.helpers.VIEW_TYPE_GRID
import org.fossify.commons.helpers.VIEW_TYPE_LIST
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.models.FAQItem
import org.fossify.commons.models.Release
import org.fossify.commons.models.contacts.Contact
import org.fossify.commons.models.contacts.ContactSource
import org.fossify.commons.models.contacts.Group
import org.fossify.contacts.BuildConfig
import org.fossify.contacts.R
import org.fossify.contacts.extensions.config
import org.fossify.contacts.extensions.editContact
import org.fossify.contacts.extensions.handleGenericContactClick
import org.fossify.contacts.extensions.shareContacts
import org.fossify.contacts.extensions.tryImportContactsFromFile
import org.fossify.contacts.extensions.viewContact
import org.fossify.contacts.helpers.ALL_TABS_MASK
import org.fossify.contacts.helpers.GROUP
import org.fossify.contacts.interfaces.RefreshContactsListener
import org.fossify.contacts.ui.dialogs.ExpressiveConfirmationDialog
import org.fossify.contacts.ui.dialogs.ExpressiveFilterSourcesDialog
import org.fossify.contacts.ui.dialogs.ExpressiveRadioDialog
import org.fossify.contacts.ui.dialogs.ExpressiveSelectContactsDialog
import org.fossify.contacts.ui.dialogs.ExpressiveSortDialog
import org.fossify.contacts.ui.dialogs.ExpressiveTextInputDialog
import org.fossify.contacts.ui.dialogs.RadioOption
import org.fossify.contacts.ui.screens.MainCallbacks
import org.fossify.contacts.ui.screens.MainDestination
import org.fossify.contacts.ui.screens.MainScreen
import org.fossify.contacts.ui.screens.MainUiState
import org.fossify.contacts.ui.theme.ContactsExpressiveTheme
import java.util.Locale

class MainActivity : SimpleActivity(), RefreshContactsListener {

    private var uiState by mutableStateOf(MainUiState())
    private var allRawContacts: List<Contact> = emptyList()
    private var werePermissionsHandled = false
    private var isGettingContacts = false

    // Dialog states
    private var showSortDialog by mutableStateOf(false)
    private var isFilterDialogOpen by mutableStateOf(false)
    private var showViewTypeDialog by mutableStateOf(false)
    private var showColumnCountDialog by mutableStateOf(false)
    private var showAddFavoritesDialog by mutableStateOf(false)
    private var showCreateGroupDialog by mutableStateOf(false)
    private var pendingGroupAccountPick by mutableStateOf<Pair<String, List<ContactSource>>?>(null)
    private var renameGroupTarget by mutableStateOf<Group?>(null)
    private var deleteContactsTarget by mutableStateOf<List<Contact>?>(null)
    private var deleteGroupsTarget by mutableStateOf<List<Group>?>(null)
    private var addToGroupContactsTarget by mutableStateOf<List<Contact>?>(null)
    private var availableGroupsForPicker by mutableStateOf<List<Group>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appLaunched(BuildConfig.APPLICATION_ID)

        val enabledTabs = computeEnabledTabs()
        uiState = buildSyncedState(
            enabledTabs = enabledTabs,
            selectedTab = computeDefaultTab(enabledTabs),
        )

        setContent {
            ContactsExpressiveTheme {
                MainScreen(
                    state = uiState,
                    callbacks = buildCallbacks(),
                )
                RenderDialogs()
            }
        }

        checkContactPermissions()
        checkWhatsNewDialog()
    }

    override fun onResume() {
        super.onResume()
        val enabledTabs = computeEnabledTabs()
        val currentTab = if (uiState.selectedTab in enabledTabs) uiState.selectedTab else enabledTabs.first()
        uiState = buildSyncedState(enabledTabs = enabledTabs, selectedTab = currentTab)

        if (werePermissionsHandled) {
            refreshContacts(ALL_TABS_MASK)
        }
        checkShortcuts()
    }

    override fun onPause() {
        super.onPause()
        val index = uiState.enabledTabs.indexOf(uiState.selectedTab).coerceAtLeast(0)
        config.lastUsedViewPagerPage = index
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!isChangingConfigurations) {
            ContactsDatabase.destroyInstance()
        }
    }

    private fun buildSyncedState(
        enabledTabs: List<MainDestination>,
        selectedTab: MainDestination,
    ): MainUiState = uiState.copy(
        hasContactsPermission = hasPermission(PERMISSION_READ_CONTACTS),
        enabledTabs = enabledTabs,
        selectedTab = selectedTab,
        showContactThumbnails = config.showContactThumbnails,
        showPhoneNumbers = config.showPhoneNumbers,
        formatPhoneNumbers = config.formatPhoneNumbers,
        showDialpadButton = config.showDialpadButton,
        startNameWithSurname = config.startNameWithSurname,
        sorting = config.sorting,
        favoritesViewType = config.viewType,
        favoritesGridColumns = config.contactsGridColumnCount,
        isGooglePlayBuild = resources.getBoolean(org.fossify.commons.R.bool.is_google_play_build),
    )

    private fun buildCallbacks() = MainCallbacks(
        onTabSelected = { dest ->
            uiState = uiState.copy(
                selectedTab = dest,
                selectedContactIds = emptySet(),
                selectedGroupIds = emptySet(),
            )
        },
        onSearchQueryChanged = { query ->
            uiState = uiState.copy(searchQuery = query)
        },
        onContactClick = { contact -> handleGenericContactClick(contact) },
        onContactAvatarClick = { contact -> viewContact(contact) },
        onToggleContactSelection = { contactId ->
            val next = uiState.selectedContactIds.toMutableSet()
            if (!next.add(contactId)) next.remove(contactId)
            uiState = uiState.copy(selectedContactIds = next)
        },
        onSelectAllContacts = {
            val currentList = if (uiState.selectedTab == MainDestination.Favorites) uiState.favorites else uiState.contacts
            val allIds = currentList.map { it.id }.toSet()
            val next = if (uiState.selectedContactIds.size == allIds.size) emptySet() else allIds
            uiState = uiState.copy(selectedContactIds = next)
        },
        onClearSelection = {
            uiState = uiState.copy(selectedContactIds = emptySet(), selectedGroupIds = emptySet())
        },
        onGroupClick = { group ->
            hideKeyboard()
            Intent(this, GroupContactsActivity::class.java).apply {
                putExtra(GROUP, group)
                startActivity(this)
            }
        },
        onToggleGroupSelection = { groupId ->
            val next = uiState.selectedGroupIds.toMutableSet()
            if (!next.add(groupId)) next.remove(groupId)
            uiState = uiState.copy(selectedGroupIds = next)
        },
        onSelectAllGroups = {
            val allIds = uiState.groups.mapNotNull { it.id }.toSet()
            val next = if (uiState.selectedGroupIds.size == allIds.size) emptySet() else allIds
            uiState = uiState.copy(selectedGroupIds = next)
        },
        onFabClick = {
            hideKeyboard()
            when (uiState.selectedTab) {
                MainDestination.Contacts -> startActivity(Intent(this, EditContactActivity::class.java))
                MainDestination.Favorites -> showAddFavoritesDialog = true
                MainDestination.Groups -> showCreateGroupDialog = true
            }
        },
        onDialpadClick = { launchDialpad() },
        onSortClick = { showSortDialog = true },
        onFilterClick = { isFilterDialogOpen = true },
        onViewTypeClick = { showViewTypeDialog = true },
        onColumnCountClick = { showColumnCountDialog = true },
        onSettingsClick = { launchSettings() },
        onAboutClick = { launchAbout() },
        onMoreAppsClick = { launchMoreAppsFromUsIntent() },
        onRequestPermissionClick = { checkContactPermissions() },
        onSelectionEdit = { contact ->
            clearSelection()
            editContact(contact, config.mergeDuplicateContacts)
        },
        onSelectionToggleFavorite = { contacts, add ->
            clearSelection()
            ensureBackgroundThread {
                val helper = ContactsHelper(this)
                if (add) helper.addFavorites(ArrayList(contacts)) else helper.removeFavorites(ArrayList(contacts))
                refreshContacts(ALL_TABS_MASK)
            }
        },
        onSelectionAddToGroup = { contacts ->
            ContactsHelper(this).getStoredGroups { groups ->
                runOnUiThread {
                    availableGroupsForPicker = groups
                    addToGroupContactsTarget = contacts
                }
            }
        },
        onSelectionShare = { contacts ->
            clearSelection()
            shareContacts(ArrayList(contacts))
        },
        onSelectionSms = { contacts ->
            clearSelection()
            sendSMSToContacts(ArrayList(contacts))
        },
        onSelectionEmail = { contacts ->
            clearSelection()
            sendEmailToContacts(ArrayList(contacts))
        },
        onSelectionPinShortcut = { contact ->
            clearSelection()
            createPinnedShortcut(contact)
        },
        onSelectionDeleteContacts = { contacts ->
            deleteContactsTarget = contacts
        },
        onSelectionRenameGroup = { group ->
            renameGroupTarget = group
        },
        onSelectionDeleteGroups = { groups ->
            deleteGroupsTarget = groups
        },
    )

    @androidx.compose.runtime.Composable
    private fun RenderDialogs() {
        if (showSortDialog) {
            ExpressiveSortDialog(
                showCustomSorting = uiState.selectedTab == MainDestination.Favorites,
                onConfirmed = {
                    uiState = uiState.copy(sorting = config.sorting)
                    refreshContacts(ALL_TABS_MASK)
                },
                onDismiss = { showSortDialog = false },
            )
        }

        if (isFilterDialogOpen) {
            ExpressiveFilterSourcesDialog(
                onConfirmed = { refreshContacts(ALL_TABS_MASK) },
                onDismiss = { isFilterDialogOpen = false },
            )
        }

        if (showViewTypeDialog) {
            val options = listOf(
                RadioOption(VIEW_TYPE_LIST, stringResource(org.fossify.commons.R.string.list_view)),
                RadioOption(VIEW_TYPE_GRID, stringResource(org.fossify.commons.R.string.grid)),
            )
            ExpressiveRadioDialog(
                title = stringResource(org.fossify.commons.R.string.change_view_type),
                options = options,
                selectedValue = config.viewType,
                onSelect = { viewType ->
                    config.viewType = viewType
                    uiState = uiState.copy(favoritesViewType = viewType)
                },
                onDismiss = { showViewTypeDialog = false },
            )
        }

        if (showColumnCountDialog) {
            val options = (1..CONTACTS_GRID_MAX_COLUMNS_COUNT).map { count ->
                RadioOption(
                    value = count,
                    label = resources.getQuantityString(org.fossify.commons.R.plurals.column_counts, count, count),
                )
            }
            ExpressiveRadioDialog(
                title = stringResource(org.fossify.commons.R.string.column_count),
                options = options,
                selectedValue = config.contactsGridColumnCount,
                onSelect = { count ->
                    config.contactsGridColumnCount = count
                    uiState = uiState.copy(favoritesGridColumns = count)
                },
                onDismiss = { showColumnCountDialog = false },
            )
        }

        if (showAddFavoritesDialog) {
            val currentFavIds = uiState.favorites.map { it.id }.toSet()
            ExpressiveSelectContactsDialog(
                title = stringResource(org.fossify.commons.R.string.add_favorites),
                allContacts = allRawContacts,
                initiallySelectedIds = currentFavIds,
                onConfirm = { added, removed ->
                    ensureBackgroundThread {
                        ContactsHelper(this).apply {
                            if (added.isNotEmpty()) addFavorites(added)
                            if (removed.isNotEmpty()) removeFavorites(removed)
                        }
                        refreshContacts(ALL_TABS_MASK)
                    }
                },
                onDismiss = { showAddFavoritesDialog = false },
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
                    startCreateGroupFlow(name)
                },
                onDismiss = { showCreateGroupDialog = false },
            )
        }

        pendingGroupAccountPick?.let { (name, sources) ->
            val options = sources.mapIndexed { index, src ->
                RadioOption(index, src.publicName.ifBlank { getString(R.string.phone_storage) })
            }
            ExpressiveRadioDialog(
                title = stringResource(R.string.create_group_under_account),
                options = options,
                selectedValue = null,
                onSelect = { idx ->
                    val chosen = sources[idx]
                    pendingGroupAccountPick = null
                    createGroupUnderSource(name, chosen)
                },
                onDismiss = { pendingGroupAccountPick = null },
            )
        }

        renameGroupTarget?.let { group ->
            ExpressiveTextInputDialog(
                title = stringResource(org.fossify.commons.R.string.rename),
                label = stringResource(org.fossify.commons.R.string.title),
                initialValue = group.title,
                confirmLabel = stringResource(org.fossify.commons.R.string.ok),
                onConfirm = { newTitle ->
                    renameGroupTarget = null
                    clearSelection()
                    ensureBackgroundThread {
                        val updated = group.copy(title = newTitle)
                        if (updated.isPrivateSecretGroup()) {
                            groupsDB.insertOrUpdate(updated)
                        } else {
                            ContactsHelper(this).renameGroup(updated)
                        }
                        refreshContacts(TAB_GROUPS)
                    }
                },
                onDismiss = { renameGroupTarget = null },
            )
        }

        addToGroupContactsTarget?.let { contacts ->
            val newGroupKey = -1L
            val options = availableGroupsForPicker.mapNotNull { g ->
                g.id?.let { RadioOption(it, g.title) }
            } + RadioOption(newGroupKey, stringResource(R.string.create_new_group))

            ExpressiveRadioDialog(
                title = stringResource(R.string.add_to_group),
                options = options,
                selectedValue = null,
                onSelect = { chosenId ->
                    addToGroupContactsTarget = null
                    clearSelection()
                    if (chosenId == newGroupKey) {
                        showCreateGroupDialog = true
                    } else {
                        ensureBackgroundThread {
                            addContactsToGroup(ArrayList(contacts), chosenId)
                            refreshContacts(TAB_GROUPS)
                        }
                    }
                },
                onDismiss = { addToGroupContactsTarget = null },
            )
        }

        deleteContactsTarget?.let { contacts ->
            val itemsText = if (contacts.size == 1) {
                "\"${contacts.first().getNameToDisplay()}\""
            } else {
                resources.getQuantityString(org.fossify.commons.R.plurals.delete_contacts, contacts.size, contacts.size)
            }
            val message = String.format(getString(org.fossify.commons.R.string.deletion_confirmation), itemsText)
            ExpressiveConfirmationDialog(
                title = stringResource(org.fossify.commons.R.string.delete),
                message = message,
                confirmLabel = stringResource(org.fossify.commons.R.string.delete),
                icon = Icons.Rounded.Delete,
                isDestructive = true,
                onConfirm = {
                    deleteContactsTarget = null
                    clearSelection()
                    deleteContacts(contacts)
                },
                onDismiss = { deleteContactsTarget = null },
            )
        }

        deleteGroupsTarget?.let { groups ->
            val itemsText = if (groups.size == 1) {
                "\"${groups.first().title}\""
            } else {
                resources.getQuantityString(R.plurals.delete_groups, groups.size, groups.size)
            }
            val message = String.format(getString(org.fossify.commons.R.string.deletion_confirmation), itemsText)
            ExpressiveConfirmationDialog(
                title = stringResource(org.fossify.commons.R.string.delete),
                message = message,
                confirmLabel = stringResource(org.fossify.commons.R.string.delete),
                icon = Icons.Rounded.Delete,
                isDestructive = true,
                onConfirm = {
                    deleteGroupsTarget = null
                    clearSelection()
                    deleteGroups(groups)
                },
                onDismiss = { deleteGroupsTarget = null },
            )
        }
    }

    private fun clearSelection() {
        uiState = uiState.copy(selectedContactIds = emptySet(), selectedGroupIds = emptySet())
    }

    private fun startCreateGroupFlow(name: String) {
        ContactsHelper(this).getContactSources { sources ->
            val mapped = sources.map { ContactSource(it.name, it.type, it.publicName) }
            runOnUiThread {
                if (mapped.size <= 1) {
                    mapped.firstOrNull()?.let { createGroupUnderSource(name, it) }
                } else {
                    pendingGroupAccountPick = name to mapped
                }
            }
        }
    }

    private fun createGroupUnderSource(name: String, source: ContactSource) {
        ensureBackgroundThread {
            ContactsHelper(this).createNewGroup(name, source.name, source.type)
            refreshContacts(TAB_GROUPS)
        }
    }

    private fun deleteContacts(contactsToRemove: List<Contact>) {
        ContactsHelper(this).getContacts(true) { allContacts ->
            ensureBackgroundThread {
                val expanded = contactsToRemove.flatMap { target ->
                    allContacts.filter {
                        (config.mergeDuplicateContacts || it.id == target.id) &&
                            it.getHashToCompare() == target.getHashToCompare()
                    }
                }
                ContactsHelper(this).deleteContacts(ArrayList(expanded))
                refreshContacts(ALL_TABS_MASK)
            }
        }
    }

    private fun deleteGroups(groupsToRemove: List<Group>) {
        ensureBackgroundThread {
            groupsToRemove.forEach { group ->
                val id = group.id ?: return@forEach
                if (group.isPrivateSecretGroup()) {
                    groupsDB.deleteGroupId(id)
                } else {
                    ContactsHelper(this).deleteGroup(id)
                }
            }
            refreshContacts(TAB_GROUPS)
        }
    }

    private fun checkContactPermissions() {
        handlePermission(PERMISSION_READ_CONTACTS) { granted ->
            werePermissionsHandled = true
            uiState = uiState.copy(hasContactsPermission = granted)
            if (granted) {
                handlePermission(PERMISSION_WRITE_CONTACTS) {
                    handlePermission(PERMISSION_GET_ACCOUNTS) {
                        refreshContacts(ALL_TABS_MASK)
                        handleExternalIntent()
                    }
                }
            } else {
                refreshContacts(ALL_TABS_MASK)
                handleExternalIntent()
            }
        }
    }

    private fun handleExternalIntent() {
        @Suppress("DEPRECATION")
        val uri = when (intent?.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> intent.getParcelableExtra(Intent.EXTRA_STREAM)
            else -> null
        }

        if (uri != null) {
            tryImportContactsFromFile(uri) { success ->
                if (success) {
                    runOnUiThread { refreshContacts(ALL_TABS_MASK) }
                }
            }
            intent.action = null
        }
    }

    override fun refreshContacts(refreshTabsMask: Int) {
        if (isDestroyed || isFinishing || isGettingContacts) return
        isGettingContacts = true

        ContactsHelper(this).getContacts { contacts ->
            isGettingContacts = false
            if (isDestroyed || isFinishing) return@getContacts

            if (config.lastUsedContactSource.isEmpty()) {
                val grouped = contacts.groupBy { it.source }.maxWithOrNull(compareBy { it.value.size })
                config.lastUsedContactSource = grouped?.key ?: ""
            }

            allRawContacts = contacts
            val visibleSources = getVisibleContactSources()
            val visibleContacts = contacts.filter { visibleSources.contains(it.source) }
            val rawFavorites = visibleContacts.filter { it.starred == 1 }
            val orderedFavorites = if (config.isCustomOrderSelected) {
                sortFavoritesCustom(rawFavorites)
            } else {
                rawFavorites
            }

            ContactsHelper(this).getStoredGroups { storedGroups ->
                val groupsCopy = storedGroups.map { it.copy(contactsCount = 0) }
                contacts.forEach { contact ->
                    contact.groups.forEach { group ->
                        groupsCopy.firstOrNull { it.id == group.id }?.addContact()
                    }
                }
                val sortedGroups = groupsCopy.sortedBy { it.title.lowercase(Locale.getDefault()) }

                runOnUiThread {
                    if (!isDestroyed && !isFinishing) {
                        uiState = uiState.copy(
                            isLoading = false,
                            contacts = visibleContacts,
                            favorites = orderedFavorites,
                            groups = sortedGroups,
                        )
                    }
                }
            }
        }
    }

    private fun sortFavoritesCustom(favorites: List<Contact>): List<Contact> {
        val orderJson = config.favoritesContactsOrder
        if (orderJson.isEmpty()) return favorites
        val orderList = Converters().jsonToStringList(orderJson)
        val map = orderList.withIndex().associate { it.value to it.index }
        return favorites.sortedBy { map[it.id.toString()] ?: Int.MAX_VALUE }
    }

    fun showFilterDialog() {
        isFilterDialogOpen = true
    }

    override fun contactClicked(contact: Contact) {
        handleGenericContactClick(contact)
    }

    private fun computeEnabledTabs(): List<MainDestination> {
        val mask = config.showTabs
        val list = MainDestination.entries.filter { mask and it.tabFlag != 0 }
        return list.ifEmpty { MainDestination.entries }
    }

    private fun computeDefaultTab(enabledTabs: List<MainDestination>): MainDestination {
        return when (config.defaultTab) {
            TAB_LAST_USED -> enabledTabs.getOrElse(config.lastUsedViewPagerPage) { enabledTabs.first() }
            TAB_CONTACTS -> enabledTabs.firstOrNull { it == MainDestination.Contacts } ?: enabledTabs.first()
            TAB_FAVORITES -> enabledTabs.firstOrNull { it == MainDestination.Favorites } ?: enabledTabs.first()
            TAB_GROUPS -> enabledTabs.firstOrNull { it == MainDestination.Groups } ?: enabledTabs.first()
            else -> enabledTabs.first()
        }
    }

    private fun launchDialpad() {
        hideKeyboard()
        Intent(Intent.ACTION_DIAL).apply {
            try {
                startActivity(this)
            } catch (_: ActivityNotFoundException) {
                toast(org.fossify.commons.R.string.no_app_found)
            } catch (e: Exception) {
                showErrorToast(e)
            }
        }
    }

    private fun launchSettings() {
        hideKeyboard()
        startActivity(Intent(applicationContext, SettingsActivity::class.java))
    }

    private fun launchAbout() {
        val licenses = LICENSE_JODA or LICENSE_GLIDE or LICENSE_GSON or
            LICENSE_INDICATOR_FAST_SCROLL or LICENSE_AUTOFITTEXTVIEW
        val faqItems = arrayListOf(
            FAQItem(R.string.faq_1_title, R.string.faq_1_text),
            FAQItem(org.fossify.commons.R.string.faq_9_title_commons, org.fossify.commons.R.string.faq_9_text_commons),
        )
        if (resources.getBoolean(org.fossify.commons.R.bool.is_google_play_build)) {
            faqItems.add(FAQItem(org.fossify.commons.R.string.faq_2_title_commons, org.fossify.commons.R.string.faq_2_text_commons))
            faqItems.add(FAQItem(org.fossify.commons.R.string.faq_6_title_commons, org.fossify.commons.R.string.faq_6_text_commons))
            faqItems.add(FAQItem(org.fossify.commons.R.string.faq_7_title_commons, org.fossify.commons.R.string.faq_7_text_commons))
        }
        startAboutActivity(R.string.app_name, licenses, BuildConfig.VERSION_NAME, faqItems, true)
    }

    @SuppressLint("NewApi")
    private fun checkShortcuts() {
        val appIconColor = config.appIconColor
        if (config.lastHandledShortcutColor != appIconColor) {
            val createNewContact = getCreateNewContactShortcut(appIconColor)
            try {
                shortcutManager.dynamicShortcuts = listOf(createNewContact)
                config.lastHandledShortcutColor = appIconColor
            } catch (_: Exception) {
            }
        }
    }

    @SuppressLint("NewApi", "UseCompatLoadingForDrawables")
    private fun getCreateNewContactShortcut(appIconColor: Int): ShortcutInfo {
        val newEvent = getString(org.fossify.commons.R.string.create_new_contact)
        val drawable = resources.getDrawable(org.fossify.commons.R.drawable.shortcut_plus, theme)
        (drawable as LayerDrawable)
            .findDrawableByLayerId(org.fossify.commons.R.id.shortcut_plus_background)
            .applyColorFilter(appIconColor)
        val bmp = drawable.convertToBitmap()
        val intent = Intent(this, EditContactActivity::class.java).apply { action = Intent.ACTION_VIEW }
        return ShortcutInfo.Builder(this, "create_new_contact")
            .setShortLabel(newEvent)
            .setLongLabel(newEvent)
            .setIcon(Icon.createWithBitmap(bmp))
            .setIntent(intent)
            .build()
    }

    @SuppressLint("NewApi", "UseCompatLoadingForDrawables")
    private fun createPinnedShortcut(contact: Contact) {
        val manager = getSystemService(ShortcutManager::class.java) ?: return
        if (!manager.isRequestPinShortcutSupported) return

        val drawable = resources.getDrawable(R.drawable.shortcut_contact, theme).mutate()
        loadShortcutDrawable(contact, drawable) {
            val intent = Intent(this, ViewContactActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                putExtra(CONTACT_ID, contact.id)
                putExtra(IS_PRIVATE, contact.isPrivate())
                flags = flags or Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NO_HISTORY
            }
            val shortcut = ShortcutInfo.Builder(this, contact.hashCode().toString())
                .setShortLabel(contact.getNameToDisplay())
                .setIcon(Icon.createWithBitmap(drawable.convertToBitmap()))
                .setIntent(intent)
                .build()
            manager.requestPinShortcut(shortcut, null)
        }
    }

    private fun loadShortcutDrawable(contact: Contact, drawable: Drawable, callback: () -> Unit) {
        (drawable as LayerDrawable)
            .findDrawableByLayerId(R.id.shortcut_contact_background)
            .applyColorFilter(config.appIconColor)
        val placeholder = BitmapDrawable(resources, SimpleContactsHelper(this).getContactLetterIcon(contact.getNameToDisplay()))
        if (contact.photoUri.isEmpty() && contact.photo == null) {
            drawable.setDrawableByLayerId(R.id.shortcut_contact_image, placeholder)
            callback()
        } else {
            ensureBackgroundThread {
                val options = RequestOptions()
                    .signature(ObjectKey(contact.getSignatureKey()))
                    .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                    .error(placeholder)
                val size = resources.getDimension(org.fossify.commons.R.dimen.shortcut_size).toInt()
                val item: Any? = contact.photoUri.ifEmpty { contact.photo }
                try {
                    val bmp = Glide.with(this).asDrawable().load(item)
                        .apply(options).apply(RequestOptions.circleCropTransform())
                        .into(size, size).get()
                    drawable.setDrawableByLayerId(R.id.shortcut_contact_image, bmp)
                } catch (_: Exception) {
                }
                runOnUiThread { callback() }
            }
        }
    }

    private fun checkWhatsNewDialog() {
        checkWhatsNew(arrayListOf<Release>(), BuildConfig.VERSION_CODE)
    }
}
