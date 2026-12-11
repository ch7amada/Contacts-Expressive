package org.fossify.contacts.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import org.fossify.commons.models.contacts.Contact
import org.fossify.commons.models.contacts.Group
import org.fossify.contacts.R
import org.fossify.contacts.ui.components.ContactAvatarContent
import org.fossify.contacts.ui.components.ExpressiveAvatarStyle
import org.fossify.contacts.ui.components.ExpressiveLoadingState
import org.fossify.contacts.ui.components.ExpressiveSectionHeader
import org.fossify.contacts.ui.components.rememberContactPhotoBitmap
import org.fossify.contacts.ui.theme.ExpressiveHeroShape

data class ViewPhoneRow(
    val displayValue: String,
    val rawValue: String,
    val typeLabel: String,
    val isPrimary: Boolean,
)

data class ViewTypedRow(
    val value: String,
    val typeLabel: String,
)

data class ViewSourceRow(
    val contact: Contact,
    val label: String,
    val hasSocialActions: Boolean,
)

data class ViewContactUiState(
    val isLoading: Boolean = true,
    val contactId: Int = 0,
    val displayName: String = "",
    val showName: Boolean = true,
    val nickname: String = "",
    val photoUri: String = "",
    val photoBitmap: Bitmap? = null,
    val isStarred: Boolean = false,
    val isPrivate: Boolean = false,
    val organizationCompany: String = "",
    val organizationJobPosition: String = "",
    val phoneNumbers: List<ViewPhoneRow> = emptyList(),
    val emails: List<ViewTypedRow> = emptyList(),
    val addresses: List<ViewTypedRow> = emptyList(),
    val ims: List<ViewTypedRow> = emptyList(),
    val events: List<ViewTypedRow> = emptyList(),
    val websites: List<String> = emptyList(),
    val groups: List<Group> = emptyList(),
    val sources: List<ViewSourceRow> = emptyList(),
    val ringtoneLabel: String? = null,
    val notes: String = "",
)

data class ViewContactCallbacks(
    val onBack: () -> Unit,
    val onEdit: () -> Unit,
    val onShare: () -> Unit,
    val onOpenWith: () -> Unit,
    val onDelete: () -> Unit,
    val onManageFields: () -> Unit,
    val onToggleFavorite: () -> Unit,
    val onCallPrimary: () -> Unit,
    val onSmsPrimary: () -> Unit,
    val onEmailPrimary: () -> Unit,
    val onPhoneClick: (String) -> Unit,
    val onPhoneSmsClick: (String) -> Unit,
    val onEmailClick: (String) -> Unit,
    val onAddressClick: (String) -> Unit,
    val onWebsiteClick: (String) -> Unit,
    val onRingtoneClick: () -> Unit,
    val onSourceClick: (Contact) -> Unit,
    val onSocialActionsClick: (Int) -> Unit,
    val onCopyText: (String) -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ViewContactScreen(
    state: ViewContactUiState,
    callbacks: ViewContactCallbacks,
    modifier: Modifier = Modifier,
) {
    var showPhotoLightbox by remember { mutableStateOf(false) }
    var overflowExpanded by remember { mutableStateOf(false) }

    BackHandler(enabled = showPhotoLightbox) {
        showPhotoLightbox = false
    }

    val photoImage by rememberContactPhotoBitmap(
        photoUri = state.photoUri,
        photo = state.photoBitmap,
        cacheKey = "view_${state.contactId}_${state.photoUri}_${state.photoBitmap?.generationId ?: 0}",
    )

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    navigationIcon = {
                        IconButton(onClick = callbacks.onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(org.fossify.commons.R.string.back),
                            )
                        }
                    },
                    title = {},
                    actions = {
                        IconButton(onClick = callbacks.onEdit) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(org.fossify.commons.R.string.edit),
                            )
                        }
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
                                    text = { Text(stringResource(R.string.manage_shown_contact_fields)) },
                                    leadingIcon = { Icon(Icons.Rounded.Tune, null) },
                                    onClick = {
                                        overflowExpanded = false
                                        callbacks.onManageFields()
                                    },
                                )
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
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    val isExpanded = maxWidth >= 840.dp
                    if (isExpanded) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(340.dp)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                ContactHeroCard(
                                    state = state,
                                    photoImage = photoImage,
                                    onPhotoClick = { if (photoImage != null) showPhotoLightbox = true },
                                    callbacks = callbacks,
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                                    .padding(bottom = 32.dp),
                            ) {
                                ContactDetailSections(state = state, callbacks = callbacks)
                            }
                        }
                    } else {
                        val gutter = if (maxWidth < 360.dp) 16.dp else 24.dp
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 680.dp)
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = gutter)
                                    .padding(bottom = 36.dp),
                            ) {
                                ContactHeroCard(
                                    state = state,
                                    photoImage = photoImage,
                                    onPhotoClick = { if (photoImage != null) showPhotoLightbox = true },
                                    callbacks = callbacks,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                ContactDetailSections(state = state, callbacks = callbacks)
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showPhotoLightbox && photoImage != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
                    .clickable { showPhotoLightbox = false },
                contentAlignment = Alignment.Center,
            ) {
                photoImage?.let { bmp ->
                    Image(
                        bitmap = bmp,
                        contentDescription = state.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .clip(RoundedCornerShape(28.dp)),
                    )
                }
                IconButton(
                    onClick = { showPhotoLightbox = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 48.dp, end = 16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(org.fossify.commons.R.string.close),
                        tint = Color.White,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
private fun ContactHeroCard(
    state: ViewContactUiState,
    photoImage: androidx.compose.ui.graphics.ImageBitmap?,
    onPhotoClick: () -> Unit,
    callbacks: ViewContactCallbacks,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = ExpressiveHeroShape,
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ContactAvatarContent(
                name = state.displayName,
                photoBitmap = photoImage,
                size = 128.dp,
                style = ExpressiveAvatarStyle.Cookie,
                onClick = if (photoImage != null) onPhotoClick else null,
            )

            if (state.showName && state.displayName.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                val fullTitle = if (state.nickname.isNotBlank()) {
                    "${state.displayName} (${state.nickname})"
                } else {
                    state.displayName
                }
                Text(
                    text = fullTitle,
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .combinedClickable(
                            onClick = {},
                            onLongClick = { callbacks.onCopyText(fullTitle) },
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }

            val subtitle = listOf(state.organizationJobPosition, state.organizationCompany)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.phoneNumbers.isNotEmpty()) {
                    HeroQuickAction(
                        icon = Icons.Rounded.Call,
                        label = stringResource(org.fossify.commons.R.string.call),
                        emphasized = true,
                        onClick = callbacks.onCallPrimary,
                    )
                    HeroQuickAction(
                        icon = Icons.AutoMirrored.Rounded.Message,
                        label = stringResource(org.fossify.commons.R.string.send_sms),
                        emphasized = false,
                        onClick = callbacks.onSmsPrimary,
                    )
                }
                if (state.emails.isNotEmpty()) {
                    HeroQuickAction(
                        icon = Icons.Rounded.Email,
                        label = stringResource(org.fossify.commons.R.string.email),
                        emphasized = state.phoneNumbers.isEmpty(),
                        onClick = callbacks.onEmailPrimary,
                    )
                }
                FilledTonalToggleButton(
                    checked = state.isStarred,
                    onCheckedChange = { callbacks.onToggleFavorite() },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Icon(
                        imageVector = if (state.isStarred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = stringResource(R.string.toggle_favorite),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroQuickAction(
    icon: ImageVector,
    label: String,
    emphasized: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FilledTonalIconButton(
            onClick = onClick,
            shape = CircleShape,
            colors = if (emphasized) {
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            },
            modifier = Modifier.size(54.dp),
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun ContactDetailSections(
    state: ViewContactUiState,
    callbacks: ViewContactCallbacks,
) {
    // Phone numbers
    if (state.phoneNumbers.isNotEmpty()) {
        ExpressiveSectionHeader(title = stringResource(R.string.phone_numbers))
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            state.phoneNumbers.forEachIndexed { index, phone ->
                SegmentedListItem(
                    onClick = { callbacks.onPhoneClick(phone.rawValue) },
                    onLongClick = { callbacks.onCopyText(phone.rawValue) },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = state.phoneNumbers.size),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    supportingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(phone.typeLabel)
                            if (phone.isPrimary) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    },
                    trailingContent = {
                        IconButton(onClick = { callbacks.onPhoneSmsClick(phone.rawValue) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Message,
                                contentDescription = stringResource(org.fossify.commons.R.string.send_sms),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    content = {
                        Text(
                            text = phone.displayValue,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    },
                )
            }
        }
    }

    // Emails
    if (state.emails.isNotEmpty()) {
        ExpressiveSectionHeader(title = stringResource(R.string.emails))
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            state.emails.forEachIndexed { index, email ->
                SegmentedListItem(
                    onClick = { callbacks.onEmailClick(email.value) },
                    onLongClick = { callbacks.onCopyText(email.value) },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = state.emails.size),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    supportingContent = { Text(email.typeLabel) },
                    content = {
                        Text(text = email.value, style = MaterialTheme.typography.titleMedium)
                    },
                )
            }
        }
    }

    // Organization
    if (state.organizationCompany.isNotBlank() || state.organizationJobPosition.isNotBlank()) {
        ExpressiveSectionHeader(title = stringResource(R.string.organization))
        SegmentedListItem(
            onClick = {},
            onLongClick = {
                val copyVal = listOf(state.organizationCompany, state.organizationJobPosition)
                    .filter { it.isNotBlank() }.joinToString(", ")
                callbacks.onCopyText(copyVal)
            },
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
            colors = ListItemDefaults.segmentedColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            leadingContent = {
                Icon(
                    imageVector = Icons.Rounded.Business,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            supportingContent = if (state.organizationJobPosition.isNotBlank() && state.organizationCompany.isNotBlank()) {
                { Text(state.organizationJobPosition) }
            } else {
                null
            },
            content = {
                Text(
                    text = state.organizationCompany.ifBlank { state.organizationJobPosition },
                    style = MaterialTheme.typography.titleMedium,
                )
            },
        )
    }

    // Addresses
    if (state.addresses.isNotEmpty()) {
        ExpressiveSectionHeader(title = stringResource(R.string.addresses))
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            state.addresses.forEachIndexed { index, address ->
                SegmentedListItem(
                    onClick = { callbacks.onAddressClick(address.value) },
                    onLongClick = { callbacks.onCopyText(address.value) },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = state.addresses.size),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    supportingContent = { Text(address.typeLabel) },
                    content = {
                        Text(text = address.value, style = MaterialTheme.typography.titleMedium)
                    },
                )
            }
        }
    }

    // Instant Messaging
    if (state.ims.isNotEmpty()) {
        ExpressiveSectionHeader(title = stringResource(R.string.instant_messaging))
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            state.ims.forEachIndexed { index, im ->
                SegmentedListItem(
                    onClick = {},
                    onLongClick = { callbacks.onCopyText(im.value) },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = state.ims.size),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    supportingContent = { Text(im.typeLabel) },
                    content = { Text(text = im.value, style = MaterialTheme.typography.titleMedium) },
                )
            }
        }
    }

    // Events
    if (state.events.isNotEmpty()) {
        ExpressiveSectionHeader(title = stringResource(R.string.events))
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            state.events.forEachIndexed { index, event ->
                SegmentedListItem(
                    onClick = {},
                    onLongClick = { callbacks.onCopyText(event.value) },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = state.events.size),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.Cake,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    supportingContent = { Text(event.typeLabel) },
                    content = { Text(text = event.value, style = MaterialTheme.typography.titleMedium) },
                )
            }
        }
    }

    // Websites
    if (state.websites.isNotEmpty()) {
        ExpressiveSectionHeader(title = stringResource(R.string.websites))
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            state.websites.forEachIndexed { index, url ->
                SegmentedListItem(
                    onClick = { callbacks.onWebsiteClick(url) },
                    onLongClick = { callbacks.onCopyText(url) },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = state.websites.size),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    content = { Text(text = url, style = MaterialTheme.typography.titleMedium) },
                )
            }
        }
    }

    // Groups
    if (state.groups.isNotEmpty()) {
        ExpressiveSectionHeader(title = stringResource(R.string.groups))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
        ) {
            state.groups.forEach { group ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .combinedClickable(
                            onClick = {},
                            onLongClick = { callbacks.onCopyText(group.title) },
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }
    }

    // Ringtone
    if (state.ringtoneLabel != null) {
        ExpressiveSectionHeader(title = stringResource(R.string.ringtone))
        SegmentedListItem(
            onClick = callbacks.onRingtoneClick,
            onLongClick = { callbacks.onCopyText(state.ringtoneLabel) },
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
            colors = ListItemDefaults.segmentedColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            leadingContent = {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            content = { Text(text = state.ringtoneLabel, style = MaterialTheme.typography.titleMedium) },
        )
    }

    // Notes
    if (state.notes.isNotBlank()) {
        ExpressiveSectionHeader(title = stringResource(org.fossify.commons.R.string.notes))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .combinedClickable(
                    onClick = {},
                    onLongClick = { callbacks.onCopyText(state.notes) },
                ),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Notes,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = state.notes,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }

    // Contact Sources
    if (state.sources.isNotEmpty()) {
        ExpressiveSectionHeader(title = stringResource(R.string.contact_source))
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            state.sources.forEachIndexed { index, sourceRow ->
                SegmentedListItem(
                    onClick = { callbacks.onSourceClick(sourceRow.contact) },
                    onLongClick = { callbacks.onCopyText(sourceRow.label) },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = state.sources.size),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingContent = if (sourceRow.hasSocialActions) {
                        {
                            FilledTonalIconButton(onClick = { callbacks.onSocialActionsClick(sourceRow.contact.id) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = sourceRow.label,
                                )
                            }
                        }
                    } else {
                        null
                    },
                    content = { Text(text = sourceRow.label, style = MaterialTheme.typography.titleMedium) },
                )
            }
        }
    }
}
