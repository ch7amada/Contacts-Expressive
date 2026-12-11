package org.fossify.contacts.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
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
import org.fossify.commons.models.contacts.Group
import org.fossify.contacts.R
import org.fossify.contacts.ui.components.ContactAvatarContent
import org.fossify.contacts.ui.components.ExpressiveAvatarStyle
import org.fossify.contacts.ui.components.ExpressiveLoadingState
import org.fossify.contacts.ui.components.ExpressiveSectionHeader
import org.fossify.contacts.ui.components.rememberContactPhotoBitmap

data class EditablePhoneItem(
    val id: Long,
    val value: String,
    val type: Int,
    val label: String,
    val typeDisplay: String,
    val normalizedNumber: String = "",
    val isPrimary: Boolean = false,
)

data class EditableTypedItem(
    val id: Long,
    val value: String,
    val type: Int,
    val label: String,
    val typeDisplay: String,
)

data class EditableAddressItem(
    val id: Long,
    val value: String,
    val street: String = "",
    val neighborhood: String = "",
    val city: String = "",
    val postcode: String = "",
    val pobox: String = "",
    val region: String = "",
    val country: String = "",
    val type: Int,
    val label: String,
    val typeDisplay: String,
)

data class EditableEventItem(
    val id: Long,
    val rawDate: String,
    val formattedDate: String,
    val type: Int,
    val typeDisplay: String,
)

data class EditableWebsiteItem(
    val id: Long,
    val value: String,
)

data class EditContactUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isNewContact: Boolean = true,
    val isPrivate: Boolean = false,
    val showFields: Int = 0,
    val photoUri: String = "",
    val photoBitmap: Bitmap? = null,
    val isStarred: Boolean = false,
    val prefix: String = "",
    val firstName: String = "",
    val middleName: String = "",
    val surname: String = "",
    val suffix: String = "",
    val nickname: String = "",
    val company: String = "",
    val jobPosition: String = "",
    val phoneNumbers: List<EditablePhoneItem> = emptyList(),
    val emails: List<EditableTypedItem> = emptyList(),
    val addresses: List<EditableAddressItem> = emptyList(),
    val ims: List<EditableTypedItem> = emptyList(),
    val events: List<EditableEventItem> = emptyList(),
    val websites: List<EditableWebsiteItem> = emptyList(),
    val groups: List<Group> = emptyList(),
    val notes: String = "",
    val ringtoneLabel: String = "",
    val sourceLabel: String = "",
)

data class EditContactCallbacks(
    val onClose: () -> Unit,
    val onSave: () -> Unit,
    val onToggleFavorite: () -> Unit,
    val onChangePhoto: () -> Unit,
    val onShare: () -> Unit,
    val onOpenWith: () -> Unit,
    val onDelete: () -> Unit,
    val onManageFields: () -> Unit,
    val onPrefixChange: (String) -> Unit,
    val onFirstNameChange: (String) -> Unit,
    val onMiddleNameChange: (String) -> Unit,
    val onSurnameChange: (String) -> Unit,
    val onSuffixChange: (String) -> Unit,
    val onNicknameChange: (String) -> Unit,
    val onCompanyChange: (String) -> Unit,
    val onJobPositionChange: (String) -> Unit,
    val onPhoneValueChange: (Long, String) -> Unit,
    val onPhoneTypeClick: (Long) -> Unit,
    val onPhonePrimaryToggle: (Long) -> Unit,
    val onPhoneRemove: (Long) -> Unit,
    val onAddPhone: () -> Unit,
    val onEmailValueChange: (Long, String) -> Unit,
    val onEmailTypeClick: (Long) -> Unit,
    val onEmailRemove: (Long) -> Unit,
    val onAddEmail: () -> Unit,
    val onAddressChange: (Long, EditableAddressItem) -> Unit,
    val onAddressTypeClick: (Long) -> Unit,
    val onAddressRemove: (Long) -> Unit,
    val onAddAddress: () -> Unit,
    val onImValueChange: (Long, String) -> Unit,
    val onImTypeClick: (Long) -> Unit,
    val onImRemove: (Long) -> Unit,
    val onAddIm: () -> Unit,
    val onEventDateClick: (Long) -> Unit,
    val onEventTypeClick: (Long) -> Unit,
    val onEventRemove: (Long) -> Unit,
    val onAddEvent: () -> Unit,
    val onWebsiteChange: (Long, String) -> Unit,
    val onWebsiteRemove: (Long) -> Unit,
    val onAddWebsite: () -> Unit,
    val onSelectGroupsClick: () -> Unit,
    val onRemoveGroup: (Long) -> Unit,
    val onNotesChange: (String) -> Unit,
    val onRingtoneClick: () -> Unit,
    val onSourceClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun EditContactScreen(
    state: EditContactUiState,
    callbacks: EditContactCallbacks,
    modifier: Modifier = Modifier,
) {
    var overflowExpanded by remember { mutableStateOf(false) }

    BackHandler { callbacks.onClose() }

    val displayNamePreview = listOf(state.firstName, state.surname)
        .filter { it.isNotBlank() }
        .joinToString(" ")
        .ifBlank { state.company.ifBlank { "A" } }

    val photoImage by rememberContactPhotoBitmap(
        photoUri = state.photoUri,
        photo = state.photoBitmap,
        cacheKey = "edit_${state.photoUri}_${state.photoBitmap?.generationId ?: 0}",
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(onClick = callbacks.onClose) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(org.fossify.commons.R.string.close),
                        )
                    }
                },
                title = {
                    Text(
                        text = if (state.isNewContact) {
                            stringResource(R.string.new_contact)
                        } else {
                            stringResource(org.fossify.commons.R.string.edit_contact)
                        },
                        style = MaterialTheme.typography.titleLargeEmphasized,
                    )
                },
                actions = {
                    IconButton(onClick = callbacks.onToggleFavorite) {
                        Icon(
                            imageVector = if (state.isStarred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = stringResource(R.string.toggle_favorite),
                            tint = if (state.isStarred) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    Button(
                        onClick = callbacks.onSave,
                        enabled = !state.isSaving,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    ) {
                        Text(stringResource(org.fossify.commons.R.string.save))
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
                                text = { Text(stringResource(R.string.manage_shown_contact_fields)) },
                                leadingIcon = { Icon(Icons.Rounded.Tune, null) },
                                onClick = {
                                    overflowExpanded = false
                                    callbacks.onManageFields()
                                },
                            )
                            if (!state.isNewContact) {
                                DropdownMenuItem(
                                    modifier = itemModifier,
                                    contentPadding = itemPadding,
                                    text = { Text(stringResource(org.fossify.commons.R.string.share)) },
                                    leadingIcon = { Icon(Icons.Rounded.Share, null) },
                                    onClick = {
                                        overflowExpanded = false
                                        callbacks.onShare()
                                    },
                                )
                                if (!state.isPrivate) {
                                    DropdownMenuItem(
                                        modifier = itemModifier,
                                        contentPadding = itemPadding,
                                        text = { Text(stringResource(org.fossify.commons.R.string.open_with)) },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, null) },
                                        onClick = {
                                            overflowExpanded = false
                                            callbacks.onOpenWith()
                                        },
                                    )
                                }
                                DropdownMenuItem(
                                    modifier = itemModifier,
                                    contentPadding = itemPadding,
                                    text = {
                                        Text(
                                            text = stringResource(org.fossify.commons.R.string.delete),
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    onClick = {
                                        overflowExpanded = false
                                        callbacks.onDelete()
                                    },
                                )
                            }
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        if (state.isLoading) {
            ExpressiveLoadingState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
            return@Scaffold
        }

        val showFields = state.showFields
        val fieldShape = RoundedCornerShape(16.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
            // Avatar header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    ContactAvatarContent(
                        name = displayNamePreview,
                        photoBitmap = photoImage,
                        size = 112.dp,
                        style = ExpressiveAvatarStyle.Cookie,
                        onClick = callbacks.onChangePhoto,
                    )
                    Surface(
                        onClick = callbacks.onChangePhoto,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = stringResource(R.string.change_photo),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Name section
            val hasAnyNameField = showFields and (
                SHOW_PREFIX_FIELD or SHOW_FIRST_NAME_FIELD or SHOW_MIDDLE_NAME_FIELD or
                    SHOW_SURNAME_FIELD or SHOW_SUFFIX_FIELD or SHOW_NICKNAME_FIELD
                ) != 0
            if (hasAnyNameField) {
                FormSectionCard(title = stringResource(org.fossify.commons.R.string.name)) {
                    if (showFields and SHOW_PREFIX_FIELD != 0) {
                        OutlinedTextField(
                            value = state.prefix,
                            onValueChange = callbacks.onPrefixChange,
                            label = { Text(stringResource(R.string.prefix)) },
                            singleLine = true,
                            shape = fieldShape,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (showFields and SHOW_FIRST_NAME_FIELD != 0) {
                        OutlinedTextField(
                            value = state.firstName,
                            onValueChange = callbacks.onFirstNameChange,
                            label = { Text(stringResource(org.fossify.commons.R.string.first_name)) },
                            singleLine = true,
                            shape = fieldShape,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (showFields and SHOW_MIDDLE_NAME_FIELD != 0) {
                        OutlinedTextField(
                            value = state.middleName,
                            onValueChange = callbacks.onMiddleNameChange,
                            label = { Text(stringResource(org.fossify.commons.R.string.middle_name)) },
                            singleLine = true,
                            shape = fieldShape,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (showFields and SHOW_SURNAME_FIELD != 0) {
                        OutlinedTextField(
                            value = state.surname,
                            onValueChange = callbacks.onSurnameChange,
                            label = { Text(stringResource(org.fossify.commons.R.string.surname)) },
                            singleLine = true,
                            shape = fieldShape,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (showFields and SHOW_SUFFIX_FIELD != 0) {
                        OutlinedTextField(
                            value = state.suffix,
                            onValueChange = callbacks.onSuffixChange,
                            label = { Text(stringResource(R.string.suffix)) },
                            singleLine = true,
                            shape = fieldShape,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (showFields and SHOW_NICKNAME_FIELD != 0) {
                        OutlinedTextField(
                            value = state.nickname,
                            onValueChange = callbacks.onNicknameChange,
                            label = { Text(stringResource(R.string.nickname)) },
                            singleLine = true,
                            shape = fieldShape,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Phone Numbers
            if (showFields and SHOW_PHONE_NUMBERS_FIELD != 0) {
                FormSectionCard(title = stringResource(R.string.phone_numbers)) {
                    state.phoneNumbers.forEach { phone ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                OutlinedTextField(
                                    value = phone.value,
                                    onValueChange = { callbacks.onPhoneValueChange(phone.id, it) },
                                    label = { Text(stringResource(org.fossify.commons.R.string.number)) },
                                    singleLine = true,
                                    shape = fieldShape,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                        imeAction = ImeAction.Next,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                                if (state.phoneNumbers.size > 1) {
                                    IconButton(onClick = { callbacks.onPhonePrimaryToggle(phone.id) }) {
                                        Icon(
                                            imageVector = if (phone.isPrimary) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                            contentDescription = stringResource(R.string.toggle_favorite),
                                            tint = if (phone.isPrimary) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                    IconButton(onClick = { callbacks.onPhoneRemove(phone.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.RemoveCircleOutline,
                                            contentDescription = stringResource(org.fossify.commons.R.string.remove),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            AssistChip(
                                onClick = { callbacks.onPhoneTypeClick(phone.id) },
                                label = { Text(phone.typeDisplay) },
                                shape = CircleShape,
                            )
                        }
                    }
                    AddFieldButton(
                        label = stringResource(org.fossify.commons.R.string.number),
                        onClick = callbacks.onAddPhone,
                    )
                }
            }

            // Emails
            if (showFields and SHOW_EMAILS_FIELD != 0) {
                FormSectionCard(title = stringResource(R.string.emails)) {
                    state.emails.forEach { email ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                OutlinedTextField(
                                    value = email.value,
                                    onValueChange = { callbacks.onEmailValueChange(email.id, it) },
                                    label = { Text(stringResource(org.fossify.commons.R.string.email)) },
                                    singleLine = true,
                                    shape = fieldShape,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Next,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                                if (state.emails.size > 1) {
                                    IconButton(onClick = { callbacks.onEmailRemove(email.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.RemoveCircleOutline,
                                            contentDescription = stringResource(org.fossify.commons.R.string.remove),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            AssistChip(
                                onClick = { callbacks.onEmailTypeClick(email.id) },
                                label = { Text(email.typeDisplay) },
                                shape = CircleShape,
                            )
                        }
                    }
                    AddFieldButton(
                        label = stringResource(org.fossify.commons.R.string.email),
                        onClick = callbacks.onAddEmail,
                    )
                }
            }

            // Organization
            if (showFields and SHOW_ORGANIZATION_FIELD != 0) {
                FormSectionCard(title = stringResource(R.string.organization)) {
                    OutlinedTextField(
                        value = state.company,
                        onValueChange = callbacks.onCompanyChange,
                        label = { Text(stringResource(R.string.company)) },
                        singleLine = true,
                        shape = fieldShape,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.jobPosition,
                        onValueChange = callbacks.onJobPositionChange,
                        label = { Text(stringResource(R.string.job_position)) },
                        singleLine = true,
                        shape = fieldShape,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Addresses
            if (showFields and SHOW_ADDRESSES_FIELD != 0) {
                val structured = showFields and SHOW_STRUCTURED_ADDRESSES_FIELD != 0
                FormSectionCard(title = stringResource(R.string.addresses)) {
                    state.addresses.forEach { address ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (structured) {
                                OutlinedTextField(
                                    value = address.street,
                                    onValueChange = { callbacks.onAddressChange(address.id, address.copy(street = it)) },
                                    label = { Text(stringResource(R.string.street)) },
                                    singleLine = true,
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = address.neighborhood,
                                    onValueChange = { callbacks.onAddressChange(address.id, address.copy(neighborhood = it)) },
                                    label = { Text(stringResource(R.string.neighborhood)) },
                                    singleLine = true,
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = address.city,
                                        onValueChange = { callbacks.onAddressChange(address.id, address.copy(city = it)) },
                                        label = { Text(stringResource(R.string.city)) },
                                        singleLine = true,
                                        shape = fieldShape,
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedTextField(
                                        value = address.postcode,
                                        onValueChange = { callbacks.onAddressChange(address.id, address.copy(postcode = it)) },
                                        label = { Text(stringResource(R.string.postcode)) },
                                        singleLine = true,
                                        shape = fieldShape,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = address.region,
                                        onValueChange = { callbacks.onAddressChange(address.id, address.copy(region = it)) },
                                        label = { Text(stringResource(R.string.region)) },
                                        singleLine = true,
                                        shape = fieldShape,
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedTextField(
                                        value = address.country,
                                        onValueChange = { callbacks.onAddressChange(address.id, address.copy(country = it)) },
                                        label = { Text(stringResource(R.string.country)) },
                                        singleLine = true,
                                        shape = fieldShape,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                OutlinedTextField(
                                    value = address.pobox,
                                    onValueChange = { callbacks.onAddressChange(address.id, address.copy(pobox = it)) },
                                    label = { Text(stringResource(R.string.pobox)) },
                                    singleLine = true,
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    OutlinedTextField(
                                        value = address.value,
                                        onValueChange = { callbacks.onAddressChange(address.id, address.copy(value = it)) },
                                        label = { Text(stringResource(R.string.address)) },
                                        shape = fieldShape,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (state.addresses.size > 1) {
                                        IconButton(onClick = { callbacks.onAddressRemove(address.id) }) {
                                            Icon(Icons.Rounded.RemoveCircleOutline, stringResource(org.fossify.commons.R.string.remove))
                                        }
                                    }
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AssistChip(
                                    onClick = { callbacks.onAddressTypeClick(address.id) },
                                    label = { Text(address.typeDisplay) },
                                    shape = CircleShape,
                                )
                                if (structured && state.addresses.size > 1) {
                                    IconButton(onClick = { callbacks.onAddressRemove(address.id) }) {
                                        Icon(Icons.Rounded.RemoveCircleOutline, stringResource(org.fossify.commons.R.string.remove))
                                    }
                                }
                            }
                        }
                    }
                    AddFieldButton(
                        label = stringResource(R.string.address),
                        onClick = callbacks.onAddAddress,
                    )
                }
            }

            // Instant Messaging
            if (showFields and SHOW_IMS_FIELD != 0) {
                FormSectionCard(title = stringResource(R.string.instant_messaging)) {
                    state.ims.forEach { im ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                OutlinedTextField(
                                    value = im.value,
                                    onValueChange = { callbacks.onImValueChange(im.id, it) },
                                    label = { Text(stringResource(R.string.instant_messaging)) },
                                    singleLine = true,
                                    shape = fieldShape,
                                    modifier = Modifier.weight(1f),
                                )
                                if (state.ims.size > 1) {
                                    IconButton(onClick = { callbacks.onImRemove(im.id) }) {
                                        Icon(Icons.Rounded.RemoveCircleOutline, stringResource(org.fossify.commons.R.string.remove))
                                    }
                                }
                            }
                            AssistChip(
                                onClick = { callbacks.onImTypeClick(im.id) },
                                label = { Text(im.typeDisplay) },
                                shape = CircleShape,
                            )
                        }
                    }
                    AddFieldButton(
                        label = stringResource(R.string.instant_messaging),
                        onClick = callbacks.onAddIm,
                    )
                }
            }

            // Events
            if (showFields and SHOW_EVENTS_FIELD != 0) {
                FormSectionCard(title = stringResource(R.string.events)) {
                    state.events.forEach { ev ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Surface(
                                shape = fieldShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(fieldShape)
                                    .clickable { callbacks.onEventDateClick(ev.id) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cake,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = ev.formattedDate.ifBlank { stringResource(org.fossify.commons.R.string.unknown) },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (ev.formattedDate.isBlank()) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                    )
                                }
                            }
                            AssistChip(
                                onClick = { callbacks.onEventTypeClick(ev.id) },
                                label = { Text(ev.typeDisplay) },
                                shape = CircleShape,
                            )
                            if (ev.rawDate.isNotEmpty() || state.events.size > 1) {
                                IconButton(onClick = { callbacks.onEventRemove(ev.id) }) {
                                    Icon(Icons.Rounded.RemoveCircleOutline, stringResource(org.fossify.commons.R.string.remove))
                                }
                            }
                        }
                    }
                    AddFieldButton(
                        label = stringResource(R.string.events),
                        onClick = callbacks.onAddEvent,
                    )
                }
            }

            // Websites
            if (showFields and SHOW_WEBSITES_FIELD != 0) {
                FormSectionCard(title = stringResource(R.string.websites)) {
                    state.websites.forEach { site ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedTextField(
                                value = site.value,
                                onValueChange = { callbacks.onWebsiteChange(site.id, it) },
                                label = { Text(stringResource(R.string.websites)) },
                                singleLine = true,
                                shape = fieldShape,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Next,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            if (state.websites.size > 1) {
                                IconButton(onClick = { callbacks.onWebsiteRemove(site.id) }) {
                                    Icon(Icons.Rounded.RemoveCircleOutline, stringResource(org.fossify.commons.R.string.remove))
                                }
                            }
                        }
                    }
                    AddFieldButton(
                        label = stringResource(R.string.websites),
                        onClick = callbacks.onAddWebsite,
                    )
                }
            }

            // Groups
            if (showFields and SHOW_GROUPS_FIELD != 0) {
                FormSectionCard(title = stringResource(R.string.groups)) {
                    if (state.groups.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            state.groups.forEach { group ->
                                InputChip(
                                    selected = true,
                                    onClick = callbacks.onSelectGroupsClick,
                                    label = { Text(group.title) },
                                    leadingIcon = { Icon(Icons.Rounded.Group, null, Modifier.size(18.dp)) },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(org.fossify.commons.R.string.remove),
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { group.id?.let(callbacks.onRemoveGroup) },
                                        )
                                    },
                                    shape = CircleShape,
                                )
                            }
                        }
                    }
                    AddFieldButton(
                        label = stringResource(R.string.groups),
                        onClick = callbacks.onSelectGroupsClick,
                    )
                }
            }

            // Notes
            if (showFields and SHOW_NOTES_FIELD != 0) {
                FormSectionCard(title = stringResource(org.fossify.commons.R.string.notes)) {
                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = callbacks.onNotesChange,
                        label = { Text(stringResource(org.fossify.commons.R.string.notes)) },
                        minLines = 3,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Ringtone & Contact Source
            val showRingtone = showFields and SHOW_RINGTONE_FIELD != 0
            val showSource = showFields and SHOW_CONTACT_SOURCE_FIELD != 0
            if (showRingtone || showSource) {
                val itemCount = (if (showRingtone) 1 else 0) + (if (showSource) 1 else 0)
                var idx = 0
                Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    if (showRingtone) {
                        SegmentedListItem(
                            onClick = callbacks.onRingtoneClick,
                            shapes = ListItemDefaults.segmentedShapes(index = idx++, count = itemCount),
                            colors = ListItemDefaults.segmentedColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                            leadingContent = {
                                Icon(Icons.Rounded.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary)
                            },
                            overlineContent = { Text(stringResource(R.string.ringtone)) },
                            content = { Text(state.ringtoneLabel, style = MaterialTheme.typography.titleMedium) },
                        )
                    }
                    if (showSource) {
                        SegmentedListItem(
                            onClick = callbacks.onSourceClick,
                            shapes = ListItemDefaults.segmentedShapes(index = idx, count = itemCount),
                            colors = ListItemDefaults.segmentedColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                            leadingContent = {
                                Icon(Icons.Rounded.AccountCircle, null, tint = MaterialTheme.colorScheme.primary)
                            },
                            overlineContent = { Text(stringResource(R.string.contact_source)) },
                            content = { Text(state.sourceLabel, style = MaterialTheme.typography.titleMedium) },
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column {
        ExpressiveSectionHeader(title = title)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun AddFieldButton(
    label: String,
    onClick: () -> Unit,
) {
    FilledTonalButton(
        onClick = onClick,
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label)
    }
}
