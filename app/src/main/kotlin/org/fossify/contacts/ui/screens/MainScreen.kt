package org.fossify.contacts.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarArrangement
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.fossify.commons.extensions.formatPhoneNumber
import org.fossify.commons.extensions.normalizePhoneNumber
import org.fossify.commons.extensions.normalizeString
import org.fossify.commons.helpers.SORT_BY_FIRST_NAME
import org.fossify.commons.helpers.SORT_BY_MIDDLE_NAME
import org.fossify.commons.helpers.SORT_BY_SURNAME
import org.fossify.commons.helpers.TAB_CONTACTS
import org.fossify.commons.helpers.TAB_FAVORITES
import org.fossify.commons.helpers.TAB_GROUPS
import org.fossify.commons.helpers.VIEW_TYPE_GRID
import org.fossify.commons.models.contacts.Contact
import org.fossify.commons.models.contacts.Group
import org.fossify.contacts.R
import org.fossify.contacts.ui.components.AlphabetFastScroller
import org.fossify.contacts.ui.components.ContactAvatar
import org.fossify.contacts.ui.components.ExpressiveAvatarStyle
import org.fossify.contacts.ui.components.ExpressiveDockedSearchBar
import org.fossify.contacts.ui.components.ExpressiveEmptyState
import org.fossify.contacts.ui.components.ExpressiveLoadingState
import org.fossify.contacts.ui.components.ExpressiveSectionHeader
import org.fossify.contacts.ui.components.GroupAvatar
import org.fossify.contacts.ui.components.HighlightedText
import java.util.Locale

enum class MainDestination(
    val tabFlag: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Contacts(
        tabFlag = TAB_CONTACTS,
        labelRes = org.fossify.commons.R.string.contacts_tab,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
    ),
    Favorites(
        tabFlag = TAB_FAVORITES,
        labelRes = org.fossify.commons.R.string.favorites_tab,
        selectedIcon = Icons.Rounded.Star,
        unselectedIcon = Icons.Outlined.StarOutline,
    ),
    Groups(
        tabFlag = TAB_GROUPS,
        labelRes = org.fossify.commons.R.string.groups_tab,
        selectedIcon = Icons.Rounded.Group,
        unselectedIcon = Icons.Outlined.Group,
    ),
}

data class MainUiState(
    val isLoading: Boolean = true,
    val hasContactsPermission: Boolean = true,
    val enabledTabs: List<MainDestination> = MainDestination.entries,
    val selectedTab: MainDestination = MainDestination.Contacts,
    val searchQuery: String = "",
    val contacts: List<Contact> = emptyList(),
    val favorites: List<Contact> = emptyList(),
    val groups: List<Group> = emptyList(),
    val selectedContactIds: Set<Int> = emptySet(),
    val selectedGroupIds: Set<Long> = emptySet(),
    val showContactThumbnails: Boolean = true,
    val showPhoneNumbers: Boolean = false,
    val formatPhoneNumbers: Boolean = true,
    val showDialpadButton: Boolean = true,
    val startNameWithSurname: Boolean = false,
    val sorting: Int = SORT_BY_FIRST_NAME,
    val favoritesViewType: Int = 0,
    val favoritesGridColumns: Int = 3,
    val isGooglePlayBuild: Boolean = false,
)

data class MainCallbacks(
    val onTabSelected: (MainDestination) -> Unit,
    val onSearchQueryChanged: (String) -> Unit,
    val onContactClick: (Contact) -> Unit,
    val onContactAvatarClick: (Contact) -> Unit,
    val onToggleContactSelection: (Int) -> Unit,
    val onSelectAllContacts: () -> Unit,
    val onClearSelection: () -> Unit,
    val onGroupClick: (Group) -> Unit,
    val onToggleGroupSelection: (Long) -> Unit,
    val onSelectAllGroups: () -> Unit,
    val onFabClick: () -> Unit,
    val onDialpadClick: () -> Unit,
    val onSortClick: () -> Unit,
    val onFilterClick: () -> Unit,
    val onViewTypeClick: () -> Unit,
    val onColumnCountClick: () -> Unit,
    val onSettingsClick: () -> Unit,
    val onAboutClick: () -> Unit,
    val onMoreAppsClick: () -> Unit,
    val onRequestPermissionClick: () -> Unit,
    val onSelectionEdit: (Contact) -> Unit,
    val onSelectionToggleFavorite: (List<Contact>, Boolean) -> Unit,
    val onSelectionAddToGroup: (List<Contact>) -> Unit,
    val onSelectionShare: (List<Contact>) -> Unit,
    val onSelectionSms: (List<Contact>) -> Unit,
    val onSelectionEmail: (List<Contact>) -> Unit,
    val onSelectionPinShortcut: (Contact) -> Unit,
    val onSelectionDeleteContacts: (List<Contact>) -> Unit,
    val onSelectionRenameGroup: (Group) -> Unit,
    val onSelectionDeleteGroups: (List<Group>) -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MainScreen(
    state: MainUiState,
    callbacks: MainCallbacks,
    modifier: Modifier = Modifier,
) {
    val isSelectingContacts = state.selectedContactIds.isNotEmpty()
    val isSelectingGroups = state.selectedGroupIds.isNotEmpty()
    val isInSelectionMode = isSelectingContacts || isSelectingGroups

    BackHandler(enabled = isInSelectionMode || state.searchQuery.isNotEmpty()) {
        if (isInSelectionMode) {
            callbacks.onClearSelection()
        } else {
            callbacks.onSearchQueryChanged("")
        }
    }

    val filteredContacts = remember(state.contacts, state.searchQuery) {
        filterContactsByQuery(state.contacts, state.searchQuery)
    }
    val filteredFavorites = remember(state.favorites, state.searchQuery) {
        filterContactsByQuery(state.favorites, state.searchQuery)
    }
    val filteredGroups = remember(state.groups, state.searchQuery) {
        val q = state.searchQuery.trim()
        if (q.isEmpty()) state.groups else state.groups.filter { it.title.contains(q, ignoreCase = true) }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val gutter = if (maxWidth < 360.dp) 12.dp else 24.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && state.enabledTabs.size > 1) {
                WideNavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    state.enabledTabs.forEach { dest ->
                        val selected = dest == state.selectedTab
                        WideNavigationRailItem(
                            railExpanded = false,
                            selected = selected,
                            onClick = { callbacks.onTabSelected(dest) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes),
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.surface,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    MainTopHeader(
                        state = state,
                        isInSelectionMode = isInSelectionMode,
                        selectedCount = if (isSelectingGroups) state.selectedGroupIds.size else state.selectedContactIds.size,
                        callbacks = callbacks,
                        gutter = gutter,
                    )
                },
                bottomBar = {
                    if (!useRail && state.enabledTabs.size > 1 && !isInSelectionMode) {
                        MainNavigationDock(state, callbacks.onTabSelected, gutter)
                    }
                },
                floatingActionButton = {
                    val motion = MaterialTheme.motionScheme
                    AnimatedVisibility(
                        visible = !isInSelectionMode,
                        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(end = (gutter - 16.dp).coerceAtLeast(0.dp), bottom = 4.dp),
                        ) {
                            if (state.showDialpadButton) {
                                SmallFloatingActionButton(
                                    onClick = callbacks.onDialpadClick,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Dialpad,
                                        contentDescription = stringResource(R.string.dialpad),
                                    )
                                }
                            }
                            val fabContentDesc = when (state.selectedTab) {
                                MainDestination.Contacts -> stringResource(org.fossify.commons.R.string.create_new_contact)
                                MainDestination.Favorites -> stringResource(org.fossify.commons.R.string.add_favorites)
                                MainDestination.Groups -> stringResource(R.string.create_group)
                            }
                            val fabIcon = when (state.selectedTab) {
                                MainDestination.Contacts -> Icons.Rounded.PersonAdd
                                MainDestination.Favorites -> Icons.Rounded.Star
                                MainDestination.Groups -> Icons.Rounded.GroupAdd
                            }
                            MediumFloatingActionButton(
                                onClick = callbacks.onFabClick,
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                            ) {
                                Icon(
                                    imageVector = fabIcon,
                                    contentDescription = fabContentDesc,
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (state.isLoading) {
                        ExpressiveLoadingState(
                            modifier = Modifier.align(Alignment.Center),
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (!state.hasContactsPermission) {
                                PermissionBanner(onRequestPermission = callbacks.onRequestPermissionClick)
                            }
                            AnimatedContent(
                                targetState = state.selectedTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "mainTabContent",
                                modifier = Modifier.weight(1f),
                            ) { tab ->
                                when (tab) {
                                    MainDestination.Contacts -> ContactsListTab(
                                        contacts = filteredContacts,
                                        state = state,
                                        callbacks = callbacks,
                                    )

                                    MainDestination.Favorites -> FavoritesTab(
                                        favorites = filteredFavorites,
                                        state = state,
                                        callbacks = callbacks,
                                    )

                                    MainDestination.Groups -> GroupsTab(
                                        groups = filteredGroups,
                                        state = state,
                                        callbacks = callbacks,
                                    )
                                }
                            }
                        }
                    }

                    // Expressive Floating Toolbar for contextual multi-select actions
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isInSelectionMode,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 16.dp, start = 16.dp, end = 16.dp),
                    ) {
                        if (isSelectingGroups) {
                            val selectedGroups = state.groups.filter { it.id in state.selectedGroupIds }
                            GroupSelectionToolbar(
                                selectedGroups = selectedGroups,
                                onRename = { selectedGroups.firstOrNull()?.let(callbacks.onSelectionRenameGroup) },
                                onDelete = { callbacks.onSelectionDeleteGroups(selectedGroups) },
                            )
                        } else {
                            val sourceList = if (state.selectedTab == MainDestination.Favorites) state.favorites else state.contacts
                            val selectedContacts = sourceList.filter { it.id in state.selectedContactIds }
                            ContactSelectionToolbar(
                                selectedContacts = selectedContacts,
                                isFavoritesTab = state.selectedTab == MainDestination.Favorites,
                                callbacks = callbacks,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionBanner(onRequestPermission: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        onClick = onRequestPermission,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
                text = stringResource(org.fossify.commons.R.string.no_contacts_permission),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MainNavigationDock(
    state: MainUiState,
    onTabSelected: (MainDestination) -> Unit,
    gutter: Dp,
) {
    val colors = MaterialTheme.colorScheme
    val configuration = LocalConfiguration.current
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val largeText = LocalDensity.current.fontScale > 1.3f
    val insets = WindowInsets.navigationBars.union(WindowInsets.ime).union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(insets)
            .padding(
                horizontal = if (largeText || configuration.screenWidthDp < 360) 8.dp else gutter,
                vertical = if (landscape) 4.dp else 12.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        ShortNavigationBar(
            modifier = Modifier
                .widthIn(max = if (landscape && largeText) 720.dp else 560.dp)
                .fillMaxWidth()
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .border(BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.24f)), CircleShape)
                // Let each item receive its share of the dock width.
                .wrapContentWidth(),
            containerColor = colors.surfaceContainerHighest,
            contentColor = colors.onSurface,
            windowInsets = WindowInsets(0),
            arrangement = ShortNavigationBarArrangement.EqualWeight,
        ) {
            state.enabledTabs.forEach { destination ->
                val selected = destination == state.selectedTab
                val (indicator, onIndicator) = when (destination) {
                    MainDestination.Contacts -> colors.primary to colors.onPrimary
                    MainDestination.Favorites -> colors.secondary to colors.onSecondary
                    MainDestination.Groups -> colors.tertiary to colors.onTertiary
                }
                ShortNavigationBarItem(
                    selected = selected,
                    onClick = { onTabSelected(destination) },
                    icon = {
                        Icon(
                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(destination.labelRes),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 12.sp),
                        )
                    },
                    iconPosition = if (landscape) NavigationItemIconPosition.Start else NavigationItemIconPosition.Top,
                    colors = ShortNavigationBarItemDefaults.colors(
                        selectedIconColor = onIndicator,
                        selectedTextColorTopIconPosition = colors.onSurface,
                        selectedTextColorStartIconPosition = onIndicator,
                        selectedIndicatorColor = indicator,
                        unselectedIconColor = colors.onSurfaceVariant,
                        unselectedTextColor = colors.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MainTopHeader(
    state: MainUiState,
    isInSelectionMode: Boolean,
    selectedCount: Int,
    callbacks: MainCallbacks,
    gutter: Dp,
) {
    val insets = WindowInsets.statusBars.union(WindowInsets.displayCutout)
        .union(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
        .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(insets)
            .padding(horizontal = gutter, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = isInSelectionMode,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "topHeaderMode",
            modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
        ) { selecting ->
            if (selecting) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = callbacks.onClearSelection) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(org.fossify.commons.R.string.cancel),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = selectedCount.toString(),
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                if (state.selectedTab == MainDestination.Groups) {
                                    callbacks.onSelectAllGroups()
                                } else {
                                    callbacks.onSelectAllContacts()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SelectAll,
                                contentDescription = stringResource(org.fossify.commons.R.string.select_all),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            } else if (state.selectedTab == MainDestination.Groups) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExpressiveDockedSearchBar(
                        query = state.searchQuery,
                        onQueryChange = callbacks.onSearchQueryChanged,
                        placeholder = stringResource(R.string.search_groups),
                        modifier = Modifier.weight(1f),
                    )
                    HorizontalFloatingToolbar(
                        expanded = true,
                        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                            toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            toolbarContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        shape = CircleShape,
                        expandedShadowElevation = 2.dp,
                    ) {
                        MainOverflowMenu(state, callbacks)
                    }
                }
            } else {
                ContactListHeader(state, callbacks)
            }
        }
    }
}

@Composable
private fun ContactListHeader(
    state: MainUiState,
    callbacks: MainCallbacks,
) {
    val placeholder = stringResource(
        if (state.selectedTab == MainDestination.Contacts) R.string.search_contacts else R.string.search_favorites,
    )
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = callbacks.onSearchQueryChanged,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = placeholder },
            placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = if (state.searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { callbacks.onSearchQueryChanged("") }) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.clear_search))
                    }
                }
            } else {
                null
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            shape = MaterialTheme.shapes.large,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainerHigh,
                unfocusedContainerColor = colors.surfaceContainerHigh,
                unfocusedBorderColor = colors.outlineVariant,
            ),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val buttonPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                FilledTonalButton(
                    onClick = callbacks.onSortClick,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 8.dp, bottomEnd = 8.dp),
                    contentPadding = buttonPadding,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(org.fossify.commons.R.string.sort_by))
                }
                FilledTonalButton(
                    onClick = callbacks.onFilterClick,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 24.dp, bottomEnd = 24.dp),
                    contentPadding = buttonPadding,
                ) {
                    Icon(Icons.Rounded.FilterList, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(org.fossify.commons.R.string.filter))
                }
            }
            HorizontalFloatingToolbar(
                expanded = true,
                colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                    toolbarContainerColor = colors.surfaceContainerHigh,
                    toolbarContentColor = colors.onSurface,
                ),
                contentPadding = PaddingValues(horizontal = 4.dp),
                shape = CircleShape,
                expandedShadowElevation = 2.dp,
            ) {
                MainOverflowMenu(state, callbacks)
            }
        }
    }
}

@Composable
private fun MainOverflowMenu(
    state: MainUiState,
    callbacks: MainCallbacks,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { menuExpanded = true }) {
            Icon(Icons.Rounded.MoreVert, stringResource(org.fossify.commons.R.string.more_options))
        }
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier.widthIn(min = 200.dp),
            offset = DpOffset(0.dp, 12.dp),
            shape = MaterialTheme.shapes.extraLarge,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            val itemModifier = Modifier.heightIn(min = 56.dp)
            val itemPadding = PaddingValues(horizontal = 20.dp)
            if (!state.showDialpadButton) {
                DropdownMenuItem(
                    modifier = itemModifier,
                    contentPadding = itemPadding,
                    text = { Text(stringResource(R.string.dialpad)) },
                    leadingIcon = { Icon(Icons.Rounded.Dialpad, null) },
                    onClick = {
                        menuExpanded = false
                        callbacks.onDialpadClick()
                    },
                )
            }
            if (state.selectedTab == MainDestination.Favorites) {
                DropdownMenuItem(
                    modifier = itemModifier,
                    contentPadding = itemPadding,
                    text = { Text(stringResource(org.fossify.commons.R.string.change_view_type)) },
                    leadingIcon = {
                        Icon(
                            if (state.favoritesViewType == VIEW_TYPE_GRID) {
                                Icons.Rounded.ViewAgenda
                            } else {
                                Icons.Rounded.GridView
                            },
                            null,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        callbacks.onViewTypeClick()
                    },
                )
                if (state.favoritesViewType == VIEW_TYPE_GRID) {
                    DropdownMenuItem(
                        modifier = itemModifier,
                        contentPadding = itemPadding,
                        text = { Text(stringResource(org.fossify.commons.R.string.column_count)) },
                        leadingIcon = { Icon(Icons.Rounded.ViewColumn, null) },
                        onClick = {
                            menuExpanded = false
                            callbacks.onColumnCountClick()
                        },
                    )
                }
            }
            DropdownMenuItem(
                modifier = itemModifier,
                contentPadding = itemPadding,
                text = { Text(stringResource(org.fossify.commons.R.string.settings)) },
                leadingIcon = { Icon(Icons.Rounded.Settings, null) },
                onClick = {
                    menuExpanded = false
                    callbacks.onSettingsClick()
                },
            )
            if (state.isGooglePlayBuild) {
                DropdownMenuItem(
                    modifier = itemModifier,
                    contentPadding = itemPadding,
                    text = { Text(stringResource(org.fossify.commons.R.string.more_fossify_apps)) },
                    leadingIcon = { Icon(Icons.Rounded.Add, null) },
                    onClick = {
                        menuExpanded = false
                        callbacks.onMoreAppsClick()
                    },
                )
            }
            DropdownMenuItem(
                modifier = itemModifier,
                contentPadding = itemPadding,
                text = { Text(stringResource(org.fossify.commons.R.string.about)) },
                leadingIcon = { Icon(Icons.Rounded.Info, null) },
                onClick = {
                    menuExpanded = false
                    callbacks.onAboutClick()
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ContactsListTab(
    contacts: List<Contact>,
    state: MainUiState,
    callbacks: MainCallbacks,
) {
    if (contacts.isEmpty()) {
        if (state.searchQuery.isNotBlank()) {
            ExpressiveEmptyState(
                icon = Icons.Rounded.SearchOff,
                title = stringResource(org.fossify.commons.R.string.no_contacts_found),
                actionLabel = stringResource(org.fossify.commons.R.string.cancel),
                onAction = { callbacks.onSearchQueryChanged("") },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            ExpressiveEmptyState(
                icon = Icons.Rounded.Person,
                title = stringResource(org.fossify.commons.R.string.no_contacts_found),
                actionLabel = stringResource(org.fossify.commons.R.string.filter),
                onAction = callbacks.onFilterClick,
                modifier = Modifier.fillMaxSize(),
            )
        }
        return
    }

    val grouped = remember(contacts, state.sorting, state.startNameWithSurname) {
        groupContactsByLetter(contacts, state.sorting, state.startNameWithSurname)
    }
    val letters = remember(grouped) { grouped.map { it.first } }
    val letterIndexMap = remember(grouped) {
        buildMap<String, Int> {
            var idx = 0
            grouped.forEach { (letter, list) ->
                put(letter, idx)
                idx += 1 + list.size
            }
        }
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = 24.dp,
                    end = if (letters.size >= 2) 38.dp else 24.dp,
                    top = 4.dp,
                    bottom = 112.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                modifier = Modifier.fillMaxSize(),
            ) {
            grouped.forEach { (letter, groupContacts) ->
                item(key = "header_$letter") {
                    ExpressiveSectionHeader(title = letter, count = groupContacts.size)
                }
                itemsIndexed(
                    items = groupContacts,
                    key = { _, contact -> "contact_${contact.id}_${contact.source}" },
                ) { index, contact ->
                    ContactSegmentedRow(
                        contact = contact,
                        index = index,
                        count = groupContacts.size,
                        selected = contact.id in state.selectedContactIds,
                        isSelectionMode = state.selectedContactIds.isNotEmpty(),
                        query = state.searchQuery,
                        showAvatar = state.showContactThumbnails,
                        showPhoneNumber = state.showPhoneNumbers,
                        formatPhoneNumbers = state.formatPhoneNumbers,
                        onClick = {
                            if (state.selectedContactIds.isNotEmpty()) {
                                callbacks.onToggleContactSelection(contact.id)
                            } else {
                                callbacks.onContactClick(contact)
                            }
                        },
                        onLongClick = { callbacks.onToggleContactSelection(contact.id) },
                        onAvatarClick = {
                            if (state.selectedContactIds.isNotEmpty()) {
                                callbacks.onToggleContactSelection(contact.id)
                            } else {
                                callbacks.onContactAvatarClick(contact)
                            }
                        },
                    )
                }
            }
        }

        AlphabetFastScroller(
            letters = letters,
            onLetterSelected = { letter ->
                val targetIndex = letterIndexMap[letter] ?: return@AlphabetFastScroller
                coroutineScope.launch {
                    listState.scrollToItem(targetIndex)
                }
            },
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(bottom = 64.dp),
        )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
private fun FavoritesTab(
    favorites: List<Contact>,
    state: MainUiState,
    callbacks: MainCallbacks,
) {
    if (favorites.isEmpty()) {
        val isSearch = state.searchQuery.isNotBlank()
        ExpressiveEmptyState(
            icon = if (isSearch) Icons.Rounded.SearchOff else Icons.Rounded.Star,
            title = if (isSearch) {
                stringResource(org.fossify.commons.R.string.no_contacts_found)
            } else {
                stringResource(R.string.no_favorites)
            },
            actionLabel = if (isSearch) {
                stringResource(org.fossify.commons.R.string.cancel)
            } else {
                stringResource(org.fossify.commons.R.string.add_favorites)
            },
            onAction = if (isSearch) {
                { callbacks.onSearchQueryChanged("") }
            } else {
                callbacks.onFabClick
            },
            modifier = Modifier.fillMaxSize(),
        )
        return
    }

    if (state.favoritesViewType == VIEW_TYPE_GRID) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(state.favoritesGridColumns.coerceIn(1, 6)),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 112.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(favorites, key = { "fav_grid_${it.id}" }) { contact ->
                val selected = contact.id in state.selectedContactIds
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .combinedClickable(
                            onClick = {
                                if (state.selectedContactIds.isNotEmpty()) {
                                    callbacks.onToggleContactSelection(contact.id)
                                } else {
                                    callbacks.onContactClick(contact)
                                }
                            },
                            onLongClick = { callbacks.onToggleContactSelection(contact.id) },
                        ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ContactAvatar(
                            contact = contact,
                            size = 64.dp,
                            style = ExpressiveAvatarStyle.Squircle,
                            selected = selected,
                        )
                        HighlightedText(
                            text = contact.getNameToDisplay(),
                            query = state.searchQuery,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (state.showPhoneNumbers) {
                            val number = contact.phoneNumbers.firstOrNull()?.value.orEmpty()
                            if (number.isNotEmpty()) {
                                Text(
                                    text = if (state.formatPhoneNumbers) number.formatPhoneNumber() else number,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(favorites, key = { _, c -> "fav_list_${c.id}" }) { index, contact ->
                ContactSegmentedRow(
                    contact = contact,
                    index = index,
                    count = favorites.size,
                    selected = contact.id in state.selectedContactIds,
                    isSelectionMode = state.selectedContactIds.isNotEmpty(),
                    query = state.searchQuery,
                    showAvatar = state.showContactThumbnails,
                    showPhoneNumber = state.showPhoneNumbers,
                    formatPhoneNumbers = state.formatPhoneNumbers,
                    avatarStyle = ExpressiveAvatarStyle.Cookie,
                    onClick = {
                        if (state.selectedContactIds.isNotEmpty()) {
                            callbacks.onToggleContactSelection(contact.id)
                        } else {
                            callbacks.onContactClick(contact)
                        }
                    },
                    onLongClick = { callbacks.onToggleContactSelection(contact.id) },
                    onAvatarClick = {
                        if (state.selectedContactIds.isNotEmpty()) {
                            callbacks.onToggleContactSelection(contact.id)
                        } else {
                            callbacks.onContactAvatarClick(contact)
                        }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun GroupsTab(
    groups: List<Group>,
    state: MainUiState,
    callbacks: MainCallbacks,
) {
    if (groups.isEmpty()) {
        val isSearch = state.searchQuery.isNotBlank()
        ExpressiveEmptyState(
            icon = if (isSearch) Icons.Rounded.SearchOff else Icons.Rounded.Group,
            title = if (isSearch) {
                stringResource(org.fossify.commons.R.string.no_items_found)
            } else {
                stringResource(R.string.no_group_created)
            },
            actionLabel = if (isSearch) {
                stringResource(org.fossify.commons.R.string.cancel)
            } else {
                stringResource(R.string.create_group)
            },
            onAction = if (isSearch) {
                { callbacks.onSearchQueryChanged("") }
            } else {
                callbacks.onFabClick
            },
            modifier = Modifier.fillMaxSize(),
        )
        return
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
        ) {
        itemsIndexed(groups, key = { _, g -> "group_${g.id}" }) { index, group ->
            val gid = group.id ?: 0L
            val isSelected = gid in state.selectedGroupIds
            SegmentedListItem(
                selected = isSelected,
                onClick = {
                    if (state.selectedGroupIds.isNotEmpty()) {
                        callbacks.onToggleGroupSelection(gid)
                    } else {
                        callbacks.onGroupClick(group)
                    }
                },
                onLongClick = { callbacks.onToggleGroupSelection(gid) },
                shapes = ListItemDefaults.segmentedShapes(index = index, count = groups.size),
                colors = ListItemDefaults.segmentedColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
                leadingContent = if (state.showContactThumbnails) {
                    {
                        GroupAvatar(title = group.title, size = 44.dp, selected = isSelected)
                    }
                } else {
                    null
                },
                trailingContent = {
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                    ) {
                        Text(
                            text = group.contactsCount.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                },
                content = {
                    HighlightedText(
                        text = group.title,
                        query = state.searchQuery,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
            )
        }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ContactSegmentedRow(
    contact: Contact,
    index: Int,
    count: Int,
    selected: Boolean,
    isSelectionMode: Boolean,
    query: String,
    showAvatar: Boolean,
    showPhoneNumber: Boolean,
    formatPhoneNumbers: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    onAvatarClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    avatarStyle: ExpressiveAvatarStyle = ExpressiveAvatarStyle.Circle,
) {
    val fullName = contact.getNameToDisplay()
    val phoneText = if (showPhoneNumber) {
        val numberObj = if (query.isBlank()) {
            contact.phoneNumbers.firstOrNull()
        } else {
            contact.phoneNumbers.firstOrNull { it.value.contains(query, ignoreCase = true) }
                ?: contact.phoneNumbers.firstOrNull()
        }
        val raw = numberObj?.value.orEmpty()
        if (raw.isNotEmpty() && formatPhoneNumbers) raw.formatPhoneNumber() else raw
    } else {
        ""
    }

    SegmentedListItem(
        selected = selected,
        onClick = onClick,
        onLongClick = onLongClick,
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        leadingContent = if (showAvatar) {
            {
                ContactAvatar(
                    contact = contact,
                    size = 44.dp,
                    style = avatarStyle,
                    selected = selected,
                    onClick = if (isSelectionMode) onClick else onAvatarClick,
                )
            }
        } else {
            null
        },
        supportingContent = if (phoneText.isNotEmpty()) {
            {
                HighlightedText(
                    text = phoneText,
                    query = query,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            null
        },
        trailingContent = if (contact.starred == 1 && !selected) {
            {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            null
        },
        modifier = modifier,
        content = {
            HighlightedText(
                text = fullName,
                query = query,
                style = MaterialTheme.typography.titleMedium,
            )
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ContactSelectionToolbar(
    selectedContacts: List<Contact>,
    isFavoritesTab: Boolean,
    callbacks: MainCallbacks,
) {
    var overflowExpanded by remember { mutableStateOf(false) }

    HorizontalFloatingToolbar(
        expanded = true,
        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
    ) {
        if (selectedContacts.size == 1) {
            IconButton(onClick = { callbacks.onSelectionEdit(selectedContacts.first()) }) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(org.fossify.commons.R.string.edit),
                )
            }
        }
        IconButton(onClick = { callbacks.onSelectionToggleFavorite(selectedContacts, !isFavoritesTab) }) {
            Icon(
                imageVector = if (isFavoritesTab) Icons.Rounded.StarOutline else Icons.Rounded.Star,
                contentDescription = if (isFavoritesTab) {
                    stringResource(org.fossify.commons.R.string.remove_from_favorites)
                } else {
                    stringResource(org.fossify.commons.R.string.add_to_favorites)
                },
            )
        }
        IconButton(onClick = { callbacks.onSelectionShare(selectedContacts) }) {
            Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = stringResource(org.fossify.commons.R.string.share),
            )
        }
        IconButton(onClick = { callbacks.onSelectionSms(selectedContacts) }) {
            Icon(
                imageVector = Icons.Rounded.Sms,
                contentDescription = stringResource(R.string.send_sms_to_contacts),
            )
        }
        if (!isFavoritesTab) {
            IconButton(onClick = { callbacks.onSelectionDeleteContacts(selectedContacts) }) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = stringResource(org.fossify.commons.R.string.delete),
                )
            }
        }
        Box {
            IconButton(onClick = { overflowExpanded = true }) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = stringResource(org.fossify.commons.R.string.more_info),
                )
            }
            DropdownMenu(
                expanded = overflowExpanded,
                onDismissRequest = { overflowExpanded = false },
                modifier = Modifier.widthIn(min = 200.dp),
                offset = DpOffset(0.dp, 12.dp),
                shape = MaterialTheme.shapes.extraLarge,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                val itemModifier = Modifier.heightIn(min = 56.dp)
                val itemPadding = PaddingValues(horizontal = 20.dp)
                DropdownMenuItem(
                    modifier = itemModifier,
                    contentPadding = itemPadding,
                    text = { Text(stringResource(R.string.add_to_group)) },
                    leadingIcon = { Icon(Icons.Rounded.GroupAdd, null) },
                    onClick = {
                        overflowExpanded = false
                        callbacks.onSelectionAddToGroup(selectedContacts)
                    },
                )
                DropdownMenuItem(
                    modifier = itemModifier,
                    contentPadding = itemPadding,
                    text = { Text(stringResource(R.string.send_email_to_contacts)) },
                    leadingIcon = { Icon(Icons.Rounded.Email, null) },
                    onClick = {
                        overflowExpanded = false
                        callbacks.onSelectionEmail(selectedContacts)
                    },
                )
                if (selectedContacts.size == 1) {
                    DropdownMenuItem(
                        modifier = itemModifier,
                        contentPadding = itemPadding,
                        text = { Text(stringResource(org.fossify.commons.R.string.create_shortcut)) },
                        leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
                        onClick = {
                            overflowExpanded = false
                            callbacks.onSelectionPinShortcut(selectedContacts.first())
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun GroupSelectionToolbar(
    selectedGroups: List<Group>,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    HorizontalFloatingToolbar(
        expanded = true,
        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
    ) {
        if (selectedGroups.size == 1) {
            IconButton(onClick = onRename) {
                Icon(
                    imageVector = Icons.Rounded.DriveFileRenameOutline,
                    contentDescription = stringResource(org.fossify.commons.R.string.rename),
                )
            }
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = stringResource(org.fossify.commons.R.string.delete),
            )
        }
    }
}

fun filterContactsByQuery(contacts: List<Contact>, query: String): List<Contact> {
    val fixedText = query.trim().replace("\\s+".toRegex(), " ")
    if (fixedText.isEmpty()) return contacts

    val shouldNormalize = fixedText.normalizeString() == fixedText
    val normalizedDigits = fixedText.normalizePhoneNumber()

    fun matchText(value: String): String = if (shouldNormalize) value.normalizeString() else value

    return contacts.filter { contact ->
        matchText(contact.getNameToDisplay()).contains(fixedText, ignoreCase = true) ||
            matchText(contact.nickname).contains(fixedText, ignoreCase = true) ||
            (fixedText.toLongOrNull() != null && contact.phoneNumbers.any {
                normalizedDigits.isNotEmpty() && it.normalizedNumber.contains(normalizedDigits, ignoreCase = true)
            }) ||
            contact.emails.any { it.value.contains(fixedText, ignoreCase = true) } ||
            contact.addresses.any { matchText(it.value).contains(fixedText, ignoreCase = true) } ||
            contact.IMs.any { it.value.contains(fixedText, ignoreCase = true) } ||
            matchText(contact.notes).contains(fixedText, ignoreCase = true) ||
            matchText(contact.organization.company).contains(fixedText, ignoreCase = true) ||
            matchText(contact.organization.jobPosition).contains(fixedText, ignoreCase = true) ||
            contact.websites.any { it.contains(fixedText, ignoreCase = true) }
    }.sortedBy { contact ->
        val display = contact.getNameToDisplay()
        !matchText(display).startsWith(fixedText, ignoreCase = true) &&
            !display.contains(fixedText, ignoreCase = true)
    }
}

fun groupContactsByLetter(
    contacts: List<Contact>,
    sorting: Int,
    startNameWithSurname: Boolean,
): List<Pair<String, List<Contact>>> {
    val linked = LinkedHashMap<String, MutableList<Contact>>()
    contacts.forEach { contact ->
        var name = when {
            contact.isABusinessContact() -> contact.getFullCompany()
            sorting and SORT_BY_SURNAME != 0 && contact.surname.isNotEmpty() -> contact.surname
            sorting and SORT_BY_MIDDLE_NAME != 0 && contact.middleName.isNotEmpty() -> contact.middleName
            sorting and SORT_BY_FIRST_NAME != 0 && contact.firstName.isNotEmpty() -> contact.firstName
            startNameWithSurname -> contact.surname
            else -> contact.firstName
        }
        if (name.isEmpty()) name = contact.getNameToDisplay()
        val rawChar = name.firstOrNull()?.toString().orEmpty().normalizeString().uppercase(Locale.getDefault())
        val letter = if (rawChar.isNotEmpty() && rawChar[0].isLetter()) rawChar else "#"
        linked.getOrPut(letter) { mutableListOf() }.add(contact)
    }
    return linked.entries.map { it.key to it.value }
}
