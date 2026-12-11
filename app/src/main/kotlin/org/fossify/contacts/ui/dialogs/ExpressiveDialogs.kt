package org.fossify.contacts.ui.dialogs

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalToggleButton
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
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
private fun ExpressiveDialogSurface(
    title: String,
    onDismiss: () -> Unit,
    icon: ImageVector? = null,
    isDestructive: Boolean = false,
    content: @Composable () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .semantics { paneTitle = title },
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        modifier = Modifier.semantics { heading() },
                    )
                }
                content()
            }
        }
    }
}

@Composable
private fun ConnectedDialogOptionSurface(
    selected: Boolean,
    first: Boolean,
    last: Boolean,
    onClick: () -> Unit,
    role: Role,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val topCorner by animateDpAsState(
        targetValue = if (selected) 16.dp else if (first) 20.dp else 6.dp,
        animationSpec = motion.fastSpatialSpec(),
        label = "Dialog option top corner",
    )
    val bottomCorner by animateDpAsState(
        targetValue = if (selected) 16.dp else if (last) 20.dp else 6.dp,
        animationSpec = motion.fastSpatialSpec(),
        label = "Dialog option bottom corner",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        animationSpec = motion.fastEffectsSpec(),
        label = "Dialog option container",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurface,
        animationSpec = motion.fastEffectsSpec(),
        label = "Dialog option content",
    )
    val shape = RoundedCornerShape(
        topStart = topCorner.coerceAtLeast(0.dp),
        topEnd = topCorner.coerceAtLeast(0.dp),
        bottomStart = bottomCorner.coerceAtLeast(0.dp),
        bottomEnd = bottomCorner.coerceAtLeast(0.dp),
    )
    Surface(
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (role == Role.RadioButton) {
                    Modifier.selectable(selected = selected, role = role, onClick = onClick)
                } else {
                    Modifier.clickable(role = role, onClick = onClick)
                },
            ),
    ) {
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
    ExpressiveDialogSurface(
        title = title,
        onDismiss = onDismiss,
        icon = icon,
        isDestructive = isDestructive,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = onDismiss) { Text(dismissLabel) }
            Button(
                onClick = onConfirm,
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
        }
    }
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
    trailingContent: (@Composable (T) -> Unit)? = null,
) {
    ExpressiveDialogSurface(title = title, onDismiss = onDismiss) {
        LazyColumn(
            modifier = Modifier
                .heightIn(max = 380.dp)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            itemsIndexed(options) { index, option ->
                val isSelected = option.value == selectedValue
                ConnectedDialogOptionSurface(
                    selected = isSelected,
                    first = index == 0,
                    last = index == options.lastIndex,
                    role = Role.RadioButton,
                    onClick = {
                        onDismiss()
                        onSelect(option.value)
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = isSelected, onClick = null)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            if (!option.supportingText.isNullOrBlank()) {
                                Text(
                                    text = option.supportingText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        trailingContent?.invoke(option.value)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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

    ExpressiveDialogSurface(title = title, onDismiss = onDismiss) {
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
            shape = MaterialTheme.shapes.large,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
            Button(onClick = ::submit) {
                Text(confirmLabel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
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

    ExpressiveDialogSurface(
        title = stringResource(org.fossify.commons.R.string.sort_by),
        onDismiss = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = 380.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                sortFields.forEachIndexed { index, (flag, label) ->
                    val selected = selectedField == flag
                    ConnectedDialogOptionSurface(
                        selected = selected,
                        first = index == 0,
                        last = index == sortFields.lastIndex,
                        role = Role.RadioButton,
                        onClick = { selectedField = flag },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = selected, onClick = null)
                            Text(text = label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            if (selectedField != SORT_BY_CUSTOM) {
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

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
            Button(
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
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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

    ExpressiveDialogSurface(
        title = stringResource(org.fossify.commons.R.string.filter),
        onDismiss = onDismiss,
    ) {
        if (isLoading) {
            ExpressiveLoadingState(modifier = Modifier.height(120.dp))
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                itemsIndexed(sources, key = { _, it -> it.getFullIdentifier() }) { index, source ->
                    val key = source.getFullIdentifier()
                    val checked = selectedKeys.contains(key)
                    val title = source.publicName.ifBlank { stringResource(R.string.phone_storage) }
                    ConnectedDialogOptionSurface(
                        selected = checked,
                        first = index == 0,
                        last = index == sources.lastIndex,
                        role = Role.Checkbox,
                        onClick = {
                            if (checked) selectedKeys.remove(key) else selectedKeys.add(key)
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(modifier = Modifier.width(12.dp))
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

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
            Button(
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
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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

    ExpressiveDialogSurface(
        title = stringResource(R.string.manage_shown_contact_fields),
        onDismiss = onDismiss,
    ) {
        LazyColumn(
            modifier = Modifier.heightIn(max = 400.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            itemsIndexed(fieldItems) { index, (flag, labelRes) ->
                val checked = mask and flag != 0
                ConnectedDialogOptionSurface(
                    selected = checked,
                    first = index == 0,
                    last = index == fieldItems.lastIndex,
                    role = Role.Checkbox,
                    onClick = {
                        mask = if (checked) mask and flag.inv() else mask or flag
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = stringResource(labelRes), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
            Button(
                onClick = {
                    val changed = context.config.showContactFields != mask
                    context.config.showContactFields = mask
                    onConfirmed(changed)
                    onDismiss()
                },
            ) {
                Text(stringResource(org.fossify.commons.R.string.ok))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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

    ExpressiveDialogSurface(
        title = stringResource(org.fossify.commons.R.string.manage_shown_tabs),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            tabItems.forEachIndexed { index, (flag, labelRes) ->
                val checked = mask and flag != 0
                ConnectedDialogOptionSurface(
                    selected = checked,
                    first = index == 0,
                    last = index == tabItems.lastIndex,
                    role = Role.Checkbox,
                    onClick = {
                        mask = if (checked) mask and flag.inv() else mask or flag
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = stringResource(labelRes), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
            Button(
                onClick = {
                    context.config.showTabs = if (mask == 0) ALL_TABS_MASK else mask
                    onConfirmed()
                    onDismiss()
                },
            ) {
                Text(stringResource(org.fossify.commons.R.string.ok))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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

    ExpressiveDialogSurface(title = title, onDismiss = onDismiss) {
        ExpressiveDockedSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = stringResource(R.string.search_contacts),
        )
        LazyColumn(
            modifier = Modifier.heightIn(max = 360.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            itemsIndexed(filtered, key = { _, it -> it.id }) { index, contact ->
                val isSelected = selectedIds.contains(contact.id)
                ConnectedDialogOptionSurface(
                    selected = isSelected,
                    first = index == 0,
                    last = index == filtered.lastIndex,
                    role = Role.Checkbox,
                    onClick = {
                        if (isSelected) selectedIds.remove(contact.id) else selectedIds.add(contact.id)
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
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
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
            Button(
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
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
    val sortedGroups = remember(groups) { groups.sortedBy { it.title.lowercase() } }

    ExpressiveDialogSurface(
        title = stringResource(R.string.groups),
        onDismiss = onDismiss,
    ) {
        LazyColumn(
            modifier = Modifier.heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            itemsIndexed(sortedGroups, key = { _, it -> it.id ?: 0L }) { index, group ->
                val gid = group.id ?: return@itemsIndexed
                val checked = selectedIds.contains(gid)
                ConnectedDialogOptionSurface(
                    selected = checked,
                    first = index == 0,
                    last = index == sortedGroups.lastIndex,
                    role = Role.Checkbox,
                    onClick = {
                        if (checked) selectedIds.remove(gid) else selectedIds.add(gid)
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Spacer(modifier = Modifier.width(12.dp))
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
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(org.fossify.commons.R.string.cancel))
            }
            Button(
                onClick = {
                    val result = ArrayList(groups.filter { it.id in selectedIds })
                    onConfirm(result)
                    onDismiss()
                },
            ) {
                Text(stringResource(org.fossify.commons.R.string.ok))
            }
        }
    }
}

@Composable
fun ExpressiveChooseSocialDialog(
    actions: List<SocialAction>,
    onActionSelected: (SocialAction) -> Unit,
    onDismiss: () -> Unit,
) {
    ExpressiveDialogSurface(
        title = stringResource(R.string.select_account),
        onDismiss = onDismiss,
    ) {
        LazyColumn(
            modifier = Modifier.heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            itemsIndexed(actions, key = { _, it -> it.dataId }) { index, action ->
                ConnectedDialogOptionSurface(
                    selected = false,
                    first = index == 0,
                    last = index == actions.lastIndex,
                    role = Role.Button,
                    onClick = {
                        onActionSelected(action)
                        onDismiss()
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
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
    }
}
