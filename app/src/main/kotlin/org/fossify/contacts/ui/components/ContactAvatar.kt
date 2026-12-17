package org.fossify.contacts.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.fossify.commons.models.contacts.Contact
import org.fossify.contacts.ui.theme.LocalContactsDarkTheme
import kotlin.math.abs

private const val AVATAR_CACHE_MAX_KB = 12 * 1024
private const val AVATAR_DECODE_MAX_PX = 512

private object AvatarBitmapCache {
    private val cache = object : LruCache<String, Bitmap>(AVATAR_CACHE_MAX_KB) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    fun get(key: String): Bitmap? = cache.get(key)

    fun put(key: String, bitmap: Bitmap) {
        cache.put(key, bitmap)
    }
}

private data class AvatarTone(
    val lightContainer: Color,
    val lightContent: Color,
    val darkContainer: Color,
    val darkContent: Color,
)

private val ExpressiveAvatarTones = listOf(
    AvatarTone(Color(0xFFC8EBD7), Color(0xFF0A3823), Color(0xFF1B4D35), Color(0xFFC8EBD7)),
    AvatarTone(Color(0xFFC6E7FA), Color(0xFF063348), Color(0xFF174961), Color(0xFFC6E7FA)),
    AvatarTone(Color(0xFFFFDCC2), Color(0xFF4A2506), Color(0xFF613615), Color(0xFFFFDCC2)),
    AvatarTone(Color(0xFFE9D6FC), Color(0xFF351952), Color(0xFF4B2B6E), Color(0xFFE9D6FC)),
    AvatarTone(Color(0xFFFFD8E4), Color(0xFF4F172B), Color(0xFF6B243E), Color(0xFFFFD8E4)),
    AvatarTone(Color(0xFFDEE8B7), Color(0xFF283505), Color(0xFF3B4A14), Color(0xFFDEE8B7)),
    AvatarTone(Color(0xFFD0E4FF), Color(0xFF0C2E57), Color(0xFF1E4474), Color(0xFFD0E4FF)),
    AvatarTone(Color(0xFFFFE0A3), Color(0xFF422C00), Color(0xFF5A3F06), Color(0xFFFFE0A3)),
)

enum class ExpressiveAvatarStyle {
    Circle,
    Cookie,
    SoftBurst,
    Clover,
    Squircle,
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun expressiveAvatarShape(style: ExpressiveAvatarStyle, seed: Int = 0): Shape = when (style) {
    ExpressiveAvatarStyle.Circle -> CircleShape
    ExpressiveAvatarStyle.Cookie -> MaterialShapes.Cookie9Sided.toShape()
    ExpressiveAvatarStyle.SoftBurst -> MaterialShapes.SoftBurst.toShape()
    ExpressiveAvatarStyle.Clover -> MaterialShapes.Clover4Leaf.toShape()
    ExpressiveAvatarStyle.Squircle -> {
        when (abs(seed) % 4) {
            0 -> MaterialShapes.Cookie9Sided.toShape()
            1 -> MaterialShapes.Clover4Leaf.toShape()
            2 -> MaterialShapes.Sunny.toShape()
            else -> MaterialShapes.Flower.toShape()
        }
    }
}

@Composable
fun ContactAvatar(
    contact: Contact,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    style: ExpressiveAvatarStyle = ExpressiveAvatarStyle.Circle,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val name = contact.getNameToDisplay()
    val photoBitmap by rememberContactPhotoBitmap(
        photoUri = contact.photoUri,
        photo = contact.photo,
        cacheKey = "${contact.id}_${contact.photoUri}_${contact.photo?.generationId ?: 0}",
    )

    ContactAvatarContent(
        name = name,
        photoBitmap = photoBitmap,
        size = size,
        style = style,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
fun ContactAvatarContent(
    name: String,
    photoBitmap: ImageBitmap?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    style: ExpressiveAvatarStyle = ExpressiveAvatarStyle.Circle,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val (containerColor, contentColor) = avatarTonalColors(name)
    val shape = expressiveAvatarShape(style = style, seed = name.hashCode())

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            role = Role.Button,
            onClickLabel = name,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(clickMod),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = selected,
            transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.85f)) togetherWith (fadeOut() + scaleOut(targetScale = 0.85f)) },
            label = "avatarSelection",
        ) { isSelected ->
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(size * 0.52f),
                    )
                }
            } else if (photoBitmap != null) {
                Image(
                    bitmap = photoBitmap,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                val initials = extractContactInitials(name)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(containerColor),
                    contentAlignment = Alignment.Center,
                ) {
                    if (initials.isNotEmpty()) {
                        // Keep the monogram inside the avatar while the adjacent name scales with text settings.
                        val fontSize = with(LocalDensity.current) {
                            val ratio = if (initials.length == 1) 0.42f else 0.36f
                            (size * ratio).coerceAtMost(38.dp).toSp()
                        }
                        Text(
                            text = initials,
                            color = contentColor,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = fontSize,
                            lineHeight = fontSize * 1.2f,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(size * 0.52f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GroupAvatar(
    title: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    selected: Boolean = false,
) {
    val isDark = LocalContactsDarkTheme.current
    val tone = ExpressiveAvatarTones[abs(title.hashCode()) % ExpressiveAvatarTones.size]
    val containerColor = if (isDark) tone.darkContainer else tone.lightContainer
    val contentColor = if (isDark) tone.darkContent else tone.lightContent
    val shape = expressiveAvatarShape(style = ExpressiveAvatarStyle.Clover, seed = title.hashCode())

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary else containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.Group,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.onPrimary else contentColor,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

@Composable
fun rememberContactPhotoBitmap(
    photoUri: String,
    photo: Bitmap?,
    cacheKey: String = photoUri,
): androidx.compose.runtime.State<ImageBitmap?> {
    val context = LocalContext.current
    return produceState<ImageBitmap?>(
        initialValue = photo?.asImageBitmap() ?: AvatarBitmapCache.get(cacheKey)?.asImageBitmap(),
        key1 = cacheKey,
        key2 = photoUri,
        key3 = photo,
    ) {
        if (photo != null) {
            value = photo.asImageBitmap()
            return@produceState
        }
        if (photoUri.isBlank()) {
            value = null
            return@produceState
        }
        AvatarBitmapCache.get(cacheKey)?.let { cached ->
            value = cached.asImageBitmap()
            return@produceState
        }
        val decoded = withContext(Dispatchers.IO) {
            decodeContactBitmap(context, photoUri)
        }
        if (decoded != null) {
            AvatarBitmapCache.put(cacheKey, decoded)
            value = decoded.asImageBitmap()
        } else {
            value = null
        }
    }
}

private fun decodeContactBitmap(context: Context, photoUri: String): Bitmap? {
    return try {
        val uri = Uri.parse(photoUri)
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        val maxDim = maxOf(boundsOptions.outWidth, boundsOptions.outHeight)
        var sampleSize = 1
        while (maxDim / sampleSize > AVATAR_DECODE_MAX_PX * 2) {
            sampleSize *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun avatarTonalColors(seedText: String): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    val buckets = listOf(
        scheme.primaryContainer to scheme.onPrimaryContainer,
        scheme.secondaryContainer to scheme.onSecondaryContainer,
        scheme.tertiaryContainer to scheme.onTertiaryContainer,
    )
    val index = Math.floorMod(seedText.hashCode(), buckets.size)
    return buckets[index]
}

internal fun extractContactInitials(raw: String): String {
    val cleaned = raw.trim()
    if (cleaned.isEmpty()) return ""
    val parts = cleaned.split(Regex("\\s+")).filter { it.isNotEmpty() }
    val lettersOnly = parts.mapNotNull { part ->
        part.firstOrNull { it.isLetter() }?.uppercaseChar()
    }
    return when {
        lettersOnly.size >= 2 -> "${lettersOnly.first()}${lettersOnly.last()}"
        lettersOnly.size == 1 -> lettersOnly.first().toString()
        else -> ""
    }
}
