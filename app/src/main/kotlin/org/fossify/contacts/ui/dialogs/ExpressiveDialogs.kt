package org.fossify.contacts.ui.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.fossify.commons.extensions.getVisibleContactSources
import org.fossify.commons.helpers.ContactsHelper
import org.fossify.commons.helpers.SHOW_ADDRESSES_FIELD
import org.fossify.commons.helpers.SHOW_CONTACT_SOURCE_FIELD
import org.fossify.commons.helpers.SHOW_EMAILS_FIELD
import org.fossify.commons.helpers.SHOW_EVENTS_FIELD
import org.fossify.commons.helpers.SHOW_FIRST_NAME_FIELD
import org.fossify.commons.helpers.SHOW_GROUPS_FIELD
import org.fossify.commons.helpers.SHOW_IMS_FIELD
import org.fossify.commons.helpers.SHOW_MIDDLE_NAME_FIELD
import org.fossify.commons.helpers.SHOW_NICKNAME_FIELD
import org.fossify.commons.helpers.SHOW_NOTES_FIELD
import org.fossify.commons.helpers.SHOW_ORGANIZATION_FIELD
import org.fossify.commons.helpers.SHOW_PHONE_NUMBERS_FIELD
import org.fossify.commons.helpers.SHOW_PREFIX_FIELD
import org.fossify.commons.helpers.SHOW_RINGTONE_FIELD
import org.fossify.commons.helpers.SHOW_STRUCTURED_ADDRESSES_FIELD
import org.fossify.commons.helpers.SHOW_SUFFIX_FIELD
import org.fossify.commons.helpers.SHOW_SURNAME_FIELD
import org.fossify.commons.helpers.SHOW_WEBSITES_FIELD
import org.fossify.commons.helpers.SMT_PRIVATE
import org.fossify.commons.helpers.SORT_BY_CUSTOM
import org.fossify.commons.helpers.SORT_BY_DATE_CREATED
import org.fossify.commons.helpers.SORT_BY_FIRST_NAME
import org.fossify.commons.helpers.SORT_BY_FULL_NAME
import org.fossify.commons.helpers.SORT_BY_MIDDLE_NAME
import org.fossify.commons.helpers.SORT_BY_SURNAME
import org.fossify.commons.helpers.SORT_DESCENDING
import org.fossify.commons.helpers.TAB_CONTACTS
import org.fossify.commons.helpers.TAB_FAVORITES
import org.fossify.commons.helpers.TAB_GROUPS
import org.fossify.commons.models.contacts.Contact
import org.fossify.commons.models.contacts.ContactSource
import org.fossify.commons.models.contacts.Group
import org.fossify.commons.models.contacts.SocialAction
import org.fossify.contacts.R
import org.fossify.contacts.extensions.config
import org.fossify.contacts.helpers.ALL_TABS_MASK
import org.fossify.contacts.ui.components.ContactAvatar
import org.fossify.contacts.ui.components.ExpressiveDockedSearchBar
import org.fossify.contacts.ui.components.ExpressiveLoadingState

@Composable
fun ExpressiveConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = stringResource(org.fossify.commons.R.string.cancel),
    icon: ImageVector? = null,
    isDestructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = icon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
        },
        title = { Text(text = title, style = MaterialTheme.typography.headlineSmall) },
        text = { Text(text = message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = CircleShape,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel)
            }
        },
    )
}

data class RadioOption<T>(
    val value: T,
    val label: String,
    val supportingText: String? = null,
)

@Composable
fun <T> ExpressiveRadioDialog(
    title: String,
    options: List<RadioOption<T>>,
    selectedValue: T?,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(options) { option ->
                    val isSelected = option.value == selectedValue
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.RadioButton) {
                                onSelect(option.value)
                                onDismiss()
                            },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = isSelected, onClick = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                if (!option.supportingText.isNullOrBlank()) {
                                    Text(
                                        text = option.supportingText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
        },
    )
}

@Composable
fun ExpressiveTextInputDialog(
    title: String,
    label: String,
    initialValue: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember(initialValue) { mutableStateOf(initialValue) }
    var showError by remember { mutableStateOf(false) }

    fun submit() {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            showError = true
        } else {
            onConfirm(trimmed)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    if (showError) showError = false
                },
                label = { Text(label) },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text(stringResource(org.fossify.commons.R.string.empty_name)) }
                } else {
                    null
                },
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(onClick = ::submit, shape = CircleShape) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveSortDialog(
    showCustomSorting: Boolean,
    onConfirmed: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val config = context.config
    val initialSorting = if (showCustomSorting && config.isCustomOrderSelected) SORT_BY_CUSTOM else config.sorting
    val initialField = when {
        initialSorting and SORT_BY_FIRST_NAME != 0 -> SORT_BY_FIRST_NAME
        initialSorting and SORT_BY_MIDDLE_NAME != 0 -> SORT_BY_MIDDLE_NAME
        initialSorting and SORT_BY_SURNAME != 0 -> SORT_BY_SURNAME
        initialSorting and SORT_BY_FULL_NAME != 0 -> SORT_BY_FULL_NAME
        initialSorting and SORT_BY_CUSTOM != 0 -> SORT_BY_CUSTOM
        else -> SORT_BY_DATE_CREATED
    }
    var selectedField by remember { mutableIntStateOf(initialField) }
    var isDescending by remember { mutableStateOf(initialSorting and SORT_DESCENDING != 0) }

    val sortFields = buildList {
        add(SORT_BY_FIRST_NAME to stringResource(org.fossify.commons.R.string.first_name))
        add(SORT_BY_MIDDLE_NAME to stringResource(org.fossify.commons.R.string.middle_name))
        add(SORT_BY_SURNAME to stringResource(org.fossify.commons.R.string.surname))
        add(SORT_BY_FULL_NAME to stringResource(org.fossify.commons.R.string.full_name))
        add(SORT_BY_DATE_CREATED to stringResource(org.fossify.commons.R.string.date_created))
        if (showCustomSorting) {
            add(SORT_BY_CUSTOM to stringResource(org.fossify.commons.R.string.custom))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(org.fossify.commons.R.string.sort_by)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                sortFields.forEach { (flag, label) ->
                    val selected = selectedField == flag
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.RadioButton) { selectedField = flag },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = selected, onClick = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                if (selectedField != SORT_BY_CUSTOM) {
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilledTonalToggleButton(
                            checked = !isDescending,
                            onCheckedChange = { if (it) isDescending = false },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 6.dp),
                            )
                            Text(
                                text = stringResource(org.fossify.commons.R.string.ascending),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        FilledTonalToggleButton(
                            checked = isDescending,
                            onCheckedChange = { if (it) isDescending = true },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 6.dp),
                            )
                            Text(
                                text = stringResource(org.fossify.commons.R.string.descending),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                shape = CircleShape,
                onClick = {
                    var sorting = selectedField
                    if (sorting != SORT_BY_CUSTOM && isDescending) {
                        sorting = sorting or SORT_DESCENDING
                    }
                    if (showCustomSorting) {
                        if (sorting == SORT_BY_CUSTOM) {
                            config.isCustomOrderSelected = true
                        } else {
                            config.isCustomOrderSelected = false
                            config.sorting = sorting
                        }
                    } else {
                        config.sorting = sorting
                    }
                    onConfirmed()
                    onDismiss()
                },
            ) {
                Text(stringResource(org.fossify.commons.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
        },
    )
}

@Composable
fun ExpressiveFilterSourcesDialog(
    onConfirmed: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var sources by remember { mutableStateOf<List<ContactSource>>(emptyList()) }
    val selectedKeys = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        ContactsHelper(context).getContactSources { loadedSources ->
            ContactsHelper(context).getContacts(getAll = true) { allContacts ->
                val visible = context.getVisibleContactSources()
                val withCounts = loadedSources.map { src ->
                    val count = allContacts.count { it.source == src.name }
                    src.copy(count = count)
                }
                sources = withCounts
                selectedKeys.clear()
                withCounts.forEach { src ->
                    if (visible.contains(src.name)) {
                        selectedKeys.add(src.getFullIdentifier())
                    }
                }
                isLoading = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(org.fossify.commons.R.string.filter)) },
        text = {
            if (isLoading) {
                ExpressiveLoadingState(modifier = Modifier.height(120.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(sources, key = { it.getFullIdentifier() }) { source ->
                        val key = source.getFullIdentifier()
                        val checked = selectedKeys.contains(key)
                        val title = source.publicName.ifBlank { stringResource(R.string.phone_storage) }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (checked) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(role = Role.Checkbox) {
                                    if (checked) selectedKeys.remove(key) else selectedKeys.add(key)
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(checked = checked, onCheckedChange = null)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = title, style = MaterialTheme.typography.bodyLarge)
                                    if (source.count >= 0) {
                                        Text(
                                            text = source.count.toString(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                shape = CircleShape,
                enabled = !isLoading,
                onClick = {
                    val ignored = sources.filter { !selectedKeys.contains(it.getFullIdentifier()) }.map {
                        if (it.type == SMT_PRIVATE) SMT_PRIVATE else it.getFullIdentifier()
                    }.toHashSet()
                    context.config.ignoredContactSources = ignored
                    onConfirmed()
                    onDismiss()
                },
            ) {
                Text(stringResource(org.fossify.commons.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
        },
    )
}

@Composable
fun ExpressiveVisibleFieldsDialog(
    onConfirmed: (hasChanged: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val initialMask = context.config.showContactFields
    var mask by remember { mutableIntStateOf(initialMask) }

    val fieldItems = listOf(
        SHOW_PREFIX_FIELD to R.string.prefix,
        SHOW_FIRST_NAME_FIELD to org.fossify.commons.R.string.first_name,
        SHOW_MIDDLE_NAME_FIELD to org.fossify.commons.R.string.middle_name,
        SHOW_SURNAME_FIELD to org.fossify.commons.R.string.surname,
        SHOW_SUFFIX_FIELD to R.string.suffix,
        SHOW_NICKNAME_FIELD to R.string.nickname,
        SHOW_PHONE_NUMBERS_FIELD to R.string.phone_numbers,
        SHOW_EMAILS_FIELD to R.string.emails,
        SHOW_ADDRESSES_FIELD to R.string.addresses,
        SHOW_STRUCTURED_ADDRESSES_FIELD to R.string.structured_addresses,
        SHOW_IMS_FIELD to R.string.instant_messaging,
        SHOW_EVENTS_FIELD to R.string.events,
        SHOW_NOTES_FIELD to org.fossify.commons.R.string.notes,
        SHOW_ORGANIZATION_FIELD to R.string.organization,
        SHOW_WEBSITES_FIELD to R.string.websites,
        SHOW_GROUPS_FIELD to R.string.groups,
        SHOW_CONTACT_SOURCE_FIELD to R.string.contact_source,
        SHOW_RINGTONE_FIELD to R.string.ringtone,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.manage_shown_contact_fields)) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(fieldItems) { (flag, labelRes) ->
                    val checked = mask and flag != 0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (checked) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Checkbox) {
                                mask = if (checked) mask and flag.inv() else mask or flag
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = stringResource(labelRes), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                shape = CircleShape,
                onClick = {
                    val changed = context.config.showContactFields != mask
                    context.config.showContactFields = mask
                    onConfirmed(changed)
                    onDismiss()
                },
            ) {
                Text(stringResource(org.fossify.commons.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
        },
    )
}

@Composable
fun ExpressiveVisibleTabsDialog(
    onConfirmed: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var mask by remember { mutableIntStateOf(context.config.showTabs) }

    val tabItems = listOf(
        TAB_CONTACTS to org.fossify.commons.R.string.contacts_tab,
        TAB_FAVORITES to org.fossify.commons.R.string.favorites_tab,
        TAB_GROUPS to org.fossify.commons.R.string.groups_tab,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(org.fossify.commons.R.string.manage_shown_tabs)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tabItems.forEach { (flag, labelRes) ->
                    val checked = mask and flag != 0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (checked) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Checkbox) {
                                mask = if (checked) mask and flag.inv() else mask or flag
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = stringResource(labelRes), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                shape = CircleShape,
                onClick = {
                    context.config.showTabs = if (mask == 0) ALL_TABS_MASK else mask
                    onConfirmed()
                    onDismiss()
                },
            ) {
                Text(stringResource(org.fossify.commons.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
        },
    )
}

@Composable
fun ExpressiveSelectContactsDialog(
    title: String,
    allContacts: List<Contact>,
    initiallySelectedIds: Set<Int>,
    onConfirm: (added: ArrayList<Contact>, removed: ArrayList<Contact>) -> Unit,
    onDismiss: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    val selectedIds = remember(initiallySelectedIds) {
        mutableStateListOf<Int>().apply { addAll(initiallySelectedIds) }
    }

    val filtered = remember(allContacts, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allContacts
        } else {
            allContacts.filter { contact ->
                contact.getNameToDisplay().contains(q, ignoreCase = true) ||
                    contact.phoneNumbers.any { it.value.contains(q, ignoreCase = true) }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExpressiveDockedSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = stringResource(R.string.search_contacts),
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(filtered, key = { it.id }) { contact ->
                        val isSelected = selectedIds.contains(contact.id)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(role = Role.Checkbox) {
                                    if (isSelected) selectedIds.remove(contact.id) else selectedIds.add(contact.id)
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ContactAvatar(
                                    contact = contact,
                                    size = 38.dp,
                                    selected = isSelected,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = contact.getNameToDisplay(),
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Checkbox(checked = isSelected, onCheckedChange = null)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                shape = CircleShape,
                onClick = {
                    val selectedSet = selectedIds.toSet()
                    val added = ArrayList(allContacts.filter { it.id in selectedSet && it.id !in initiallySelectedIds })
                    val removed = ArrayList(allContacts.filter { it.id !in selectedSet && it.id in initiallySelectedIds })
                    onConfirm(added, removed)
                    onDismiss()
                },
            ) {
                Text(stringResource(org.fossify.commons.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
        },
    )
}

@Composable
fun ExpressiveSelectGroupsDialog(
    groups: List<Group>,
    initiallySelected: List<Group>,
    onCreateNewGroupClick: () -> Unit,
    onConfirm: (ArrayList<Group>) -> Unit,
    onDismiss: () -> Unit,
) {
    val selectedIds = remember(initiallySelected) {
        mutableStateListOf<Long>().apply {
            addAll(initiallySelected.mapNotNull { it.id })
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.groups)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(groups.sortedBy { it.title.lowercase() }, key = { it.id ?: 0L }) { group ->
                        val gid = group.id ?: return@items
                        val checked = selectedIds.contains(gid)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (checked) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(role = Role.Checkbox) {
                                    if (checked) selectedIds.remove(gid) else selectedIds.add(gid)
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(checked = checked, onCheckedChange = null)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = group.title, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
                FilledTonalButton(
                    onClick = onCreateNewGroupClick,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.create_new_group))
                }
            }
        },
        confirmButton = {
            Button(
                shape = CircleShape,
                onClick = {
                    val result = ArrayList(groups.filter { it.id in selectedIds })
                    onConfirm(result)
                    onDismiss()
                },
            ) {
                Text(stringResource(org.fossify.commons.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
        },
    )
}

@Composable
fun ExpressiveChooseSocialDialog(
    actions: List<SocialAction>,
    onActionSelected: (SocialAction) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.select_account)) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(actions, key = { it.dataId }) { action ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onActionSelected(action)
                                onDismiss()
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
        },
    )
}
