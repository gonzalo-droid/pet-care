package com.bestid.core.designsystem.component

import com.bestid.core.designsystem.theme.PetTint
import com.bestid.core.designsystem.resources.ds_close
import androidx.compose.runtime.Immutable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import com.bestid.core.designsystem.resources.ds_loading
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.preview.PreviewData
import com.bestid.core.designsystem.preview.PreviewSurface
import com.bestid.core.designsystem.resources.Res
import com.bestid.core.designsystem.resources.ds_add_pet
import com.bestid.core.designsystem.resources.ds_change_pet
import com.bestid.core.designsystem.theme.isLargeFont
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.height
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.resources.DrawableResource
import com.bestid.core.designsystem.resources.ds_add
import com.bestid.core.designsystem.resources.ds_pet_photo
import com.bestid.core.designsystem.resources.ds_pets_title
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.PetPalette
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Especie para el placeholder del avatar. El design system no depende del modelo de dominio:
 * cada feature traduce su especie a este valor.
 */
enum class AvatarSpecies { DOG, CAT, REPTILE, BIRD, SMALL_MAMMAL, OTHER, RABBIT, FISH, TURTLE }

/** Tamaño del avatar. */
enum class AvatarSize { SMALL, MEDIUM, LARGE }

/** Retrato y colores de cada especie. "Otro" es un dinosaurio. */
@Composable
private fun AvatarSpecies.look(): Pair<DrawableResource, PetPalette> {
    val colors = BestIdTheme.colors
    return when (this) {
        AvatarSpecies.CAT -> BestIdIcons.PetCat to colors.cat
        AvatarSpecies.DOG -> BestIdIcons.PetDog to colors.dog
        AvatarSpecies.REPTILE -> BestIdIcons.PetReptile to colors.reptile
        AvatarSpecies.BIRD -> BestIdIcons.PetBird to colors.bird
        AvatarSpecies.SMALL_MAMMAL -> BestIdIcons.PetSmallMammal to colors.smallMammal
        AvatarSpecies.RABBIT -> BestIdIcons.PetRabbit to colors.rabbit
        AvatarSpecies.FISH -> BestIdIcons.PetFish to colors.fish
        AvatarSpecies.TURTLE -> BestIdIcons.PetTurtle to colors.turtle
        AvatarSpecies.OTHER -> BestIdIcons.PetOther to colors.other
    }
}

/** Los colores con los que la especie tiñe las pantallas de la mascota. */
@Composable
fun AvatarSpecies.palette(): PetPalette = look().second

/**
 * Encabezado de Inicio: la mascota sobre el color de su especie y, colgada de su collar, la placa
 * [tag]. Es decorativo: lo que diga la placa va también en el texto de abajo.
 */
@Composable
fun PetHero(species: AvatarSpecies, photo: String?, modifier: Modifier = Modifier, tag: @Composable () -> Unit) {
    val sizes = BestIdTheme.sizes
    val (portrait, palette) = species.look()
    Box(modifier.fillMaxWidth().background(palette.ground).clearAndSetSemantics {}, contentAlignment = Alignment.TopCenter) {
        if (photo == null) {
            Image(painterResource(portrait), contentDescription = null, modifier = Modifier.height(sizes.heroPortrait))
        } else {
            AsyncImage(
                model = photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(sizes.heroPhoto)
                    .clip(BestIdTheme.shapes.pill)
                    .border(BorderStroke(sizes.eyeletRing, BestIdTheme.colors.surface), BestIdTheme.shapes.pill),
            )
        }
        Box(Modifier.matchParentSize().padding(top = sizes.heroSheetTop).background(palette.soft, BestIdTheme.shapes.sheet))
        Box(Modifier.padding(top = sizes.heroTagTop)) { tag() }
    }
}

/** Foto de la mascota o, si no hay, el retrato de su especie sobre su color. */
@Composable
fun PetAvatar(
    photo: String?,
    species: AvatarSpecies,
    name: String,
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.MEDIUM,
) {
    val colors = BestIdTheme.colors
    val dp: Dp = when (size) {
        AvatarSize.SMALL -> BestIdTheme.sizes.avatarSmall
        AvatarSize.MEDIUM -> BestIdTheme.sizes.avatarMedium
        AvatarSize.LARGE -> BestIdTheme.sizes.avatarLarge
    }
    val description = stringResource(Res.string.ds_pet_photo, name)
    val shape = BestIdTheme.shapes.pill
    val (portrait, palette) = species.look()
    Box(
        modifier = modifier
            .size(dp)
            .clip(shape)
            .background(palette.ground, shape)
            .border(BorderStroke(BestIdTheme.sizes.border, colors.surface), shape)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (photo != null) {
            AsyncImage(
                model = photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(dp),
            )
        } else {
            // El retrato mide 240 x 300: el círculo muestra los 240 de arriba.
            Image(
                painterResource(portrait),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.size(dp),
            )
        }
    }
}

/** Mascota en el [PetSelector]. */
data class PetSelectorItem(
    val id: String,
    val name: String,
    val photo: String?,
    val species: AvatarSpecies,
)

/**
 * Selector de mascota de la barra superior: avatar y nombre; al tocar abre una hoja
 * con la lista para cambiar o agregar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetSelector(
    pets: List<PetSelectorItem>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BestIdTheme.colors
    val selected = pets.firstOrNull { it.id == selectedId } ?: pets.firstOrNull()
    var open by remember { mutableStateOf(false) }
    if (selected == null) {
        // Sin mascotas: el selector se convierte en la acción de agregar.
        TextAction(text = stringResource(Res.string.ds_add_pet), onClick = onAdd, icon = BestIdIcons.Add, modifier = modifier)
        return
    }
    val description = stringResource(Res.string.ds_change_pet, selected.name)

    Row(
        modifier = modifier
            .heightIn(min = BestIdTheme.sizes.secondaryButton)
            .shadow(BestIdTheme.elevation.card, BestIdTheme.shapes.pill, ambientColor = colors.shadow, spotColor = colors.shadow)
            .clip(BestIdTheme.shapes.pill)
            .background(colors.surface, BestIdTheme.shapes.pill)
            .clickable(role = Role.Button, onClick = { open = true })
            .semantics { contentDescription = description }
            .padding(start = BestIdTheme.spacing.xxs, end = BestIdTheme.spacing.sm, top = BestIdTheme.spacing.xxs, bottom = BestIdTheme.spacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
    ) {
        PetAvatar(selected.photo, selected.species, selected.name, size = AvatarSize.SMALL)
        Text(
            selected.name,
            style = BestIdTheme.typography.card,
            color = colors.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            // Sin fill: el chip sigue al ancho del nombre, pero un nombre largo no empuja la flecha fuera.
            modifier = Modifier.weight(1f, fill = false),
        )
        Icon(painterResource(BestIdIcons.ExpandMore), contentDescription = null, tint = colors.muted)
    }

    if (open) {
        val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val hideThen = rememberHideThen(state)
        ModalBottomSheet(
            onDismissRequest = { open = false },
            sheetState = state,
            containerColor = colors.bg,
            shape = BestIdTheme.shapes.sheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = BestIdTheme.spacing.screen, vertical = BestIdTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
            ) {
                Text(
                    stringResource(Res.string.ds_pets_title),
                    style = BestIdTheme.typography.subtitle,
                    modifier = Modifier.semantics { heading() },
                )
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
                    pets.forEach { pet ->
                        val isSelected = pet.id == selected.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = BestIdTheme.sizes.minTouch)
                                .clip(BestIdTheme.shapes.card)
                                .background(if (isSelected) colors.primarySoft else colors.surface, BestIdTheme.shapes.card)
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = {
                                        hideThen {
                                            open = false
                                            onSelect(pet.id)
                                        }
                                    },
                                )
                                .padding(BestIdTheme.spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm),
                        ) {
                            PetAvatar(pet.photo, pet.species, pet.name, size = AvatarSize.SMALL)
                            Text(pet.name, style = BestIdTheme.typography.body, modifier = Modifier.weight(1f))
                            if (isSelected) {
                                Icon(painterResource(BestIdIcons.CheckCircle), contentDescription = null, tint = colors.primary)
                            }
                        }
                    }
                }
                DashedButton(
                    text = stringResource(Res.string.ds_add_pet),
                    onClick = {
                        hideThen {
                            open = false
                            onAdd()
                        }
                    },
                )
            }
        }
    }
}

/** Las mascotas colgadas de la correa y, al final, el hueco para agregar otra. Si no entran, se desplaza. */
@Composable
fun PetMedals(pets: List<PetSelectorItem>, onSelect: (String) -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BestIdTheme.colors
    Box(modifier.fillMaxWidth()) {
        Strap(colors.brand.strap, Modifier.clip(BestIdTheme.shapes.pill))
        Row(Modifier.padding(top = BestIdTheme.sizes.strap / 2).horizontalScroll(rememberScrollState())) {
            pets.forEach { pet ->
                Medal(pet.name, onClick = { onSelect(pet.id) }) { PetAvatar(pet.photo, pet.species, pet.name) }
            }
            Medal(stringResource(Res.string.ds_add), onClick = onAdd) {
                Box(Modifier.size(BestIdTheme.sizes.avatarMedium).background(colors.surface, BestIdTheme.shapes.pill).dashedCircle(colors.primary), contentAlignment = Alignment.Center) {
                    Icon(painterResource(BestIdIcons.Add), contentDescription = null, tint = colors.primary)
                }
            }
        }
    }
}

@Composable
private fun Medal(label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .clip(BestIdTheme.shapes.card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = BestIdTheme.spacing.sm)
            .padding(bottom = BestIdTheme.spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xxs),
    ) {
        Hanging(content = content)
        Text(label, style = BestIdTheme.typography.bodyStrong, color = BestIdTheme.colors.ink)
    }
}

/**
 * Foto de la mascota en su formulario: círculo punteado con cámara si no hay foto, o la foto.
 * [actionLabel] es "Agregar foto" o "Cambiar foto"; al tocar se eligen la cámara o la galería.
 */
@Composable
fun PetPhotoPicker(
    photo: String?,
    species: AvatarSpecies,
    name: String,
    actionLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
) {
    val colors = BestIdTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = !loading, role = Role.Button, onClickLabel = actionLabel, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
    ) {
        if (photo != null) {
            PetAvatar(photo, species, name, size = AvatarSize.LARGE)
        } else {
            Box(
                modifier = Modifier
                    .size(BestIdTheme.sizes.avatarLarge)
                    .clip(BestIdTheme.shapes.pill)
                    .background(colors.surface)
                    .dashedCircle(colors.outlineStrong),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(BestIdIcons.PhotoCamera), contentDescription = null, tint = colors.primary)
            }
        }
        Text(
            if (loading) stringResource(Res.string.ds_loading) else actionLabel,
            style = BestIdTheme.typography.bodyStrong,
            color = colors.primary,
        )
    }
}

/**
 * Carnet BestID de la pestaña Mascota, colgado de su gancho: el nombre y [subtitle] ("Gata · 3 años")
 * junto al retrato, las [alerts] (alergias y condiciones) siempre arriba de todo, [details] en dos
 * columnas (una con letra grande) y [completion] opcional (por ejemplo, la fila "Faltan…").
 */
@Composable
fun PetIdCard(
    name: String,
    photo: String?,
    species: AvatarSpecies,
    subtitle: String,
    details: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
    alerts: List<String> = emptyList(),
    completion: (@Composable () -> Unit)? = null,
) {
    val colors = BestIdTheme.colors
    val sizes = BestIdTheme.sizes
    val spacing = BestIdTheme.spacing
    val shape = BestIdTheme.shapes.cardLarge
    val (portrait, palette) = species.look()
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .padding(top = sizes.hookHeight / 2)
                .fillMaxWidth()
                .shadow(BestIdTheme.elevation.card, shape, ambientColor = colors.shadow, spotColor = colors.shadow)
                .clip(shape)
                .background(colors.surface, shape),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().background(palette.ground).padding(start = spacing.md, end = spacing.xs, top = spacing.xl),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(Modifier.weight(1f).padding(bottom = spacing.sm)) {
                    Text(name, style = BestIdTheme.typography.title, color = colors.ink, modifier = Modifier.semantics { heading() })
                    Text(subtitle, style = BestIdTheme.typography.bodyStrong, color = colors.ink)
                }
                if (photo == null) {
                    // El retrato mide 240 x 300 y el carnet muestra los 240 de arriba.
                    Image(
                        painterResource(portrait),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.size(sizes.idCardPortrait),
                    )
                } else {
                    PetAvatar(photo, species, name, Modifier.padding(spacing.sm), AvatarSize.LARGE)
                }
            }
            Column(Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                if (alerts.isNotEmpty()) {
                    AlertCard {
                        alerts.forEachIndexed { index, alert ->
                            Text(alert, style = if (index == 0) BestIdTheme.typography.bodyStrong else BestIdTheme.typography.body)
                        }
                    }
                }
                val columns = if (isLargeFont()) 1 else 2
                details.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
                        row.forEach { (label, value) ->
                            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                                Text(label, style = BestIdTheme.typography.support, color = colors.muted)
                                Text(value, style = BestIdTheme.typography.bodyStrong, color = colors.ink)
                            }
                        }
                        repeat(columns - row.size) { Box(Modifier.weight(1f)) }
                    }
                }
                completion?.invoke()
            }
        }
        // La ranura del carnet y el gancho que pasa por ella.
        Box(Modifier.padding(top = sizes.hookHeight - sizes.eyeletRing).size(sizes.icon * 2, sizes.dayBar).background(colors.surface, BestIdTheme.shapes.pill))
        Box(Modifier.size(sizes.hookWidth, sizes.hookHeight + sizes.eyeletRing).border(BorderStroke(sizes.eyeletRing, colors.hook), BestIdTheme.shapes.pill))
    }
}

/** Una especie en [SpeciesPicker]. */
@Immutable
data class SpeciesOption(val species: AvatarSpecies, val label: String)

/** "¿Quién es?": los retratos de a tres (de a dos con letra grande). El elegido lleva aro y un visto, no solo color. */
@Composable
fun SpeciesPicker(options: List<SpeciesOption>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = BestIdTheme.colors
    val sizes = BestIdTheme.sizes
    val columns = if (isLargeFont()) 2 else 3
    Column(modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm)) {
        options.withIndex().chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
                row.forEach { (index, option) ->
                    val selected = index == selectedIndex
                    val (portrait, palette) = option.species.look()
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(BestIdTheme.shapes.field)
                            .selectable(selected, role = Role.RadioButton) { onSelect(index) }
                            .padding(vertical = BestIdTheme.spacing.xxs),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xxs),
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Image(
                                painterResource(portrait),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                                modifier = Modifier
                                    .widthIn(max = sizes.avatarLarge)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .border(BorderStroke(sizes.eyeletRing, if (selected) colors.primary else colors.surface), BestIdTheme.shapes.pill)
                                    .padding(sizes.eyeletRing)
                                    .clip(BestIdTheme.shapes.pill)
                                    .background(palette.ground),
                            )
                            if (selected) {
                                Box(Modifier.size(sizes.icon).background(colors.primary, BestIdTheme.shapes.pill), contentAlignment = Alignment.Center) {
                                    Icon(painterResource(BestIdIcons.Check), contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(sizes.iconSmall))
                                }
                            }
                        }
                        Text(option.label, style = if (selected) BestIdTheme.typography.bodyStrong else BestIdTheme.typography.body, textAlign = TextAlign.Center)
                    }
                }
                repeat(columns - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

/** Una forma de anotar algo en [AddPage]. */
@Immutable
data class AddOption(val icon: DrawableResource, val label: String, val onClick: () -> Unit)

/**
 * "Agregar": la mascota arriba y, en la hoja, la acción principal [main] y las [options] colgadas de su
 * correa, de a cuatro (de a dos con letra grande).
 */
@Composable
fun AddPage(
    title: String,
    species: AvatarSpecies,
    photo: String?,
    onClose: () -> Unit,
    optionsTitle: String,
    options: List<AddOption>,
    modifier: Modifier = Modifier,
    main: @Composable () -> Unit,
) {
    val sizes = BestIdTheme.sizes
    val spacing = BestIdTheme.spacing
    val (portrait, palette) = species.look()
    PetTint(palette) {
        Column(modifier.fillMaxSize().background(palette.soft).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().background(palette.ground).statusBarsPadding().padding(top = spacing.md), contentAlignment = Alignment.TopCenter) {
                if (photo == null) {
                    Image(
                        painterResource(portrait),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.size(sizes.addPortrait),
                    )
                } else {
                    AsyncImage(
                        model = photo,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.padding(bottom = spacing.md).size(sizes.addPortrait - spacing.md).clip(BestIdTheme.shapes.pill),
                    )
                }
            }
            Box(Modifier.background(palette.ground)) {
                Column(
                    Modifier.fillMaxWidth().background(palette.soft, BestIdTheme.shapes.sheet).padding(vertical = spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    val inset = Modifier.centeredMaxWidth().padding(horizontal = spacing.screen)
                    Row(inset, verticalAlignment = Alignment.CenterVertically) {
                        Text(title, style = BestIdTheme.typography.title, color = BestIdTheme.colors.ink, modifier = Modifier.weight(1f).semantics { heading() })
                        IconAction(BestIdIcons.Close, stringResource(Res.string.ds_close), onClose)
                    }
                    Box(inset) { main() }
                    SectionTitle(optionsTitle, inset)
                    val columns = if (isLargeFont()) 2 else 4
                    options.chunked(columns).forEach { row ->
                        Box {
                            Strap(palette.strap)
                            Row(Modifier.padding(top = sizes.strap / 2).centeredMaxWidth().padding(horizontal = spacing.xs)) {
                                row.forEach { HangingMedal(it.icon, it.label, Modifier.weight(1f), it.onClick) }
                                repeat(columns - row.size) { Box(Modifier.weight(1f)) }
                            }
                        }
                    }
                    Box(Modifier.navigationBarsPadding())
                }
            }
        }
    }
}

private val previewPets = listOf(
    PetSelectorItem("1", PreviewData.PET_NAME, null, AvatarSpecies.CAT),
    PetSelectorItem("2", PreviewData.PET_NAME_2, null, AvatarSpecies.DOG),
)

@Preview
@Composable
private fun PetPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
        PetAvatar(null, AvatarSpecies.CAT, PreviewData.PET_NAME, size = AvatarSize.SMALL)
        PetAvatar(null, AvatarSpecies.DOG, PreviewData.PET_NAME_2, size = AvatarSize.MEDIUM)
        PetAvatar(null, AvatarSpecies.OTHER, PreviewData.PET_NAME, size = AvatarSize.LARGE)
        listOf(AvatarSpecies.REPTILE, AvatarSpecies.BIRD, AvatarSpecies.SMALL_MAMMAL).forEach { PetAvatar(null, it, PreviewData.PET_NAME) }
    }
    PetSelector(previewPets, selectedId = "1", onSelect = {}, onAdd = {})
    PetSelector(emptyList(), selectedId = null, onSelect = {}, onAdd = {})
    PetIdCard(
        name = PreviewData.PET_NAME,
        photo = null,
        species = AvatarSpecies.CAT,
        subtitle = PreviewData.ID_SUBTITLE,
        details = listOf(PreviewData.ID_OWNER to PreviewData.ID_OWNER_NAME),
        alerts = listOf(PreviewData.ALERT),
        completion = { ProgressRow(PreviewData.ID_MISSING, 0.25f, PreviewData.ID_COMPLETE, onClick = {}) },
    )
    SpeciesPicker(AvatarSpecies.entries.map { SpeciesOption(it, it.name) }, selectedIndex = 1, onSelect = {})
}

@Preview(fontScale = 2f)
@Composable
private fun PetLongTextPreview() = PreviewSurface {
    PetSelector(
        listOf(PetSelectorItem("1", PreviewData.LONG_TEXT, null, AvatarSpecies.CAT)),
        selectedId = "1",
        onSelect = {},
        onAdd = {},
    )
    PetIdCard(
        name = PreviewData.LONG_TEXT,
        photo = null,
        species = AvatarSpecies.DOG,
        subtitle = PreviewData.LONG_TEXT,
        details = listOf(PreviewData.ID_BIRTH to PreviewData.LONG_TEXT, PreviewData.ID_OWNER to PreviewData.ID_OWNER_NAME),
        completion = { ProgressRow(PreviewData.ID_MISSING, 0.5f, PreviewData.ID_COMPLETE, onClick = {}) },
    )
}
