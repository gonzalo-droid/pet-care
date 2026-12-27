package com.bestid.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Colores propios de una especie: cada mascota tiñe su pantalla. */
@Immutable
data class PetPalette(
    /** Fondo detrás del retrato. */
    val ground: Color,
    /** Fondo de la pantalla que acompaña al retrato. */
    val soft: Color,
    /** Correa del collar. */
    val strap: Color,
)

/**
 * Tokens de color de la sección 7 de SYSTEM_DESIGN.md.
 * Es la única fuente de colores de la app: ninguna pantalla define colores sueltos.
 */
@Immutable
data class BestIdColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val track: Color,
    /** Borde decorativo y punteado (no delimita controles: 1,97:1 sobre surface). */
    val outline: Color,
    /** Borde de controles interactivos. Cumple 3:1 sobre surface y bg (WCAG 1.4.11). */
    val outlineStrong: Color,
    val primary: Color,
    val onPrimary: Color,
    val primarySoft: Color,
    val primaryInk: Color,
    /** Aro del ojal de la placa (botón principal y placa del collar). */
    val eyelet: Color,
    /** Placa del collar y encabezado del carnet: son un objeto, no cambian de noche. */
    val tag: Color,
    val onTag: Color,
    val tagOverdue: Color,
    /** Barra de abajo: oscura en los dos temas, con texto [onTag]. */
    val bar: Color,
    /** Gancho de metal que une la placa con la correa. */
    val hook: Color,
    val alert: Color,
    val alertInk: Color,
    val error: Color,
    /** Color de la sombra de las superficies. */
    val shadow: Color,
    /** Pespunte de la correa, sobre [PetPalette.strap]. */
    val stitch: Color,
    val brand: PetPalette,
    val cat: PetPalette,
    val dog: PetPalette,
    val rabbit: PetPalette,
    val smallMammal: PetPalette,
    val fish: PetPalette,
    val turtle: PetPalette,
    val bird: PetPalette,
    val reptile: PetPalette,
    val other: PetPalette,
)

val LightBestIdColors = BestIdColors(
    isDark = false,
    bg = Color(0xFFF1FBF7),
    surface = Color(0xFFFFFFFF),
    ink = Color(0xFF10312A),
    muted = Color(0xFF4A6059),
    line = Color(0xFFDCE5E1),
    track = Color(0xFFDFECE6),
    outline = Color(0xFFA9BDB5),
    outlineStrong = Color(0xFF6B8279),
    primary = Color(0xFF0F4A3C),
    onPrimary = Color(0xFFFFFFFF),
    primarySoft = Color(0xFFD3F2E6),
    primaryInk = Color(0xFF10312A),
    eyelet = Color(0xFF8FCDB9),
    tag = Color(0xFF0F4A3C),
    onTag = Color(0xFFFFFFFF),
    tagOverdue = Color(0xFFCC2F17),
    bar = Color(0xFF10312A),
    hook = Color(0xFF7C918A),
    alert = Color(0xFFFFDCD3),
    alertInk = Color(0xFF6E1A0B),
    error = Color(0xFFCC2F17),
    shadow = Color(0xFF10312A).copy(alpha = 0.18f),
    stitch = Color(0xFFFFFFFF).copy(alpha = 0.55f),
    brand = PetPalette(ground = Color(0xFFB5E8D3), soft = Color(0xFFF1FBF7), strap = Color(0xFFE23D78)),
    cat = PetPalette(ground = Color(0xFFC9BBFF), soft = Color(0xFFF5F1FF), strap = Color(0xFFE23D78)),
    dog = PetPalette(ground = Color(0xFFFFD39B), soft = Color(0xFFFFF6EA), strap = Color(0xFF1F7FB5)),
    rabbit = PetPalette(ground = Color(0xFFFFBCD0), soft = Color(0xFFFFF2F6), strap = Color(0xFF7A5AE0)),
    smallMammal = PetPalette(ground = Color(0xFFF2CF7E), soft = Color(0xFFFFF9E9), strap = Color(0xFFD9532C)),
    fish = PetPalette(ground = Color(0xFF8FE3DA), soft = Color(0xFFECFAF8), strap = Color(0xFFF4B400)),
    turtle = PetPalette(ground = Color(0xFFC3E58C), soft = Color(0xFFF5FBE9), strap = Color(0xFFF08A24)),
    bird = PetPalette(ground = Color(0xFFA8DDFF), soft = Color(0xFFEFF8FF), strap = Color(0xFF9A6238)),
    reptile = PetPalette(ground = Color(0xFFFFDD6B), soft = Color(0xFFFFFAE5), strap = Color(0xFF8B5E3C)),
    other = PetPalette(ground = Color(0xFFFFAF9A), soft = Color(0xFFFFF3EF), strap = Color(0xFF6B4BD8)),
)

/** De noche: los botones se aclaran y los fondos se apagan. Correas, placas, dibujos y stickers no cambian. */
val DarkBestIdColors = LightBestIdColors.copy(
    isDark = true,
    bg = Color(0xFF0E1A17),
    surface = Color(0xFF182924),
    ink = Color(0xFFEDF7F3),
    muted = Color(0xFFAEC4BC),
    line = Color(0xFF2C403A),
    track = Color(0xFF263A34),
    outline = Color(0xFF4E665E),
    outlineStrong = Color(0xFF7F978E),
    primary = Color(0xFF9FE6CB),
    onPrimary = Color(0xFF10312A),
    primarySoft = Color(0xFF234339),
    primaryInk = Color(0xFFEDF7F3),
    eyelet = Color(0xFF0F4A3C),
    alert = Color(0xFF4A1F1A),
    alertInk = Color(0xFFFFC9BE),
    error = Color(0xFFFF9C88),
    shadow = Color(0xFF000000).copy(alpha = 0.4f),
    brand = LightBestIdColors.brand.copy(ground = Color(0xFF1D4A3D), soft = Color(0xFF0E1A17)),
    cat = LightBestIdColors.cat.copy(ground = Color(0xFF3B2F73), soft = Color(0xFF16121F)),
    dog = LightBestIdColors.dog.copy(ground = Color(0xFF5E3E12), soft = Color(0xFF1C150C)),
    rabbit = LightBestIdColors.rabbit.copy(ground = Color(0xFF6B2A45), soft = Color(0xFF1F1218)),
    smallMammal = LightBestIdColors.smallMammal.copy(ground = Color(0xFF5A4614), soft = Color(0xFF1B170D)),
    fish = LightBestIdColors.fish.copy(ground = Color(0xFF12505A), soft = Color(0xFF0C191C)),
    turtle = LightBestIdColors.turtle.copy(ground = Color(0xFF355520), soft = Color(0xFF131A0E)),
    bird = LightBestIdColors.bird.copy(ground = Color(0xFF1B4A6B), soft = Color(0xFF0E1820)),
    reptile = LightBestIdColors.reptile.copy(ground = Color(0xFF574A0F), soft = Color(0xFF1A180C)),
    other = LightBestIdColors.other.copy(ground = Color(0xFF6B2F22), soft = Color(0xFF1F1310)),
)

/** Los fondos y tintes de una pantalla, con el color de la mascota. De noche también las tarjetas. */
internal fun BestIdColors.tintedBy(palette: PetPalette): BestIdColors {
    val tinted = copy(bg = palette.soft, primarySoft = lerp(palette.soft, palette.ground, if (isDark) 0.7f else 0.4f))
    return if (!isDark) tinted else tinted.copy(
        surface = lerp(palette.soft, palette.ground, 0.25f),
        track = lerp(palette.soft, palette.ground, 0.45f),
        line = lerp(palette.soft, palette.ground, 0.6f),
    )
}

/** Traducción de los tokens al esquema de Material 3, para que sus componentes hereden los colores. */
internal fun BestIdColors.toMaterialColorScheme(): ColorScheme = (if (isDark) darkColorScheme() else lightColorScheme()).copy(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primarySoft,
    onPrimaryContainer = primaryInk,
    secondary = primary,
    onSecondary = onPrimary,
    secondaryContainer = primarySoft,
    onSecondaryContainer = primaryInk,
    tertiary = alertInk,
    onTertiary = onPrimary,
    tertiaryContainer = alert,
    onTertiaryContainer = alertInk,
    background = bg,
    onBackground = ink,
    surface = surface,
    onSurface = ink,
    surfaceVariant = track,
    onSurfaceVariant = muted,
    surfaceContainerLowest = surface,
    surfaceContainerLow = surface,
    surfaceContainer = surface,
    surfaceContainerHigh = surface,
    surfaceContainerHighest = track,
    inverseSurface = ink,
    inverseOnSurface = surface,
    inversePrimary = primarySoft,
    outline = outlineStrong,
    outlineVariant = line,
    error = error,
    onError = onPrimary,
    errorContainer = alert,
    onErrorContainer = alertInk,
    scrim = if (isDark) Color(0xFF000000) else ink,
)
