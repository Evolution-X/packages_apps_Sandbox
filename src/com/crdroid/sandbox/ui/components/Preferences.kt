/*
 * SPDX-FileCopyrightText: crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.crdroid.sandbox.ui.components

import android.database.ContentObserver
import android.graphics.drawable.BitmapDrawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.crdroid.sandbox.R
import com.crdroid.sandbox.ui.theme.segmented
import com.android.evolution.utils.IconTinterUtils

private const val DISABLED_ALPHA = 0.38f

enum class PreferencePosition { Single, Top, Middle, Bottom }

private val LocalPreferencePosition = compositionLocalOf { PreferencePosition.Single }

fun positionOf(index: Int, count: Int): PreferencePosition = when {
    count == 1 -> PreferencePosition.Single
    index == 0 -> PreferencePosition.Top
    index == count - 1 -> PreferencePosition.Bottom
    else -> PreferencePosition.Middle
}

@Composable
fun ProvidePosition(position: PreferencePosition, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalPreferencePosition provides position, content = content)
}

@Composable
fun preferenceShape(position: PreferencePosition = LocalPreferencePosition.current): Shape =
    MaterialTheme.shapes.segmented(
        first = position == PreferencePosition.Single || position == PreferencePosition.Top,
        last = position == PreferencePosition.Single || position == PreferencePosition.Bottom,
    )

@Composable
fun rememberClickSound(): () -> Unit {
    val view = LocalView.current
    return remember(view) { { view.playSoundEffect(SoundEffectConstants.CLICK) } }
}

// Click sound plus the toggle haptic the system switches use
@Composable
fun rememberToggleFeedback(onCheckedChange: (Boolean) -> Unit): (Boolean) -> Unit {
    val view = LocalView.current
    val callback by rememberUpdatedState(onCheckedChange)
    return remember(view) {
        { checked ->
            view.playSoundEffect(SoundEffectConstants.CLICK)
            view.performHapticFeedback(
                if (checked) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.TOGGLE_OFF
            )
            callback(checked)
        }
    }
}

class PreferenceGroupScope internal constructor() {
    internal val items = mutableListOf<@Composable () -> Unit>()

    fun item(content: @Composable () -> Unit) {
        items += content
    }
}

@Composable
fun BackButton(onBack: () -> Unit) {
    FilledTonalIconButton(
        onClick = onBack,
        modifier = Modifier.padding(start = 8.dp),
        shape = IconButtonDefaults.smallRoundShape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
    ) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
    }
}

@Composable
fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val container = MaterialTheme.colorScheme.surfaceContainer
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = container,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { BackButton(onBack) },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = container,
                    scrolledContainerColor = container,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        content = { padding -> ProvideIconStyle { content(padding) } },
    )
}

@Composable
fun SettingsList(
    padding: PaddingValues,
    spacing: Dp = 16.dp,
    content: LazyListScope.() -> Unit,
) {
    val direction = LocalLayoutDirection.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = padding.calculateStartPadding(direction) + 16.dp,
            end = padding.calculateEndPadding(direction) + 16.dp,
            top = padding.calculateTopPadding() + 8.dp,
            bottom = padding.calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}

@Composable
fun PreferenceGroupTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 16.dp, top = 12.dp, bottom = 8.dp),
    )
}

@Composable
fun PreferenceGroup(
    title: String? = null,
    modifier: Modifier = Modifier,
    collapsible: Boolean = false,
    initiallyExpanded: Boolean = true,
    content: PreferenceGroupScope.() -> Unit,
) {
    val items = PreferenceGroupScope().apply(content).items
    if (items.isEmpty()) return
    var expanded by rememberSaveable(title) { mutableStateOf(initiallyExpanded) }
    val clickSound = rememberClickSound()
    Column(modifier) {
        if (title != null) {
            if (collapsible) {
                val rotation by animateFloatAsState(
                    targetValue = if (expanded) 180f else 0f,
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                    label = "groupChevron",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .clickable {
                            clickSound()
                            expanded = !expanded
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PreferenceGroupTitle(title, Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .graphicsLayer { rotationZ = rotation },
                    )
                }
            } else {
                PreferenceGroupTitle(title)
            }
        }
        val motion = MaterialTheme.motionScheme
        AnimatedVisibility(
            visible = !collapsible || expanded,
            enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items.forEachIndexed { index, item ->
                    ProvidePosition(positionOf(index, items.size), item)
                }
            }
        }
    }
}

private val IconStyleKeys = listOf(
    "settings_icon_style",
    "settings_icon_random_colors",
    "settings_icon_corner_style",
)

private val LocalIconStyleVersion = compositionLocalOf { 0 }

@Composable
fun ProvideIconStyle(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var version by remember { mutableIntStateOf(0) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                version++
            }
        }
        IconStyleKeys.forEach {
            context.contentResolver.registerContentObserver(
                Settings.System.getUriFor(it), false, observer
            )
        }
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    CompositionLocalProvider(LocalIconStyleVersion provides version, content = content)
}

// Follows the icon style picked for Settings, keyed like a preference for stable colors
@Composable
fun PreferenceIcon(icon: ImageVector, enabled: Boolean = true, key: String? = null) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val version = LocalIconStyleVersion.current
    val painter = rememberVectorPainter(icon)
    val glyphPx = with(density) { 24.dp.roundToPx() }
    val bitmap = remember(icon, key, version, glyphPx) {
        val glyph = ImageBitmap(glyphPx, glyphPx)
        val glyphSize = Size(glyphPx.toFloat(), glyphPx.toFloat())
        CanvasDrawScope().draw(density, direction, Canvas(glyph), glyphSize) {
            with(painter) { draw(glyphSize, colorFilter = ColorFilter.tint(Color.White)) }
        }
        val source = BitmapDrawable(context.resources, glyph.asAndroidBitmap())
        val tinted = IconTinterUtils.tintDrawable(source, key ?: icon.name, context) ?: source
        tinted.toBitmap().asImageBitmap()
    }
    Box(
        modifier = Modifier
            .size(40.dp)
            .alpha(if (enabled) 1f else DISABLED_ALPHA),
        contentAlignment = Alignment.Center,
    ) {
        Image(bitmap = bitmap, contentDescription = null)
    }
}

@Composable
fun BasePreference(
    title: String,
    leading: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surfaceBright,
    below: (@Composable ColumnScope.() -> Unit)? = null,
    widget: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(preferenceShape())
            .background(containerColor)
            .then(modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Column(Modifier.alpha(if (enabled) 1f else DISABLED_ALPHA)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!summary.isNullOrEmpty()) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            below?.invoke(this)
        }
        if (widget != null) {
            Spacer(Modifier.width(16.dp))
            widget()
        }
    }
}

@Composable
fun BasePreference(
    title: String,
    icon: ImageVector?,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    widget: (@Composable () -> Unit)? = null,
) {
    val leading: (@Composable () -> Unit)? = if (icon != null) {
        { PreferenceIcon(icon, enabled) }
    } else {
        null
    }
    BasePreference(
        title = title,
        leading = leading,
        modifier = modifier,
        summary = summary,
        enabled = enabled,
        widget = widget,
    )
}

@Composable
fun ClickablePreference(
    title: String,
    icon: ImageVector?,
    onClick: () -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
    widget: (@Composable () -> Unit)? = null,
) {
    val clickSound = rememberClickSound()
    BasePreference(
        title = title,
        icon = icon,
        summary = summary,
        enabled = enabled,
        widget = widget,
        modifier = Modifier.clickable(enabled = enabled) {
            clickSound()
            onClick()
        },
    )
}

@Composable
fun SandboxSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange?.let { rememberToggleFeedback(it) },
        modifier = modifier,
        enabled = enabled,
        interactionSource = interactionSource,
        thumbContent = {
            Crossfade(checked, animationSpec = MaterialTheme.motionScheme.slowEffectsSpec()) {
                Icon(
                    imageVector = if (it) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                )
            }
        },
    )
}

@Composable
fun SwitchPreference(
    title: String,
    icon: ImageVector?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    BasePreference(
        title = title,
        icon = icon,
        summary = summary,
        enabled = enabled,
        modifier = Modifier.toggleable(
            value = checked,
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            role = Role.Switch,
            onValueChange = rememberToggleFeedback(onCheckedChange),
        ),
        widget = {
            SandboxSwitch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                interactionSource = interactionSource,
            )
        },
    )
}

@Composable
fun <T> ListPreference(
    title: String,
    icon: ImageVector?,
    options: List<Pair<T, String>>,
    value: T,
    onValueChange: (T) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    ClickablePreference(
        title = title,
        icon = icon,
        summary = summary ?: options.firstOrNull { it.first == value }?.second,
        enabled = enabled,
        onClick = { showDialog = true },
    )
    if (!showDialog) return
    val clickSound = rememberClickSound()
    val dialogIcon: (@Composable () -> Unit)? = if (icon != null) {
        { Icon(icon, contentDescription = null) }
    } else {
        null
    }
    AlertDialog(
        onDismissRequest = { showDialog = false },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = dialogIcon,
        title = { Text(title) },
        text = {
            Column(Modifier.selectableGroup().verticalScroll(rememberScrollState())) {
                options.forEach { (key, label) ->
                    DialogOptionRow(
                        label = label,
                        modifier = Modifier.selectable(
                            selected = key == value,
                            role = Role.RadioButton,
                            onClick = {
                                clickSound()
                                showDialog = false
                                if (key != value) onValueChange(key)
                            },
                        ),
                    ) {
                        RadioButton(selected = key == value, onClick = null)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            SandboxTextButton(onClick = { showDialog = false }) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
fun DialogOptionRow(
    label: String,
    modifier: Modifier,
    control: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.medium)
            .then(modifier)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        control()
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
