package com.bestid.core.designsystem.component

import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.preview.PreviewData
import com.bestid.core.designsystem.resources.Res
import com.bestid.core.designsystem.resources.ds_close
import com.bestid.core.designsystem.resources.ds_discard_body
import com.bestid.core.designsystem.resources.ds_discard_confirm
import com.bestid.core.designsystem.resources.ds_discard_keep
import com.bestid.core.designsystem.resources.ds_discard_title
import com.bestid.core.designsystem.theme.AppTheme
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.PetPalette
import com.bestid.core.designsystem.theme.PetTint
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Pestaña de la [BottomBar]. */
@Immutable
data class BottomBarItem(
    val label: String,
    val icon: DrawableResource,
)

/**
 * Barra inferior: una correa oscura con las 4 pestañas y, al centro, el disco "+" con su ojal, que abre
 * "Agregar". La pestaña activa lleva fondo detrás del ícono y texto en negrita: nunca solo color.
 * [tint] es el color de la mascota. La letra crece hasta 1,3: más grande, las etiquetas se parten.
 */
@Composable
fun BottomBar(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    addLabel: String,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = BestIdTheme.colors.primarySoft,
) {
    val colors = BestIdTheme.colors
    val sizes = BestIdTheme.sizes
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.3f))) {
        Box(
            modifier
                .navigationBarsPadding()
                .centeredMaxWidth()
                .padding(start = BestIdTheme.spacing.sm, end = BestIdTheme.spacing.sm, bottom = BestIdTheme.spacing.xs),
        ) {
            Box(Modifier.matchParentSize().padding(top = sizes.barLift).background(colors.bar, BestIdTheme.shapes.cardLarge))
            Row(Modifier.fillMaxWidth().selectableGroup().padding(horizontal = BestIdTheme.spacing.xxs)) {
                items.forEachIndexed { index, item ->
                    if (index == items.size / 2) AddDisc(addLabel, tint, onAdd)
                    BarTab(item, index == selectedIndex, tint, onClick = { onSelect(index) }, Modifier.weight(1f).padding(top = sizes.barLift))
                }
            }
        }
    }
}

@Composable
private fun BarTab(item: BottomBarItem, selected: Boolean, tint: Color, onClick: () -> Unit, modifier: Modifier) {
    val colors = BestIdTheme.colors
    // Sin el efecto de pulsación rectangular (en iOS se ve como un recuadro gris): la
    // respuesta es el fondo de la pestaña, que aparece con un fundido corto.
    val pill by animateColorAsState(if (selected) tint else colors.bar)
    Column(
        modifier = modifier
            .heightIn(min = BestIdTheme.sizes.field)
            .selectable(selected = selected, interactionSource = null, indication = null, role = Role.Tab, onClick = onClick)
            .padding(vertical = BestIdTheme.spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.background(pill, BestIdTheme.shapes.pill).padding(horizontal = BestIdTheme.spacing.sm, vertical = BestIdTheme.spacing.xxs)) {
            Icon(painterResource(item.icon), contentDescription = null, tint = if (selected) colors.ink else colors.onTag)
        }
        Text(
            item.label,
            style = if (selected) BestIdTheme.typography.label.copy(fontWeight = FontWeight.ExtraBold) else BestIdTheme.typography.label,
            color = colors.onTag,
            textAlign = TextAlign.Center,
        )
    }
}

/** El disco "+": una placa del color de la mascota que sobresale de la barra. */
@Composable
private fun AddDisc(label: String, tint: Color, onClick: () -> Unit) {
    val colors = BestIdTheme.colors
    val sizes = BestIdTheme.sizes
    Box(
        Modifier
            .size(sizes.barDisc)
            .background(colors.bg, BestIdTheme.shapes.pill)
            .padding(sizes.eyeletRing)
            .clip(BestIdTheme.shapes.pill)
            .background(tint)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.align(Alignment.TopCenter).padding(top = sizes.eyeletRing).size(sizes.eyelet).background(colors.bg, BestIdTheme.shapes.pill))
        Icon(painterResource(BestIdIcons.Add), contentDescription = label, tint = colors.ink)
    }
}

/**
 * Estructura de las 4 pestañas: barra superior con el selector de mascota (y acciones a la derecha),
 * contenido y barra inferior. [containerColor] y [topBarColor] la tiñen con los colores de la mascota.
 * El contenido llega de borde a borde: cada pantalla centra lo suyo con [centeredMaxWidth].
 */
@Composable
fun MainScaffold(
    tabs: List<BottomBarItem>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    petSelector: @Composable () -> Unit,
    addLabel: String,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    /** Color de la mascota en la barra de abajo. */
    tint: Color = BestIdTheme.colors.primarySoft,
    containerColor: Color = BestIdTheme.colors.bg,
    topBarColor: Color = containerColor,
    actions: @Composable RowScope.() -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable (PaddingValues) -> Unit,
) {
    val container by animateColorAsState(containerColor)
    val topBar by animateColorAsState(topBarColor)
    Scaffold(
        modifier = modifier,
        containerColor = container,
        contentColor = BestIdTheme.colors.ink,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topBar)
                    .statusBarsPadding()
                    .centeredMaxWidth()
                    .padding(horizontal = BestIdTheme.spacing.screen, vertical = BestIdTheme.spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) { petSelector() }
                actions()
            }
        },
        bottomBar = { BottomBar(tabs, selectedTab, onSelectTab, addLabel, onAdd, tint = tint) },
        snackbarHost = { SnackbarHost(snackbarHostState) { UndoSnackbar(it) } },
    ) { padding ->
        content(padding)
    }
}

/** Encabezado de una pestaña: el título (y [detail]) sobre el color de la mascota, cerrado por su correa. */
@Composable
fun TabHeader(title: String, palette: PetPalette, detail: String? = null) {
    Column(Modifier.fillMaxWidth().background(palette.ground)) {
        Column(Modifier.centeredMaxWidth().padding(start = BestIdTheme.spacing.screen, end = BestIdTheme.spacing.screen, bottom = BestIdTheme.spacing.sm)) {
            Text(title, style = BestIdTheme.typography.title, modifier = Modifier.semantics { heading() })
            if (detail != null) Text(detail, style = BestIdTheme.typography.body, color = BestIdTheme.colors.ink)
        }
        Strap(palette.strap)
    }
}

/**
 * Ancho del contenido en tablets e iPad (TAB-01): ocupa todo el ancho hasta
 * [BestIdSizes.contentMaxWidth][com.bestid.core.designsystem.theme.BestIdSizes.contentMaxWidth] y se centra.
 * En un teléfono no cambia nada.
 */
@Composable
fun Modifier.centeredMaxWidth(): Modifier =
    fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = BestIdTheme.sizes.contentMaxWidth).fillMaxWidth()

/**
 * Pantalla con scroll que ocupa al menos todo el alto: [content] arriba y [bottom] (los botones) al
 * pie cuando sobra espacio. Con letra grande todo queda en una sola columna desplazable, sin cortes.
 */
@Composable
fun FillScrollColumn(
    bottom: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    spacing: Dp = BestIdTheme.spacing.md,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .centeredMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = Arrangement.spacedBy(spacing),
                content = content,
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = spacing),
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = Arrangement.spacedBy(spacing),
                content = bottom,
            )
        }
    }
}

/** Botón de ícono con alto táctil de 48 y descripción obligatoria. */
@Composable
fun IconAction(icon: DrawableResource, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BestIdTheme.colors
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(BestIdTheme.sizes.minTouch)
            .shadow(BestIdTheme.elevation.card, BestIdTheme.shapes.pill, ambientColor = colors.shadow, spotColor = colors.shadow)
            .background(colors.surface, BestIdTheme.shapes.pill),
    ) {
        Icon(painterResource(icon), contentDescription = contentDescription, tint = colors.ink)
    }
}

/**
 * Estructura de flujos modales y formularios: título, botón para cerrar, contenido desplazable
 * y acción principal fija al pie (sube con el teclado). Con [confirmDiscard] (hay cambios sin
 * guardar), la X y el gesto atrás preguntan antes de descartar. Con [palette], el encabezado lleva el
 * color y la correa de la mascota, y todo lo de adentro se tiñe con él.
 */
@Composable
fun FlowScaffold(
    title: String?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    closeIcon: DrawableResource = BestIdIcons.Close,
    closeDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomAction: (@Composable () -> Unit)? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    confirmDiscard: Boolean = false,
    palette: PetPalette? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (palette != null && BestIdTheme.colors.bg != palette.soft) {
        PetTint(palette) {
            FlowScaffold(title, onClose, modifier, closeIcon, closeDescription, actions, bottomAction, snackbarHostState, confirmDiscard, palette, content)
        }
        return
    }
    val colors = BestIdTheme.colors
    var askDiscard by remember { mutableStateOf(false) }
    val close = { if (confirmDiscard) askDiscard = true else onClose() }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = confirmDiscard,
        onBackCompleted = { askDiscard = true },
    )
    if (askDiscard) {
        ConfirmSheet(
            title = stringResource(Res.string.ds_discard_title),
            body = stringResource(Res.string.ds_discard_body),
            confirmText = stringResource(Res.string.ds_discard_confirm),
            dismissText = stringResource(Res.string.ds_discard_keep),
            destructive = true,
            onConfirm = {
                askDiscard = false
                onClose()
            },
            onDismiss = { askDiscard = false },
        )
    }
    Scaffold(
        modifier = modifier,
        containerColor = colors.bg,
        contentColor = colors.ink,
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette?.ground ?: colors.bg)
                        .statusBarsPadding()
                        .centeredMaxWidth()
                        .padding(horizontal = BestIdTheme.spacing.xs, vertical = if (palette == null) BestIdTheme.spacing.xxs else BestIdTheme.spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconAction(closeIcon, closeDescription ?: stringResource(Res.string.ds_close), close)
                    Box(modifier = Modifier.weight(1f).padding(horizontal = BestIdTheme.spacing.sm)) {
                        if (title != null) {
                            Text(
                                title,
                                style = BestIdTheme.typography.subtitle,
                                textAlign = if (palette == null) TextAlign.Center else TextAlign.Start,
                                modifier = Modifier.fillMaxWidth().semantics { heading() },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.widthIn(min = BestIdTheme.sizes.minTouch),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions,
                    )
                }
                if (palette != null) Strap(palette.strap)
            }
        },
        bottomBar = {
            if (bottomAction != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.bg)
                        .navigationBarsPadding()
                        .imePadding()
                        .centeredMaxWidth()
                        .padding(horizontal = BestIdTheme.spacing.screen, vertical = BestIdTheme.spacing.sm),
                ) { bottomAction() }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) { UndoSnackbar(it) } },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .centeredMaxWidth()
                .padding(horizontal = BestIdTheme.spacing.screen, vertical = BestIdTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.md),
            content = content,
        )
    }
}

private val previewTabs = PreviewData.TABS.zip(
    listOf(BestIdIcons.Home, BestIdIcons.Album, BestIdIcons.Health, BestIdIcons.Tag),
) { label, icon -> BottomBarItem(label, icon) }

@Preview
@Composable
private fun MainScaffoldPreview() = AppTheme {
    MainScaffold(
        tabs = previewTabs,
        selectedTab = 1,
        onSelectTab = {},
        petSelector = {
            PetSelector(listOf(PetSelectorItem("1", PreviewData.PET_NAME, null, AvatarSpecies.CAT)), "1", {}, {})
        },
        addLabel = PreviewData.BUTTON,
        onAdd = {},
        actions = { IconAction(BestIdIcons.Settings, PreviewData.FLOW_TITLE, onClick = {}) },
    ) { padding ->
        EmptyState(
            BestIdIcons.Vaccines,
            PreviewData.EMPTY_TITLE,
            PreviewData.EMPTY_BODY,
            modifier = Modifier.padding(padding),
        )
    }
}

@Preview(fontScale = 2f)
@Composable
private fun BottomBarLongTextPreview() = AppTheme {
    BottomBar(previewTabs, selectedIndex = 0, onSelect = {}, addLabel = PreviewData.BUTTON, onAdd = {})
}

@Preview
@Composable
private fun FlowScaffoldPreview() = AppTheme {
    FlowScaffold(
        title = PreviewData.FLOW_TITLE,
        onClose = {},
        bottomAction = { PrimaryButton(PreviewData.BUTTON, onClick = {}) },
    ) {
        FormField(PreviewData.FIELD_LABEL, PreviewData.FIELD_VALUE, {})
        DateField(PreviewData.DATE_LABEL, null, onClick = {})
    }
}
